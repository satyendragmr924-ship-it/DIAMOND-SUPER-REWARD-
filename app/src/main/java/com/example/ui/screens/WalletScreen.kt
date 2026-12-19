package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SecurityUtils
import com.example.data.UserEntity
import com.example.data.WalletTransactionEntity
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassVaultCard
import com.example.ui.components.GoldCoinGraphic
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.components.formatNumber
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HeroCardBrush
import com.example.ui.theme.MidnightVault
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftLavenderBorder

@Composable
fun WalletScreen(
    user: UserEntity,
    transactions: List<WalletTransactionEntity>,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onOpenRedeemCenter: () -> Unit
) {
    val strings = LocalAppStrings.current
    var filter by remember { mutableStateOf("ALL") }

    val filteredTx = remember(transactions, filter) {
        transactions.filter { tx ->
            when (filter) {
                "EARNED" -> tx.amount > 0 && tx.status == "COMPLETED"
                "PENDING" -> tx.status == "PENDING"
                "DEBIT" -> tx.amount < 0
                else -> true
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = strings.myWallet,
            subtitle = strings.walletSub,
            language = language,
            onToggleLanguage = onToggleLanguage
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GlassVaultCard(
                    modifier = Modifier.fillMaxWidth(),
                    brush = HeroCardBrush,
                    borderColor = GoldPrimary.copy(alpha = 0.55f),
                    cornerRadius = 24.dp
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = strings.totalDemoCoins,
                            style = MaterialTheme.typography.labelMedium.copy(color = MutedLavender)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GoldCoinGraphic(size = 34.dp)
                            Text(
                                text = formatNumber(user.totalCoins),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    color = GoldLight,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ObsidianNavy.copy(alpha = 0.65f))
                                    .padding(12.dp)
                            ) {
                                Text(strings.earnedCoins, style = MaterialTheme.typography.labelSmall.copy(color = MutedLavender))
                                Text(
                                    text = formatNumber(user.earnedCoins),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = EmeraldSuccess,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ObsidianNavy.copy(alpha = 0.65f))
                                    .padding(12.dp)
                            ) {
                                Text(strings.pendingCoins, style = MaterialTheme.typography.labelSmall.copy(color = MutedLavender))
                                Text(
                                    text = formatNumber(user.pendingCoins),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = AmberPending,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                        Text(
                            text = strings.demoValueNote,
                            style = MaterialTheme.typography.labelSmall.copy(color = DiamondCyan)
                        )
                        PrimaryGoldButton(
                            text = strings.openRedeemCenter,
                            icon = Icons.Default.CardGiftcard,
                            onClick = onOpenRedeemCenter,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "wallet_open_redeem_button"
                        )
                    }
                }
            }

            item {
                Text(
                    text = strings.transactionHistory,
                    style = MaterialTheme.typography.titleLarge.copy(color = SlateText)
                )
                Spacer(Modifier.height(8.dp))
                val chips = listOf(
                    "ALL" to strings.filterAll,
                    "EARNED" to strings.filterEarned,
                    "PENDING" to strings.filterPending,
                    "DEBIT" to strings.filterDebit
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(chips) { (k, label) ->
                        FilterChip(
                            selected = filter == k,
                            onClick = { filter = k },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricViolet,
                                selectedLabelColor = SlateText,
                                containerColor = MidnightVault,
                                labelColor = MutedLavender
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = filter == k,
                                borderColor = SoftLavenderBorder,
                                selectedBorderColor = DiamondCyan
                            )
                        )
                    }
                }
            }

            if (filteredTx.isEmpty()) {
                item {
                    EmptyStateCard(message = strings.noTransactions, icon = Icons.Default.AccountBalanceWallet)
                }
            } else {
                items(filteredTx, key = { it.id }) { tx ->
                    val isPending = tx.status == "PENDING"
                    val isPositive = tx.amount > 0
                    val (bg, fg, icon) = when {
                        isPending -> Triple(AmberContainer, AmberPending, Icons.Default.HourglassTop)
                        isPositive -> Triple(EmeraldContainer, EmeraldSuccess, Icons.Default.ArrowDownward)
                        tx.amount < 0 -> Triple(CrimsonContainer, CrimsonDanger, Icons.Default.ArrowUpward)
                        else -> Triple(ObsidianNavy, MutedLavender, Icons.Default.AccountBalanceWallet)
                    }
                    GlassVaultCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(bg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, null, tint = fg, modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (strings.isHindi) tx.titleHi else tx.titleEn,
                                    style = MaterialTheme.typography.titleSmall.copy(color = SlateText),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = SecurityUtils.formatDateTime(tx.timestamp),
                                    style = MaterialTheme.typography.labelSmall.copy(color = MutedLavender)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = when {
                                        tx.amount > 0 -> "+${tx.amount}"
                                        else -> "${tx.amount}"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = fg,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                StatusPill(
                                    label = tx.status,
                                    tone = when (tx.status) {
                                        "COMPLETED" -> StatusTone.SUCCESS
                                        "PENDING" -> StatusTone.PENDING
                                        else -> StatusTone.DANGER
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
