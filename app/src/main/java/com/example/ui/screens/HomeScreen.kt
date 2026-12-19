package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.OfferEntity
import com.example.data.SecurityUtils
import com.example.data.UserEntity
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.components.CoinBalancePill
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.DiamondGraphic
import com.example.ui.components.GlassVaultCard
import com.example.ui.components.GoldCoinGraphic
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.components.formatNumber
import com.example.ui.components.resolveOfferIcon
import com.example.ui.navigation.AppRoute
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.DiamondIce
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HeroCardBrush
import com.example.ui.theme.MegaCardBrush
import com.example.ui.theme.MidnightVault
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.RoyalAmethyst
import com.example.ui.theme.SkillZoneCardBrush
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftLavenderBorder

@Composable
fun HomeScreen(
    user: UserEntity,
    featuredOffers: List<OfferEntity>,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
    onQuickCheckIn: () -> Unit
) {
    val strings = LocalAppStrings.current
    val checkedInToday = user.lastCheckInDate == SecurityUtils.todayKey()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header with User Profile shortcut, Balance, and Language Toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(2.dp, GoldPrimary.copy(alpha = 0.8f), CircleShape)
                        .clickable { onNavigate(AppRoute.PROFILE) }
                        .testTag("home_profile_avatar")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_avatar_player),
                        contentDescription = strings.navProfile,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${strings.helloUser}, ${user.name.substringBefore(" ")}",
                        style = MaterialTheme.typography.titleMedium.copy(color = SlateText),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusPill(
                            label = if (user.role == "ADMIN") strings.roleAdmin else strings.roleUser,
                            tone = if (user.role == "ADMIN") StatusTone.PENDING else StatusTone.INFO
                        )
                        StatusPill(label = strings.localPrototypeBadge, tone = StatusTone.PURPLE)
                    }
                }
                LanguageTogglePill(currentLanguage = language, onToggle = onToggleLanguage)
            }
        }

        // Hero Coin Vault Banner Card
        item {
            GlassVaultCard(
                modifier = Modifier.fillMaxWidth(),
                brush = HeroCardBrush,
                borderColor = GoldPrimary.copy(alpha = 0.45f),
                cornerRadius = 24.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_vault),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = 0.42f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(186.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(186.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        ObsidianNavy.copy(alpha = 0.88f),
                                        ObsidianNavy.copy(alpha = 0.55f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column {
                                    Text(
                                        text = strings.demoCoinBalance,
                                        style = MaterialTheme.typography.labelMedium.copy(color = MutedLavender)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        GoldCoinGraphic(size = 30.dp)
                                        Text(
                                            text = formatNumber(user.totalCoins),
                                            style = MaterialTheme.typography.displayMedium.copy(
                                                color = GoldLight,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        )
                                    }
                                }
                                CoinBalancePill(
                                    coins = user.pendingCoins,
                                    onClick = { onNavigate(AppRoute.WALLET) }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MiniStatChip(
                                    label = strings.earnedLabel,
                                    value = formatNumber(user.earnedCoins),
                                    color = EmeraldSuccess,
                                    modifier = Modifier.weight(1f)
                                )
                                MiniStatChip(
                                    label = strings.pendingLabel,
                                    value = formatNumber(user.pendingCoins),
                                    color = GoldPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    onClick = { onNavigate(AppRoute.REDEEM_CENTER) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = ElectricViolet,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("home_redeem_shortcut")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.CardGiftcard,
                                            contentDescription = null,
                                            tint = SlateText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (strings.isHindi) "रिडीम" else "Redeem",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = SlateText,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Daily Check-In Quick Streak Banner
        item {
            GlassVaultCard(
                modifier = Modifier.fillMaxWidth(),
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFF281959), Color(0xFF17274D))
                ),
                borderColor = DiamondCyan.copy(alpha = 0.45f),
                onClick = { onNavigate(AppRoute.DAILY_CHECK_IN) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(RoyalAmethyst),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (checkedInToday) Icons.Default.CheckCircle else Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = if (checkedInToday) EmeraldSuccess else GoldPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.dailyCheckIn,
                            style = MaterialTheme.typography.titleMedium.copy(color = SlateText)
                        )
                        Text(
                            text = "${strings.dayPrefix} ${user.streakDay}/7 • ${strings.dailyStreakLabel}",
                            style = MaterialTheme.typography.bodySmall.copy(color = DiamondIce)
                        )
                    }
                    PrimaryGoldButton(
                        text = if (checkedInToday) strings.claimedToday else strings.claimToday,
                        enabled = !checkedInToday,
                        onClick = {
                            if (!checkedInToday) onQuickCheckIn() else onNavigate(AppRoute.DAILY_CHECK_IN)
                        },
                        testTag = "home_daily_checkin_button"
                    )
                }
            }
        }

        // Admin Console Shortcut if signed in as ADMIN
        if (user.role == "ADMIN") {
            item {
                GlassVaultCard(
                    modifier = Modifier.fillMaxWidth(),
                    brush = Brush.horizontalGradient(listOf(Color(0xFF47300A), Color(0xFF281959))),
                    borderColor = GoldPrimary.copy(alpha = 0.7f),
                    onClick = { onNavigate(AppRoute.ADMIN_PANEL) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.adminPanel,
                                style = MaterialTheme.typography.titleMedium.copy(color = GoldLight)
                            )
                            Text(
                                text = strings.adminSub,
                                style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = GoldPrimary
                        )
                    }
                }
            }
        }

        // Quick Action Grid covering all requested modules
        item {
            Text(
                text = strings.quickActions,
                style = MaterialTheme.typography.titleLarge.copy(color = SlateText)
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VaultActionTile(
                        title = strings.superOffers,
                        badge = if (strings.isHindi) "टास्क" else "TASKS",
                        icon = Icons.Default.LocalOffer,
                        accent = GoldPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_super_offers"),
                        onClick = { onNavigate(AppRoute.SUPER_OFFERS) }
                    )
                    VaultActionTile(
                        title = strings.megaOffers,
                        badge = if (strings.isHindi) "बोनस" else "BONUS",
                        icon = Icons.Default.AutoAwesome,
                        accent = ElectricViolet,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_mega_offers"),
                        onClick = { onNavigate(AppRoute.MEGA_OFFERS) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VaultActionTile(
                        title = strings.timeWall,
                        badge = if (strings.isHindi) "टाइमर" else "TIMER",
                        icon = Icons.Default.Timer,
                        accent = DiamondCyan,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_time_wall"),
                        onClick = { onNavigate(AppRoute.TIME_WALL) }
                    )
                    VaultActionTile(
                        title = strings.dailyCheckIn,
                        badge = "7-DAY",
                        icon = Icons.Default.CalendarMonth,
                        accent = EmeraldSuccess,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_daily_checkin"),
                        onClick = { onNavigate(AppRoute.DAILY_CHECK_IN) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VaultActionTile(
                        title = strings.myWallet,
                        badge = formatNumber(user.totalCoins),
                        icon = Icons.Default.AccountBalanceWallet,
                        accent = GoldLight,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_wallet"),
                        onClick = { onNavigate(AppRoute.WALLET) }
                    )
                    VaultActionTile(
                        title = strings.referralTitle,
                        badge = "+150",
                        icon = Icons.Default.GroupAdd,
                        accent = DiamondIce,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_referral"),
                        onClick = { onNavigate(AppRoute.REFERRAL) }
                    )
                }
            }
        }

        // PUBG Skill Zone Featured Banner
        item {
            GlassVaultCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_skill_zone_banner"),
                brush = SkillZoneCardBrush,
                borderColor = DiamondCyan.copy(alpha = 0.45f),
                cornerRadius = 22.dp,
                onClick = { onNavigate(AppRoute.PUBG_SKILL_ZONE) }
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_skill_zone),
                        contentDescription = strings.pubgSkillZone,
                        contentScale = ContentScale.Crop,
                        alpha = 0.55f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        ObsidianNavy.copy(alpha = 0.90f),
                                        ObsidianNavy.copy(alpha = 0.40f)
                                    )
                                )
                            )
                            .padding(18.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(label = strings.skillPlayFreeTag, tone = StatusTone.INFO)
                            Text(
                                text = strings.pubgSkillZone,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = SlateText,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.EmojiEvents, null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (strings.isHindi) "क्विज़ • लीडरबोर्ड • बैज" else "Quizzes • Leaderboard • Badges",
                                    style = MaterialTheme.typography.bodySmall.copy(color = GoldLight)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Featured Missions Carousel
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.featuredMissions,
                    style = MaterialTheme.typography.titleLarge.copy(color = SlateText)
                )
                TextButton(onClick = { onNavigate(AppRoute.MEGA_OFFERS) }) {
                    Text(strings.viewAll, color = GoldPrimary)
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(featuredOffers.take(4), key = { it.id }) { offer ->
                    GlassVaultCard(
                        modifier = Modifier.width(248.dp),
                        brush = if (offer.category == "MEGA") MegaCardBrush else null,
                        borderColor = if (offer.category == "MEGA") ElectricViolet.copy(alpha = 0.7f) else SoftLavenderBorder,
                        onClick = {
                            onNavigate(if (offer.category == "MEGA") AppRoute.MEGA_OFFERS else AppRoute.SUPER_OFFERS)
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ElectricViolet.copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = resolveOfferIcon(offer.iconType),
                                        contentDescription = null,
                                        tint = if (offer.category == "MEGA") DiamondCyan else GoldPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                StatusPill(
                                    label = offer.category,
                                    tone = if (offer.category == "MEGA") StatusTone.PURPLE else StatusTone.INFO
                                )
                            }
                            Text(
                                text = if (strings.isHindi) offer.titleHi else offer.titleEn,
                                style = MaterialTheme.typography.titleMedium.copy(color = SlateText),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (strings.isHindi) offer.descHi else offer.descEn,
                                style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    GoldCoinGraphic(size = 18.dp)
                                    Text(
                                        text = "+${offer.rewardCoins + offer.bonusCoins}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = GoldLight,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = DiamondCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Demo Disclaimer Banner
        item {
            DemoNoticeBanner(
                title = strings.demoBannerTitle,
                body = strings.demoBannerBody
            )
        }
    }
}

@Composable
private fun MiniStatChip(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianNavy.copy(alpha = 0.65f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = MutedLavender),
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(color = color, fontWeight = FontWeight.Bold),
            maxLines = 1
        )
    }
}

@Composable
private fun VaultActionTile(
    title: String,
    badge: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassVaultCard(
        modifier = modifier,
        borderColor = accent.copy(alpha = 0.38f),
        cornerRadius = 18.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(color = SlateText),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = accent,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }
        }
    }
}
