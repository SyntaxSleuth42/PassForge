package com.passforge.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.passforge.game.ui.GameViewModel
import com.passforge.game.ui.MainScreen
import com.passforge.game.ui.MenuScreen
import com.passforge.game.ui.theme.PassForgeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: GameViewModel = viewModel()
            val state by viewModel.uiState.collectAsState()

            PassForgeTheme(themeMode = state.settings.themeMode) {
                Crossfade(targetState = state.showMenu, label = "screenFade") { showMenu ->
                    if (showMenu) {
                        MenuScreen(
                            state = state,
                            onResume = viewModel::resumeGame,
                            onNewGame = viewModel::startNewGame,
                            onOpenStats = { viewModel.setShowStatsSheet(true) },
                            onCloseStats = { viewModel.setShowStatsSheet(false) },
                            onOpenHowToPlay = { viewModel.setShowHowToPlay(true) },
                            onCloseHowToPlay = { viewModel.setShowHowToPlay(false) },
                            onThemeChange = viewModel::updateThemeMode,
                            onToggleSound = viewModel::toggleSound,
                            onToggleHaptics = viewModel::toggleHaptics
                        )
                    } else {
                        MainScreen(
                            state = state,
                            onPasswordChange = viewModel::onPasswordChange,
                            onInsertToken = viewModel::insertToken,
                            onClearPassword = viewModel::clearPassword,
                            onToggleHint = viewModel::toggleHint,
                            onToggleCompletedRules = viewModel::toggleCompletedRules,
                            onRefreshCaptcha = viewModel::refreshCaptcha,
                            onOpenStats = { viewModel.setShowStatsSheet(true) },
                            onCloseStats = { viewModel.setShowStatsSheet(false) },
                            onThemeChange = viewModel::updateThemeMode,
                            onToggleSound = viewModel::toggleSound,
                            onToggleHaptics = viewModel::toggleHaptics,
                            onNewGame = viewModel::startNewGame,
                            onOpenMenu = viewModel::openMenu,
                            onDismissWin = viewModel::dismissWinDialog,
                            onReopenWin = viewModel::reopenWinDialog,
                            shareText = viewModel::buildShareText
                        )
                    }
                }
            }
        }
    }
}
