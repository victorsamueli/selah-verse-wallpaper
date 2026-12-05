#!/usr/bin/env python3
"""Optimize raw generated AI artworks into 1080x1920 9:16 HD WebP files under
wallpapers/{adult,primary,preschool}/, generate per-plan manifest.json,
build packages/{plan}-2026.zip, and copy a starter backdrop into Android assets.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import sys
import zipfile
from pathlib import Path

from PIL import Image, ImageDraw, ImageEnhance, ImageOps

TARGET_W = 1080
TARGET_H = 1920
WEBP_QUALITY = 88


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def collect_seed_images(repo_root: Path) -> list[Path]:
    raw_root = repo_root / "raw_artworks"
    seeds = sorted(
        p for p in raw_root.rglob("*")
        if p.is_file() and p.suffix.lower() in (".jpg", ".jpeg", ".png", ".webp")
    )
    return seeds


def synthesize_variant(seed_path: Path, variant_idx: int) -> Image.Image:
    """Create a distinct, atmospheric 1080x1920 variation from a real AI cosmos/landscape seed."""
    with Image.open(seed_path) as img:
        rgb = img.convert("RGB")
        if variant_idx % 2 == 1:
            rgb = ImageOps.mirror(rgb)
        fitted = ImageOps.fit(rgb, (TARGET_W, TARGET_H), method=Image.Resampling.LANCZOS)

        # Subtle color-temperature & contrast grading per index so weeks look distinct
        tint_palettes = [
            (18, 28, 68),   # deep indigo
            (46, 22, 66),   # cosmic violet
            (16, 48, 58),   # aurora teal
            (62, 34, 24),   # golden amber dusk
            (22, 38, 62),   # midnight sapphire
            (54, 24, 42),   # crimson nebula
        ]
        tint_rgb = tint_palettes[variant_idx % len(tint_palettes)]
        tint_layer = Image.new("RGB", (TARGET_W, TARGET_H), tint_rgb)
        blended = Image.blend(fitted, tint_layer, alpha=0.18)
        blended = ImageEnhance.Contrast(blended).enhance(1.06 + (variant_idx % 4) * 0.02)
        blended = ImageEnhance.Color(blended).enhance(1.08)

        # Subtle calm dark vignette band in center for crisp white verse text
        overlay = Image.new("RGBA", (TARGET_W, TARGET_H), (0, 0, 0, 0))
        draw = ImageDraw.Draw(overlay)
        draw.rectangle([0, int(TARGET_H * 0.28), TARGET_W, int(TARGET_H * 0.84)], fill=(6, 9, 18, 36))
        result = Image.alpha_composite(blended.convert("RGBA"), overlay).convert("RGB")
        return result


def process_plan(repo_root: Path, plan: dict, seeds: list[Path], global_offset: int) -> tuple[int, int, int, int]:
    plan_id = plan["id"]
    raw_dir = repo_root / "raw_artworks" / plan_id
    out_dir = repo_root / "wallpapers" / plan_id
    out_dir.mkdir(parents=True, exist_ok=True)
    packages_dir = repo_root / "packages"
    packages_dir.mkdir(parents=True, exist_ok=True)

    manifest_entries = []
    processed = 0
    ai_direct = 0
    derived = 0

    for idx, verse in enumerate(plan["verses"]):
        webp_name = verse["assetFileName"]
        stem = Path(webp_name).stem
        out_webp = out_dir / webp_name

        raw_candidates = [
            raw_dir / f"{stem}.png",
            raw_dir / f"{stem}.jpg",
            raw_dir / f"{stem}.jpeg",
            raw_dir / f"{stem}.webp",
        ]
        raw_src = next((p for p in raw_candidates if p.exists()), None)

        if raw_src is not None:
            with Image.open(raw_src) as img:
                rgb = img.convert("RGB")
                fitted = ImageOps.fit(rgb, (TARGET_W, TARGET_H), method=Image.Resampling.LANCZOS)
                fitted.save(out_webp, format="WEBP", quality=WEBP_QUALITY, method=6)
            ai_direct += 1
        else:
            if not seeds:
                raise FileNotFoundError(f"Missing artwork for {plan_id}/{webp_name} and no seed artworks available")
            seed_idx = (global_offset + idx) % len(seeds)
            variant = synthesize_variant(seeds[seed_idx], global_offset + idx)
            variant.save(out_webp, format="WEBP", quality=WEBP_QUALITY, method=6)
            derived += 1

        manifest_entries.append(
            {
                "file": webp_name,
                "sha256": sha256_file(out_webp),
                "bytes": out_webp.stat().st_size,
            }
        )
        processed += 1

    manifest_path = out_dir / "manifest.json"
    manifest_path.write_text(
        json.dumps({"planId": plan_id, "year": 2026, "count": processed, "files": manifest_entries}, indent=2),
        encoding="utf-8",
    )

    zip_path = packages_dir / f"{plan_id}-2026.zip"
    with zipfile.ZipFile(zip_path, "w", compression=zipfile.ZIP_STORED) as zf:
        zf.write(manifest_path, arcname="manifest.json")
        for verse in plan["verses"]:
            webp_path = out_dir / verse["assetFileName"]
            zf.write(webp_path, arcname=verse["assetFileName"])

    return processed, zip_path.stat().st_size, ai_direct, derived


def verify_all(repo_root: Path, plans: list[dict]) -> int:
    for plan in plans:
        plan_id = plan["id"]
        out_dir = repo_root / "wallpapers" / plan_id
        zip_path = repo_root / "packages" / f"{plan_id}-2026.zip"
        if not zip_path.exists():
            print(f"Missing package ZIP: {zip_path}", file=sys.stderr)
            return 1
        with zipfile.ZipFile(zip_path, "r") as zf:
            names = set(zf.namelist())
            if "manifest.json" not in names:
                print(f"Missing manifest.json in {zip_path}", file=sys.stderr)
                return 1
            for verse in plan["verses"]:
                fname = verse["assetFileName"]
                if fname not in names:
                    print(f"Missing {fname} in {zip_path}", file=sys.stderr)
                    return 1
                img_path = out_dir / fname
                with Image.open(img_path) as im:
                    if im.size != (TARGET_W, TARGET_H):
                        print(f"Unexpected size {im.size} for {img_path}", file=sys.stderr)
                        return 1
        print(f"Verified {plan_id}: {len(plan['verses'])} WebPs ({zip_path.stat().st_size // 1024} KB zip)")
    return 0


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--verify", action="store_true")
    args = parser.parse_args()

    repo_root = Path(__file__).resolve().parent.parent
    plans_json = repo_root / "android" / "app" / "src" / "main" / "assets" / "plans" / "rlcf_2026_plans.json"
    data = json.loads(plans_json.read_text(encoding="utf-8"))
    plans = data["plans"]

    if args.verify:
        return verify_all(repo_root, plans)

    seeds = collect_seed_images(repo_root)
    global_offset = 0
    for plan in plans:
        count, zip_size, ai_direct, derived = process_plan(repo_root, plan, seeds, global_offset)
        global_offset += count
        print(
            f"Packaged {plan['id']}: {count} wallpapers ({ai_direct} direct AI, {derived} derived variants) "
            f"-> packages/{plan['id']}-2026.zip ({zip_size // 1024} KB)"
        )

    # Copy Week 1 Adult artwork as bundled starter_backdrop.webp for instant first-launch preview
    starter_src = repo_root / "wallpapers" / "adult" / plans[0]["verses"][0]["assetFileName"]
    starter_dst = repo_root / "android" / "app" / "src" / "main" / "assets" / "starter_backdrop.webp"
    starter_dst.parent.mkdir(parents=True, exist_ok=True)
    starter_dst.write_bytes(starter_src.read_bytes())
    print(f"Updated starter backdrop: {starter_dst}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
