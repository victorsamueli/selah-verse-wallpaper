package church.rlcf.versewallpaper.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CosmosColorScheme = darkColorScheme(
    primary = Color(0xFF9BB6FF),
    onPrimary = Color(0xFF0A1B47),
    primaryContainer = Color(0xFF1F3673),
    onPrimaryContainer = Color(0xFFDDE6FF),
    secondary = Color(0xFFF0C674),
    onSecondary = Color(0xFF2B1D00),
    secondaryContainer = Color(0xFF42300E),
    onSecondaryContainer = Color(0xFFFFE4AF),
    background = Color(0xFF090D18),
    onBackground = Color(0xFFECEFF8),
    surface = Color(0xFF101628),
    onSurface = Color(0xFFECEFF8),
    surfaceVariant = Color(0xFF1A2238),
    onSurfaceVariant = Color(0xFFAEB8D4),
    outline = Color(0xFF394466),
)

@Composable
fun CosmosVerseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CosmosColorScheme,
        content = content,
    )
}
