package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.UserEntity
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.DiamondGraphic
import com.example.ui.components.GlassVaultCard
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.DiamondIce
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HeroCardBrush
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftLavenderBorder

@Composable
fun ReferralScreen(
    user: UserEntity,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onCoinClick: () -> Unit,
    onApplyCode: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var inputCode by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = strings.referralTitle,
            subtitle = strings.referralSub,
            onBack = onBack,
            coins = user.totalCoins,
            onCoinClick = onCoinClick,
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
                    borderColor = GoldPrimary.copy(alpha = 0.6f),
                    cornerRadius = 24.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DiamondGraphic(size = 44.dp)
                        StatusPill(label = strings.referralBonusLabel, tone = StatusTone.SUCCESS)
                        Text(
                            text = strings.yourReferralCode,
                            style = MaterialTheme.typography.labelMedium.copy(color = MutedLavender)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(ObsidianNavy.copy(alpha = 0.78f))
                                .border(1.5.dp, GoldPrimary.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = user.referralCode,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    color = GoldLight,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Referral Code", user.referralCode))
                                    onShowMessage(strings.codeCopied)
                                },
                                border = BorderStroke(1.dp, DiamondCyan),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("copy_referral_button")
                            ) {
                                Icon(Icons.Default.ContentCopy, null, tint = DiamondCyan, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.copyCode, color = DiamondIce)
                            }
                            PrimaryGoldButton(
                                text = strings.inviteFriends,
                                icon = Icons.Default.Share,
                                onClick = {
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Join Diamond Super Rewards (Demo Prototype) with my code ${user.referralCode} for +150 demo bonus coins!"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(intent, strings.inviteFriends))
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "share_referral_button"
                            )
                        }
                    }
                }
            }

            item {
                GlassVaultCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.GroupAdd, null, tint = DiamondCyan)
                            Text(strings.applyReferralTitle, style = MaterialTheme.typography.titleMedium.copy(color = SlateText))
                        }

                        if (user.referredByCode.isNotBlank()) {
                            StatusPill(
                                label = "Applied: ${user.referredByCode}",
                                tone = StatusTone.SUCCESS
                            )
                        } else {
                            OutlinedTextField(
                                value = inputCode,
                                onValueChange = { inputCode = it.uppercase() },
                                placeholder = { Text(strings.applyReferralHint) },
                                leadingIcon = { Icon(Icons.Default.Redeem, null, tint = GoldPrimary) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("referral_code_input")
                            )
                            PrimaryGoldButton(
                                text = strings.applyCodeBtn,
                                onClick = { onApplyCode(inputCode) },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "apply_referral_button"
                            )
                        }
                    }
                }
            }

            item {
                DemoNoticeBanner(
                    title = strings.localPrototypeBadge,
                    body = strings.referralDemoNote
                )
            }
        }
    }
}
