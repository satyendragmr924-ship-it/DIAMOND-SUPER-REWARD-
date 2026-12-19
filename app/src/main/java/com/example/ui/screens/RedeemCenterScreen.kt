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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.RedeemRequestEntity
import com.example.data.SecurityUtils
import com.example.data.UserEntity
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassVaultCard
import com.example.ui.components.GoldCoinGraphic
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.components.formatNumber
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightVault
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.RoyalAmethyst
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftLavenderBorder

data class DemoRedeemCatalogItem(
    val provider: String,
    val label: String,
    val coinsCost: Int,
    val demoValueInr: Int,
    val accent: Color,
    val icon: ImageVector
)

@Composable
fun RedeemCenterScreen(
    user: UserEntity,
    requests: List<RedeemRequestEntity>,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onCoinClick: () -> Unit,
    onSubmitDemoRedeem: (provider: String, label: String, handle: String, coinsCost: Int, demoValueInr: Int) -> Unit
) {
    val strings = LocalAppStrings.current
    val catalog = remember {
        listOf(
            DemoRedeemCatalogItem("GOOGLE_PLAY", "Google Play ₹25 Demo", 250, 25, EmeraldSuccess, Icons.Default.PlayArrow),
            DemoRedeemCatalogItem("GOOGLE_PLAY", "Google Play ₹50 Demo", 500, 50, EmeraldSuccess, Icons.Default.PlayArrow),
            DemoRedeemCatalogItem("AMAZON", "Amazon Pay ₹50 Demo", 500, 50, GoldPrimary, Icons.Default.ShoppingBag),
            DemoRedeemCatalogItem("AMAZON", "Amazon Pay ₹100 Demo", 1000, 100, GoldPrimary, Icons.Default.ShoppingBag),
            DemoRedeemCatalogItem("UPI", "UPI ₹50 Demo Preview", 500, 50, DiamondCyan, Icons.Default.AccountBalance),
            DemoRedeemCatalogItem("GPAY", "Google Pay ₹100 Demo", 1000, 100, ElectricViolet, Icons.Default.Payments)
        )
    }
    var selectedItem by remember { mutableStateOf<DemoRedeemCatalogItem?>(null) }
    var handleInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = strings.redeemCenter,
            subtitle = strings.redeemSub,
            onBack = onBack,
            coins = user.totalCoins,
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
                DemoNoticeBanner(
                    title = strings.demoOnlyRedeemTitle,
                    body = strings.demoOnlyRedeemBody
                )
            }

            item {
                Text(
                    text = strings.selectOption,
                    style = MaterialTheme.typography.titleLarge.copy(color = SlateText)
                )
            }

            items(catalog) { option ->
                val canAfford = user.totalCoins >= option.coinsCost
                GlassVaultCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = option.accent.copy(alpha = if (canAfford) 0.55f else 0.25f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(option.accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(option.icon, null, tint = option.accent, modifier = Modifier.size(26.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.titleSmall.copy(color = SlateText)
                                )
                                StatusPill(label = strings.localPrototypeBadge, tone = StatusTone.PENDING)
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                GoldCoinGraphic(size = 16.dp)
                                Text(
                                    text = "${formatNumber(option.coinsCost)} coins",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (canAfford) GoldLight else MutedLavender
                                    )
                                )
                            }
                        }
                        PrimaryGoldButton(
                            text = if (strings.isHindi) "अनुरोध" else "Demo",
                            enabled = canAfford,
                            onClick = {
                                handleInput = ""
                                selectedItem = option
                            },
                            testTag = "redeem_option_${option.provider}_${option.demoValueInr}"
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.redemptionHistory,
                    style = MaterialTheme.typography.titleLarge.copy(color = SlateText)
                )
                Text(
                    text = strings.noRealPaymentNotice,
                    style = MaterialTheme.typography.labelSmall.copy(color = MutedLavender)
                )
            }

            if (requests.isEmpty()) {
                item {
                    EmptyStateCard(message = strings.noRedemptions, icon = Icons.Default.CardGiftcard)
                }
            } else {
                items(requests, key = { it.id }) { req ->
                    GlassVaultCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(req.targetLabel, style = MaterialTheme.typography.titleSmall.copy(color = SlateText))
                                Text(
                                    text = "${req.maskedAccount} • ${SecurityUtils.formatDateTime(req.timestamp)}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = MutedLavender)
                                )
                                Text(
                                    text = "-${req.coinsCost} demo coins",
                                    style = MaterialTheme.typography.labelSmall.copy(color = GoldLight)
                                )
                            }
                            StatusPill(
                                label = when (req.status) {
                                    "DEMO_APPROVED" -> strings.demoApproved
                                    "DEMO_REJECTED" -> strings.demoRejected
                                    else -> strings.demoPending
                                },
                                tone = when (req.status) {
                                    "DEMO_APPROVED" -> StatusTone.INFO
                                    "DEMO_REJECTED" -> StatusTone.DANGER
                                    else -> StatusTone.PENDING
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    selectedItem?.let { item ->
        AlertDialog(
            onDismissRequest = { selectedItem = null },
            containerColor = MidnightVault,
            title = {
                Text(item.label, color = GoldLight, style = MaterialTheme.typography.titleLarge)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.demoOnlyRedeemBody,
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender)
                    )
                    OutlinedTextField(
                        value = handleInput,
                        onValueChange = { handleInput = it },
                        label = { Text(strings.accountInputLabel) },
                        placeholder = {
                            Text(
                                when (item.provider) {
                                    "GOOGLE_PLAY" -> strings.accountInputHintPlay
                                    "AMAZON" -> strings.accountInputHintAmazon
                                    else -> strings.accountInputHintUpi
                                }
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("redeem_account_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitDemoRedeem(
                            item.provider,
                            item.label,
                            handleInput.ifBlank { "demo-handle@example" },
                            item.coinsCost,
                            item.demoValueInr
                        )
                        selectedItem = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = ObsidianNavy),
                    modifier = Modifier.testTag("confirm_demo_redeem_button")
                ) {
                    Text(strings.confirmDemoRequest, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedItem = null }) {
                    Text(strings.cancel, color = MutedLavender)
                }
            }
        )
    }
}
