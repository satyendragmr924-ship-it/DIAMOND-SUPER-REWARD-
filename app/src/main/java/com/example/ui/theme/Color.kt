package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Luxury Vault Palette — Dark Navy Blue & Royal Amethyst Purple
val ObsidianNavy = Color(0xFF0A0E24)
val DeepSpaceNavy = Color(0xFF0E1330)
val MidnightVault = Color(0xFF141A3D)
val IndigoSurface = Color(0xFF1B214C)
val RoyalAmethyst = Color(0xFF2B1A5B)
val DeepPlum = Color(0xFF392075)
val ElectricViolet = Color(0xFF7C4DFF)
val BrightViolet = Color(0xFF9F7AFF)
val SoftLavenderBorder = Color(0xFF443B7C)

// Golden Coins & Diamond Accents
val GoldPrimary = Color(0xFFF5C451)
val GoldLight = Color(0xFFFFE082)
val GoldDeep = Color(0xFFD9941E)
val GoldAmberDark = Color(0xFF7C5100)

val DiamondCyan = Color(0xFF38BDF8)
val DiamondIce = Color(0xFF93E5FF)
val DiamondDeep = Color(0xFF0284C7)

// Semantic Status Colors
val EmeraldSuccess = Color(0xFF22C55E)
val EmeraldContainer = Color(0xFF0F3524)
val AmberPending = Color(0xFFF59E0B)
val AmberContainer = Color(0xFF3B2809)
val CrimsonDanger = Color(0xFFEF4444)
val CrimsonContainer = Color(0xFF3B1219)
val InfoBlue = Color(0xFF60A5FA)
val InfoContainer = Color(0xFF12284A)

// Text Hierarchy
val SlateText = Color(0xFFEEF1FF)
val MutedLavender = Color(0xFFA7AAD4)
val SubtleSlate = Color(0xFF7378A8)
val OnGoldText = Color(0xFF231600)

// Reusable Brand Gradients
val VaultBackgroundBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF13133A),
        ObsidianNavy,
        Color(0xFF120E2E)
    )
)

val HeroCardBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFF2B1A63),
        Color(0xFF181E46),
        Color(0xFF0E1433)
    )
)

val GoldButtonBrush = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFFFFDF7E),
        Color(0xFFF5C451),
        Color(0xFFDF9B24)
    )
)

val DiamondChipBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFF0F3859),
        Color(0xFF1E295E)
    )
)

val PurpleAccentBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFF7C4DFF),
        Color(0xFF5328C6)
    )
)

val MegaCardBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFF3E1C72),
        Color(0xFF1E1A4A)
    )
)

val SkillZoneCardBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFF142A54),
        Color(0xFF2F1758)
    )
)
