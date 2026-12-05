package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CourtRole
import com.example.model.PassAndPlayPhase
import com.example.model.PassAndPlayPlayer
import com.example.model.PassAndPlayState
import com.example.model.passAndPlayBasePoints
import com.example.ui.theme.BaghEmeraldStart
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.MarigoldPrimary
import com.example.ui.theme.PeacockSecondary
import com.example.ui.theme.RajaCrimsonStart
import com.example.ui.theme.TurmericBright
import com.example.ui.theme.TurmericGold

private val setupAvatarColors = listOf(
    Color(0xFFC1121F),
    Color(0xFF0A7E78),
    Color(0xFFD97706),
    Color(0xFF6A4C93)
)

@Composable
fun PassAndPlayNameSetupStage(
    nameInputs: List<String>,
    onNameChange: (Int, String) -> Unit,
    onStartMatch: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(R.string.pnp_setup_heading),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.pnp_setup_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                nameInputs.forEachIndexed { index, value ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(setupAvatarColors[index])
                                .border(2.dp, TurmericBright, CircleShape)
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        OutlinedTextField(
                            value = value,
                            onValueChange = { onNameChange(index, it) },
                            label = {
                                Text(text = stringResource(R.string.pnp_player_label, index + 1))
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = if (index < 3) ImeAction.Next else ImeAction.Done
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("player_name_input_$index")
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onStartMatch,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = MarigoldPrimary,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .testTag("start_match_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.pnp_start_match),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
            )
        }
    }
}

@Composable
fun PassAndPlaySecretChitStage(
    state: PassAndPlayState,
    phase: PassAndPlayPhase.SecretChitPicking,
    onChitTapped: (Int) -> Unit,
    onHideAndPass: () -> Unit
) {
    val currentPlayer = state.players.getOrNull(phase.currentPlayerIndex) ?: return

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (!phase.isShowingRole) {
            // Pass-the-phone banner
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = currentPlayer.avatarColor,
                border = BorderStroke(2.dp, TurmericBright),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pass_phone_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                            .border(2.dp, TurmericBright, CircleShape)
                    ) {
                        Text(
                            text = currentPlayer.name.first().uppercase(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.pnp_pass_phone_to, currentPlayer.name),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = stringResource(R.string.pnp_secret_pick_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 2x2 grid of folded chits (claimed chits show who picked them)
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (row in 0..1) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (col in 0..1) {
                            val chitIdx = row * 2 + col
                            val claimedBy = state.players.find { it.pickedChitIndex == chitIdx }
                            if (claimedBy == null) {
                                FoldedChitCard(
                                    index = chitIdx,
                                    onClick = { onChitTapped(chitIdx) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pnp_chit_$chitIdx")
                                )
                            } else {
                                ClaimedChitPlaceholder(
                                    playerName = claimedBy.name,
                                    accentColor = claimedBy.avatarColor,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val revealedRole = currentPlayer.currentRole ?: return
            val rolePoints = revealedRole.passAndPlayBasePoints()

            Card(
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                border = BorderStroke(2.5.dp, TurmericBright),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pnp_secret_role_card")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(revealedRole.primaryColor, revealedRole.secondaryColor)
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 26.dp)
                ) {
                    Text(
                        text = stringResource(R.string.pnp_secret_role_for, currentPlayer.name).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = TurmericBright
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .border(2.5.dp, TurmericBright, CircleShape)
                    ) {
                        Icon(
                            imageVector = courtRoleIcon(revealedRole),
                            contentDescription = null,
                            tint = TurmericBright,
                            modifier = Modifier.size(46.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "${stringResource(revealedRole.titleRes)} (${stringResource(revealedRole.hindiTitleRes)})",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = TurmericBright
                    ) {
                        Text(
                            text = stringResource(R.string.pnp_role_points_pill, rolePoints),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = CocoaInk,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = stringResource(revealedRole.descriptionRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.94f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = onHideAndPass,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MarigoldPrimary,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("hide_and_pass_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.pnp_hide_and_pass),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
            }
        }
    }
}

@Composable
private fun ClaimedChitPlaceholder(
    playerName: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
        border = BorderStroke(1.25.dp, accentColor.copy(alpha = 0.45f)),
        modifier = modifier.aspectRatio(1.05f)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.pnp_picked_by, playerName),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PassAndPlayCenterTableStage(
    state: PassAndPlayState,
    onGuessChor: (Int) -> Unit
) {
    val mantriPlayer = state.players.firstOrNull { it.currentRole == CourtRole.MANTRI } ?: return

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Mantri accusation prompt
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = TurmericBright.copy(alpha = 0.28f),
            border = BorderStroke(2.dp, TurmericGold),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pnp_mantri_prompt")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(14.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(TurmericGold)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Gavel,
                        contentDescription = null,
                        tint = CocoaInk,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.pnp_mantri_tap_chor, mantriPlayer.name),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.pnp_center_table_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2x2 Center Table showing all 4 players
        CenterTablePlayerGrid(
            players = state.players,
            isResolved = false,
            guessedPlayerIndex = null,
            onPlayerTap = onGuessChor
        )

        Spacer(modifier = Modifier.height(16.dp))

        ScoreboardCard(
            players = state.players,
            showRoundDeltas = false
        )
    }
}

@Composable
fun PassAndPlayRoundResultStage(
    state: PassAndPlayState,
    result: PassAndPlayPhase.RoundResult,
    onNextRoundOrFinish: () -> Unit
) {
    val mantri = state.players[result.mantriPlayerIndex]
    val guessed = state.players[result.guessedPlayerIndex]
    val chor = state.players[result.actualChorPlayerIndex]

    val title = if (result.mantriGuessedCorrectly) {
        stringResource(R.string.pnp_round_mantri_win_title, mantri.name)
    } else {
        stringResource(R.string.pnp_round_mantri_lose_title, mantri.name)
    }

    val subtitle = if (result.mantriGuessedCorrectly) {
        stringResource(R.string.pnp_round_mantri_win_msg, mantri.name, chor.name)
    } else {
        stringResource(R.string.pnp_round_mantri_lose_msg, mantri.name, guessed.name, chor.name)
    }

    val bannerBg = if (result.mantriGuessedCorrectly) {
        BaghEmeraldStart.copy(alpha = 0.14f)
    } else {
        RajaCrimsonStart.copy(alpha = 0.13f)
    }
    val bannerBorder = if (result.mantriGuessedCorrectly) BaghEmeraldStart else RajaCrimsonStart

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = bannerBg,
            border = BorderStroke(2.dp, bannerBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pnp_round_result_banner")
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        CenterTablePlayerGrid(
            players = state.players,
            isResolved = true,
            guessedPlayerIndex = result.guessedPlayerIndex,
            onPlayerTap = {}
        )

        Spacer(modifier = Modifier.height(16.dp))

        ScoreboardCard(
            players = state.players,
            showRoundDeltas = true
        )

        Spacer(modifier = Modifier.height(18.dp))

        val isFinalRound = state.roundNumber >= state.totalRounds
        Button(
            onClick = onNextRoundOrFinish,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isFinalRound) TurmericGold else MarigoldPrimary,
                contentColor = if (isFinalRound) CocoaInk else Color.White
            ),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .testTag(if (isFinalRound) "pnp_see_winner_button" else "pnp_next_round_button")
        ) {
            Icon(
                imageVector = if (isFinalRound) Icons.Rounded.EmojiEvents else Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isFinalRound) {
                    stringResource(R.string.pnp_declare_winner_btn)
                } else {
                    stringResource(R.string.pnp_next_round_btn, state.roundNumber + 1, state.totalRounds)
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
            )
        }
    }
}

@Composable
fun PassAndPlayMatchOverStage(
    players: List<PassAndPlayPlayer>,
    onPlayAgain: () -> Unit,
    onChangeNames: () -> Unit,
    onBackToHome: () -> Unit
) {
    val ranked = remember(players) { players.sortedByDescending { it.totalScore } }
    val topScore = ranked.firstOrNull()?.totalScore ?: 0
    val winners = ranked.filter { it.totalScore == topScore }
    val isTie = winners.size > 1
    val winnerNames = winners.joinToString(" & ") { it.name }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            border = BorderStroke(2.5.dp, TurmericBright),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pnp_winner_card")
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(RajaCrimsonStart, MarigoldPrimary)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 26.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(TurmericBright)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = CocoaInk,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (isTie) {
                        stringResource(R.string.pnp_tie_heading)
                    } else {
                        stringResource(R.string.pnp_winner_heading)
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = TurmericBright,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = winnerNames,
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (isTie) {
                        stringResource(R.string.pnp_tie_subtitle, winnerNames, topScore)
                    } else {
                        stringResource(R.string.pnp_winner_subtitle, winnerNames, topScore)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        ScoreboardCard(
            players = ranked,
            showRoundDeltas = false,
            title = stringResource(R.string.pnp_final_standings),
            showRankNumbers = true
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onPlayAgain,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = MarigoldPrimary,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("pnp_rematch_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.pnp_play_again),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = onChangeNames,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("pnp_change_names_button")
            ) {
                Text(
                    text = stringResource(R.string.pnp_change_names),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            OutlinedButton(
                onClick = onBackToHome,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("pnp_finish_home_button")
            ) {
                Text(
                    text = stringResource(R.string.rmcs_back_to_home),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CenterTablePlayerGrid(
    players: List<PassAndPlayPlayer>,
    isResolved: Boolean,
    guessedPlayerIndex: Int?,
    onPlayerTap: (Int) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        val rows = players.chunked(2)
        rows.forEach { rowPlayers ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
            ) {
                rowPlayers.forEach { player ->
                    CenterTablePlayerCard(
                        player = player,
                        isResolved = isResolved,
                        wasGuessed = guessedPlayerIndex == player.index,
                        onTap = { onPlayerTap(player.index) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CenterTablePlayerCard(
    player: PassAndPlayPlayer,
    isResolved: Boolean,
    wasGuessed: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val role = player.currentRole
    val isPubliclyRevealed = isResolved || role == CourtRole.RAJA || role == CourtRole.MANTRI
    val isHiddenSuspect = !isResolved && (role == CourtRole.CHOR || role == CourtRole.SIPAHI)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && isHiddenSuspect) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "table_card_scale_${player.index}"
    )

    val borderColor = when {
        isResolved && role == CourtRole.CHOR -> RajaCrimsonStart
        isResolved && wasGuessed -> TurmericGold
        isHiddenSuspect -> MarigoldPrimary
        role == CourtRole.RAJA -> TurmericGold
        role == CourtRole.MANTRI -> PeacockSecondary
        else -> MaterialTheme.colorScheme.outline
    }

    val shape = RoundedCornerShape(22.dp)
    val clickModifier = if (isHiddenSuspect) {
        Modifier
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = MarigoldPrimary),
                onClick = onTap
            )
    } else {
        Modifier
    }

    Card(
        shape = shape,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isHiddenSuspect) 7.dp else 3.dp),
        border = BorderStroke(if (isHiddenSuspect || (isResolved && role == CourtRole.CHOR)) 2.dp else 1.5.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .scale(scale)
            .fillMaxHeight()
            .heightIn(min = 152.dp)
            .testTag("pnp_table_player_${player.index}")
            .then(clickModifier)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isHiddenSuspect) MarigoldPrimary else player.avatarColor)
                        .border(2.dp, TurmericBright, CircleShape)
                ) {
                    if (isHiddenSuspect) {
                        Text(
                            text = stringResource(R.string.pnp_hidden_question),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                    } else if (role != null) {
                        Icon(
                            imageVector = courtRoleIcon(role),
                            contentDescription = null,
                            tint = TurmericBright,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = player.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (isPubliclyRevealed && role != null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = role.primaryColor,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(role.titleRes),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                    if (isResolved) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.pnp_delta_pts, player.lastRoundPoints),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (player.lastRoundPoints > 0) BaghEmeraldStart else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MarigoldPrimary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.pnp_tap_suspect),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ScoreboardCard(
    players: List<PassAndPlayPlayer>,
    showRoundDeltas: Boolean,
    title: String = stringResource(R.string.pnp_scoreboard_title),
    showRankNumbers: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pnp_scoreboard_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                players.forEachIndexed { listIndex, player ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(if (showRankNumbers && listIndex == 0) TurmericGold else player.avatarColor)
                            ) {
                                Text(
                                    text = if (showRankNumbers) "#${listIndex + 1}" else player.name.first().uppercase(),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (showRankNumbers && listIndex == 0) CocoaInk else Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = player.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (showRoundDeltas) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (player.lastRoundPoints > 0) {
                                        BaghEmeraldStart.copy(alpha = 0.16f)
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    }
                                ) {
                                    Text(
                                        text = stringResource(R.string.pnp_delta_pts, player.lastRoundPoints),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (player.lastRoundPoints > 0) {
                                            BaghEmeraldStart
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                            }

                            Text(
                                text = stringResource(R.string.pnp_pts_suffix, player.totalScore),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun courtRoleIcon(role: CourtRole): ImageVector = when (role) {
    CourtRole.RAJA -> Icons.Rounded.WorkspacePremium
    CourtRole.MANTRI -> Icons.Rounded.HistoryEdu
    CourtRole.CHOR -> Icons.Rounded.VisibilityOff
    CourtRole.SIPAHI -> Icons.Rounded.Shield
}
