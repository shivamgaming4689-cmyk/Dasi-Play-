package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.games.baghbakri.BaghBakriScreen
import com.example.games.gillidanda.GilliDandaScreen
import com.example.games.kanche.KancheScreen
import com.example.ui.screens.DesiPlayHubScreen
import com.example.ui.screens.PassAndPlayScreen
import com.example.ui.screens.RajaMantriGameScreen
import com.example.ui.screens.RajaMantriModeSelectionScreen
import com.example.ui.theme.DesiPlayTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.DesiPlayViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            DesiPlayTheme {
                DesiPlayApp()
            }
        }
    }
}

@Composable
private fun DesiPlayApp(
    viewModel: DesiPlayViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = uiState.currentScreen,
        transitionSpec = {
            if (targetState != AppScreen.HUB) {
                (slideInHorizontally(tween(260)) { it / 4 } + fadeIn(tween(220)))
                    .togetherWith(fadeOut(tween(180)))
            } else {
                (slideInHorizontally(tween(260)) { -it / 4 } + fadeIn(tween(220)))
                    .togetherWith(fadeOut(tween(180)))
            }
        },
        label = "desi_play_screen_transition"
    ) { screen ->
        when (screen) {
            AppScreen.HUB -> {
                DesiPlayHubScreen(viewModel = viewModel)
            }

            AppScreen.RAJA_MANTRI_MODE_SELECT -> {
                RajaMantriModeSelectionScreen(
                    coins = uiState.coins,
                    onSelectBotsMode = viewModel::onSelectBotsMode,
                    onSelectPassAndPlayMode = viewModel::onSelectPassAndPlayMode,
                    onBackToHome = viewModel::onBackToHome
                )
            }

            AppScreen.RAJA_MANTRI_BOTS -> {
                RajaMantriGameScreen(
                    coins = uiState.coins,
                    roundState = uiState.rajaMantriState,
                    onChitSelected = viewModel::onChitSelected,
                    onBotGuessed = viewModel::onBotGuessed,
                    onPlayNextRound = viewModel::onPlayNextRound,
                    onBackToHome = viewModel::onBackToHome
                )
            }

            AppScreen.RAJA_MANTRI_PASS_AND_PLAY -> {
                PassAndPlayScreen(
                    state = uiState.passAndPlayState,
                    onNameChange = viewModel::onPassAndPlayNameChanged,
                    onStartMatch = viewModel::onStartPassAndPlayMatch,
                    onChitTapped = viewModel::onPassAndPlayChitTapped,
                    onHideAndPass = viewModel::onPassAndPlayHideAndPass,
                    onGuessChor = viewModel::onPassAndPlayGuessChor,
                    onNextRoundOrFinish = viewModel::onPassAndPlayNextRoundOrFinish,
                    onChangeNames = viewModel::onPassAndPlayChangeNames,
                    onBackToHome = viewModel::onBackToHome
                )
            }

            AppScreen.BAGH_BAKRI -> {
                BaghBakriScreen(onBackToHome = viewModel::onBackToHome)
            }

            AppScreen.KANCHE -> {
                KancheScreen(onBackToHome = viewModel::onBackToHome)
            }

            AppScreen.GILLI_DANDA -> {
                GilliDandaScreen(onBackToHome = viewModel::onBackToHome)
            }
        }
    }
}
