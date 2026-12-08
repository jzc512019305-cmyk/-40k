package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val GothicDarkColorScheme = darkColorScheme(
    primary = BrassGold,
    onPrimary = ObsidianHull,
    primaryContainer = BrassDim,
    onPrimaryContainer = BrassBright,
    secondary = WaxCrimson,
    onSecondary = TextPrimary,
    secondaryContainer = CrimsonDark,
    onSecondaryContainer = Parchment,
    tertiary = CrtGreen,
    onTertiary = ObsidianHull,
    tertiaryContainer = CrtGreenDim,
    onTertiaryContainer = CrtGreen,
    background = ObsidianHull,
    onBackground = TextPrimary,
    surface = SteelPlate,
    onSurface = TextPrimary,
    surfaceVariant = IronPanel,
    onSurfaceVariant = TextSecondary,
    outline = BrassDim,
    outlineVariant = RivetBorder,
    error = CrimsonBright,
    onError = TextPrimary
)

@Composable
fun StarWarrantTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GothicDarkColorScheme,
        typography = AppTypography,
        content = content
    )
}
