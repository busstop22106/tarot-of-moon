package com.tarot.of.moon.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MoonDarkScheme = darkColorScheme(
    primary = MoonColors.CrescentGold,
    onPrimary = MoonColors.SkyAbyss,
    primaryContainer = MoonColors.StoneShadowRight,
    onPrimaryContainer = MoonColors.MoonCream,
    secondary = MoonColors.SeafoamMint,
    onSecondary = MoonColors.SkyAbyss,
    tertiary = MoonColors.DustyRose,
    background = MoonColors.SkyAbyss,
    onBackground = MoonColors.MoonCream,
    surface = MoonColors.SkyMidnight,
    onSurface = MoonColors.MoonCream,
    surfaceVariant = MoonColors.StoneShadowRight,
    onSurfaceVariant = MoonColors.MoonSilver,
    outline = MoonColors.CardGlassBorder,
)

@Composable
fun Theme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = MoonDarkScheme,
        typography = Typography,
        content = content,
    )
}
