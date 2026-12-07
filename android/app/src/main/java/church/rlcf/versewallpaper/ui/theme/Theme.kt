package church.rlcf.versewallpaper.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import church.rlcf.versewallpaper.data.AppThemePalette

private fun colorSchemeFor(palette: AppThemePalette): ColorScheme = when (palette) {
    AppThemePalette.COSMOS_GOLD -> darkColorScheme(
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
    AppThemePalette.OCEAN_TEAL -> darkColorScheme(
        primary = Color(0xFF6ED6DF),
        onPrimary = Color(0xFF002A30),
        primaryContainer = Color(0xFF124752),
        onPrimaryContainer = Color(0xFFCBF8FC),
        secondary = Color(0xFFA6F0C6),
        onSecondary = Color(0xFF062917),
        secondaryContainer = Color(0xFF16422C),
        onSecondaryContainer = Color(0xFFD5FCE6),
        background = Color(0xFF071318),
        onBackground = Color(0xFFE8F5F7),
        surface = Color(0xFF0E1F26),
        onSurface = Color(0xFFE8F5F7),
        surfaceVariant = Color(0xFF172D36),
        onSurfaceVariant = Color(0xFFA3C2C9),
        outline = Color(0xFF31505C),
    )
    AppThemePalette.FOREST_EMERALD -> darkColorScheme(
        primary = Color(0xFF7AD9A3),
        onPrimary = Color(0xFF062916),
        primaryContainer = Color(0xFF164A2D),
        onPrimaryContainer = Color(0xFFD0FCE2),
        secondary = Color(0xFFE4C97A),
        onSecondary = Color(0xFF2A2104),
        secondaryContainer = Color(0xFF423510),
        onSecondaryContainer = Color(0xFFFFEEB8),
        background = Color(0xFF08140E),
        onBackground = Color(0xFFE9F4EE),
        surface = Color(0xFF102118),
        onSurface = Color(0xFFE9F4EE),
        surfaceVariant = Color(0xFF193023),
        onSurfaceVariant = Color(0xFFA5C4B2),
        outline = Color(0xFF325441),
    )
    AppThemePalette.CRIMSON_ROSE -> darkColorScheme(
        primary = Color(0xFFF4A2B8),
        onPrimary = Color(0xFF3C091B),
        primaryContainer = Color(0xFF5D1931),
        onPrimaryContainer = Color(0xFFFFDCE5),
        secondary = Color(0xFFF2C57C),
        onSecondary = Color(0xFF2E1B00),
        secondaryContainer = Color(0xFF4B300B),
        onSecondaryContainer = Color(0xFFFFE5BE),
        background = Color(0xFF160910),
        onBackground = Color(0xFFF9ECEF),
        surface = Color(0xFF24111B),
        onSurface = Color(0xFFF9ECEF),
        surfaceVariant = Color(0xFF331927),
        onSurfaceVariant = Color(0xFFD6B2C1),
        outline = Color(0xFF5B3649),
    )
    AppThemePalette.ROYAL_VIOLET -> darkColorScheme(
        primary = Color(0xFFC6A8FF),
        onPrimary = Color(0xFF240954),
        primaryContainer = Color(0xFF3B1F78),
        onPrimaryContainer = Color(0xFFEBDDFF),
        secondary = Color(0xFFF3C37A),
        onSecondary = Color(0xFF2D1B00),
        secondaryContainer = Color(0xFF472F0A),
        onSecondaryContainer = Color(0xFFFFE4BE),
        background = Color(0xFF0F091A),
        onBackground = Color(0xFFF2EDFC),
        surface = Color(0xFF1A122C),
        onSurface = Color(0xFFF2EDFC),
        surfaceVariant = Color(0xFF261C3E),
        onSurfaceVariant = Color(0xFFBDB0DA),
        outline = Color(0xFF483A6E),
    )
    AppThemePalette.AMOLED_BLACK -> darkColorScheme(
        primary = Color(0xFFA8C0FF),
        onPrimary = Color(0xFF0A183D),
        primaryContainer = Color(0xFF1B2B54),
        onPrimaryContainer = Color(0xFFDDE6FF),
        secondary = Color(0xFFF0C674),
        onSecondary = Color(0xFF2B1D00),
        secondaryContainer = Color(0xFF3B2C0D),
        onSecondaryContainer = Color(0xFFFFE4AF),
        background = Color(0xFF000000),
        onBackground = Color(0xFFF0F2F7),
        surface = Color(0xFF0B0D12),
        onSurface = Color(0xFFF0F2F7),
        surfaceVariant = Color(0xFF161922),
        onSurfaceVariant = Color(0xFFAEB5C9),
        outline = Color(0xFF2F3545),
    )
}

@Composable
fun CosmosVerseTheme(
    palette: AppThemePalette = AppThemePalette.COSMOS_GOLD,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = colorSchemeFor(palette),
        content = content,
    )
}
