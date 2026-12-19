package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.QuizAttemptEntity
import com.example.data.QuizQuestionEntity
import com.example.data.UserEntity
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.components.GlassVaultCard
import com.example.ui.components.GoldCoinGraphic
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.components.formatNumber
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.DiamondIce
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightVault
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.RoyalAmethyst
import com.example.ui.theme.SkillZoneCardBrush
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftLavenderBorder

@Composable
fun PubgSkillZoneScreen(
    user: UserEntity,
    questions: List<QuizQuestionEntity>,
    attempts: List<QuizAttemptEntity>,
    leaderboard: List<UserEntity>,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onCoinClick: () -> Unit,
    onQuizCompleted: (score: Int, total: Int, earnedCoins: Int) -> Unit
) {
    val strings = LocalAppStrings.current
    var activeTab by remember { mutableIntStateOf(0) }
    var inQuiz by remember { mutableStateOf(false) }
    var quizFinished by remember { mutableStateOf(false) }
    var questionIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableIntStateOf(-1) }
    var answered by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var earnedCoins by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = strings.pubgSkillZone,
            subtitle = strings.skillZoneSub,
            coins = user.totalCoins,
            onCoinClick = onCoinClick,
            language = language,
            onToggleLanguage = onToggleLanguage
        )

        if (inQuiz && questions.isNotEmpty()) {
            QuizPlayerView(
                questions = questions,
                questionIndex = questionIndex,
                selectedOption = selectedOption,
                answered = answered,
                score = score,
                earnedCoins = earnedCoins,
                finished = quizFinished,
                onSelectOption = { idx ->
                    if (!answered) {
                        selectedOption = idx
                        answered = true
                        val q = questions[questionIndex]
                        if (idx == q.correctIndex) {
                            score += 1
                            earnedCoins += q.rewardCoins
                        }
                    }
                },
                onNext = {
                    if (questionIndex < questions.lastIndex) {
                        questionIndex += 1
                        selectedOption = -1
                        answered = false
                    } else {
                        quizFinished = true
                        onQuizCompleted(score, questions.size, earnedCoins)
                    }
                },
                onPlayAgain = {
                    questionIndex = 0
                    selectedOption = -1
                    answered = false
                    score = 0
                    earnedCoins = 0
                    quizFinished = false
                },
                onExit = {
                    inQuiz = false
                    quizFinished = false
                }
            )
            return@Column
        }

        val tabs = listOf(strings.tabQuizzes, strings.tabLeaderboard, strings.tabBadges)
        PrimaryTabRow(
            selectedTabIndex = activeTab,
            containerColor = MidnightVault.copy(alpha = 0.7f),
            contentColor = GoldPrimary
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    text = {
                        Text(
                            title,
                            fontWeight = if (activeTab == idx) FontWeight.Bold else FontWeight.Medium,
                            color = if (activeTab == idx) GoldLight else MutedLavender
                        )
                    },
                    modifier = Modifier.testTag("skill_tab_$idx")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Free Play / No Gambling Banner
            item {
                GlassVaultCard(
                    modifier = Modifier.fillMaxWidth(),
                    brush = SkillZoneCardBrush,
                    borderColor = DiamondCyan.copy(alpha = 0.45f)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_skill_zone),
                            contentDescription = strings.pubgSkillZone,
                            contentScale = ContentScale.Crop,
                            alpha = 0.45f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(ObsidianNavy.copy(alpha = 0.90f), ObsidianNavy.copy(alpha = 0.42f))
                                    )
                                )
                                .padding(16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(label = strings.skillPlayFreeTag, tone = StatusTone.SUCCESS)
                                Text(
                                    text = strings.freeNoGamblingNotice,
                                    style = MaterialTheme.typography.bodySmall.copy(color = SlateText)
                                )
                                Text(
                                    text = "${user.quizzesCompleted} ${if (strings.isHindi) "क्विज़ पूर्ण" else "Quizzes Completed"} • ${formatNumber(user.quizCoinsTotal)} ${if (strings.isHindi) "कॉइन" else "Quiz Coins"}",
                                    style = MaterialTheme.typography.labelMedium.copy(color = GoldLight)
                                )
                            }
                        }
                    }
                }
            }

            when (activeTab) {
                0 -> {
                    item {
                        GlassVaultCard(modifier = Modifier.fillMaxWidth(), borderColor = GoldPrimary.copy(alpha = 0.55f)) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(RoyalAmethyst),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.SportsEsports, null, tint = DiamondCyan, modifier = Modifier.size(26.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (strings.isHindi) "क्लासिक बैटल रॉयल नॉलेज क्विज़" else "Classic Battle Royale Quiz",
                                            style = MaterialTheme.typography.titleMedium.copy(color = SlateText)
                                        )
                                        Text(
                                            text = "${questions.size} ${if (strings.isHindi) "प्रश्न • मुफ़्त एंट्री" else "Questions • Free Entry"}",
                                            style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender)
                                        )
                                    }
                                }
                                val maxCoins = questions.sumOf { it.rewardCoins }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    GoldCoinGraphic(size = 18.dp)
                                    Text(
                                        text = if (strings.isHindi) "$maxCoins डेमो कॉइन तक जीतें" else "Earn up to +$maxCoins Demo Coins",
                                        style = MaterialTheme.typography.labelLarge.copy(color = GoldLight)
                                    )
                                }
                                PrimaryGoldButton(
                                    text = strings.startQuizBtn,
                                    icon = Icons.Default.PlayArrow,
                                    onClick = {
                                        questionIndex = 0
                                        selectedOption = -1
                                        answered = false
                                        score = 0
                                        earnedCoins = 0
                                        quizFinished = false
                                        inQuiz = true
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "start_pubg_quiz_button"
                                )
                            }
                        }
                    }
                    if (attempts.isNotEmpty()) {
                        item {
                            Text(
                                text = if (strings.isHindi) "आपके हाल के क्विज़" else "Your Recent Attempts",
                                style = MaterialTheme.typography.titleMedium.copy(color = SlateText)
                            )
                        }
                        itemsIndexed(attempts.take(5)) { _, attempt ->
                            GlassVaultCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Default.Quiz, null, tint = DiamondCyan)
                                        Text(
                                            text = "${strings.quizScoreLabel}: ${attempt.score}/${attempt.totalQuestions}",
                                            style = MaterialTheme.typography.titleSmall.copy(color = SlateText)
                                        )
                                    }
                                    StatusPill(label = "+${attempt.earnedCoins}", tone = StatusTone.SUCCESS)
                                }
                            }
                        }
                    }
                }
                1 -> {
                    item {
                        Text(
                            text = strings.leaderboardSubtitle,
                            style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender)
                        )
                    }
                    itemsIndexed(leaderboard, key = { _, u -> u.id }) { idx, player ->
                        val rankColor = when (idx) {
                            0 -> GoldPrimary
                            1 -> Color(0xFFD1D5DB)
                            2 -> Color(0xFFCD7F32)
                            else -> DiamondCyan
                        }
                        GlassVaultCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = if (player.id == user.id) GoldPrimary else SoftLavenderBorder.copy(alpha = 0.5f)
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
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(rankColor.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = rankColor,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (player.id == user.id) "${player.name} (You)" else player.name,
                                        style = MaterialTheme.typography.titleSmall.copy(color = SlateText),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${player.quizzesCompleted} ${if (strings.isHindi) "क्विज़" else "quizzes"}",
                                        style = MaterialTheme.typography.labelSmall.copy(color = MutedLavender)
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    GoldCoinGraphic(size = 16.dp)
                                    Text(
                                        text = formatNumber(player.quizCoinsTotal),
                                        style = MaterialTheme.typography.titleSmall.copy(color = GoldLight)
                                    )
                                }
                            }
                        }
                    }
                }
                else -> {
                    item {
                        Text(
                            text = strings.badgesSubtitle,
                            style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender)
                        )
                    }
                    val badges = listOf(
                        Triple(
                            if (strings.isHindi) "फर्स्ट ड्रॉप" else "First Drop",
                            if (strings.isHindi) "1 स्किल क्विज़ पूरा करें" else "Complete 1 skill quiz",
                            user.quizzesCompleted >= 1
                        ),
                        Triple(
                            if (strings.isHindi) "स्क्वॉड टैक्टिशियन" else "Squad Tactician",
                            if (strings.isHindi) "3 क्विज़ पूरे करें" else "Complete 3 skill quizzes",
                            user.quizzesCompleted >= 3
                        ),
                        Triple(
                            if (strings.isHindi) "एयरड्रॉप स्कॉलर" else "Airdrop Scholar",
                            if (strings.isHindi) "250+ क्विज़ कॉइन कमाएँ" else "Earn 250+ demo quiz coins",
                            user.quizCoinsTotal >= 250
                        ),
                        Triple(
                            if (strings.isHindi) "स्ट्रीक वारियर" else "Streak Warrior",
                            if (strings.isHindi) "5-दिन डेली चेक-इन पूरा करें" else "Reach a 5-day check-in streak",
                            user.streakDay >= 5
                        )
                    )
                    itemsIndexed(badges) { _, (title, desc, unlocked) ->
                        GlassVaultCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = if (unlocked) EmeraldSuccess.copy(alpha = 0.6f) else SoftLavenderBorder.copy(alpha = 0.45f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(if (unlocked) EmeraldContainer else RoyalAmethyst.copy(alpha = 0.5f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (unlocked) Icons.Default.MilitaryTech else Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = if (unlocked) GoldPrimary else MutedLavender,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, style = MaterialTheme.typography.titleMedium.copy(color = SlateText))
                                    Text(desc, style = MaterialTheme.typography.bodySmall.copy(color = MutedLavender))
                                }
                                StatusPill(
                                    label = if (unlocked) strings.badgeUnlocked else strings.badgeLocked,
                                    tone = if (unlocked) StatusTone.SUCCESS else StatusTone.INFO
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizPlayerView(
    questions: List<QuizQuestionEntity>,
    questionIndex: Int,
    selectedOption: Int,
    answered: Boolean,
    score: Int,
    earnedCoins: Int,
    finished: Boolean,
    onSelectOption: (Int) -> Unit,
    onNext: () -> Unit,
    onPlayAgain: () -> Unit,
    onExit: () -> Unit
) {
    val strings = LocalAppStrings.current
    if (finished) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            GlassVaultCard(
                modifier = Modifier.fillMaxWidth(),
                brush = SkillZoneCardBrush,
                borderColor = GoldPrimary.copy(alpha = 0.65f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.EmojiEvents, null, tint = GoldPrimary, modifier = Modifier.size(56.dp))
                    Text(
                        text = strings.quizCompleteTitle,
                        style = MaterialTheme.typography.headlineMedium.copy(color = GoldLight)
                    )
                    Text(
                        text = "${strings.quizScoreLabel}: $score / ${questions.size}",
                        style = MaterialTheme.typography.titleLarge.copy(color = SlateText)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GoldCoinGraphic(size = 22.dp)
                        Text(
                            text = "+$earnedCoins ${strings.quizBonusEarned}",
                            style = MaterialTheme.typography.titleMedium.copy(color = EmeraldSuccess)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    PrimaryGoldButton(
                        text = strings.playAgain,
                        onClick = onPlayAgain,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = onExit,
                        border = BorderStroke(1.dp, SoftLavenderBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(strings.backToSkillZone, color = SlateText)
                    }
                }
            }
        }
        return
    }

    val q = questions[questionIndex]
    val options = if (strings.isHindi) {
        listOf(q.optionAHi, q.optionBHi, q.optionCHi, q.optionDHi)
    } else {
        listOf(q.optionAEn, q.optionBEn, q.optionCEn, q.optionDEn)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(
                label = "${strings.quizQuestionOf} ${questionIndex + 1}/${questions.size}",
                tone = StatusTone.INFO
            )
            StatusPill(label = "${q.difficulty} • +${q.rewardCoins}", tone = StatusTone.PENDING)
        }

        LinearProgressIndicator(
            progress = { (questionIndex + 1f) / questions.size },
            color = GoldPrimary,
            trackColor = ObsidianNavy,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
        )

        GlassVaultCard(modifier = Modifier.fillMaxWidth(), borderColor = ElectricViolet.copy(alpha = 0.6f)) {
            Text(
                text = if (strings.isHindi) q.questionHi else q.questionEn,
                style = MaterialTheme.typography.titleLarge.copy(color = SlateText),
                modifier = Modifier.padding(20.dp)
            )
        }

        options.forEachIndexed { idx, optText ->
            val bg = when {
                !answered -> MidnightVault
                idx == q.correctIndex -> EmeraldContainer
                idx == selectedOption -> CrimsonContainer
                else -> MidnightVault.copy(alpha = 0.6f)
            }
            val border = when {
                !answered -> SoftLavenderBorder
                idx == q.correctIndex -> EmeraldSuccess
                idx == selectedOption -> CrimsonDanger
                else -> SoftLavenderBorder.copy(alpha = 0.4f)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(bg)
                    .border(1.dp, border, RoundedCornerShape(14.dp))
                    .clickable(enabled = !answered) { onSelectOption(idx) }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("quiz_option_$idx"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(RoyalAmethyst),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ('A' + idx).toString(),
                            style = MaterialTheme.typography.labelLarge.copy(color = DiamondIce)
                        )
                    }
                    Text(optText, style = MaterialTheme.typography.bodyLarge.copy(color = SlateText))
                }
                if (answered && idx == q.correctIndex) {
                    Icon(Icons.Default.CheckCircle, null, tint = EmeraldSuccess)
                }
            }
        }

        Spacer(Modifier.weight(1f))

        if (answered) {
            PrimaryGoldButton(
                text = if (questionIndex < questions.lastIndex) strings.nextQuestion else strings.finishQuiz,
                onClick = onNext,
                modifier = Modifier.fillMaxWidth(),
                testTag = "quiz_next_button"
            )
        } else {
            OutlinedButton(
                onClick = onExit,
                border = BorderStroke(1.dp, SoftLavenderBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(strings.backToSkillZone, color = MutedLavender)
            }
        }
        Spacer(Modifier.height(70.dp))
    }
}
