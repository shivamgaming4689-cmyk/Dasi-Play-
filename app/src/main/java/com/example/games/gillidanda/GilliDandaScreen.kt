package com.example.games.gillidanda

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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsCricket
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

// Scoped Gilli-Danda Sunset Terracotta & Saffron Theme (isolated from global styles)
private val GdHeaderStart = Color(0xFFB34118)
private val GdHeaderEnd = Color(0xFFEC8407)
private val GdBgTop = Color(0xFFFFF8ED)
private val GdBgMid = Color(0xFFFDEBD0)
private val GdGold = Color(0xFFFFD166)
private val GdGoldDeep = Color(0xFFD98A00)
private val GdEmerald = Color(0xFF157A4C)
private val GdCrimson = Color(0xFFC1121F)
private val GdInk = Color(0xFF2B170E)
private val GdMuted = Color(0xFF6B4C3B)

@Composable
fun GilliDandaScreen(
    onBackToHome: () -> Unit,
    viewModel: GilliDandaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(onBack = onBackToHome)

    // 60fps simulation loop whenever game is active
    val isRunning = uiState.mode != null &&
        (uiState.phase == GilliPhase.STEP1_TIP_UP ||
            uiState.phase == GilliPhase.STEP2_MID_AIR_SMASH ||
            uiState.phase == GilliPhase.FLYING ||
            uiState.particles.isNotEmpty() ||
            uiState.dandaSwinging)

    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    viewModel.onFrameTick(dt)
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
                    Brush.verticalGradient(colors = listOf(GdBgTop, GdBgMid, GdBgTop))
                )
                .padding(innerPadding)
        ) {
            GilliDandaTopBar(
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
                        .widthIn(max = 600.dp)
                        .padding(horizontal = horizontalPadding, vertical = 14.dp)
                ) {
                    AnimatedContent(
                        targetState = uiState.mode == null,
                        transitionSpec = {
                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220)))
                                .togetherWith(fadeOut(tween(160)))
                        },
                        label = "gd_mode_transition"
                    ) { isSelectingMode ->
                        if (isSelectingMode) {
                            GilliDandaModeSelector(
                                highScoreMeters = uiState.highScoreMeters,
                                onStart1P = { viewModel.startGame(GilliDandaMode.HIGH_SCORE_1P) },
                                onStart2P = { viewModel.startGame(GilliDandaMode.PASS_AND_PLAY_2P) },
                                onOpenRules = viewModel::openRulesDialog
                            )
                        } else {
                            GilliDandaArena(
                                uiState = uiState,
                                onActionTap = viewModel::onActionTap,
                                onNextTurn = viewModel::advanceToNextTurn,
                                onRestart = viewModel::restartGame,
                                onChangeMode = viewModel::openModePicker,
                                onOpenRules = viewModel::openRulesDialog
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (uiState.showRulesDialog) {
        GilliDandaRulesModal(onDismiss = viewModel::dismissRulesDialog)
    }
}

@Composable
private fun GilliDandaTopBar(
    isSoundEnabled: Boolean,
    onBackToHome: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenRules: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(colors = listOf(GdHeaderStart, GdHeaderEnd)),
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
                    .testTag("gd_back_to_home")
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
                    text = "गिल्ली-डंडा",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = GdGold
                )
                Text(
                    text = "Gilli-Danda Arcade",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("gd_sound_toggle")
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
                        .testTag("gd_how_to_play")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = "नियम (How to Play)",
                        tint = GdGold
                    )
                }
            }
        }
    }
}

@Composable
private fun GilliDandaModeSelector(
    highScoreMeters: Int,
    onStart1P: () -> Unit,
    onStart2P: () -> Unit,
    onOpenRules: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, GdGoldDeep.copy(alpha = 0.6f)),
            shadowElevation = 5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(18.dp)
            ) {
                Text(text = "🏏  🪵  💨", fontSize = 34.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "गिल्ली-डंडा (Gilli-Danda)",
                    style = MaterialTheme.typography.headlineSmall,
                    color = GdInk,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Step 1: Tip the Gilli up from the pit! Step 2: Smash it mid-air across the village field!",
                    style = MaterialTheme.typography.bodySmall,
                    color = GdMuted,
                    textAlign = TextAlign.Center
                )
                if (highScoreMeters > 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GdGold
                    ) {
                        Text(
                            text = "🏆 Best 3-Turn Score: ${highScoreMeters}m (${GilliDandaUiState.metersToDandas(highScoreMeters)} Danda)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = GdInk,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Mode 1: 1 Player (High Score Challenge)
        Card(
            onClick = onStart1P,
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 7.dp),
            border = BorderStroke(2.dp, GdGold),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("gd_mode_1p")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(GdHeaderStart, GdHeaderEnd)))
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
                        imageVector = Icons.Rounded.SportsCricket,
                        contentDescription = null,
                        tint = GdGold,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "1 Player (High Score Challenge)",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                    Text(
                        text = "हाई स्कोर चैलेंज • 3 बारी में सबसे दूर गिल्ली मारें!",
                        style = MaterialTheme.typography.bodySmall,
                        color = GdGold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Mode 2: 2 Players (Pass & Play)
        Card(
            onClick = onStart2P,
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 7.dp),
            border = BorderStroke(2.dp, GdGold),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("gd_mode_2p")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(GdEmerald, Color(0xFF1F9D7A))))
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
                        tint = GdGold,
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
                        text = "2 खिलाड़ी • 3-3 बारी खेलें और देखें कौन सबसे दूर मारता है!",
                        style = MaterialTheme.typography.bodySmall,
                        color = GdGold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onOpenRules,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.5.dp, GdHeaderStart),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("gd_start_rules_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                contentDescription = null,
                tint = GdHeaderStart,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "नियम (How to Play)",
                style = MaterialTheme.typography.labelLarge,
                color = GdHeaderStart
            )
        }
    }
}

@Composable
private fun GilliDandaArena(
    uiState: GilliDandaUiState,
    onActionTap: () -> Unit,
    onNextTurn: () -> Unit,
    onRestart: () -> Unit,
    onChangeMode: () -> Unit,
    onOpenRules: () -> Unit
) {
    // 1. Live HUD Strip
    GilliDandaHudBar(uiState = uiState)

    Spacer(modifier = Modifier.height(10.dp))

    // 2. Match Over Celebration OR Live Turn Status Strip
    if (uiState.phase == GilliPhase.MATCH_OVER) {
        GilliMatchOverBanner(
            uiState = uiState,
            onPlayAgain = onRestart
        )
        Spacer(modifier = Modifier.height(10.dp))
    } else {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White.copy(alpha = 0.9f),
            border = BorderStroke(1.2.dp, GdGoldDeep.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = uiState.statusHint,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = GdInk,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
    }

    // 3. Scrolling Village Field Canvas (Tap anywhere to Tip-Up / Smash!)
    GilliDandaCanvas(
        uiState = uiState,
        onCanvasTap = onActionTap
    )

    Spacer(modifier = Modifier.height(12.dp))

    // 4. Big Mobile-Friendly Primary Action Button (synced with tap-anywhere canvas)
    when (uiState.phase) {
        GilliPhase.STEP1_TIP_UP -> {
            Button(
                onClick = onActionTap,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GdEmerald,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("gd_primary_action_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = GdGold,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "TAP TO TIP-UP! (गिल्ली उछालें)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
            }
        }

        GilliPhase.STEP2_MID_AIR_SMASH -> {
            Button(
                onClick = onActionTap,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GdCrimson,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("gd_primary_action_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.SportsCricket,
                    contentDescription = null,
                    tint = GdGold,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "SMASH NOW! (जोर से मारें!)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
            }
        }

        GilliPhase.FLYING -> {
            Surface(
                shape = RoundedCornerShape(50),
                color = GdGold.copy(alpha = 0.3f),
                border = BorderStroke(1.5.dp, GdGoldDeep),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "गिल्ली उड़ रही है... ${uiState.liveFlightMeters}m (${uiState.liveFlightDandas} Danda)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = GdInk
                    )
                }
            }
        }

        GilliPhase.TURN_RESULT -> {
            Button(
                onClick = onNextTurn,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GdHeaderStart,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("gd_next_turn_btn")
            ) {
                val nextLabel = if (uiState.mode == GilliDandaMode.PASS_AND_PLAY_2P) {
                    val nextP = if (uiState.currentPlayer == 1) 2 else 1
                    "Pass to Player $nextP (अगली बारी)"
                } else {
                    "Next Turn • अगली बारी (${uiState.activeTurnsLeft} left)"
                }
                Text(
                    text = nextLabel,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
            }
        }

        GilliPhase.MATCH_OVER -> Unit
    }

    Spacer(modifier = Modifier.height(12.dp))

    // 5. Secondary Controls Row: Restart + नियम (How to Play)
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Button(
            onClick = onRestart,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = GdHeaderEnd,
                contentColor = GdInk
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("gd_restart")
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Restart",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
            )
        }

        OutlinedButton(
            onClick = onOpenRules,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.5.dp, GdHeaderStart),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            modifier = Modifier
                .weight(1.1f)
                .heightIn(min = 48.dp)
                .testTag("gd_rules_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                contentDescription = null,
                tint = GdHeaderStart,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "नियम (How to Play)",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = GdHeaderStart,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    OutlinedButton(
        onClick = onChangeMode,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, GdMuted.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 46.dp)
            .testTag("gd_change_mode")
    ) {
        Text(
            text = "Change Mode (1P High Score / 2P Pass & Play)",
            style = MaterialTheme.typography.labelMedium,
            color = GdMuted
        )
    }
}

@Composable
private fun GilliDandaHudBar(uiState: GilliDandaUiState) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gd_hud_bar")
    ) {
        if (uiState.mode == GilliDandaMode.HIGH_SCORE_1P) {
            GdHudPill(
                value = "${uiState.p1TotalMeters}m",
                label = "${GilliDandaUiState.metersToDandas(uiState.p1TotalMeters)} Danda",
                bg = GdHeaderStart,
                valueColor = Color.White,
                labelColor = GdGold,
                modifier = Modifier.weight(1.1f)
            )
            GdHudPill(
                value = "${uiState.p1TurnsUsed}/${GilliConstants.TURNS_PER_PLAYER}",
                label = "बारी (Turns)",
                bg = Color.White,
                valueColor = GdInk,
                labelColor = GdMuted,
                border = GdHeaderStart.copy(alpha = 0.45f),
                modifier = Modifier.weight(0.95f)
            )
            GdHudPill(
                value = "${maxOf(uiState.highScoreMeters, uiState.p1TotalMeters)}m",
                label = "Best Score",
                bg = Color.White,
                valueColor = GdEmerald,
                labelColor = GdMuted,
                border = GdEmerald.copy(alpha = 0.45f),
                modifier = Modifier.weight(1f)
            )
        } else {
            val p1Active = uiState.currentPlayer == 1 && uiState.phase != GilliPhase.MATCH_OVER
            val p2Active = uiState.currentPlayer == 2 && uiState.phase != GilliPhase.MATCH_OVER
            GdHudPill(
                value = "P1: ${uiState.p1TotalMeters}m",
                label = "${GilliDandaUiState.metersToDandas(uiState.p1TotalMeters)} D • ${uiState.p1TurnsUsed}/3",
                bg = if (p1Active) GdHeaderStart else Color.White,
                valueColor = if (p1Active) Color.White else GdInk,
                labelColor = if (p1Active) GdGold else GdMuted,
                border = GdHeaderStart.copy(alpha = 0.5f),
                modifier = Modifier.weight(1f)
            )
            GdHudPill(
                value = "P2: ${uiState.p2TotalMeters}m",
                label = "${GilliDandaUiState.metersToDandas(uiState.p2TotalMeters)} D • ${uiState.p2TurnsUsed}/3",
                bg = if (p2Active) GdEmerald else Color.White,
                valueColor = if (p2Active) Color.White else GdInk,
                labelColor = if (p2Active) GdGold else GdMuted,
                border = GdEmerald.copy(alpha = 0.5f),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun GdHudPill(
    value: String,
    label: String,
    bg: Color,
    valueColor: Color,
    labelColor: Color,
    border: Color = Color.Transparent,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = if (border != Color.Transparent) BorderStroke(1.2.dp, border) else null,
        shadowElevation = 3.dp,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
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
private fun GilliMatchOverBanner(
    uiState: GilliDandaUiState,
    onPlayAgain: () -> Unit
) {
    val (headline, subtext) = if (uiState.mode == GilliDandaMode.HIGH_SCORE_1P) {
        val totalDandas = GilliDandaUiState.metersToDandas(uiState.p1TotalMeters)
        val title = if (uiState.isNewHighScore) {
            "🎉 NEW HIGH SCORE! (${uiState.p1TotalMeters}m)"
        } else {
            "🏆 Round Complete! (${uiState.p1TotalMeters}m)"
        }
        title to "Total: $totalDandas Danda • Longest Hit: ${uiState.bestSingleHitMeters}m"
    } else {
        when {
            uiState.p1TotalMeters > uiState.p2TotalMeters ->
                "🏆 Player 1 Wins!" to "P1: ${uiState.p1TotalMeters}m vs P2: ${uiState.p2TotalMeters}m"
            uiState.p2TotalMeters > uiState.p1TotalMeters ->
                "🏆 Player 2 Wins!" to "P2: ${uiState.p2TotalMeters}m vs P1: ${uiState.p1TotalMeters}m"
            else ->
                "🤝 Match Tied!" to "Both scored ${uiState.p1TotalMeters}m!"
        }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, GdGold),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gd_match_over_banner")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(GdHeaderStart, GdHeaderEnd)))
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = GdGold,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = headline,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                    Text(
                        text = subtext,
                        style = MaterialTheme.typography.bodySmall,
                        color = GdGold
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onPlayAgain,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GdGold,
                    contentColor = GdInk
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
private fun GilliDandaRulesModal(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = GdBgTop,
            border = BorderStroke(2.dp, GdGoldDeep),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("gd_rules_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "नियम • How to Play Gilli-Danda",
                    style = MaterialTheme.typography.headlineSmall,
                    color = GdHeaderStart
                )
                Spacer(modifier = Modifier.height(12.dp))

                GdRuleBlock(
                    title = "1. Step 1 — Tip-Up (गिल्ली को उछालना)",
                    body = "Watch the moving power meter above the pit (गड्ढा). Tap anywhere when the needle hits the green center to pop the Gilli high into the air!\nमीटर की सुई हरे हिस्से पर आते ही टैप करें और गिल्ली को हवा में उछालें।"
                )
                GdRuleBlock(
                    title = "2. Step 2 — Mid-Air Smash (हवा में जोर से मारना)",
                    body = "A target ring shrinks around the spinning Gilli. Tap a second time right when it matches the golden ring for a PERFECT SMASH!\nघेरा सुनहरे निशान पर आते ही दूसरी बार टैप करके जोर से मारें!"
                )
                GdRuleBlock(
                    title = "3. Distance & 3 Turns (डंडे से नाप और 3 बारी)",
                    body = "When the Gilli stops rolling, your distance is measured in meters & Danda lengths (डंडे). Each player gets 3 turns — highest total distance wins!\nगिल्ली रुकने पर दूरी मीटर और डंडे में नापी जाती है। हर खिलाड़ी को 3 मौके मिलते हैं।"
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GdHeaderStart,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("gd_rules_close")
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
private fun GdRuleBlock(title: String, body: String) {
    Column(modifier = Modifier.padding(bottom = 10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = GdInk
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = GdMuted
        )
    }
}
