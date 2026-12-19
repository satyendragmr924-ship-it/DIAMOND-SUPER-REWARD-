package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.OfferEntity
import com.example.data.OfferSubmissionEntity
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassVaultCard
import com.example.ui.components.GoldCoinGraphic
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.components.resolveOfferIcon
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.DiamondIce
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MegaCardBrush
import com.example.ui.theme.MidnightVault
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.RoyalAmethyst
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftLavenderBorder

@Composable
fun OffersScreen(
    isMega: Boolean,
    coins: Int,
    offers: List<OfferEntity>,
    submissions: List<OfferSubmissionEntity>,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onBack: (() -> Unit)?,
    onCoinClick: () -> Unit,
    onAdvanceStep: (OfferEntity) -> Unit,
    onSubmitProof: (OfferEntity, String) -> Unit
) {
    val strings = LocalAppStrings.current
    val categoryFilter = if (isMega) "MEGA" else "SUPER"
    val categoryOffers = remember(offers, categoryFilter) {
        offers.filter { it.category == categoryFilter }
    }
    val subByOffer = remember(submissions) {
        submissions.associateBy { it.offerId }
    }

    var selectedStatus by remember { mutableStateOf("ALL") }
    var dialogOffer by remember { mutableStateOf<OfferEntity?>(null) }
    var proofNote by remember { mutableStateOf("") }

    val filtered = remember(categoryOffers, subByOffer, selectedStatus) {
        categoryOffers.filter { offer ->
            val st = subByOffer[offer.id]?.status ?: "NEW"
            when (selectedStatus) {
                "ACTIVE" -> st == "NEW" || st == "IN_PROGRESS" || st == "REJECTED"
                "PENDING" -> st == "PENDING"
                "DONE" -> st == "APPROVED"
                else -> true
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = if (isMega) strings.megaOffers else strings.superOffers,
            subtitle = if (isMega) strings.megaOffersSub else strings.superOffersSub,
            onBack = onBack,
            coins = coins,
            onCoinClick = onCoinClick,
            language = language,
            onToggleLanguage = onToggleLanguage
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isMega) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(22.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_mega_mission),
                            contentDescription = strings.megaOffers,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            ObsidianNavy.copy(alpha = 0.90f),
                                            ObsidianNavy.copy(alpha = 0.35f)
                                        )
                                    )
                                )
                                .padding(18.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(label = strings.featuredBadge, tone = StatusTone.PURPLE)
                                Text(
                                    text = strings.megaOffers,
                                    style = MaterialTheme.typography.headlineMedium.copy(color = GoldLight)
                                )
                                Text(
                                    text = if (strings.isHindi) "अतिरिक्त बोनस + वेरिफ़िकेशन" else "Extra Bonus Coins + Verification",
                                    style = MaterialTheme.typography.bodySmall.copy(color = SlateText)
                                )
                            }
                        }
                    }
                }
            }

            item {
                val filterChips = listOf(
                    "ALL" to strings.filterAll,
                    "ACTIVE" to strings.filterInProgress,
                    "PENDING" to strings.filterPending,
                    "DONE" to strings.filterCompleted
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filterChips) { (key, label) ->
                        FilterChip(
                            selected = selectedStatus == key,
                            onClick = { selectedStatus = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricViolet,
                                selectedLabelColor = SlateText,
                                containerColor = MidnightVault,
                                labelColor = MutedLavender
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedStatus == key,
                                borderColor = SoftLavenderBorder,
                                selectedBorderColor = DiamondCyan
                            ),
                            modifier = Modifier.testTag("offer_filter_$key")
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        message = strings.noOffersFound,
                        icon = if (isMega) Icons.Default.AutoAwesome else Icons.Default.LocalOffer
                    )
                }
            } else {
                items(filtered, key = { it.id }) { offer ->
                    val sub = subByOffer[offer.id]
                    val progress = sub?.progress ?: 0
                    val status = sub?.status ?: "NEW"
                    val ratio = (progress.toFloat() / offer.stepsTotal.coerceAtLeast(1)).coerceIn(0f, 1f)

                    GlassVaultCard(
                        modifier = Modifier.fillMaxWidth(),
                        brush = if (isMega) MegaCardBrush else null,
                        borderColor = when (status) {
                            "APPROVED" -> EmeraldSuccess.copy(alpha = 0.55f)
                            "PENDING" -> GoldPrimary.copy(alpha = 0.55f)
                            else -> SoftLavenderBorder.copy(alpha = 0.7f)
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isMega) ElectricViolet.copy(alpha = 0.30f) else RoyalAmethyst),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = resolveOfferIcon(offer.iconType),
                                        contentDescription = null,
                                        tint = if (isMega) DiamondCyan else GoldPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (strings.isHindi) offer.titleHi else offer.titleEn,
                                        style = MaterialTheme.typography.titleMedium.copy(color = SlateText),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (offer.isFeatured) {
                                            StatusPill(label = strings.featuredBadge, tone = StatusTone.PURPLE)
                                        }
                                        val (pillText, tone) = when (status) {
                                            "PENDING" -> strings.awaitingReview to StatusTone.PENDING
                                            "APPROVED" -> strings.completedStatus to StatusTone.SUCCESS
                                            "REJECTED" -> strings.rejectedStatus to StatusTone.DANGER
                                            else -> "${offer.verificationType}" to StatusTone.INFO
                                        }
                                        StatusPill(label = pillText, tone = tone)
                                    }
                                }
                            }

                            Text(
                                text = if (strings.isHindi) offer.descHi else offer.descEn,
                                style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender)
                            )

                            // Reward Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ObsidianNavy.copy(alpha = 0.65f))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    GoldCoinGraphic(size = 18.dp)
                                    Text(
                                        text = "${strings.rewardLabel}: +${offer.rewardCoins}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = GoldLight,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                if (offer.bonusCoins > 0) {
                                    StatusPill(
                                        label = "${strings.bonusLabel} +${offer.bonusCoins}",
                                        tone = StatusTone.SUCCESS
                                    )
                                }
                            }

                            // Progress Track
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = strings.stepProgress,
                                        style = MaterialTheme.typography.labelSmall.copy(color = MutedLavender)
                                    )
                                    Text(
                                        text = "$progress / ${offer.stepsTotal}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = DiamondIce,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    color = if (status == "APPROVED") EmeraldSuccess else GoldPrimary,
                                    trackColor = ObsidianNavy,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }

                            // Action Button
                            when (status) {
                                "APPROVED" -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Default.CheckCircle, null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = strings.completedStatus,
                                            style = MaterialTheme.typography.labelLarge.copy(color = EmeraldSuccess)
                                        )
                                    }
                                }
                                "PENDING" -> {
                                    OutlinedButton(
                                        onClick = {},
                                        enabled = false,
                                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    ) {
                                        Icon(Icons.Default.HourglassTop, null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(strings.awaitingReview, color = GoldLight)
                                    }
                                }
                                else -> {
                                    if (progress < offer.stepsTotal) {
                                        PrimaryGoldButton(
                                            text = if (progress == 0) strings.startTask else strings.markStepDone,
                                            icon = Icons.Default.PlayArrow,
                                            onClick = { onAdvanceStep(offer) },
                                            modifier = Modifier.fillMaxWidth(),
                                            testTag = "offer_action_${offer.id}"
                                        )
                                    } else {
                                        Button(
                                            onClick = {
                                                proofNote = ""
                                                dialogOffer = offer
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = ElectricViolet,
                                                contentColor = SlateText
                                            ),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("offer_submit_${offer.id}")
                                        ) {
                                            Icon(Icons.Default.VerifiedUser, null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text(strings.submitVerification, fontWeight = FontWeight.Bold)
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

    dialogOffer?.let { offer ->
        AlertDialog(
            onDismissRequest = { dialogOffer = null },
            containerColor = MidnightVault,
            title = {
                Text(
                    text = strings.submitVerification,
                    color = SlateText,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (strings.isHindi) offer.titleHi else offer.titleEn,
                        color = GoldLight,
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedTextField(
                        value = proofNote,
                        onValueChange = { proofNote = it },
                        label = { Text(strings.proofNoteLabel) },
                        placeholder = { Text(strings.proofNoteHint) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("proof_note_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitProof(offer, proofNote.ifBlank { "Completed all demo steps" })
                        dialogOffer = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = ObsidianNavy),
                    modifier = Modifier.testTag("confirm_proof_submit_button")
                ) {
                    Text(strings.submitNow, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogOffer = null }) {
                    Text(strings.cancel, color = MutedLavender)
                }
            }
        )
    }
}
