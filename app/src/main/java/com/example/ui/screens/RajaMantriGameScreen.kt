package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BotPlayer
import com.example.model.CourtRole
import com.example.model.RajaMantriPhase
import com.example.model.RajaMantriRoundState
import com.example.ui.components.FoldedChitCard
import com.example.ui.theme.BaghEmeraldStart
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.MarigoldPrimary
import com.example.ui.theme.PeacockSecondary
import com.example.ui.theme.RajaCrimsonEnd
import com.example.ui.theme.RajaCrimsonStart
import com.example.ui.theme.TurmericBright
import com.example.ui.theme.TurmericDark
import com.example.ui.theme.TurmericGold

@Composable
fun RajaMantriGameScreen(
    coins: Int,
    roundState: RajaMantriRoundState,
    onChitSelected: (Int) -> Unit,
    onBotGuessed: (String) -> Unit,
    onPlayNextRound: () -> Unit,
    onBackToHome: () -> Unit
) {
    BackHandler(onBack = onBackToHome)

    // Pop animation on coin badge whenever coins increase
    val coinPulse = remember { Animatable(1f) }
    LaunchedEffect(coins) {
        coinPulse.snapTo(1f)
        coinPulse.animateTo(1.16f, animationSpec = tween(140))
        coinPulse.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.background
        )
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(innerPadding)
        ) {
            GameTopHeader(
                coins = coins,
                coinScale = coinPulse.value,
                onBackToHome = onBackToHome
            )

            BoxWithConstraints(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
            ) {
                val isWide = maxWidth >= 600.dp
                val horizontalPadding = if (isWide) 24.dp else 16.dp

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .padding(horizontal = horizontalPadding, vertical = 16.dp)
                ) {
                    GameTitleBanner(roundNumber = roundState.roundNumber)

                    Spacer(modifier = Modifier.height(16.dp))

                    AnimatedContent(
                        targetState = roundState.phase is RajaMantriPhase.PickChit,
                        transitionSpec = {
                            (fadeIn(tween(240)) + scaleIn(initialScale = 0.94f, animationSpec = tween(240)))
                                .togetherWith(fadeOut(tween(180)))
                        },
                        label = "game_stage_transition"
                    ) { isPickingChit ->
                        if (isPickingChit) {
                            ChitSelectionStage(onChitSelected = onChitSelected)
                        } else {
                            RoleAndCourtStage(
                                roundState = roundState,
                                onBotGuessed = onBotGuessed,
                                onPlayNextRound = onPlayNextRound,
                                onBackToHome = onBackToHome
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun GameTopHeader(
    coins: Int,
    coinScale: Float,
    onBackToHome: () -> Unit
) {
    val coinsAccessibility = stringResource(R.string.coins_badge_cd, coins)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(RajaCrimsonStart, RajaCrimsonEnd)
                ),
                shape = RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp)
            )
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                onClick = onBackToHome,
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.18f),
                border = BorderStroke(1.25.dp, Color.White.copy(alpha = 0.55f)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("back_to_home_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.rmcs_back_to_home),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Transparent,
                border = BorderStroke(2.dp, Color.White.copy(alpha = 0.85f)),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .scale(coinScale)
                    .heightIn(min = 48.dp)
                    .testTag("game_coins_badge")
                    .semantics { contentDescription = coinsAccessibility }
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(TurmericBright, TurmericGold)
                        )
                    )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(TurmericDark.copy(alpha = 0.22f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = null,
                            tint = CocoaInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.coins_badge_label, coins),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = CocoaInk,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun GameTitleBanner(roundNumber: Int) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.25.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_raja_mantri_1796402835476),
                    contentDescription = stringResource(R.string.game_raja_mantri_cd),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.5.dp, TurmericGold, RoundedCornerShape(12.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.game_raja_mantri_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.game_raja_mantri_tagline),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = PeacockSecondary
            ) {
                Text(
                    text = stringResource(R.string.rmcs_round_label, roundNumber),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun ChitSelectionStage(
    onChitSelected: (Int) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(R.string.rmcs_pick_chit_heading),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = stringResource(R.string.rmcs_pick_chit_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 2x2 Grid of 4 folded paper chits
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FoldedChitCard(
                    index = 0,
                    onClick = { onChitSelected(0) },
                    modifier = Modifier.weight(1f)
                )
                FoldedChitCard(
                    index = 1,
                    onClick = { onChitSelected(1) },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FoldedChitCard(
                    index = 2,
                    onClick = { onChitSelected(2) },
                    modifier = Modifier.weight(1f)
                )
                FoldedChitCard(
                    index = 3,
                    onClick = { onChitSelected(3) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RoleAndCourtStage(
    roundState: RajaMantriRoundState,
    onBotGuessed: (String) -> Unit,
    onPlayNextRound: () -> Unit,
    onBackToHome: () -> Unit
) {
    val userRole = roundState.userRole ?: return
    val phase = roundState.phase

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        // User's unfolded royal role showcase
        UserRoleCard(role = userRole)

        Spacer(modifier = Modifier.height(14.dp))

        // Phase instruction or result banner
        when (phase) {
            RajaMantriPhase.MantriGuessing -> {
                MantriActionBanner()
            }

            RajaMantriPhase.BotMantriThinking -> {
                val mantriBotName = roundState.bots
                    .firstOrNull { it.role == CourtRole.MANTRI }
                    ?.name
                    .orEmpty()
                BotThinkingBanner(mantriName = mantriBotName)
            }

            is RajaMantriPhase.RoundResolved -> {
                RoundResultCard(result = phase)
            }

            RajaMantriPhase.PickChit -> Unit
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = stringResource(R.string.rmcs_court_players_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 3 Computer Bots seated in the courtyard
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max)
        ) {
            roundState.bots.forEach { bot ->
                BotPlayerCard(
                    bot = bot,
                    phase = phase,
                    isGuessedByMantri = roundState.guessedBotId == bot.id,
                    onTapBot = { onBotGuessed(bot.id) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (phase is RajaMantriPhase.RoundResolved) {
            Spacer(modifier = Modifier.height(22.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onBackToHome,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("bottom_back_to_home_button")
                ) {
                    Text(
                        text = stringResource(R.string.rmcs_back_to_home),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onPlayNextRound,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MarigoldPrimary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .heightIn(min = 50.dp)
                        .testTag("play_next_round_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.rmcs_play_next_round),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun UserRoleCard(role: CourtRole) {
    Card(
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        border = BorderStroke(2.dp, TurmericBright),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("user_role_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(role.primaryColor, role.secondaryColor)
                    )
                )
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                        .border(2.dp, TurmericBright, CircleShape)
                ) {
                    Icon(
                        imageVector = roleIcon(role),
                        contentDescription = null,
                        tint = TurmericBright,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.rmcs_your_role_prefix).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = TurmericBright
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(role.titleRes),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            modifier = Modifier.testTag("revealed_role_name")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.24f)
                        ) {
                            Text(
                                text = stringResource(role.hindiTitleRes),
                                style = MaterialTheme.typography.labelMedium,
                                color = TurmericBright,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(role.descriptionRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MantriActionBanner() {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = TurmericBright.copy(alpha = 0.25f),
        border = BorderStroke(1.5.dp, TurmericGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mantri_guess_banner")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(TurmericGold)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Gavel,
                    contentDescription = null,
                    tint = CocoaInk,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.rmcs_mantri_prompt_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.rmcs_mantri_prompt_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun BotThinkingBanner(mantriName: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.25.dp, PeacockSecondary.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Casino,
                    contentDescription = null,
                    tint = PeacockSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.rmcs_bot_mantri_thinking, mantriName),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                color = PeacockSecondary,
                trackColor = MaterialTheme.colorScheme.secondaryContainer,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}

@Composable
private fun RoundResultCard(result: RajaMantriPhase.RoundResolved) {
    val isUserBigWin = result.userWasMantri && result.mantriGuessedCorrectly
    val containerColor = when {
        isUserBigWin -> BaghEmeraldStart.copy(alpha = 0.14f)
        result.userWasMantri -> RajaCrimsonStart.copy(alpha = 0.12f)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        isUserBigWin -> BaghEmeraldStart
        result.userWasMantri -> RajaCrimsonStart
        else -> TurmericGold
    }

    val guessedRoleTitle = stringResource(result.guessedTargetRole.titleRes)
    val headline = when {
        result.userWasMantri && result.mantriGuessedCorrectly ->
            stringResource(R.string.rmcs_result_mantri_win_title)
        result.userWasMantri ->
            stringResource(R.string.rmcs_result_mantri_lose_title)
        result.mantriGuessedCorrectly ->
            stringResource(R.string.rmcs_result_bot_caught_chor_title, result.mantriName)
        else ->
            stringResource(R.string.rmcs_result_bot_missed_chor_title)
    }

    val message = when {
        result.userWasMantri && result.mantriGuessedCorrectly ->
            stringResource(R.string.rmcs_result_mantri_win_msg, result.actualChorName)
        result.userWasMantri ->
            stringResource(
                R.string.rmcs_result_mantri_lose_msg,
                result.guessedTargetName,
                guessedRoleTitle,
                result.actualChorName
            )
        result.mantriGuessedCorrectly ->
            stringResource(
                R.string.rmcs_result_bot_caught_chor_msg,
                result.mantriName,
                result.actualChorName
            )
        else ->
            stringResource(
                R.string.rmcs_result_bot_missed_chor_msg,
                result.mantriName,
                result.guessedTargetName,
                result.actualChorName
            )
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(2.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("round_result_card")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            if (result.coinsAwarded > 0) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = TurmericGold,
                    modifier = Modifier.testTag("coins_earned_badge")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = CocoaInk,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.rmcs_coins_earned_badge, result.coinsAwarded),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = CocoaInk
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text(
                text = headline,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BotPlayerCard(
    bot: BotPlayer,
    phase: RajaMantriPhase,
    isGuessedByMantri: Boolean,
    onTapBot: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isGuessable = phase is RajaMantriPhase.MantriGuessing
    val isResolved = phase is RajaMantriPhase.RoundResolved
    val showRolePublicly = isResolved ||
        bot.role == CourtRole.RAJA ||
        (phase is RajaMantriPhase.BotMantriThinking && bot.role == CourtRole.MANTRI)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && isGuessable) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bot_scale_${bot.id}"
    )

    val highlightBorder = when {
        isResolved && bot.role == CourtRole.CHOR -> RajaCrimsonStart
        isResolved && isGuessedByMantri -> TurmericGold
        isGuessable && bot.role != CourtRole.RAJA -> MarigoldPrimary
        bot.role == CourtRole.RAJA -> TurmericGold
        else -> MaterialTheme.colorScheme.outline
    }

    val shape = RoundedCornerShape(20.dp)
    val clickableModifier = if (isGuessable) {
        Modifier
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = MarigoldPrimary),
                onClick = onTapBot
            )
    } else {
        Modifier
    }

    Card(
        shape = shape,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isGuessable) 6.dp else 3.dp),
        border = BorderStroke(if (isGuessable || (isResolved && bot.role == CourtRole.CHOR)) 2.dp else 1.25.dp, highlightBorder),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .scale(scale)
            .fillMaxHeight()
            .heightIn(min = 148.dp)
            .testTag("bot_card_${bot.id}")
            .then(clickableModifier)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(bot.avatarColor)
                        .border(2.dp, TurmericBright.copy(alpha = 0.75f), CircleShape)
                ) {
                    Text(
                        text = bot.name.first().toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = bot.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            when {
                isResolved -> {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = bot.role.primaryColor,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = if (isGuessedByMantri) Icons.Rounded.CheckCircle else roleIcon(bot.role),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(bot.role.titleRes),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                isGuessable && bot.role != CourtRole.RAJA -> {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MarigoldPrimary,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.rmcs_tap_to_accuse),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                        )
                    }
                }

                showRolePublicly && bot.role == CourtRole.RAJA -> {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        border = BorderStroke(1.dp, TurmericGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.rmcs_raja_revealed_tag),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                        )
                    }
                }

                showRolePublicly && bot.role == CourtRole.MANTRI -> {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PeacockSecondary.copy(alpha = 0.18f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.rmcs_bot_mantri_tag),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = PeacockSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                        )
                    }
                }

                else -> {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HelpOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = stringResource(R.string.rmcs_hidden_role),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun roleIcon(role: CourtRole): ImageVector = when (role) {
    CourtRole.RAJA -> Icons.Rounded.WorkspacePremium
    CourtRole.MANTRI -> Icons.Rounded.HistoryEdu
    CourtRole.CHOR -> Icons.Rounded.VisibilityOff
    CourtRole.SIPAHI -> Icons.Rounded.Shield
}
