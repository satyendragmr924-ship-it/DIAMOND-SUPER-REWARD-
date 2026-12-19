package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.OfferEntity
import com.example.data.OfferSubmissionEntity
import com.example.data.RedeemRequestEntity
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
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightVault
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.SlateText

@Composable
fun AdminPanelScreen(
    currentUser: UserEntity,
    allUsers: List<UserEntity>,
    allOffers: List<OfferEntity>,
    allSubmissions: List<OfferSubmissionEntity>,
    allRedeems: List<RedeemRequestEntity>,
    allTransactions: List<WalletTransactionEntity>,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onToggleUserActive: (Int) -> Unit,
    onAdjustCoins: (Int, Int, String) -> Unit,
    onCreateOffer: (String, String, String, String, Int, Int, Int) -> Unit,
    onToggleOffer: (OfferEntity) -> Unit,
    onReviewSubmission: (Int, Boolean) -> Unit,
    onReviewRedeem: (Int, Boolean) -> Unit
) {
    val strings = LocalAppStrings.current

    if (currentUser.role != "ADMIN") {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenTopBar(
                title = strings.adminPanel,
                onBack = onBack,
                language = language,
                onToggleLanguage = onToggleLanguage
            )
            Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(message = strings.adminAccessDenied, icon = Icons.Default.AdminPanelSettings)
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var adjustTargetUser by remember { mutableStateOf<UserEntity?>(null) }
    var adjustAmountText by remember { mutableStateOf("250") }
    var adjustReason by remember { mutableStateOf("Demo Bonus") }
    var showCreateOffer by remember { mutableStateOf(false) }

    val pendingSubCount = allSubmissions.count { it.status == "PENDING" }
    val pendingRedeemCount = allRedeems.count { it.status == "DEMO_PENDING" }
    val totalDemoCoins = allUsers.sumOf { it.totalCoins }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = strings.adminPanel,
            subtitle = strings.adminSub,
            onBack = onBack,
            language = language,
            onToggleLanguage = onToggleLanguage
        )

        val tabs = listOf(
            strings.adminTabOverview,
            strings.adminTabUsers,
            strings.adminTabOffers,
            "${strings.adminTabSubmissions} ($pendingSubCount)",
            "${strings.adminTabRedeems} ($pendingRedeemCount)"
        )

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MidnightVault.copy(alpha = 0.7f),
            contentColor = GoldPrimary,
            edgePadding = 12.dp
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            label,
                            color = if (selectedTab == idx) GoldLight else MutedLavender,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    modifier = Modifier.testTag("admin_tab_$idx")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                // OVERVIEW / REPORTS
                0 -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AdminKpiCard(strings.totalUsersStat, "${allUsers.size}", DiamondCyan, Modifier.weight(1f))
                            AdminKpiCard(strings.coinsCirculatingStat, formatNumber(totalDemoCoins), GoldPrimary, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AdminKpiCard(strings.pendingTasksStat, "$pendingSubCount", AmberPending, Modifier.weight(1f))
                            AdminKpiCard(strings.pendingRedeemsStat, "$pendingRedeemCount", ElectricViolet, Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Assessment, null, tint = DiamondCyan)
                            Text(strings.activityReportTitle, style = MaterialTheme.typography.titleLarge.copy(color = SlateText))
                        }
                    }
                    items(allTransactions.take(12), key = { it.id }) { tx ->
                        GlassVaultCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (strings.isHindi) tx.titleHi else tx.titleEn,
                                        style = MaterialTheme.typography.labelLarge.copy(color = SlateText),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "UID #${tx.userId} • ${SecurityUtils.formatDateTime(tx.timestamp)}",
                                        style = MaterialTheme.typography.labelSmall.copy(color = MutedLavender)
                                    )
                                }
                                StatusPill(
                                    label = if (tx.amount >= 0) "+${tx.amount}" else "${tx.amount}",
                                    tone = if (tx.status == "PENDING") StatusTone.PENDING else if (tx.amount >= 0) StatusTone.SUCCESS else StatusTone.DANGER
                                )
                            }
                        }
                    }
                }
                // USERS
                1 -> {
                    items(allUsers, key = { it.id }) { target ->
                        GlassVaultCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(target.name, style = MaterialTheme.typography.titleMedium.copy(color = SlateText))
                                        Text(target.email, style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender))
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(target.role, if (target.role == "ADMIN") StatusTone.PENDING else StatusTone.INFO)
                                        StatusPill(
                                            if (target.isActive) strings.activeLabel else strings.disabledLabel,
                                            if (target.isActive) StatusTone.SUCCESS else StatusTone.DANGER
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        GoldCoinGraphic(size = 18.dp)
                                        Text(formatNumber(target.totalCoins), style = MaterialTheme.typography.titleMedium.copy(color = GoldLight))
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                adjustTargetUser = target
                                                adjustAmountText = "250"
                                                adjustReason = "Admin Demo Bonus"
                                            },
                                            border = BorderStroke(1.dp, GoldPrimary),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text(strings.adjustCoinsBtn, color = GoldLight)
                                        }
                                        if (target.role != "ADMIN") {
                                            OutlinedButton(
                                                onClick = { onToggleUserActive(target.id) },
                                                border = BorderStroke(1.dp, if (target.isActive) CrimsonDanger else EmeraldSuccess),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text(
                                                    if (target.isActive) strings.disabledLabel else strings.activeLabel,
                                                    color = if (target.isActive) CrimsonDanger else EmeraldSuccess
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // OFFERS
                2 -> {
                    item {
                        PrimaryGoldButton(
                            text = strings.createOfferBtn,
                            icon = Icons.Default.Add,
                            onClick = { showCreateOffer = true },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "admin_create_offer_button"
                        )
                    }
                    items(allOffers, key = { it.id }) { offer ->
                        GlassVaultCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        StatusPill(offer.category, if (offer.category == "MEGA") StatusTone.PURPLE else StatusTone.INFO)
                                        StatusPill(
                                            if (offer.isActive) strings.activeLabel else strings.disabledLabel,
                                            if (offer.isActive) StatusTone.SUCCESS else StatusTone.DANGER
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(offer.titleEn, style = MaterialTheme.typography.titleSmall.copy(color = SlateText))
                                    Text(
                                        "+${offer.rewardCoins} (+${offer.bonusCoins} bonus) • ${offer.stepsTotal} steps",
                                        style = MaterialTheme.typography.labelSmall.copy(color = GoldLight)
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onToggleOffer(offer) },
                                    border = BorderStroke(1.dp, DiamondCyan),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text(if (offer.isActive) "Hide" else "Show", color = DiamondCyan)
                                }
                            }
                        }
                    }
                }
                // SUBMISSIONS
                3 -> {
                    if (allSubmissions.isEmpty()) {
                        item { EmptyStateCard("No task submissions yet.", Icons.Default.TaskAlt) }
                    } else {
                        items(allSubmissions, key = { it.id }) { sub ->
                            GlassVaultCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(sub.offerTitle, style = MaterialTheme.typography.titleMedium.copy(color = SlateText))
                                            Text("${sub.userName} • +${sub.rewardCoins} demo coins", style = MaterialTheme.typography.bodySmall.copy(color = GoldLight))
                                        }
                                        StatusPill(
                                            sub.status,
                                            when (sub.status) {
                                                "APPROVED" -> StatusTone.SUCCESS
                                                "PENDING" -> StatusTone.PENDING
                                                "REJECTED" -> StatusTone.DANGER
                                                else -> StatusTone.INFO
                                            }
                                        )
                                    }
                                    if (sub.proofNote.isNotBlank()) {
                                        Text("Note: ${sub.proofNote}", style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender))
                                    }
                                    if (sub.status == "PENDING") {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Button(
                                                onClick = { onReviewSubmission(sub.id, true) },
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = ObsidianNavy),
                                                modifier = Modifier.weight(1f).height(48.dp)
                                            ) {
                                                Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(strings.approveBtn, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = { onReviewSubmission(sub.id, false) },
                                                border = BorderStroke(1.dp, CrimsonDanger),
                                                modifier = Modifier.weight(1f).height(48.dp)
                                            ) {
                                                Icon(Icons.Default.Close, null, tint = CrimsonDanger, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(strings.rejectBtn, color = CrimsonDanger)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // REDEEMS
                else -> {
                    if (allRedeems.isEmpty()) {
                        item { EmptyStateCard("No demo redemption requests yet.", Icons.Default.Redeem) }
                    } else {
                        items(allRedeems, key = { it.id }) { req ->
                            GlassVaultCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(req.targetLabel, style = MaterialTheme.typography.titleMedium.copy(color = SlateText))
                                            Text(
                                                "${req.userName} • ${req.maskedAccount} • ${req.coinsCost} coins",
                                                style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender)
                                            )
                                        }
                                        StatusPill(
                                            req.status,
                                            when (req.status) {
                                                "DEMO_APPROVED" -> StatusTone.INFO
                                                "DEMO_REJECTED" -> StatusTone.DANGER
                                                else -> StatusTone.PENDING
                                            }
                                        )
                                    }
                                    if (req.status == "DEMO_PENDING") {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Button(
                                                onClick = { onReviewRedeem(req.id, true) },
                                                colors = ButtonDefaults.buttonColors(containerColor = DiamondCyan, contentColor = ObsidianNavy),
                                                modifier = Modifier.weight(1f).height(48.dp)
                                            ) {
                                                Text(strings.approveDemoBtn, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = { onReviewRedeem(req.id, false) },
                                                border = BorderStroke(1.dp, CrimsonDanger),
                                                modifier = Modifier.weight(1f).height(48.dp)
                                            ) {
                                                Text(strings.rejectRefundBtn, color = CrimsonDanger, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Adjust Coins Dialog
    adjustTargetUser?.let { target ->
        AlertDialog(
            onDismissRequest = { adjustTargetUser = null },
            containerColor = MidnightVault,
            title = { Text("${strings.adjustCoinsBtn}: ${target.name}", color = GoldLight) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = adjustAmountText,
                        onValueChange = { adjustAmountText = it },
                        label = { Text(strings.adjustAmountHint) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = adjustReason,
                        onValueChange = { adjustReason = it },
                        label = { Text("Reason") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val delta = adjustAmountText.trim().toIntOrNull() ?: 0
                        onAdjustCoins(target.id, delta, adjustReason)
                        adjustTargetUser = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = ObsidianNavy)
                ) {
                    Text(strings.save, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { adjustTargetUser = null }) { Text(strings.cancel, color = MutedLavender) }
            }
        )
    }

    // Create Offer Dialog
    if (showCreateOffer) {
        var titleEn by remember { mutableStateOf("") }
        var titleHi by remember { mutableStateOf("") }
        var descEn by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("SUPER") }
        var rewardText by remember { mutableStateOf("200") }
        var bonusText by remember { mutableStateOf("50") }

        AlertDialog(
            onDismissRequest = { showCreateOffer = false },
            containerColor = MidnightVault,
            title = { Text(strings.createOfferBtn, color = GoldLight) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = category == "SUPER",
                            onClick = { category = "SUPER" },
                            label = { Text("SUPER") }
                        )
                        FilterChip(
                            selected = category == "MEGA",
                            onClick = { category = "MEGA" },
                            label = { Text("MEGA") }
                        )
                    }
                    OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text(strings.offerTitleEnLabel) }, singleLine = true)
                    OutlinedTextField(value = titleHi, onValueChange = { titleHi = it }, label = { Text(strings.offerTitleHiLabel) }, singleLine = true)
                    OutlinedTextField(value = descEn, onValueChange = { descEn = it }, label = { Text(strings.offerDescEnLabel) })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = rewardText,
                            onValueChange = { rewardText = it.filter(Char::isDigit) },
                            label = { Text(strings.rewardCoinsLabel) },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = bonusText,
                            onValueChange = { bonusText = it.filter(Char::isDigit) },
                            label = { Text(strings.bonusCoinsLabel) },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateOffer(
                            titleEn,
                            titleHi,
                            descEn,
                            category,
                            rewardText.toIntOrNull() ?: 150,
                            bonusText.toIntOrNull() ?: 0,
                            3
                        )
                        showCreateOffer = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = ObsidianNavy)
                ) {
                    Text(strings.createOfferBtn, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateOffer = false }) { Text(strings.cancel, color = MutedLavender) }
            }
        )
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassVaultCard(modifier = modifier, borderColor = accent.copy(alpha = 0.5f)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = MutedLavender))
            Text(value, style = MaterialTheme.typography.headlineMedium.copy(color = accent, fontWeight = FontWeight.ExtraBold))
        }
    }
}
