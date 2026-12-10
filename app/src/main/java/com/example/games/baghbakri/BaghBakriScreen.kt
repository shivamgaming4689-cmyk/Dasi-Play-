package com.example.games.baghbakri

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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SmartToy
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
import androidx.compose.runtime.getValue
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

// Scoped Bagh-Bakri Desi Terracotta & Emerald Theme Palette (isolated from global styles)
private val BbHeaderStart = Color(0xFF126E44)
private val BbHeaderEnd = Color(0xFF1B8A6B)
private val BbWarmCanvasTop = Color(0xFFFFF7EA)
private val BbWarmCanvasMid = Color(0xFFFDEBD2)
private val BbTerracottaAccent = Color(0xFFB34118)
private val BbGoldHighlight = Color(0xFFFFD166)
private val BbGoldStrong = Color(0xFFF4A200)
private val BbInkDark = Color(0xFF2B170E)
private val BbInkMuted = Color(0xFF6A4A3A)
private val BbCrimson = Color(0xFFC1121F)

@Composable
fun BaghBakriScreen(
    onBackToHome: () -> Unit,
    viewModel: BaghBakriViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(onBack = onBackToHome)

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(BbWarmCanvasTop, BbWarmCanvasMid, BbWarmCanvasTop)
                    )
                )
                .padding(innerPadding)
        ) {
            BaghBakriTopBar(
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
                        .widthIn(max = 560.dp)
                        .padding(horizontal = horizontalPadding, vertical = 14.dp)
                ) {
                    AnimatedContent(
                        targetState = uiState.mode == null,
                        transitionSpec = {
                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220)))
                                .togetherWith(fadeOut(tween(160)))
                        },
                        label = "bb_mode_transition"
                    ) { isSelectingMode ->
                        if (isSelectingMode) {
                            BaghBakriModeSelector(
                                selectedAiSide = uiState.humanSideInAiMode,
                                onSelectAiSide = viewModel::selectHumanSideForAi,
                                onStartPassAndPlay = { viewModel.startGame(BaghBakriMode.PASS_AND_PLAY) },
                                onStartVsAi = { viewModel.startGame(BaghBakriMode.VS_AI) },
                                onOpenRules = viewModel::openRulesDialog
                            )
                        } else {
                            BaghBakriGameArena(
                                uiState = uiState,
                                onNodeTapped = viewModel::onNodeTapped,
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
        BaghBakriRulesModal(onDismiss = viewModel::dismissRulesDialog)
    }
}

@Composable
private fun BaghBakriTopBar(
    isSoundEnabled: Boolean,
    onBackToHome: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenRules: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(colors = listOf(BbHeaderStart, BbHeaderEnd)),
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
                border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.5f)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("bb_back_to_home")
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
                    text = "बाघ-बकरी",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = BbGoldHighlight
                )
                Text(
                    text = "Bagh-Chal Classic",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("bb_sound_toggle")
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
                        .testTag("bb_how_to_play")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = "How to Play (नियम)",
                        tint = BbGoldHighlight
                    )
                }
            }
        }
    }
}

@Composable
private fun BaghBakriModeSelector(
    selectedAiSide: PlayerSide,
    onSelectAiSide: (PlayerSide) -> Unit,
    onStartPassAndPlay: () -> Unit,
    onStartVsAi: () -> Unit,
    onOpenRules: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, BbGoldStrong.copy(alpha = 0.65f)),
            shadowElevation = 5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = "🐅  vs  🐐",
                    fontSize = 36.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "बाघ-बकरी (Bagh-Chal)",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BbInkDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "4 Tigers hunt 5 Goats • 20 Goats trap all 4 Tigers!",
                    style = MaterialTheme.typography.bodySmall,
                    color = BbInkMuted,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Mode 1: 2 Players (Pass & Play)
        Card(
            onClick = onStartPassAndPlay,
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 7.dp),
            border = BorderStroke(2.dp, BbGoldHighlight),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("bb_mode_pvp")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(BbHeaderStart, BbHeaderEnd)))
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
                        tint = BbGoldHighlight,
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
                        text = "दो खिलाड़ी • एक ही फ़ोन पर बारी-बारी से खेलें",
                        style = MaterialTheme.typography.bodySmall,
                        color = BbGoldHighlight
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Mode 2: Play vs Computer (AI) with Goat / Tiger selector
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            border = BorderStroke(2.dp, BbTerracottaAccent),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(BbTerracottaAccent.copy(alpha = 0.14f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SmartToy,
                            contentDescription = null,
                            tint = BbTerracottaAccent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Play vs Computer (AI)",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = BbInkDark
                        )
                        Text(
                            text = "कंप्यूटर के साथ • अपनी टीम चुनें",
                            style = MaterialTheme.typography.bodySmall,
                            color = BbInkMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SideChoicePill(
                        label = "🐐 Goat (बकरी)",
                        selected = selectedAiSide == PlayerSide.GOAT,
                        onClick = { onSelectAiSide(PlayerSide.GOAT) },
                        testTag = "bb_choose_goat",
                        modifier = Modifier.weight(1f)
                    )
                    SideChoicePill(
                        label = "🐅 Tiger (बाघ)",
                        selected = selectedAiSide == PlayerSide.TIGER,
                        onClick = { onSelectAiSide(PlayerSide.TIGER) },
                        testTag = "bb_choose_tiger",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onStartVsAi,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BbTerracottaAccent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("bb_mode_ai")
                ) {
                    Text(
                        text = if (selectedAiSide == PlayerSide.GOAT) {
                            "Start as Goat 🐐 vs AI"
                        } else {
                            "Start as Tiger 🐅 vs AI"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedButton(
            onClick = onOpenRules,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.5.dp, BbHeaderStart),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("bb_start_rules_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                contentDescription = null,
                tint = BbHeaderStart,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "How to Play (नियम)",
                style = MaterialTheme.typography.labelLarge,
                color = BbHeaderStart
            )
        }
    }
}

@Composable
private fun SideChoicePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) BbGoldHighlight else Color(0xFFF6ECDD),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) BbTerracottaAccent else Color(0xFFD9C0A0)
        ),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                ),
                color = BbInkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BaghBakriGameArena(
    uiState: BaghBakriUiState,
    onNodeTapped: (Int) -> Unit,
    onRestart: () -> Unit,
    onChangeMode: () -> Unit,
    onOpenRules: () -> Unit
) {
    val board = uiState.board
    val isHumanGoatPlacementTurn = board.winner == null &&
        !uiState.isAiThinking &&
        board.currentTurn == PlayerSide.GOAT &&
        board.isPlacementPhase &&
        (uiState.mode == BaghBakriMode.PASS_AND_PLAY || uiState.humanSideInAiMode == PlayerSide.GOAT)

    // 1. Clean Top HUD Bar
    BaghBakriHudBar(
        board = board,
        isAiThinking = uiState.isAiThinking
    )

    Spacer(modifier = Modifier.height(10.dp))

    // 2. Victory Banner OR Helpful Turn Action Hint
    if (board.winner != null) {
        WinnerCelebrationBanner(
            winner = board.winner,
            onPlayAgain = onRestart
        )
        Spacer(modifier = Modifier.height(12.dp))
    } else {
        val phaseHint = when {
            uiState.isAiThinking -> "Computer (AI) सोच रहा है..."
            board.currentTurn == PlayerSide.GOAT && board.isPlacementPhase ->
                "Phase 1: Tap any empty chalk point to place a Goat (बकरी रखें)"
            board.currentTurn == PlayerSide.GOAT ->
                "Phase 2: Tap a Goat 🐐 then tap a glowing green dot to move"
            else ->
                "Tap a Tiger 🐅 to move 1 step or jump over a Goat to capture!"
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, BbGoldStrong.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = phaseHint,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = BbInkDark,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
    }

    // 3. Terracotta & Chalk 5x5 Board Canvas
    BaghBakriBoardCanvas(
        board = board,
        selectedIndex = uiState.selectedIndex,
        validMoves = uiState.validMovesForSelection,
        lastMoveFrom = uiState.lastMoveFrom,
        lastMoveTo = uiState.lastMoveTo,
        showPlacementHints = isHumanGoatPlacementTurn,
        onNodeTapped = onNodeTapped
    )

    Spacer(modifier = Modifier.height(14.dp))

    // 4. Game Controls Row: Restart Game + How to Play (नियम) + Change Mode
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Button(
            onClick = onRestart,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = BbTerracottaAccent,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("bb_restart")
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Restart Game",
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        OutlinedButton(
            onClick = onOpenRules,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.5.dp, BbHeaderStart),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("bb_rules_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                contentDescription = null,
                tint = BbHeaderStart,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "How to Play (नियम)",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = BbHeaderStart,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    OutlinedButton(
        onClick = onChangeMode,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, BbInkMuted.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("bb_change_mode")
    ) {
        Text(
            text = "Change Mode (Pass & Play / AI)",
            style = MaterialTheme.typography.labelMedium,
            color = BbInkMuted
        )
    }
}

@Composable
private fun BaghBakriHudBar(
    board: BaghBakriBoardState,
    isAiThinking: Boolean
) {
    val isTigerTurn = board.currentTurn == PlayerSide.TIGER
    val turnTitle = when {
        board.winner == GameWinner.TIGERS -> "🐅 बाघ जीते!"
        board.winner == GameWinner.GOATS -> "🐐 बकरियां जीतीं!"
        isTigerTurn -> "🐅 बाघ की चाल"
        else -> "🐐 बकरी की चाल"
    }
    val turnSub = when {
        board.winner != null -> "Match Over"
        isAiThinking -> "AI Turn..."
        isTigerTurn -> "Tiger's Turn"
        else -> "Goat's Turn"
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bb_hud_bar")
    ) {
        // Active Turn Pill
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isTigerTurn) BbCrimson else BbHeaderStart,
            shadowElevation = 4.dp,
            modifier = Modifier.weight(1.25f)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp)
            ) {
                Text(
                    text = turnTitle,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = turnSub,
                    style = MaterialTheme.typography.labelSmall,
                    color = BbGoldHighlight,
                    maxLines = 1
                )
            }
        }

        // Goats Left to Place
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.2.dp, BbHeaderStart.copy(alpha = 0.45f)),
            shadowElevation = 2.dp,
            modifier = Modifier.weight(1f)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp)
            ) {
                Text(
                    text = "🐐 ${board.goatsToPlace}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = BbHeaderStart
                )
                Text(
                    text = "बची बकरियां",
                    style = MaterialTheme.typography.labelSmall,
                    color = BbInkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Goats Captured (0/5)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.2.dp, BbCrimson.copy(alpha = 0.45f)),
            shadowElevation = 2.dp,
            modifier = Modifier.weight(1f)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp)
            ) {
                Text(
                    text = "${board.goatsCaptured}/${BaghBakriBoardState.CAPTURES_TO_WIN}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = BbCrimson
                )
                Text(
                    text = "शिकार हुई",
                    style = MaterialTheme.typography.labelSmall,
                    color = BbInkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun WinnerCelebrationBanner(
    winner: GameWinner,
    onPlayAgain: () -> Unit
) {
    val isTigersWin = winner == GameWinner.TIGERS
    val bgBrush = if (isTigersWin) {
        Brush.horizontalGradient(listOf(BbCrimson, BbTerracottaAccent))
    } else {
        Brush.horizontalGradient(listOf(BbHeaderStart, BbHeaderEnd))
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, BbGoldHighlight),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bb_winner_banner")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .background(bgBrush)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = BbGoldHighlight,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isTigersWin) "🐅 Tigers Win! (बाघ जीते!)" else "🐐 Goats Win! (बकरियां जीतीं!)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                    Text(
                        text = if (isTigersWin) {
                            "5 Goats captured!"
                        } else {
                            "All 4 Tigers are completely trapped!"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = BbGoldHighlight
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onPlayAgain,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BbGoldHighlight,
                    contentColor = BbInkDark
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
private fun BaghBakriRulesModal(
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = BbWarmCanvasTop,
            border = BorderStroke(2.dp, BbGoldStrong),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("bb_rules_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "How to Play • खेल के नियम",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BbTerracottaAccent
                )
                Spacer(modifier = Modifier.height(12.dp))

                RuleItem(
                    title = "1. Setup (शुरुआत)",
                    body = "4 Tigers 🐅 start at the 4 corners. 20 Goats 🐐 start off-board. Goats always play first.\n4 बाघ कोनों पर होते हैं और 20 बकरियां बाहर से शुरू होती हैं। पहली चाल बकरी की होती है।"
                )
                RuleItem(
                    title = "2. Goat Phase 1 — Placement (बकरी रखना)",
                    body = "Tap any empty intersection to place 1 goat each turn until all 20 goats are placed. Goats cannot move until all 20 are on the board.\nजब तक सभी 20 बकरियां बोर्ड पर न रख दी जाएं, वे चल नहीं सकतीं।"
                )
                RuleItem(
                    title = "3. Goat Phase 2 — Movement (बकरी की चाल)",
                    body = "Once all 20 goats are placed, tap a goat and move it 1 step along a chalk line to an adjacent empty dot.\nसभी 20 बकरियां रखने के बाद एक कदम खाली बिंदु पर चलें।"
                )
                RuleItem(
                    title = "4. Tiger Moves & Capture (बाघ का शिकार)",
                    body = "On every turn, a Tiger moves 1 step along a line OR jumps straight over an adjacent Goat onto an empty spot behind it to capture (eat) it!\nबाघ एक कदम चल सकता है या सीधी रेखा में बगल की बकरी के ऊपर कूदकर उसका शिकार कर सकता है।"
                )
                RuleItem(
                    title = "5. Win Conditions (जीत)",
                    body = "🐅 Tigers Win: Capture 5 Goats (5 बकरियों का शिकार).\n🐐 Goats Win: Completely block all 4 Tigers so none can move (सभी 4 बाघों को घेर लें)."
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BbHeaderStart,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("bb_rules_close")
                ) {
                    Text(
                        text = "Got It! (समझ गया)",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun RuleItem(title: String, body: String) {
    Column(modifier = Modifier.padding(bottom = 10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = BbInkDark
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = BbInkMuted
        )
    }
}
