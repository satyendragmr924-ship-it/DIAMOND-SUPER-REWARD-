package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.DiamondDeep
import com.example.ui.theme.DiamondIce
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldButtonBrush
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightVault
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.OnGoldText
import com.example.ui.theme.RoyalAmethyst
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftLavenderBorder
import com.example.ui.theme.VaultBackgroundBrush

@Composable
fun VaultBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VaultBackgroundBrush)
    ) {
        // Atmospheric radial purple and cyan glow accents drawn cleanly behind content
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ElectricViolet.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.08f),
                    radius = size.width * 0.72f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(DiamondCyan.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.35f),
                    radius = size.width * 0.65f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GoldPrimary.copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.75f, size.height * 0.78f),
                    radius = size.width * 0.6f
                )
            )
        }
        content()
    }
}

@Composable
fun GlassVaultCard(
    modifier: Modifier = Modifier,
    brush: Brush? = null,
    borderColor: Color = SoftLavenderBorder.copy(alpha = 0.55f),
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .clip(shape)
        .then(
            if (brush != null) Modifier.background(brush, shape)
            else Modifier.background(MidnightVault.copy(alpha = 0.90f), shape)
        )
        .border(1.dp, borderColor, shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Box(modifier = baseModifier) {
        content()
    }
}

@Composable
fun GoldCoinGraphic(modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(GoldLight, GoldPrimary, GoldDeep)
            ),
            radius = r,
            center = c
        )
        drawCircle(
            color = GoldDeep.copy(alpha = 0.85f),
            radius = r * 0.76f,
            center = c,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = r * 0.14f)
        )
        val star = Path().apply {
            moveTo(c.x, c.y - r * 0.42f)
            lineTo(c.x + r * 0.24f, c.y)
            lineTo(c.x, c.y + r * 0.42f)
            lineTo(c.x - r * 0.24f, c.y)
            close()
        }
        drawPath(star, color = Color(0xFFFFF3C4))
    }
}

@Composable
fun DiamondGraphic(modifier: Modifier = Modifier, size: Dp = 26.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val outer = Path().apply {
            moveTo(w * 0.22f, h * 0.14f)
            lineTo(w * 0.78f, h * 0.14f)
            lineTo(w * 0.96f, h * 0.40f)
            lineTo(w * 0.50f, h * 0.92f)
            lineTo(w * 0.04f, h * 0.40f)
            close()
        }
        drawPath(
            path = outer,
            brush = Brush.linearGradient(
                colors = listOf(DiamondIce, DiamondCyan, DiamondDeep)
            )
        )
        val facetTop = Path().apply {
            moveTo(w * 0.22f, h * 0.14f)
            lineTo(w * 0.78f, h * 0.14f)
            lineTo(w * 0.64f, h * 0.40f)
            lineTo(w * 0.36f, h * 0.40f)
            close()
        }
        drawPath(path = facetTop, color = Color.White.copy(alpha = 0.42f))
        val facetLeft = Path().apply {
            moveTo(w * 0.36f, h * 0.40f)
            lineTo(w * 0.50f, h * 0.92f)
            lineTo(w * 0.04f, h * 0.40f)
            close()
        }
        drawPath(path = facetLeft, color = DiamondDeep.copy(alpha = 0.45f))
    }
}

@Composable
fun CoinBalancePill(
    coins: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = Color(0xFF1F1C44),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.65f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("coin_balance_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GoldCoinGraphic(size = 18.dp)
            Text(
                text = formatNumber(coins),
                style = MaterialTheme.typography.labelLarge.copy(
                    color = GoldLight,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun LanguageTogglePill(
    currentLanguage: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (currentLanguage == AppLanguage.HINDI) RoyalAmethyst else Color(0xFF1D224A),
        label = "langBg"
    )
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, DiamondCyan.copy(alpha = 0.55f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("language_toggle_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = if (currentLanguage == AppLanguage.ENGLISH) "EN" else "हिं",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = DiamondIce,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "|",
                color = MutedLavender.copy(alpha = 0.5f),
                fontSize = 11.sp
            )
            Text(
                text = if (currentLanguage == AppLanguage.ENGLISH) "हिं" else "EN",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MutedLavender
                )
            )
        }
    }
}

@Composable
fun PrimaryGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String? = null
) {
    val scale by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.98f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "goldBtnScale"
    )
    Box(
        modifier = modifier
            .scale(scale)
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (enabled) GoldButtonBrush
                else Brush.horizontalGradient(listOf(Color(0xFF424565), Color(0xFF333652)))
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) OnGoldText else MutedLavender,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = if (enabled) OnGoldText else MutedLavender,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    tone: StatusTone,
    modifier: Modifier = Modifier
) {
    val (bg, fg, border) = when (tone) {
        StatusTone.SUCCESS -> Triple(EmeraldContainer, EmeraldSuccess, EmeraldSuccess.copy(alpha = 0.45f))
        StatusTone.PENDING -> Triple(AmberContainer, AmberPending, AmberPending.copy(alpha = 0.45f))
        StatusTone.DANGER -> Triple(CrimsonContainer, CrimsonDanger, CrimsonDanger.copy(alpha = 0.45f))
        StatusTone.INFO -> Triple(Color(0xFF132C52), DiamondIce, DiamondCyan.copy(alpha = 0.45f))
        StatusTone.PURPLE -> Triple(RoyalAmethyst, Color(0xFFD6C2FF), ElectricViolet.copy(alpha = 0.55f))
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = fg,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
    }
}

enum class StatusTone { SUCCESS, PENDING, DANGER, INFO, PURPLE }

@Composable
fun DemoNoticeBanner(
    title: String,
    body: String,
    modifier: Modifier = Modifier
) {
    GlassVaultCard(
        modifier = modifier.fillMaxWidth(),
        brush = Brush.horizontalGradient(
            listOf(Color(0xFF36260A), Color(0xFF23183E))
        ),
        borderColor = GoldPrimary.copy(alpha = 0.55f),
        cornerRadius = 16.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = GoldPrimary,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = GoldLight,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SlateText.copy(alpha = 0.88f)
                    )
                )
            }
        }
    }
}

@Composable
fun ScreenTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    coins: Int? = null,
    onCoinClick: (() -> Unit)? = null,
    language: AppLanguage,
    onToggleLanguage: () -> Unit
) {
    val strings = LocalAppStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MidnightVault.copy(alpha = 0.85f))
                    .border(1.dp, SoftLavenderBorder.copy(alpha = 0.5f), CircleShape)
                    .testTag("top_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.back,
                    tint = SlateText,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(color = SlateText),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (coins != null && onCoinClick != null) {
            CoinBalancePill(coins = coins, onClick = onCoinClick)
            Spacer(Modifier.width(8.dp))
        }
        LanguageTogglePill(currentLanguage = language, onToggle = onToggleLanguage)
    }
}

@Composable
fun EmptyStateCard(
    message: String,
    icon: ImageVector = Icons.Default.Star,
    modifier: Modifier = Modifier
) {
    GlassVaultCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(RoyalAmethyst),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = GoldPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedLavender)
            )
        }
    }
}

fun resolveOfferIcon(iconType: String): ImageVector = when (iconType) {
    "diamond" -> Icons.Default.Diamond
    "bolt" -> Icons.Default.Bolt
    "shield" -> Icons.Default.Shield
    "trophy" -> Icons.Default.EmojiEvents
    "timer" -> Icons.Default.Timer
    else -> Icons.Default.Star
}

fun formatNumber(value: Int): String = "%,d".format(value)
