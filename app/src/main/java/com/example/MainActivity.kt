package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.localization.AppLanguage
import com.example.localization.EnglishStrings
import com.example.localization.HindiStrings
import com.example.localization.LocalAppStrings
import com.example.ui.components.VaultBackground
import com.example.ui.navigation.AppRoute
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DailyCheckInScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OffersScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PubgSkillZoneScreen
import com.example.ui.screens.RedeemCenterScreen
import com.example.ui.screens.ReferralScreen
import com.example.ui.screens.TimeWallScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.DiamondRewardsTheme
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightVault
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.RoyalAmethyst
import com.example.ui.theme.SlateText
import com.example.viewmodel.RewardsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val vm: RewardsViewModel = viewModel()
            val language by vm.language.collectAsStateWithLifecycle()
            val strings = if (language == AppLanguage.HINDI) HindiStrings else EnglishStrings

            CompositionLocalProvider(LocalAppStrings provides strings) {
                DiamondRewardsTheme(isHindi = language == AppLanguage.HINDI) {
                    DiamondRewardsApp(vm = vm, language = language)
                }
            }
        }
    }
}

private data class NavTabItem(
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
private fun DiamondRewardsApp(
    vm: RewardsViewModel,
    language: AppLanguage
) {
    val strings = LocalAppStrings.current
    val isInitializing by vm.isInitializing.collectAsStateWithLifecycle()
    val currentUser by vm.currentUser.collectAsStateWithLifecycle()
    val authError by vm.authError.collectAsStateWithLifecycle()
    val currentRoute by vm.currentRoute.collectAsStateWithLifecycle()
    val feedback by vm.feedback.collectAsStateWithLifecycle()

    val activeOffers by vm.activeOffers.collectAsStateWithLifecycle()
    val allOffers by vm.allOffers.collectAsStateWithLifecycle()
    val userSubmissions by vm.userSubmissions.collectAsStateWithLifecycle()
    val allSubmissions by vm.allSubmissions.collectAsStateWithLifecycle()
    val transactions by vm.transactions.collectAsStateWithLifecycle()
    val allTransactions by vm.allTransactions.collectAsStateWithLifecycle()
    val checkInHistory by vm.checkInHistory.collectAsStateWithLifecycle()
    val timeWallTasks by vm.timeWallTasks.collectAsStateWithLifecycle()
    val timeWallProgress by vm.timeWallProgress.collectAsStateWithLifecycle()
    val tickerState by vm.tickerState.collectAsStateWithLifecycle()
    val quizQuestions by vm.quizQuestions.collectAsStateWithLifecycle()
    val quizAttempts by vm.quizAttempts.collectAsStateWithLifecycle()
    val leaderboard by vm.leaderboard.collectAsStateWithLifecycle()
    val userRedeems by vm.userRedeemRequests.collectAsStateWithLifecycle()
    val allRedeems by vm.allRedeemRequests.collectAsStateWithLifecycle()
    val allUsers by vm.allUsers.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback?.id) {
        feedback?.let {
            snackbarHostState.showSnackbar(it.text)
            vm.clearFeedback()
        }
    }

    if (isInitializing) {
        VaultBackground {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = GoldPrimary)
            }
        }
        return
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            language = language,
            errorMessage = authError,
            onToggleLanguage = vm::toggleLanguage,
            onSignIn = vm::signIn,
            onSignUp = vm::signUp,
            onClearError = vm::clearAuthError
        )
        return
    }

    // Intercept hardware/gesture back press on any secondary screen
    BackHandler(enabled = currentRoute != AppRoute.HOME) {
        vm.navigateBack()
    }

    val navItems = listOf(
        NavTabItem(AppRoute.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home),
        NavTabItem(AppRoute.SUPER_OFFERS, strings.navOffers, Icons.Filled.LocalOffer, Icons.Outlined.LocalOffer),
        NavTabItem(AppRoute.PUBG_SKILL_ZONE, strings.navSkillZone, Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports),
        NavTabItem(AppRoute.WALLET, strings.navWallet, Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
        NavTabItem(AppRoute.PROFILE, strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person)
    )

    VaultBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = if (feedback?.isError == true) CrimsonContainer else RoyalAmethyst,
                            contentColor = SlateText,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                },
                bottomBar = {
                    if (!isExpanded && currentRoute.isTopLevel) {
                        NavigationBar(
                            containerColor = Color(0xFF0E1330).copy(alpha = 0.96f),
                            tonalElevation = 8.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            navItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { vm.navigateTo(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = GoldLight,
                                        selectedTextColor = GoldLight,
                                        indicatorColor = ElectricViolet.copy(alpha = 0.35f),
                                        unselectedIconColor = MutedLavender,
                                        unselectedTextColor = MutedLavender
                                    ),
                                    modifier = Modifier.testTag("nav_${item.route.routeName}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .safeDrawingPadding()
                ) {
                    if (isExpanded) {
                        NavigationRail(
                            containerColor = MidnightVault.copy(alpha = 0.92f),
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            navItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { vm.navigateTo(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = GoldLight,
                                        selectedTextColor = GoldLight,
                                        indicatorColor = ElectricViolet.copy(alpha = 0.35f),
                                        unselectedIconColor = MutedLavender,
                                        unselectedTextColor = MutedLavender
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxSize()
                        ) {
                            Crossfade(targetState = currentRoute, label = "screenRoute") { route ->
                                when (route) {
                                    AppRoute.HOME -> HomeScreen(
                                        user = user,
                                        featuredOffers = activeOffers,
                                        language = language,
                                        onToggleLanguage = vm::toggleLanguage,
                                        onNavigate = vm::navigateTo,
                                        onQuickCheckIn = vm::claimDailyCheckIn
                                    )
                                    AppRoute.SUPER_OFFERS -> OffersScreen(
                                        isMega = false,
                                        coins = user.totalCoins,
                                        offers = activeOffers,
                                        submissions = userSubmissions,
                                        language = language,
                                        onToggleLanguage = vm::toggleLanguage,
                                        onBack = null,
                                        onCoinClick = { vm.navigateTo(AppRoute.WALLET) },
                                        onAdvanceStep = vm::advanceOfferStep,
                                        onSubmitProof = vm::submitOfferVerification
                                    )
                                    AppRoute.MEGA_OFFERS -> OffersScreen(
                                        isMega = true,
                                        coins = user.totalCoins,
                                        offers = activeOffers,
                                        submissions = userSubmissions,
                                        language = language,
                                        onToggleLanguage = vm::toggleLanguage,
                                        onBack = vm::navigateBack,
                                        onCoinClick = { vm.navigateTo(AppRoute.WALLET) },
                                        onAdvanceStep = vm::advanceOfferStep,
                                        onSubmitProof = vm::submitOfferVerification
                                    )
                                    AppRoute.PUBG_SKILL_ZONE -> PubgSkillZoneScreen(
                                        user = user,
                                        questions = quizQuestions,
                                        attempts = quizAttempts,
                                        leaderboard = leaderboard,
                                        language = language,
                                        onToggleLanguage = vm::toggleLanguage,
                                        onCoinClick = { vm.navigateTo(AppRoute.WALLET) },
                                        onQuizCompleted = vm::submitQuizResult
                                    )
                                    AppRoute.DAILY_CHECK_IN -> DailyCheckInScreen(
                                        user = user,
                                        history = checkInHistory,
                                        language = language,
                                        onToggleLanguage = vm::toggleLanguage,
                                        onBack = vm::navigateBack,
                                        onCoinClick = { vm.navigateTo(AppRoute.WALLET) },
                                        onClaimCheckIn = vm::claimDailyCheckIn
                                    )
                                    AppRoute.TIME_WALL -> TimeWallScreen(
                                        coins = user.totalCoins,
                                        tasks = timeWallTasks,
                                        progressList = timeWallProgress,
                                        tickerState = tickerState,
                                        language = language,
                                        onToggleLanguage = vm::toggleLanguage,
                                        onBack = vm::navigateBack,
                                        onCoinClick = { vm.navigateTo(AppRoute.WALLET) },
                                        onToggleTask = vm::toggleTimeWallTask,
                                        onClaimReward = vm::claimTimeWallReward
                                    )
                                    AppRoute.WALLET -> WalletScreen(
                                        user = user,
                                        transactions = transactions,
                                        language = language,
                                        onToggleLanguage = vm::toggleLanguage,
                                        onOpenRedeemCenter = { vm.navigateTo(AppRoute.REDEEM_CENTER) }
                                    )
                                    AppRoute.REDEEM_CENTER -> RedeemCenterScreen(
                                        user = user,
                                        requests = userRedeems,
                                        language = language,
                                        onToggleLanguage = vm::toggleLanguage,
                                        onBack = vm::navigateBack,
                                        onCoinClick = { vm.navigateTo(AppRoute.WALLET) },
                                        onSubmitDemoRedeem = vm::submitDemoRedeem
                                    )
                                    AppRoute.REFERRAL -> ReferralScreen(
                                        user = user,
                                        language = language,
                                        onToggleLanguage = vm::toggleLanguage,
                                        onBack = vm::navigateBack,
                                        onCoinClick = { vm.navigateTo(AppRoute.WALLET) },
                                        onApplyCode = vm::applyReferralCode,
                                        onShowMessage = vm::showInfoMessage
                                    )
                                    AppRoute.PROFILE -> ProfileScreen(
                                        user = user,
                                        language = language,
                                        onToggleLanguage = vm::toggleLanguage,
                                        onUpdateName = vm::updateDisplayName,
                                        onToggleNotifications = vm::setNotificationsEnabled,
                                        onOpenReferral = { vm.navigateTo(AppRoute.REFERRAL) },
                                        onOpenAdminPanel = { vm.navigateTo(AppRoute.ADMIN_PANEL) },
                                        onSignOut = vm::signOut
                                    )
                                    AppRoute.ADMIN_PANEL -> AdminPanelScreen(
                                        currentUser = user,
                                        allUsers = allUsers,
                                        allOffers = allOffers,
                                        allSubmissions = allSubmissions,
                                        allRedeems = allRedeems,
                                        allTransactions = allTransactions,
                                        language = language,
                                        onToggleLanguage = vm::toggleLanguage,
                                        onBack = vm::navigateBack,
                                        onToggleUserActive = vm::adminToggleUserActive,
                                        onAdjustCoins = vm::adminAdjustCoins,
                                        onCreateOffer = vm::adminCreateOffer,
                                        onToggleOffer = vm::adminToggleOffer,
                                        onReviewSubmission = vm::adminReviewSubmission,
                                        onReviewRedeem = vm::adminReviewRedeem
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
