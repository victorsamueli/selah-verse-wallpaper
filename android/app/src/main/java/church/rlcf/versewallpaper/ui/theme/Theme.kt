package church.rlcf.versewallpaper.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import church.rlcf.versewallpaper.data.ThemeAccent
import church.rlcf.versewallpaper.data.ThemeAppearance

private fun darkSchemeFor(accent: ThemeAccent): ColorScheme = when (accent) {
    ThemeAccent.GOLD -> darkColorScheme(
        primary = Color(0xFFF0C674),
        onPrimary = Color(0xFF2B1D00),
        primaryContainer = Color(0xFF42300E),
        onPrimaryContainer = Color(0xFFFFE4AF),
        secondary = Color(0xFFF0C674),
        onSecondary = Color(0xFF2B1D00),
        secondaryContainer = Color(0xFF3E2D0F),
        onSecondaryContainer = Color(0xFFFFE4AF),
        background = Color(0xFF090D18),
        onBackground = Color(0xFFECEFF8),
        surface = Color(0xFF101628),
        onSurface = Color(0xFFECEFF8),
        surfaceVariant = Color(0xFF1A2238),
        onSurfaceVariant = Color(0xFFAEB8D4),
        outline = Color(0xFF394466),
    )
    ThemeAccent.INDIGO -> darkColorScheme(
        primary = Color(0xFF9BB6FF),
        onPrimary = Color(0xFF0A1B47),
        primaryContainer = Color(0xFF1F3673),
        onPrimaryContainer = Color(0xFFDDE6FF),
        secondary = Color(0xFFA8C0FF),
        onSecondary = Color(0xFF0A1B47),
        secondaryContainer = Color(0xFF23345F),
        onSecondaryContainer = Color(0xFFDDE6FF),
        background = Color(0xFF090D18),
        onBackground = Color(0xFFECEFF8),
        surface = Color(0xFF101628),
        onSurface = Color(0xFFECEFF8),
        surfaceVariant = Color(0xFF1A2238),
        onSurfaceVariant = Color(0xFFAEB8D4),
        outline = Color(0xFF394466),
    )
    ThemeAccent.TEAL -> darkColorScheme(
        primary = Color(0xFF6ED6DF),
        onPrimary = Color(0xFF002A30),
        primaryContainer = Color(0xFF124752),
        onPrimaryContainer = Color(0xFFCBF8FC),
        secondary = Color(0xFF6ED6DF),
        onSecondary = Color(0xFF002A30),
        secondaryContainer = Color(0xFF143E46),
        onSecondaryContainer = Color(0xFFCBF8FC),
        background = Color(0xFF0A0F14),
        onBackground = Color(0xFFEAF3F5),
        surface = Color(0xFF111B22),
        onSurface = Color(0xFFEAF3F5),
        surfaceVariant = Color(0xFF1A2730),
        onSurfaceVariant = Color(0xFFA5BDC2),
        outline = Color(0xFF334B54),
    )
    ThemeAccent.EMERALD -> darkColorScheme(
        primary = Color(0xFF7AD9A3),
        onPrimary = Color(0xFF062916),
        primaryContainer = Color(0xFF164A2D),
        onPrimaryContainer = Color(0xFFD0FCE2),
        secondary = Color(0xFF7AD9A3),
        onSecondary = Color(0xFF062916),
        secondaryContainer = Color(0xFF183D28),
        onSecondaryContainer = Color(0xFFD0FCE2),
        background = Color(0xFF0A100D),
        onBackground = Color(0xFFE9F4EE),
        surface = Color(0xFF111C16),
        onSurface = Color(0xFFE9F4EE),
        surfaceVariant = Color(0xFF1B2B22),
        onSurfaceVariant = Color(0xFFA7C2B3),
        outline = Color(0xFF334E3F),
    )
    ThemeAccent.ROSE -> darkColorScheme(
        primary = Color(0xFFF4A2B8),
        onPrimary = Color(0xFF3C091B),
        primaryContainer = Color(0xFF5D1931),
        onPrimaryContainer = Color(0xFFFFDCE5),
        secondary = Color(0xFFF4A2B8),
        onSecondary = Color(0xFF3C091B),
        secondaryContainer = Color(0xFF4F182B),
        onSecondaryContainer = Color(0xFFFFDCE5),
        background = Color(0xFF120B0F),
        onBackground = Color(0xFFF7ECEF),
        surface = Color(0xFF1D1218),
        onSurface = Color(0xFFF7ECEF),
        surfaceVariant = Color(0xFF2B1B24),
        onSurfaceVariant = Color(0xFFD1B3BF),
        outline = Color(0xFF533543),
    )
    ThemeAccent.VIOLET -> darkColorScheme(
        primary = Color(0xFFC6A8FF),
        onPrimary = Color(0xFF240954),
        primaryContainer = Color(0xFF3B1F78),
        onPrimaryContainer = Color(0xFFEBDDFF),
        secondary = Color(0xFFC6A8FF),
        onSecondary = Color(0xFF240954),
        secondaryContainer = Color(0xFF341D63),
        onSecondaryContainer = Color(0xFFEBDDFF),
        background = Color(0xFF0D0A14),
        onBackground = Color(0xFFF2EDFC),
        surface = Color(0xFF161124),
        onSurface = Color(0xFFF2EDFC),
        surfaceVariant = Color(0xFF211A36),
        onSurfaceVariant = Color(0xFFB9AED6),
        outline = Color(0xFF433866),
    )
}

private fun lightSchemeFor(accent: ThemeAccent): ColorScheme = when (accent) {
    ThemeAccent.GOLD -> lightColorScheme(
        primary = Color(0xFF9A6B12),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFDE8BE),
        onPrimaryContainer = Color(0xFF3B2600),
        secondary = Color(0xFFA8720C),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFCE4B4),
        onSecondaryContainer = Color(0xFF3B2600),
        background = Color(0xFFF7F8FC),
        onBackground = Color(0xFF151926),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF151926),
        surfaceVariant = Color(0xFFECEFF6),
        onSurfaceVariant = Color(0xFF545E75),
        outline = Color(0xFFC4CCE0),
    )
    ThemeAccent.INDIGO -> lightColorScheme(
        primary = Color(0xFF3252B2),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFDAE4FF),
        onPrimaryContainer = Color(0xFF0B1F5C),
        secondary = Color(0xFF3252B2),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE0E8FF),
        onSecondaryContainer = Color(0xFF0B1F5C),
        background = Color(0xFFF6F7FC),
        onBackground = Color(0xFF141826),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF141826),
        surfaceVariant = Color(0xFFEAEEF8),
        onSurfaceVariant = Color(0xFF525C76),
        outline = Color(0xFFC2CBE0),
    )
    ThemeAccent.TEAL -> lightColorScheme(
        primary = Color(0xFF0C7480),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFC7F2F7),
        onPrimaryContainer = Color(0xFF00282E),
        secondary = Color(0xFF0C7480),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD2F4F8),
        onSecondaryContainer = Color(0xFF00282E),
        background = Color(0xFFF4F9FA),
        onBackground = Color(0xFF121C1E),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF121C1E),
        surfaceVariant = Color(0xFFE6F0F2),
        onSurfaceVariant = Color(0xFF4F6468),
        outline = Color(0xFFBDD0D4),
    )
    ThemeAccent.EMERALD -> lightColorScheme(
        primary = Color(0xFF157644),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFC9F5DC),
        onPrimaryContainer = Color(0xFF042914),
        secondary = Color(0xFF157644),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD4F6E2),
        onSecondaryContainer = Color(0xFF042914),
        background = Color(0xFFF5FAF7),
        onBackground = Color(0xFF121D17),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF121D17),
        surfaceVariant = Color(0xFFE6F1EB),
        onSurfaceVariant = Color(0xFF4F6558),
        outline = Color(0xFFBFD2C6),
    )
    ThemeAccent.ROSE -> lightColorScheme(
        primary = Color(0xFFB33258),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFD9E3),
        onPrimaryContainer = Color(0xFF3F0619),
        secondary = Color(0xFFB33258),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFFE1E9),
        onSecondaryContainer = Color(0xFF3F0619),
        background = Color(0xFFFCF7F9),
        onBackground = Color(0xFF211419),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF211419),
        surfaceVariant = Color(0xFFF4EAEF),
        onSurfaceVariant = Color(0xFF6B535D),
        outline = Color(0xFFD8C1CB),
    )
    ThemeAccent.VIOLET -> lightColorScheme(
        primary = Color(0xFF6538B4),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE7DAFF),
        onPrimaryContainer = Color(0xFF220554),
        secondary = Color(0xFF6538B4),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFEDE2FF),
        onSecondaryContainer = Color(0xFF220554),
        background = Color(0xFFF8F6FC),
        onBackground = Color(0xFF181424),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF181424),
        surfaceVariant = Color(0xFFEEEAF7),
        onSurfaceVariant = Color(0xFF5C5473),
        outline = Color(0xFFCAC2DF),
    )
}

@Composable
fun isAppDarkTheme(appearance: ThemeAppearance): Boolean = when (appearance) {
    ThemeAppearance.SYSTEM -> isSystemInDarkTheme()
    ThemeAppearance.LIGHT -> false
    ThemeAppearance.DARK -> true
}

@Composable
fun CosmosVerseTheme(
    appearance: ThemeAppearance = ThemeAppearance.SYSTEM,
    accent: ThemeAccent = ThemeAccent.GOLD,
    content: @Composable () -> Unit,
) {
    val isDark = isAppDarkTheme(appearance)
    MaterialTheme(
        colorScheme = if (isDark) darkSchemeFor(accent) else lightSchemeFor(accent),
        content = content,
    )
}
