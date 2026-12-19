package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DiamondDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = OnGoldText,
    primaryContainer = GoldAmberDark,
    onPrimaryContainer = GoldLight,
    secondary = ElectricViolet,
    onSecondary = SlateText,
    secondaryContainer = RoyalAmethyst,
    onSecondaryContainer = BrightViolet,
    tertiary = DiamondCyan,
    onTertiary = ObsidianNavy,
    tertiaryContainer = InfoContainer,
    onTertiaryContainer = DiamondIce,
    background = ObsidianNavy,
    onBackground = SlateText,
    surface = MidnightVault,
    onSurface = SlateText,
    surfaceVariant = IndigoSurface,
    onSurfaceVariant = MutedLavender,
    outline = SoftLavenderBorder,
    outlineVariant = Color(0xFF282D59),
    error = CrimsonDanger,
    onError = SlateText,
    errorContainer = CrimsonContainer,
    onErrorContainer = Color(0xFFFFB4B4)
)

val DiamondShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private fun Color(hex: Long) = androidx.compose.ui.graphics.Color(hex)

@Composable
fun DiamondRewardsTheme(
    isHindi: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DiamondDarkColorScheme,
        typography = buildAppTypography(isHindi = isHindi),
        shapes = DiamondShapes,
        content = content
    )
}
