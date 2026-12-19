package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.TimeWallProgressEntity
import com.example.data.TimeWallTaskEntity
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.components.GlassVaultCard
import com.example.ui.components.GoldCoinGraphic
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.components.resolveOfferIcon
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.DiamondIce
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.RoyalAmethyst
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftLavenderBorder
import com.example.viewmodel.TimeWallTickerState

@Composable
fun TimeWallScreen(
    coins: Int,
    tasks: List<TimeWallTaskEntity>,
    progressList: List<TimeWallProgressEntity>,
    tickerState: TimeWallTickerState,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onCoinClick: () -> Unit,
    onToggleTask: (TimeWallTaskEntity, Int) -> Unit,
    onClaimReward: (TimeWallTaskEntity) -> Unit
) {
    val strings = LocalAppStrings.current
    val progressMap = remember(progressList) { progressList.associateBy { it.taskId } }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = strings.timeWall,
            subtitle = strings.timeWallSub,
            onBack = onBack,
            coins = coins,
            onCoinClick = onCoinClick,
            language = language,
            onToggleLanguage = onToggleLanguage
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassVaultCard(modifier = Modifier.fillMaxWidth(), borderColor = DiamondCyan.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Timer, null, tint = DiamondCyan)
                        Text(
                            text = strings.timeWallActiveTip,
                            style = MaterialTheme.typography.bodySmall.copy(color = DiamondIce)
                        )
                    }
                }
            }

            items(tasks, key = { it.id }) { task ->
                val saved = progressMap[task.id]
                val liveElapsed = tickerState.liveElapsedByTask[task.id] ?: saved?.elapsedSeconds ?: 0
                val elapsed = liveElapsed.coerceIn(0, task.durationSeconds)
                val remaining = (task.durationSeconds - elapsed).coerceAtLeast(0)
                val ratio = (elapsed.toFloat() / task.durationSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
                val isRunning = tickerState.runningTaskId == task.id
                val isCompleted = (saved?.completed == true) || elapsed >= task.durationSeconds
                val isClaimed = saved?.claimed == true

                GlassVaultCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = when {
                        isClaimed -> EmeraldSuccess.copy(alpha = 0.55f)
                        isCompleted -> GoldPrimary
                        isRunning -> DiamondCyan
                        else -> SoftLavenderBorder.copy(alpha = 0.6f)
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Circular countdown gauge
                            Box(
                                modifier = Modifier.size(66.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val stroke = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                                    drawArc(
                                        color = ObsidianNavy,
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = stroke
                                    )
                                    drawArc(
                                        color = if (isClaimed) EmeraldSuccess else if (isCompleted) GoldPrimary else DiamondCyan,
                                        startAngle = -90f,
                                        sweepAngle = ratio * 360f,
                                        useCenter = false,
                                        style = stroke
                                    )
                                }
                                if (isClaimed) {
                                    Icon(Icons.Default.CheckCircle, null, tint = EmeraldSuccess, modifier = Modifier.size(28.dp))
                                } else {
                                    Text(
                                        text = "${remaining}s",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = if (isCompleted) GoldLight else SlateText,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = resolveOfferIcon(task.iconType),
                                        contentDescription = null,
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (strings.isHindi) task.titleHi else task.titleEn,
                                        style = MaterialTheme.typography.titleMedium.copy(color = SlateText)
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (strings.isHindi) task.descHi else task.descEn,
                                    style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender)
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        GoldCoinGraphic(size = 16.dp)
                                        Text(
                                            text = "+${task.rewardCoins}",
                                            style = MaterialTheme.typography.labelLarge.copy(color = GoldLight)
                                        )
                                    }
                                    StatusPill(
                                        label = when {
                                            isClaimed -> strings.rewardClaimed
                                            isCompleted -> strings.completedStatus
                                            isRunning -> "$remaining ${strings.secondsLeft}"
                                            else -> "${task.durationSeconds}s"
                                        },
                                        tone = when {
                                            isClaimed -> StatusTone.SUCCESS
                                            isCompleted -> StatusTone.PENDING
                                            isRunning -> StatusTone.INFO
                                            else -> StatusTone.PURPLE
                                        }
                                    )
                                }
                            }
                        }

                        when {
                            isClaimed -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(EmeraldSuccess.copy(alpha = 0.14f))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.rewardClaimed, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                                }
                            }
                            isCompleted -> {
                                PrimaryGoldButton(
                                    text = "${strings.claimActivityReward} (+${task.rewardCoins})",
                                    onClick = { onClaimReward(task) },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "timewall_claim_${task.id}"
                                )
                            }
                            isRunning -> {
                                OutlinedButton(
                                    onClick = { onToggleTask(task, elapsed) },
                                    border = BorderStroke(1.dp, DiamondCyan),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("timewall_pause_${task.id}")
                                ) {
                                    Icon(Icons.Default.Pause, null, tint = DiamondCyan)
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.pauseTimer, color = DiamondIce, fontWeight = FontWeight.Bold)
                                }
                            }
                            else -> {
                                PrimaryGoldButton(
                                    text = if (elapsed > 0) strings.resumeTimer else strings.startTimer,
                                    icon = Icons.Default.PlayArrow,
                                    onClick = { onToggleTask(task, elapsed) },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "timewall_start_${task.id}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
