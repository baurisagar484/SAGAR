package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppScreen
import com.example.ui.LudoViewModel
import com.example.ui.screens.GameScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.theme.RoyalLudoTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      RoyalLudoTheme {
        val viewModel: LudoViewModel = viewModel()
        val activeScreen by viewModel.activeScreen.collectAsStateWithLifecycle()
        val lobbyState by viewModel.lobbyState.collectAsStateWithLifecycle()
        val gameState by viewModel.gameState.collectAsStateWithLifecycle()
        val settings by viewModel.settings.collectAsStateWithLifecycle()
        val careerStats by viewModel.careerStats.collectAsStateWithLifecycle()

        Crossfade(targetState = activeScreen, label = "screen_transition") { screen ->
          when (screen) {
            AppScreen.LOBBY -> {
              LobbyScreen(
                lobbyState = lobbyState,
                settings = settings,
                careerStats = careerStats,
                hasActiveMatch = gameState != null,
                onSelectPreset = viewModel::selectPreset,
                onSelectPlayerCount = viewModel::selectPlayerCount,
                onToggleSlotType = viewModel::toggleSlotType,
                onUpdatePlayerName = viewModel::updatePlayerName,
                onStartMatch = viewModel::startNewMatch,
                onResumeMatch = viewModel::resumeMatch,
                onToggleSound = viewModel::toggleSound,
                onToggleHaptics = viewModel::toggleHaptics,
                onToggleAutoMove = viewModel::toggleAutoMoveSingle,
                onShowRules = viewModel::setShowHowToPlay,
              )
            }
            AppScreen.GAME -> {
              val activeMatch = gameState
              if (activeMatch != null) {
                GameScreen(
                  gameState = activeMatch,
                  settings = settings,
                  onRollDice = viewModel::onDiceRollTapped,
                  onPawnTap = viewModel::onPawnTapped,
                  onRestartMatch = viewModel::restartMatch,
                  onExitToLobby = viewModel::returnToLobby,
                  onToggleSound = viewModel::toggleSound,
                )
              }
            }
          }
        }
      }
    }
  }
}
