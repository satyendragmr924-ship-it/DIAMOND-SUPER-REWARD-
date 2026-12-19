package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SecurityUtils
import com.example.data.UserEntity
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.components.GlassVaultCard
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HeroCardBrush
import com.example.ui.theme.MidnightVault
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftLavenderBorder

@Composable
fun ProfileScreen(
    user: UserEntity,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onUpdateName: (String) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onOpenReferral: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignOut: () -> Unit
) {
    val strings = LocalAppStrings.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showPolicyDialog by remember { mutableStateOf(false) }
    var nameDraft by remember(user.name) { mutableStateOf(user.name) }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = strings.navProfile,
            subtitle = strings.profileSub,
            language = language,
            onToggleLanguage = onToggleLanguage
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassVaultCard(
                    modifier = Modifier.fillMaxWidth(),
                    brush = HeroCardBrush,
                    borderColor = GoldPrimary.copy(alpha = 0.55f),
                    cornerRadius = 24.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .border(2.dp, GoldPrimary, CircleShape)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_avatar_player),
                                contentDescription = user.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(user.name, style = MaterialTheme.typography.titleLarge.copy(color = SlateText))
                            Text(user.email, style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(
                                    label = if (user.role == "ADMIN") strings.roleAdmin else strings.roleUser,
                                    tone = if (user.role == "ADMIN") StatusTone.PENDING else StatusTone.INFO
                                )
                                StatusPill(
                                    label = SecurityUtils.formatShortDate(user.createdAt),
                                    tone = StatusTone.PURPLE
                                )
                            }
                        }
                    }
                }
            }

            if (user.role == "ADMIN") {
                item {
                    PrimaryGoldButton(
                        text = strings.openAdminConsole,
                        icon = Icons.Default.AdminPanelSettings,
                        onClick = onOpenAdminPanel,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "profile_open_admin_button"
                    )
                }
            }

            item {
                GlassVaultCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        SettingsActionRow(
                            icon = Icons.Default.Edit,
                            title = strings.editName,
                            subtitle = user.name,
                            onClick = {
                                nameDraft = user.name
                                showEditDialog = true
                            }
                        )
                        SettingsActionRow(
                            icon = Icons.Default.GroupAdd,
                            title = strings.referralTitle,
                            subtitle = user.referralCode,
                            onClick = onOpenReferral
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.Language, null, tint = DiamondCyan, modifier = Modifier.size(22.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.languageSetting, style = MaterialTheme.typography.titleSmall.copy(color = SlateText))
                                Text(
                                    if (language == AppLanguage.HINDI) "हिन्दी" else "English",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender)
                                )
                            }
                            LanguageTogglePill(currentLanguage = language, onToggle = onToggleLanguage)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.Notifications, null, tint = GoldPrimary, modifier = Modifier.size(22.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.notificationsSetting, style = MaterialTheme.typography.titleSmall.copy(color = SlateText))
                                Text(strings.notificationsDesc, style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender))
                            }
                            Switch(
                                checked = user.notificationsEnabled,
                                onCheckedChange = onToggleNotifications,
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = ElectricViolet,
                                    checkedThumbColor = GoldLight
                                ),
                                modifier = Modifier.testTag("notifications_switch")
                            )
                        }
                        SettingsActionRow(
                            icon = Icons.Default.HelpOutline,
                            title = strings.helpAndSupport,
                            subtitle = "support-demo@diamondrewards.example",
                            onClick = { showHelpDialog = true }
                        )
                        SettingsActionRow(
                            icon = Icons.Default.Policy,
                            title = strings.demoDisclosureTitle,
                            subtitle = strings.localPrototypeBadge,
                            onClick = { showPolicyDialog = true }
                        )
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onSignOut,
                    border = BorderStroke(1.dp, CrimsonDanger.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, null, tint = CrimsonDanger, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.signOut, color = CrimsonDanger, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = MidnightVault,
            title = { Text(strings.editName, color = SlateText) },
            text = {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateName(nameDraft)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = ObsidianNavy)
                ) {
                    Text(strings.save, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text(strings.cancel, color = MutedLavender)
                }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = MidnightVault,
            title = { Text(strings.helpAndSupport, color = GoldLight) },
            text = { Text(strings.helpBody, color = SlateText, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text(strings.close, color = GoldPrimary) }
            }
        )
    }

    if (showPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPolicyDialog = false },
            containerColor = MidnightVault,
            title = { Text(strings.demoDisclosureTitle, color = GoldLight) },
            text = {
                Text(
                    "${strings.demoBannerBody}\n\n${strings.freeNoGamblingNotice}",
                    color = SlateText,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { showPolicyDialog = false }) { Text(strings.close, color = GoldPrimary) }
            }
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, null, tint = DiamondCyan, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(color = SlateText))
            Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender))
        }
    }
}
