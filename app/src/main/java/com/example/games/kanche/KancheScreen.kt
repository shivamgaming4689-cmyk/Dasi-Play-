package com.example.games.kanche

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

// Scoped Kanche Glass-Peacock & Earthy Sand Theme (isolated from global styles)
private val KcHeaderStart = Color(0xFF1A4F8B)
private val KcHeaderEnd = Color(0xFF0086A8)
private val KcBgTop = Color(0xFFFFF8EE)
private val KcBgMid = Color(0xFFFBEAD2)
private val KcGold = Color(0xFFFFD166)
private val KcGoldDeep = Color(0xFFE09F00)
private val KcTerracotta = Color(0xFFB34118)
private val KcEmerald = Color(0xFF157A4C)
private val KcCrimson = Color(0xFFC1121F)
private val KcInk = Color(0xFF28180E)
private val KcMuted = Color(0xFF684E3D)

@Composable
fun KancheScreen(
    onBackToHome: () -> Unit,
    viewModel: KancheViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(onBack = onBackToHome)

    // Smooth 60fps frame loop while marbles are moving or bursts are active
    val needsLoop = uiState.isSimulating || uiState.bursts.isNotEmpty()
    LaunchedEffect(needsLoop) {
        if (!needsLoop) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val deltaSec = (frameNanos - lastNanos) / 1_000_000_000f
                    viewModel.onPhysicsFrame(deltaSec)
                }
                lastNanos = frameNanos
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(colors = listOf(KcBgTop, KcBgMid, KcBgTop))
                )
                .padding(innerPadding)
        ) {
            KancheTopBar(
                isSoundEnabled = uiState.isSoundEnabled,
                onBackToHome = onBackToHome,
                onToggleSound = viewModel::toggleSound,
                onOpenRules = viewModel::openRulesDialog
            )

            BoxWithConstraints(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
            ) {
                val horizontalPadding = if (maxWidth >= 600.dp) 24.dp else 14.dp

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .padding(horizontal = horizontalPadding, vertical = 12.dp)
                ) {
                    AnimatedContent(
                        targetState = uiState.mode == null,
                        transitionSpec = {
                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220)))
                                .togetherWith(fadeOut(tween(160)))
                        },
                        label = "kc_mode_transition"
                    ) { selectingMode ->
                        if (selectingMode) {
                            KancheModeSelector(
                                onStartChallenge1P = { viewModel.startGame(KancheMode.CHALLENGE_1P) },
                                onStartPassAndPlay2P = { viewModel.startGame(KancheMode.PASS_AND_PLAY_2P) },
                                onOpenRules = viewModel::openRulesDialog
                            )
                        } else {
                            KancheGameArena(
                                uiState = uiState,
                                onMoveStrikerBaseline = viewModel::moveStrikerAlongBaseline,
                                onResetStrikerLine = viewModel::resetStrikerToBaseline,
                                onShoot = viewModel::launchStriker,
                                onRestart = viewModel::restartGame,
                                onChangeMode = viewModel::openModePicker,
                                onOpenRules = viewModel::openRulesDialog
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }

    if (uiState.showRulesDialog) {
        KancheRulesModal(onDismiss = viewModel::dismissRulesDialog)
    }
}

@Composable
private fun KancheTopBar(
    isSoundEnabled: Boolean,
    onBackToHome: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenRules: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(colors = listOf(KcHeaderStart, KcHeaderEnd)),
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            )
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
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
                border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.55f)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("kc_back_to_home")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Home",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Home",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "कंचे • Kanche",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = KcGold
                )
                Text(
                    text = "Indian Marbles Physics",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("kc_sound_toggle")
                ) {
                    Icon(
                        imageVector = if (isSoundEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = if (isSoundEnabled) "Mute Sound" else "Unmute Sound",
                        tint = Color.White
                    )
                }
                IconButton(
                    onClick = onOpenRules,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("kc_how_to_play")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = "नियम (How to Play)",
                        tint = KcGold
                    )
                }
            }
        }
    }
}

@Composable
private fun KancheModeSelector(
    onStartChallenge1P: () -> Unit,
    onStartPassAndPlay2P: () -> Unit,
    onOpenRules: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, KcHeaderEnd.copy(alpha = 0.55f)),
            shadowElevation = 5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(18.dp)
            ) {
                Text(text = "🔮  🎯  ✨", fontSize = 34.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "कंचे (Indian Marbles)",
                    style = MaterialTheme.typography.headlineSmall,
                    color = KcInk,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Aim your Striker (अंटा), knock colorful glass marbles outside the chalk circle, and chain bonus shots!",
                    style = MaterialTheme.typography.bodySmall,
                    color = KcMuted,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Mode 1: 1 Player (Challenge Mode)
        Card(
            onClick = onStartChallenge1P,
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 7.dp),
            border = BorderStroke(2.dp, KcGold),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("kc_mode_1p")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(KcHeaderStart, KcHeaderEnd)))
                    .padding(18.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsScore,
                        contentDescription = null,
                        tint = KcGold,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "1 Player (Challenge Mode)",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                    Text(
                        text = "चैलेंज मोड • Clear all 9 marbles in 10 shots (Bonus shots on hits!)",
                        style = MaterialTheme.typography.bodySmall,
                        color = KcGold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Mode 2: 2 Players (Pass & Play)
        Card(
            onClick = onStartPassAndPlay2P,
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 7.dp),
            border = BorderStroke(2.dp, KcGold),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("kc_mode_2p")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(KcTerracotta, Color(0xFFE67E22))))
                    .padding(18.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = KcGold,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "2 Players (Pass & Play)",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                    Text(
                        text = "2 खिलाड़ी • Compete head-to-head to win the most marbles!",
                        style = MaterialTheme.typography.bodySmall,
                        color = KcGold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onOpenRules,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.5.dp, KcHeaderStart),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("kc_start_rules_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                contentDescription = null,
                tint = KcHeaderStart,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "नियम (How to Play)",
                style = MaterialTheme.typography.labelLarge,
                color = KcHeaderStart
            )
        }
    }
}

@Composable
private fun KancheGameArena(
    uiState: KancheUiState,
    onMoveStrikerBaseline: (Float) -> Unit,
    onResetStrikerLine: () -> Unit,
    onShoot: (Float, Float) -> Unit,
    onRestart: () -> Unit,
    onChangeMode: () -> Unit,
    onOpenRules: () -> Unit
) {
    // 1. Top HUD Bar
    KancheHudBar(uiState = uiState)

    Spacer(modifier = Modifier.height(8.dp))

    // 2. Match Outcome Banner OR Live Feedback Strip
    if (uiState.matchOutcome != null) {
        KancheOutcomeBanner(
            outcome = uiState.matchOutcome,
            p1Score = uiState.player1Score,
            p2Score = uiState.player2Score,
            onRestart = onRestart
        )
        Spacer(modifier = Modifier.height(10.dp))
    } else {
        val statusBg = when {
            uiState.isFoulBanner -> KcCrimson.copy(alpha = 0.14f)
            uiState.isBonusTurnBanner -> KcEmerald.copy(alpha = 0.16f)
            else -> Color.White.copy(alpha = 0.88f)
        }
        val statusBorder = when {
            uiState.isFoulBanner -> KcCrimson
            uiState.isBonusTurnBanner -> KcEmerald
            else -> KcGoldDeep.copy(alpha = 0.5f)
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = statusBg,
            border = BorderStroke(1.2.dp, statusBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = uiState.statusMessage,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = KcInk,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }

    // 3. Interactive Earthy Mud Ground + Glossy 3D Glass Marbles Canvas
    KancheCanvas(
        marbles = uiState.marbles,
        bursts = uiState.bursts,
        canAim = !uiState.isSimulating && uiState.matchOutcome == null,
        strikerOnBaseline = uiState.strikerOnBaseline,
        onMoveStrikerBaseline = onMoveStrikerBaseline,
        onShoot = onShoot
    )

    // Optional convenience pill on bonus turns when striker stopped mid-ground
    if (!uiState.strikerOnBaseline && !uiState.isSimulating && uiState.matchOutcome == null) {
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onResetStrikerLine,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.2.dp, KcHeaderStart),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .testTag("kc_reset_to_line")
        ) {
            Icon(
                imageVector = Icons.Rounded.MyLocation,
                contentDescription = null,
                tint = KcHeaderStart,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Move Striker Back to Shooter Line",
                style = MaterialTheme.typography.labelMedium,
                color = KcHeaderStart
            )
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // 4. Bottom Action Row: Restart + नियम (How to Play)
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Button(
            onClick = onRestart,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = KcTerracotta,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("kc_restart")
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Restart",
                style = MaterialTheme.typography.labelLarge
            )
        }

        OutlinedButton(
            onClick = onOpenRules,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.5.dp, KcHeaderStart),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            modifier = Modifier
                .weight(1.1f)
                .heightIn(min = 48.dp)
                .testTag("kc_rules_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                contentDescription = null,
                tint = KcHeaderStart,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "नियम (How to Play)",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = KcHeaderStart,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    OutlinedButton(
        onClick = onChangeMode,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, KcMuted.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 46.dp)
            .testTag("kc_change_mode")
    ) {
        Text(
            text = "Change Mode (1P Challenge / 2P Pass & Play)",
            style = MaterialTheme.typography.labelMedium,
            color = KcMuted
        )
    }
}

@Composable
private fun KancheHudBar(uiState: KancheUiState) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("kc_hud_bar")
    ) {
        if (uiState.mode == KancheMode.CHALLENGE_1P) {
            // Current Turn / Mode Pill
            HudStatPill(
                value = "🎯 1P Mode",
                label = if (uiState.isSimulating) "Rolling..." else "Your Turn",
                containerColor = KcHeaderStart,
                valueColor = Color.White,
                labelColor = KcGold,
                modifier = Modifier.weight(1.1f)
            )
            // Marbles Won
            HudStatPill(
                value = "${uiState.player1Score}/${KancheConstants.TARGET_MARBLE_COUNT}",
                label = "जीते हुए कंचे",
                containerColor = Color.White,
                valueColor = KcEmerald,
                labelColor = KcMuted,
                borderColor = KcEmerald.copy(alpha = 0.45f),
                modifier = Modifier.weight(1f)
            )
            // Shots Remaining
            HudStatPill(
                value = "${uiState.shotsRemaining}",
                label = "बचे हुए मौके",
                containerColor = Color.White,
                valueColor = if (uiState.shotsRemaining <= 2) KcCrimson else KcTerracotta,
                labelColor = KcMuted,
                borderColor = KcTerracotta.copy(alpha = 0.45f),
                modifier = Modifier.weight(1f)
            )
        } else {
            // Player 1 Score
            val p1Active = uiState.currentPlayer == 1 && uiState.matchOutcome == null
            HudStatPill(
                value = "P1: ${uiState.player1Score}",
                label = if (p1Active) "बारी (Turn)" else "जीते कंचे",
                containerColor = if (p1Active) KcHeaderStart else Color.White,
                valueColor = if (p1Active) Color.White else KcInk,
                labelColor = if (p1Active) KcGold else KcMuted,
                borderColor = KcHeaderStart.copy(alpha = 0.55f),
                modifier = Modifier.weight(1f)
            )
            // Center Left Marbles
            HudStatPill(
                value = "${uiState.remainingTargetMarbles}",
                label = "घेरे में बाकी",
                containerColor = Color.White,
                valueColor = KcEmerald,
                labelColor = KcMuted,
                borderColor = KcGoldDeep.copy(alpha = 0.55f),
                modifier = Modifier.weight(0.9f)
            )
            // Player 2 Score
            val p2Active = uiState.currentPlayer == 2 && uiState.matchOutcome == null
            HudStatPill(
                value = "P2: ${uiState.player2Score}",
                label = if (p2Active) "बारी (Turn)" else "जीते कंचे",
                containerColor = if (p2Active) KcTerracotta else Color.White,
                valueColor = if (p2Active) Color.White else KcInk,
                labelColor = if (p2Active) KcGold else KcMuted,
                borderColor = KcTerracotta.copy(alpha = 0.55f),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun HudStatPill(
    value: String,
    label: String,
    containerColor: Color,
    valueColor: Color,
    labelColor: Color,
    borderColor: Color = Color.Transparent,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = if (borderColor != Color.Transparent) BorderStroke(1.2.dp, borderColor) else null,
        shadowElevation = 3.dp,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun KancheOutcomeBanner(
    outcome: KancheMatchOutcome,
    p1Score: Int,
    p2Score: Int,
    onRestart: () -> Unit
) {
    val (title, sub, colors) = when (outcome) {
        KancheMatchOutcome.CHALLENGE_WON -> Triple(
            "🏆 Challenge Cleared! (जीत गए!)",
            "You knocked out all ${KancheConstants.TARGET_MARBLE_COUNT} marbles!",
            listOf(KcEmerald, Color(0xFF1F9D7A))
        )
        KancheMatchOutcome.CHALLENGE_OUT_OF_SHOTS -> Triple(
            "Out of Shots! (मौके खत्म)",
            "You won $p1Score/${KancheConstants.TARGET_MARBLE_COUNT} marbles. Try again!",
            listOf(KcCrimson, KcTerracotta)
        )
        KancheMatchOutcome.PLAYER_1_WINS -> Triple(
            "🏆 Player 1 Wins!",
            "Final Score: P1 ($p1Score) vs P2 ($p2Score)",
            listOf(KcHeaderStart, KcHeaderEnd)
        )
        KancheMatchOutcome.PLAYER_2_WINS -> Triple(
            "🏆 Player 2 Wins!",
            "Final Score: P2 ($p2Score) vs P1 ($p1Score)",
            listOf(KcTerracotta, Color(0xFFE67E22))
        )
        KancheMatchOutcome.TIE -> Triple(
            "🤝 Match Tied!",
            "Both players won $p1Score marbles each!",
            listOf(KcEmerald, KcHeaderEnd)
        )
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, KcGold),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("kc_outcome_banner")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(colors))
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = KcGold,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                    Text(
                        text = sub,
                        style = MaterialTheme.typography.bodySmall,
                        color = KcGold
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onRestart,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KcGold,
                    contentColor = KcInk
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.heightIn(min = 42.dp)
            ) {
                Text(
                    text = "Play Again",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
            }
        }
    }
}

@Composable
private fun KancheRulesModal(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = KcBgTop,
            border = BorderStroke(2.dp, KcGoldDeep),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("kc_rules_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "नियम • How to Play Kanche",
                    style = MaterialTheme.typography.headlineSmall,
                    color = KcHeaderStart
                )
                Spacer(modifier = Modifier.height(12.dp))

                KancheRuleBlock(
                    title = "1. Aim & Shoot (निशाना लगाएं)",
                    body = "Touch the large Striker marble (अंटा), drag backward to aim along the dotted line, and release to shoot! You can also tap along the bottom shooter line to slide your striker.\nबड़े कंचे (अंटे) को पीछे खींचकर निशाना लगाएं और छोड़ दें!"
                )
                KancheRuleBlock(
                    title = "2. Win Marbles (कंचे जीतें)",
                    body = "Any colorful marble knocked completely outside the white chalk circle (खड़िया का घेरा) is won by you!\nजो कंचा खड़िया के घेरे से पूरी तरह बाहर निकल जाए, वह आपका!"
                )
                KancheRuleBlock(
                    title = "3. Bonus Turn (बोनस बारी)",
                    body = "Knock out 1 or more marbles on a shot to earn a Bonus Turn — keep shooting right from where your striker stopped (or tap to return to the shooter line)!\nकम से कम 1 कंचा बाहर निकालने पर आपको बोनस बारी मिलती है।"
                )
                KancheRuleBlock(
                    title = "4. Foul Rule (फाउल नियम)",
                    body = "If your Striker marble stops inside the chalk circle, it's a Foul! The striker returns to the shooter line and the turn passes.\nअगर अंटा घेरे के अंदर रुक जाए, तो फाउल होगा और बारी अगले खिलाड़ी को जाएगी।"
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KcHeaderStart,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("kc_rules_close")
                ) {
                    Text(
                        text = "समझ गया! (Got It)",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun KancheRuleBlock(title: String, body: String) {
    Column(modifier = Modifier.padding(bottom = 10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = KcInk
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = KcMuted
        )
    }
}
