package church.rlcf.versewallpaper.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import church.rlcf.versewallpaper.data.WallpaperTarget
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    uiState: MainUiState,
    onToggleWallpaper: (Boolean) -> Unit,
    onToggleWidget: (Boolean) -> Unit,
    onTargetSelected: (WallpaperTarget) -> Unit,
    onOpenStudioWallpaper: () -> Unit,
    onOpenStudioWidget: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val wallpaperEnabled = uiState.prefs.outputMode.isWallpaperEnabled
    val widgetEnabled = uiState.prefs.outputMode.isWidgetEnabled

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Selah Catchphrase & Intent Description
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "Pause. Behold. Remember.",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = "Keep God's Word before your eyes all day so you can familiarize and memorize Scripture effortlessly.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }

        // Card 1: Wallpaper Preview + On/Off Switch
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(22.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Wallpaper",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = if (wallpaperEnabled) {
                                "Active · ${uiState.prefs.target.label}"
                            } else {
                                "Off · Paused"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = wallpaperEnabled,
                        onCheckedChange = onToggleWallpaper,
                    )
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.54f)
                            .aspectRatio(9f / 16f)
                            .clip(RoundedCornerShape(20.dp))
                            .border(
                                1.5.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                                RoundedCornerShape(20.dp),
                            )
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .alpha(if (wallpaperEnabled) 1f else 0.45f)
                            .clickable { onOpenStudioWallpaper() },
                        contentAlignment = Alignment.Center,
                    ) {
                        val wallBmp = uiState.wallpaperPreviewBitmap
                        if (wallBmp != null) {
                            Image(
                                bitmap = wallBmp.asImageBitmap(),
                                contentDescription = uiState.activeVerse?.reference ?: "Wallpaper preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
                        } else {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                        }

                        if (!wallpaperEnabled) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Text(
                                    text = "Wallpaper Off",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }

                // Target selector directly underneath the Wallpaper preview
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    WallpaperTarget.entries.forEachIndexed { idx, target ->
                        SegmentedButton(
                            selected = uiState.prefs.target == target,
                            onClick = { onTargetSelected(target) },
                            shape = SegmentedButtonDefaults.itemShape(idx, WallpaperTarget.entries.size),
                        ) {
                            Text(target.label, fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onOpenStudioWallpaper) {
                        Text("Customize in Studio")
                    }
                }
            }
        }

        // Card 2: Home Widget Preview + On/Off Switch
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(22.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Home Screen Widget",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = when {
                                !widgetEnabled -> "Off · Paused"
                                uiState.hasPlacedWidgets -> "Active on Home Screen"
                                else -> "On · Tap switch or Studio to pin"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = widgetEnabled,
                        onCheckedChange = onToggleWidget,
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9.5f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1B2B4B), Color(0xFF2B2246), Color(0xFF142D38))
                            )
                        )
                        .padding(12.dp)
                        .alpha(if (widgetEnabled) 1f else 0.45f)
                        .clickable { onOpenStudioWidget() },
                    contentAlignment = Alignment.Center,
                ) {
                    val widBmp = uiState.widgetPreviewBitmap
                    if (widBmp != null) {
                        Image(
                            bitmap = widBmp.asImageBitmap(),
                            contentDescription = "Widget preview",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                        )
                    } else {
                        CircularProgressIndicator(modifier = Modifier.size(26.dp))
                    }

                    if (!widgetEnabled) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text(
                                text = "Widget Off",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onOpenStudioWidget) {
                        Text("Customize Widget")
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))
    }
}
