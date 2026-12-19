package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CheckInHistoryEntity
import com.example.data.RewardsRepository
import com.example.data.SecurityUtils
import com.example.data.UserEntity
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassVaultCard
import com.example.ui.components.GoldCoinGraphic
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HeroCardBrush
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.RoyalAmethyst
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftLavenderBorder

@Composable
fun DailyCheckInScreen(
    user: UserEntity,
    history: List<CheckInHistoryEntity>,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onCoinClick: () -> Unit,
    onClaimCheckIn: () -> Unit
) {
    val strings = LocalAppStrings.current
    val checkedToday = user.lastCheckInDate == SecurityUtils.todayKey()
    val nextDay = if (user.streakDay >= 7) 1 else user.streakDay + 1

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = strings.dailyCheckIn,
            subtitle = strings.checkInSub,
            onBack = onBack,
            coins = user.totalCoins,
            onCoinClick = onCoinClick,
            language = language,
            onToggleLanguage = onToggleLanguage
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                GlassVaultCard(
                    modifier = Modifier.fillMaxWidth(),
                    brush = HeroCardBrush,
                    borderColor = GoldPrimary.copy(alpha = 0.55f)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(GoldPrimary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = strings.streakCounterTitle,
                                    style = MaterialTheme.typography.labelMedium.copy(color = MutedLavender)
                                )
                                Text(
                                    text = "${user.streakDay} / 7 ${strings.dailyStreakLabel}",
                                    style = MaterialTheme.typography.headlineMedium.copy(color = GoldLight)
                                )
                            }
                        }

                        // 7-day Calendar Grid (Row of 4 + Row of 3 with wide Day 7 jackpot!)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (1..4).forEach { day ->
                                CheckInDayCell(
                                    day = day,
                                    reward = RewardsRepository.CHECK_IN_REWARDS[day - 1],
                                    claimed = day <= user.streakDay,
                                    isToday = !checkedToday && day == nextDay,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (5..6).forEach { day ->
                                CheckInDayCell(
                                    day = day,
                                    reward = RewardsRepository.CHECK_IN_REWARDS[day - 1],
                                    claimed = day <= user.streakDay,
                                    isToday = !checkedToday && day == nextDay,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            CheckInDayCell(
                                day = 7,
                                reward = RewardsRepository.CHECK_IN_REWARDS[6],
                                claimed = 7 <= user.streakDay,
                                isToday = !checkedToday && 7 == nextDay,
                                isJackpot = true,
                                modifier = Modifier.weight(1.8f)
                            )
                        }

                        PrimaryGoldButton(
                            text = if (checkedToday) strings.checkInAlreadyDone else strings.checkInClaimBtn,
                            enabled = !checkedToday,
                            icon = if (checkedToday) Icons.Default.Check else Icons.Default.CalendarMonth,
                            onClick = onClaimCheckIn,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "claim_daily_checkin_button"
                        )
                    }
                }
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.History, null, tint = DiamondCyan, modifier = Modifier.size(20.dp))
                    Text(
                        text = strings.checkInHistoryTitle,
                        style = MaterialTheme.typography.titleLarge.copy(color = SlateText)
                    )
                }
            }

            if (history.isEmpty()) {
                item {
                    EmptyStateCard(
                        message = strings.noCheckInHistory,
                        icon = Icons.Default.CalendarMonth
                    )
                }
            } else {
                items(history, key = { it.id }) { entry ->
                    GlassVaultCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Check, null, tint = EmeraldSuccess, modifier = Modifier.size(20.dp))
                                }
                                Column {
                                    Text(
                                        text = "${strings.dayPrefix} ${entry.dayNumber}",
                                        style = MaterialTheme.typography.titleMedium.copy(color = SlateText)
                                    )
                                    Text(
                                        text = SecurityUtils.formatDateTime(entry.timestamp),
                                        style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender)
                                    )
                                }
                            }
                            StatusPill(label = "+${entry.rewardCoins}", tone = StatusTone.SUCCESS)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckInDayCell(
    day: Int,
    reward: Int,
    claimed: Boolean,
    isToday: Boolean,
    isJackpot: Boolean = false,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val border by animateColorAsState(
        targetValue = when {
            claimed -> EmeraldSuccess.copy(alpha = 0.7f)
            isToday -> GoldPrimary
            isJackpot -> DiamondCyan.copy(alpha = 0.6f)
            else -> SoftLavenderBorder.copy(alpha = 0.45f)
        },
        label = "dayBorder"
    )
    Column(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                when {
                    claimed -> Brush.verticalGradient(listOf(EmeraldContainer, ObsidianNavy))
                    isToday -> Brush.verticalGradient(listOf(Color(0xFF42310E), RoyalAmethyst))
                    isJackpot -> Brush.verticalGradient(listOf(Color(0xFF193C61), RoyalAmethyst))
                    else -> Brush.verticalGradient(listOf(ObsidianNavy.copy(alpha = 0.85f), Color(0xFF171C42)))
                }
            )
            .border(if (isToday) 2.dp else 1.dp, border, RoundedCornerShape(16.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "${strings.dayPrefix} $day",
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (isToday) GoldLight else MutedLavender,
                fontWeight = FontWeight.Bold
            )
        )
        if (claimed) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(EmeraldSuccess.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Check, null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
            }
        } else {
            GoldCoinGraphic(size = if (isJackpot) 28.dp else 22.dp)
        }
        Text(
            text = "+$reward",
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (claimed) EmeraldSuccess else GoldLight,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
