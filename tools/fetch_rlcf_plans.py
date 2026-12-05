#!/usr/bin/env python3
"""Fetch RLCF 2026 memory verse plans (Adults & Youth, Primary, Preschool)
and export normalized JSON for the Android app plus AI image prompt metadata.
"""

from __future__ import annotations

import argparse
import json
import re
import sys
import urllib.request
from pathlib import Path

PLANS = [
    {
        "id": "adult",
        "label": "Adults & Youth",
        "url": "https://rlcf.church/page-data/memory-verses/plan/2026/page-data.json",
    },
    {
        "id": "primary",
        "label": "Primary",
        "url": "https://rlcf.church/page-data/memory-verses/plan/2026/primary/page-data.json",
    },
    {
        "id": "preschool",
        "label": "Preschool",
        "url": "https://rlcf.church/page-data/memory-verses/plan/2026/preschool/page-data.json",
    },
]

# Diverse dramatic cosmos & cinematic landscape themes to keep all 152 wallpapers
# visually distinct while ensuring a darker/calm middle band for verse legibility.
THEME_PALETTES = [
    "deep indigo cosmic nebula with faint gold stardust and quiet dark central space",
    "dramatic alpine mountain peaks above misty clouds under twilight aurora borealis",
    "golden hour sunbeams piercing dramatic storm clouds over a calm dark ocean horizon",
    "deep teal and violet milky way night sky reflected on still mirror-like mountain lake",
    "cinematic desert canyon silhouettes under a vast twilight sky with distant stars",
    "majestic waterfall mist glowing softly in golden dusk light surrounded by dark basalt cliffs",
    "bioluminescent deep blue ocean waves beneath a sweeping starry cosmos",
    "fiery amber and crimson sunset clouds parting over dark rolling hills",
    "snow-capped Himalayan ridge glowing in first dawn light with deep navy sky above",
    "ancient cedar forest silhouette against a luminous emerald and violet night sky",
    "vast tranquil fjord under northern lights with dark shadowed water in the center",
    "celestial spiral galaxy and soft cosmic dust clouds in obsidian and warm bronze tones",
]


def slugify(text: str) -> str:
    slug = re.sub(r"[^a-z0-9]+", "_", text.lower()).strip("_")
    return slug[:48]


def fetch_json(url: str) -> dict:
    req = urllib.request.Request(url, headers={"User-Agent": "RLCFVerseWallpaper/1.0"})
    with urllib.request.urlopen(req, timeout=20) as resp:
        return json.loads(resp.read().decode("utf-8"))


def build_prompt(plan_label: str, index: int, verse: dict) -> str:
    palette = THEME_PALETTES[index % len(THEME_PALETTES)]
    ref = verse["reference"]
    vtype = "Promise" if verse["verseType"] == "PRO" else "Command"
    # Keep prompt concise, atmospheric, vertical 9:16, zero embedded text, calm center band
    return (
        f"Vertical 9:16 portrait mobile phone wallpaper background artwork inspired by the mood of "
        f"{ref} ({vtype} - {plan_label}). Bold dramatic cosmos and cinematic landscape: {palette}. "
        f"Rich atmospheric depth, subtle vignette, calm darker uncluttered middle area suitable for white text overlay. "
        f"Photorealistic digital matte painting, ultra sharp, 8k detail. "
        f"Strictly NO text, NO letters, NO words, NO numbers, NO watermarks, NO borders."
    )


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--verify", action="store_true", help="Verify existing exported JSON")
    args = parser.parse_args()

    repo_root = Path(__file__).resolve().parent.parent
    android_assets_json = repo_root / "android" / "app" / "src" / "main" / "assets" / "plans" / "rlcf_2026_plans.json"
    prompts_json = repo_root / "tools" / "verse_prompts.json"

    if args.verify:
        if not android_assets_json.exists() or not prompts_json.exists():
            print("Missing exported JSON files.", file=sys.stderr)
            return 1
        data = json.loads(android_assets_json.read_text(encoding="utf-8"))
        prompts = json.loads(prompts_json.read_text(encoding="utf-8"))
        total = sum(len(p["verses"]) for p in data["plans"])
        assert total == 152, f"Expected 152 verses, got {total}"
        assert len(prompts) == 152, f"Expected 152 prompts, got {len(prompts)}"
        for plan in data["plans"]:
            for v in plan["verses"]:
                assert v["text"].strip(), f"Empty text for {v['id']}"
                assert v["reference"].strip(), f"Empty reference for {v['id']}"
                assert v["assetFileName"].endswith(".webp"), f"Bad asset name {v['assetFileName']}"
        print(f"Verified {len(data['plans'])} plans, {total} total verses.")
        return 0

    exported_plans = []
    prompt_entries = []
    global_idx = 0

    for plan in PLANS:
        raw = fetch_json(plan["url"])
        ctx = raw["result"]["pageContext"]
        raw_verses = ctx["memoryVerses"]
        verses = []
        for idx, item in enumerate(raw_verses):
            date_str = item["date"]
            ref_slug = slugify(item["reference"])
            asset_filename = f"{idx + 1:02d}_{date_str}_{ref_slug}.webp"
            verse_obj = {
                "id": item["id"],
                "weekNumber": idx + 1,
                "date": date_str,
                "verseType": item["verseType"],
                "text": item["text"].strip(),
                "reference": item["reference"].strip(),
                "translation": item.get("translation", "NASB").strip(),
                "assetFileName": asset_filename,
            }
            verses.append(verse_obj)
            prompt_entries.append(
                {
                    "planId": plan["id"],
                    "planLabel": plan["label"],
                    "weekNumber": idx + 1,
                    "date": date_str,
                    "reference": verse_obj["reference"],
                    "verseType": verse_obj["verseType"],
                    "text": verse_obj["text"],
                    "assetFileName": asset_filename,
                    "rawImageName": f"{idx + 1:02d}_{date_str}_{ref_slug}.png",
                    "prompt": build_prompt(plan["label"], global_idx, verse_obj),
                }
            )
            global_idx += 1

        exported_plans.append(
            {
                "id": plan["id"],
                "label": plan["label"],
                "year": 2026,
                "verses": verses,
            }
        )

    android_assets_json.parent.mkdir(parents=True, exist_ok=True)
    android_assets_json.write_text(
        json.dumps({"year": 2026, "source": "https://rlcf.church/memory-verses/plan/2026/", "plans": exported_plans}, indent=2, ensure_ascii=False),
        encoding="utf-8",
    )
    prompts_json.parent.mkdir(parents=True, exist_ok=True)
    prompts_json.write_text(json.dumps(prompt_entries, indent=2, ensure_ascii=False), encoding="utf-8")

    counts = {p["id"]: len(p["verses"]) for p in exported_plans}
    print(f"Exported plans: {counts} (total={sum(counts.values())})")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
