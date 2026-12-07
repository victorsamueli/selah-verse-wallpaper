package church.rlcf.versewallpaper.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private data class TourStep(
    val title: String,
    val subtitle: String,
    val description: String,
    val icon: ImageVector,
)

private val TOUR_STEPS = listOf(
    TourStep(
        title = "Welcome to Selah",
        subtitle = "Pause. Behold. Remember.",
        description = "Selah keeps God's Word before your eyes all day so you can familiarize yourself with and memorize Scripture effortlessly.",
        icon = Icons.AutoMirrored.Rounded.MenuBook,
    ),
    TourStep(
        title = "Home: Instant Control",
        subtitle = "Wallpaper, Targets & Widget",
        description = "Use the Home tab to preview your Wallpaper and Widget, choose Lock Screen / Home Screen / Both, and toggle either output ON or OFF.",
        icon = Icons.Rounded.Wallpaper,
    ),
    TourStep(
        title = "Studio: Make It Yours",
        subtitle = "Typography, Blur & Loop Carousel",
        description = "Switch to Studio to spin through backdrops endlessly or pick your own photo, choose fonts, alignment, colors, blur, and dark hue.",
        icon = Icons.Rounded.AutoAwesome,
    ),
    TourStep(
        title = "Database & Curated Lists",
        subtitle = "Read-Only Curated or Custom Lists",
        description = "Browse predefined curated lists (preview their CSV before adding), or build your own Custom Database via paste, CSV/TSV import, or Bible app Share.",
        icon = Icons.Rounded.Share,
    ),
    TourStep(
        title = "Schedule: Automatic Renewal",
        subtitle = "Weekly or Daily Rotation",
        description = "Open the Schedule tab to set Weekly (default Sunday 12:00 AM) or Daily rotation, choose exact time, and download optional extra wallpaper packs.",
        icon = Icons.Rounded.Schedule,
    ),
)

@Composable
fun GuidedTourDialog(
    onDismiss: () -> Unit,
) {
    var stepIndex by remember { mutableIntStateOf(0) }
    val step = TOUR_STEPS[stepIndex]
    val isLast = stepIndex == TOUR_STEPS.lastIndex

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false),
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(24.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Step ${stepIndex + 1} of ${TOUR_STEPS.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    TextButton(onClick = onDismiss) {
                        Text("Skip")
                    }
                }

                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = step.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(32.dp),
                    )
                }

                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = step.subtitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = step.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                // Progress dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    TOUR_STEPS.indices.forEach { idx ->
                        Box(
                            modifier = Modifier
                                .size(if (idx == stepIndex) 10.dp else 7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx == stepIndex) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                ),
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (stepIndex > 0) {
                        TextButton(onClick = { stepIndex-- }) {
                            Text("Back")
                        }
                    } else {
                        Spacer(Modifier.width(64.dp))
                    }

                    Button(
                        onClick = {
                            if (isLast) onDismiss() else stepIndex++
                        },
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(if (isLast) "Get Started" else "Next")
                    }
                }
            }
        }
    }
}
