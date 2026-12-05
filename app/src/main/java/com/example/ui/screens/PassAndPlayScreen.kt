package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PassAndPlayPhase
import com.example.model.PassAndPlayState
import com.example.ui.components.PassAndPlayCenterTableStage
import com.example.ui.components.PassAndPlayMatchOverStage
import com.example.ui.components.PassAndPlayNameSetupStage
import com.example.ui.components.PassAndPlayRoundResultStage
import com.example.ui.components.PassAndPlaySecretChitStage
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.RajaCrimsonEnd
import com.example.ui.theme.RajaCrimsonStart
import com.example.ui.theme.TurmericBright

@Composable
fun PassAndPlayScreen(
    state: PassAndPlayState,
    onNameChange: (Int, String) -> Unit,
    onStartMatch: () -> Unit,
    onChitTapped: (Int) -> Unit,
    onHideAndPass: () -> Unit,
    onGuessChor: (Int) -> Unit,
    onNextRoundOrFinish: () -> Unit,
    onChangeNames: () -> Unit,
    onBackToHome: () -> Unit
) {
    BackHandler(onBack = onBackToHome)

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
            PassAndPlayTopBar(
                showRoundBadge = state.phase !is PassAndPlayPhase.NameSetup,
                roundNumber = state.roundNumber,
                totalRounds = state.totalRounds,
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
                    AnimatedContent(
                        targetState = state.phase,
                        transitionSpec = {
                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220)))
                                .togetherWith(fadeOut(tween(160)))
                        },
                        label = "pnp_phase_transition"
                    ) { phase ->
                        when (phase) {
                            PassAndPlayPhase.NameSetup -> {
                                PassAndPlayNameSetupStage(
                                    nameInputs = state.nameInputs,
                                    onNameChange = onNameChange,
                                    onStartMatch = onStartMatch
                                )
                            }

                            is PassAndPlayPhase.SecretChitPicking -> {
                                PassAndPlaySecretChitStage(
                                    state = state,
                                    phase = phase,
                                    onChitTapped = onChitTapped,
                                    onHideAndPass = onHideAndPass
                                )
                            }

                            PassAndPlayPhase.CenterTableGuess -> {
                                PassAndPlayCenterTableStage(
                                    state = state,
                                    onGuessChor = onGuessChor
                                )
                            }

                            is PassAndPlayPhase.RoundResult -> {
                                PassAndPlayRoundResultStage(
                                    state = state,
                                    result = phase,
                                    onNextRoundOrFinish = onNextRoundOrFinish
                                )
                            }

                            PassAndPlayPhase.MatchOver -> {
                                PassAndPlayMatchOverStage(
                                    players = state.players,
                                    onPlayAgain = onStartMatch,
                                    onChangeNames = onChangeNames,
                                    onBackToHome = onBackToHome
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun PassAndPlayTopBar(
    showRoundBadge: Boolean,
    roundNumber: Int,
    totalRounds: Int,
    onBackToHome: () -> Unit
) {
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
                    .testTag("pnp_back_to_home_button")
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
                        color = Color.White
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = TurmericBright,
                shadowElevation = 4.dp,
                modifier = Modifier.heightIn(min = 42.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = CocoaInk,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (showRoundBadge) {
                            stringResource(R.string.pnp_round_progress, roundNumber, totalRounds)
                        } else {
                            stringResource(R.string.pnp_title)
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = CocoaInk
                    )
                }
            }
        }
    }
}
