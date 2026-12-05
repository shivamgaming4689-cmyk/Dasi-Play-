package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.VillageGame
import com.example.ui.components.CoinsWalletDialog
import com.example.ui.components.FestiveHeader
import com.example.ui.components.GameLoadingDialog
import com.example.ui.components.VillageGameCard
import com.example.ui.theme.MarigoldPrimary
import com.example.ui.theme.PeacockSecondary
import com.example.ui.theme.TurmericGold
import com.example.viewmodel.DesiPlayViewModel
import kotlinx.coroutines.launch

@Composable
fun DesiPlayHubScreen(
    viewModel: DesiPlayViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var contentVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        contentVisible = true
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
        containerColor = Color.Transparent,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(innerPadding)
        ) {
            // Subtle folk Rangoli geometric background pattern
            VillageRangoliBackdrop(
                accentColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
                secondaryColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.06f),
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                FestiveHeader(
                    coins = uiState.coins,
                    onCoinsClick = viewModel::onCoinsBadgeClicked
                )

                BoxWithConstraints(
                    contentAlignment = Alignment.TopCenter,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                ) {
                    val isWideScreen = maxWidth >= 600.dp
                    val horizontalPadding = if (isWideScreen) 24.dp else 14.dp
                    val gridSpacing = if (isWideScreen) 18.dp else 12.dp

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 700.dp)
                            .padding(horizontal = horizontalPadding, vertical = 16.dp)
                    ) {
                        AnimatedVisibility(
                            visible = contentVisible,
                            enter = fadeIn(tween(260)) + slideInVertically(
                                initialOffsetY = { -it / 4 },
                                animationSpec = tween(260)
                            )
                        ) {
                            ArenaWelcomeRibbon()
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // 2x2 Grid of vibrant village game cards
                        val gameRows = remember(uiState.games) { uiState.games.chunked(2) }
                        gameRows.forEachIndexed { rowIndex, rowGames ->
                            AnimatedVisibility(
                                visible = contentVisible,
                                enter = fadeIn(tween(260, delayMillis = 60 + rowIndex * 90)) +
                                    slideInVertically(
                                        initialOffsetY = { it / 5 },
                                        animationSpec = tween(280, delayMillis = 60 + rowIndex * 90)
                                    )
                            ) {
                                GameGridRow(
                                    games = rowGames,
                                    spacing = gridSpacing,
                                    lastTappedGameId = uiState.lastTappedGameId,
                                    pulseNonce = uiState.clickPulseNonce,
                                    onPlayNowClick = viewModel::onPlayNowClicked,
                                    onComingSoonClick = { tappedGame ->
                                        viewModel.onComingSoonClicked(tappedGame)
                                        val title = context.getString(tappedGame.titleRes)
                                        val message = context.getString(
                                            R.string.coming_soon_snackbar,
                                            title
                                        )
                                        coroutineScope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            snackbarHostState.showSnackbar(
                                                message = message,
                                                duration = SnackbarDuration.Short
                                            )
                                        }
                                    }
                                )
                            }

                            if (rowIndex < gameRows.lastIndex) {
                                Spacer(modifier = Modifier.height(gridSpacing))
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Festive village footer caption
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Celebration,
                                contentDescription = null,
                                tint = MarigoldPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.footer_caption),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }

    uiState.loadingGame?.let { selectedGame ->
        GameLoadingDialog(
            game = selectedGame,
            onDismiss = viewModel::dismissLoadingDialog
        )
    }

    if (uiState.showCoinsDialog) {
        CoinsWalletDialog(
            coins = uiState.coins,
            onDismiss = viewModel::dismissCoinsDialog
        )
    }
}

@Composable
private fun ArenaWelcomeRibbon() {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        border = BorderStroke(1.25.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("arena_welcome_ribbon")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(MarigoldPrimary, TurmericGold)
                            )
                        )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsEsports,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = stringResource(R.string.arena_banner_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.arena_banner_subtitle),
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
                    text = stringResource(R.string.arena_live_pill),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun GameGridRow(
    games: List<VillageGame>,
    spacing: androidx.compose.ui.unit.Dp,
    lastTappedGameId: String?,
    pulseNonce: Int,
    onPlayNowClick: (VillageGame) -> Unit,
    onComingSoonClick: (VillageGame) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing),
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max)
    ) {
        games.forEach { game ->
            VillageGameCard(
                game = game,
                isRecentlyTapped = lastTappedGameId == game.id,
                pulseNonce = pulseNonce,
                onPlayNowClick = onPlayNowClick,
                onComingSoonClick = onComingSoonClick,
                modifier = Modifier.weight(1f)
            )
        }
        if (games.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun VillageRangoliBackdrop(
    accentColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val topRightCenter = Offset(size.width * 0.94f, size.height * 0.24f)
        val bottomLeftCenter = Offset(size.width * 0.08f, size.height * 0.86f)
        val strokeWidth = 2.dp.toPx()

        for (ring in 1..4) {
            drawCircle(
                color = accentColor,
                radius = ring * 34.dp.toPx(),
                center = topRightCenter,
                style = Stroke(width = strokeWidth)
            )
            drawCircle(
                color = secondaryColor,
                radius = ring * 30.dp.toPx(),
                center = bottomLeftCenter,
                style = Stroke(width = strokeWidth)
            )
        }
    }
}
