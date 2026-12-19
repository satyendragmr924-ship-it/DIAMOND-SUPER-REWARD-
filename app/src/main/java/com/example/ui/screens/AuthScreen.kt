package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.RewardsRepository
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.DiamondGraphic
import com.example.ui.components.GlassVaultCard
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.VaultBackground
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.DiamondIce
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IndigoSurface
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftLavenderBorder

@Composable
fun AuthScreen(
    language: AppLanguage,
    errorMessage: String?,
    onToggleLanguage: () -> Unit,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String, String) -> Unit,
    onClearError: () -> Unit
) {
    val strings = LocalAppStrings.current
    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(RewardsRepository.DEMO_PLAYER_EMAIL) }
    var password by remember { mutableStateOf(RewardsRepository.DEMO_PLAYER_PASS) }
    var referral by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    VaultBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DiamondGraphic(size = 24.dp)
                        Text(
                            text = strings.localPrototypeBadge,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = GoldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    LanguageTogglePill(currentLanguage = language, onToggle = onToggleLanguage)
                }

                Spacer(Modifier.height(14.dp))

                // Hero artwork card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(164.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_vault),
                        contentDescription = strings.appName,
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
                            .padding(20.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ElectricViolet.copy(alpha = 0.35f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "DIAMOND VAULT",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = DiamondIce,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Text(
                                text = strings.appName,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = GoldLight,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            Text(
                                text = strings.appTagline,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = SlateText.copy(alpha = 0.9f)
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                GlassVaultCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isRegister) strings.createAccount else strings.welcomeBack,
                            style = MaterialTheme.typography.headlineMedium.copy(color = SlateText)
                        )
                        Text(
                            text = if (isRegister) strings.signUpSubtitle else strings.signInSubtitle,
                            style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender)
                        )

                        AnimatedVisibility(visible = isRegister) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it; onClearError() },
                                label = { Text(strings.fullName) },
                                leadingIcon = { Icon(Icons.Default.Person, null, tint = DiamondCyan) },
                                singleLine = true,
                                colors = authFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_name_input")
                            )
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; onClearError() },
                            label = { Text(strings.email) },
                            leadingIcon = { Icon(Icons.Default.Email, null, tint = DiamondCyan) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            colors = authFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_email_input")
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; onClearError() },
                            label = { Text(strings.password) },
                            leadingIcon = { Icon(Icons.Default.Lock, null, tint = DiamondCyan) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Toggle password",
                                        tint = MutedLavender
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            colors = authFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_password_input")
                        )

                        AnimatedVisibility(visible = isRegister) {
                            OutlinedTextField(
                                value = referral,
                                onValueChange = { referral = it.uppercase() },
                                label = { Text(strings.referralCodeOptional) },
                                leadingIcon = { Icon(Icons.Default.Redeem, null, tint = GoldPrimary) },
                                singleLine = true,
                                colors = authFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_referral_input")
                            )
                        }

                        if (!errorMessage.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CrimsonContainer)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = errorMessage,
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFFFB4B4))
                                )
                            }
                        }

                        Spacer(Modifier.height(2.dp))

                        PrimaryGoldButton(
                            text = if (isRegister) strings.signUpBtn else strings.signInBtn,
                            onClick = {
                                if (isRegister) onSignUp(name, email, password, referral)
                                else onSignIn(email, password)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "auth_submit_button"
                        )

                        TextButton(
                            onClick = {
                                isRegister = !isRegister
                                onClearError()
                            },
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .testTag("auth_switch_mode_button")
                        ) {
                            Text(
                                text = if (isRegister) strings.switchToSignIn else strings.switchToSignUp,
                                color = DiamondIce
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Quick Fill Demo Accounts (User + Admin roles)
                GlassVaultCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = strings.demoAccountsHint,
                            style = MaterialTheme.typography.labelLarge.copy(color = GoldLight)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    isRegister = false
                                    email = RewardsRepository.DEMO_PLAYER_EMAIL
                                    password = RewardsRepository.DEMO_PLAYER_PASS
                                    onClearError()
                                },
                                border = BorderStroke(1.dp, DiamondCyan.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("fill_demo_player_button")
                            ) {
                                Icon(Icons.Default.Person, null, tint = DiamondCyan, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.fillDemoUser, color = SlateText, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    isRegister = false
                                    email = RewardsRepository.DEMO_ADMIN_EMAIL
                                    password = RewardsRepository.DEMO_ADMIN_PASS
                                    onClearError()
                                },
                                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("fill_demo_admin_button")
                            ) {
                                Icon(Icons.Default.AdminPanelSettings, null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.fillDemoAdmin, color = GoldLight, maxLines = 1)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                DemoNoticeBanner(
                    title = strings.demoBannerTitle,
                    body = strings.demoBannerBody
                )

                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.authDisclaimer,
                    style = MaterialTheme.typography.labelSmall.copy(color = MutedLavender.copy(alpha = 0.75f)),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GoldPrimary,
    unfocusedBorderColor = SoftLavenderBorder,
    focusedLabelColor = GoldLight,
    unfocusedLabelColor = MutedLavender,
    focusedContainerColor = IndigoSurface.copy(alpha = 0.65f),
    unfocusedContainerColor = IndigoSurface.copy(alpha = 0.45f),
    focusedTextColor = SlateText,
    unfocusedTextColor = SlateText,
    cursorColor = GoldPrimary
)
