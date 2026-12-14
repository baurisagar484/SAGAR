package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.LudoSoundEffects
import com.example.data.LudoPreferencesRepository
import com.example.domain.CareerStats
import com.example.domain.LudoEngine
import com.example.domain.LudoGameState
import com.example.domain.LudoSettings
import com.example.domain.MatchPreset
import com.example.domain.PlayerColor
import com.example.domain.PlayerConfig
import com.example.domain.PlayerMatchStats
import com.example.domain.PlayerType
import com.example.domain.TurnPhase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppScreen {
  LOBBY,
  GAME,
}

data class LobbyUiState(
  val preset: MatchPreset = MatchPreset.VS_COMPUTER,
  val playerCount: Int = 4,
  val slots: List<PlayerConfig> = defaultSlotsFor(MatchPreset.VS_COMPUTER),
  val showHowToPlay: Boolean = false,
) {
  companion object {
    fun defaultSlotsFor(preset: MatchPreset): List<PlayerConfig> =
      when (preset) {
        MatchPreset.VS_COMPUTER -> listOf(
          PlayerConfig(PlayerColor.RED, "You", PlayerType.HUMAN),
          PlayerConfig(PlayerColor.GREEN, "Emerald Bot", PlayerType.BOT),
          PlayerConfig(PlayerColor.YELLOW, "Amber Bot", PlayerType.BOT),
          PlayerConfig(PlayerColor.BLUE, "Sapphire Bot", PlayerType.BOT),
        )
        MatchPreset.PASS_AND_PLAY -> listOf(
          PlayerConfig(PlayerColor.RED, "Player 1", PlayerType.HUMAN),
          PlayerConfig(PlayerColor.GREEN, "Player 2", PlayerType.HUMAN),
          PlayerConfig(PlayerColor.YELLOW, "Player 3", PlayerType.HUMAN),
          PlayerConfig(PlayerColor.BLUE, "Player 4", PlayerType.HUMAN),
        )
      }
  }

  fun activeColors(): Set<PlayerColor> =
    when (playerCount) {
      2 -> setOf(PlayerColor.RED, PlayerColor.YELLOW)
      3 -> setOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.YELLOW)
      else -> setOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.YELLOW, PlayerColor.BLUE)
    }

  fun activePlayers(): List<PlayerConfig> {
    val active = activeColors()
    return slots.filter { it.color in active }
  }
}

class LudoViewModel(application: Application) : AndroidViewModel(application) {

  private val prefsRepo = LudoPreferencesRepository(application)
  private val soundEffects = LudoSoundEffects()

  val settings: StateFlow<LudoSettings> =
    prefsRepo.settingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = LudoSettings(),
    )

  val careerStats: StateFlow<CareerStats> =
    prefsRepo.careerStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = CareerStats(),
    )

  private val _activeScreen = MutableStateFlow(AppScreen.LOBBY)
  val activeScreen: StateFlow<AppScreen> = _activeScreen.asStateFlow()

  private val _lobbyState = MutableStateFlow(LobbyUiState())
  val lobbyState: StateFlow<LobbyUiState> = _lobbyState.asStateFlow()

  private val _gameState = MutableStateFlow<LudoGameState?>(null)
  val gameState: StateFlow<LudoGameState?> = _gameState.asStateFlow()

  private var turnJob: Job? = null

  fun selectPreset(preset: MatchPreset) {
    _lobbyState.update { current ->
      val freshDefaults = LobbyUiState.defaultSlotsFor(preset)
      current.copy(preset = preset, slots = freshDefaults)
    }
  }

  fun selectPlayerCount(count: Int) {
    _lobbyState.update { it.copy(playerCount = count.coerceIn(2, 4)) }
  }

  fun toggleSlotType(color: PlayerColor) {
    _lobbyState.update { current ->
      val updated = current.slots.map { slot ->
        if (slot.color != color) {
          slot
        } else {
          val nextType = if (slot.type == PlayerType.HUMAN) PlayerType.BOT else PlayerType.HUMAN
          val nextName = when {
            nextType == PlayerType.BOT && (slot.name.startsWith("Player") || slot.name == "You") ->
              "${color.displayName} Bot"
            nextType == PlayerType.HUMAN && slot.name.endsWith("Bot") ->
              if (color == PlayerColor.RED) "You" else "Player ${color.ordinal + 1}"
            else -> slot.name
          }
          slot.copy(type = nextType, name = nextName)
        }
      }
      current.copy(slots = updated)
    }
  }

  fun updatePlayerName(color: PlayerColor, newName: String) {
    val sanitized = newName.take(14)
    _lobbyState.update { current ->
      current.copy(
        slots = current.slots.map { if (it.color == color) it.copy(name = sanitized) else it }
      )
    }
  }

  fun setShowHowToPlay(show: Boolean) {
    _lobbyState.update { it.copy(showHowToPlay = show) }
  }

  fun toggleSound() {
    val next = !settings.value.soundEnabled
    viewModelScope.launch { prefsRepo.setSoundEnabled(next) }
  }

  fun toggleHaptics() {
    val next = !settings.value.hapticsEnabled
    viewModelScope.launch { prefsRepo.setHapticsEnabled(next) }
  }

  fun toggleAutoMoveSingle() {
    val next = !settings.value.autoMoveSingle
    viewModelScope.launch { prefsRepo.setAutoMoveSingle(next) }
  }

  fun startNewMatch() {
    turnJob?.cancel()
    val configured = _lobbyState.value.activePlayers().map { player ->
      val trimmed = player.name.trim()
      if (trimmed.isEmpty()) player.copy(name = player.color.displayName) else player.copy(name = trimmed)
    }
    val initial = LudoEngine.createInitialState(configured)
    _gameState.value = initial
    _activeScreen.value = AppScreen.GAME
    scheduleBotTurnIfNeeded()
  }

  fun resumeMatch() {
    if (_gameState.value != null) {
      _activeScreen.value = AppScreen.GAME
      scheduleBotTurnIfNeeded()
    }
  }

  fun returnToLobby() {
    turnJob?.cancel()
    _activeScreen.value = AppScreen.LOBBY
  }

  fun restartMatch() {
    val currentPlayers = _gameState.value?.players ?: return
    turnJob?.cancel()
    _gameState.value = LudoEngine.createInitialState(currentPlayers)
    scheduleBotTurnIfNeeded()
  }

  fun onDiceRollTapped() {
    val state = _gameState.value ?: return
    if (state.phase != TurnPhase.WAITING_FOR_ROLL) return
    if (state.currentPlayer.type != PlayerType.HUMAN) return
    executeRollSequence()
  }

  fun onPawnTapped(pawnUid: Int) {
    val state = _gameState.value ?: return
    if (state.phase != TurnPhase.SELECTING_PAWN) return
    if (state.currentPlayer.type != PlayerType.HUMAN) return
    if (pawnUid !in state.movablePawnUids) return

    turnJob?.cancel()
    turnJob = viewModelScope.launch {
      executeMoveSequence(pawnUid)
    }
  }

  private fun scheduleBotTurnIfNeeded() {
    val state = _gameState.value ?: return
    if (state.phase == TurnPhase.GAME_OVER) return
    if (state.currentPlayer.type != PlayerType.BOT) return

    turnJob?.cancel()
    turnJob = viewModelScope.launch {
      delay(480L)
      val latest = _gameState.value ?: return@launch
      if (latest.phase == TurnPhase.WAITING_FOR_ROLL && latest.currentPlayer.type == PlayerType.BOT) {
        performRollFlow()
      }
    }
  }

  private fun executeRollSequence() {
    turnJob?.cancel()
    turnJob = viewModelScope.launch {
      performRollFlow()
    }
  }

  private suspend fun performRollFlow() {
    val startState = _gameState.value ?: return
    if (startState.phase != TurnPhase.WAITING_FOR_ROLL) return

    val soundOn = settings.value.soundEnabled
    soundEffects.playDiceRoll(soundOn)

    _gameState.update {
      it?.copy(
        phase = TurnPhase.ROLLING_DICE,
        bannerMessage = null,
        captureFlashCoord = null,
        statusMessage = "${startState.currentPlayer.name} is rolling...",
      )
    }

    // Visual dice tumble
    repeat(5) {
      delay(75L)
      _gameState.update { current ->
        current?.copy(diceValue = Random.nextInt(1, 7))
      }
    }

    val rolled = Random.nextInt(1, 7)
    val afterRollState = _gameState.value ?: return
    val currentPlayer = afterRollState.currentPlayer
    val updatedStats = afterRollState.stats.toMutableMap()
    if (rolled == 6) {
      val prev = updatedStats[currentPlayer.color] ?: PlayerMatchStats()
      updatedStats[currentPlayer.color] = prev.copy(sixes = prev.sixes + 1)
    }

    // Three consecutive 6s forfeits turn
    if (rolled == 6 && afterRollState.consecutiveSixes >= 2) {
      _gameState.update {
        it?.copy(
          diceValue = 6,
          stats = updatedStats,
          bannerMessage = "THREE 6s! TURN SKIPPED",
          statusMessage = "${currentPlayer.name} rolled three 6s in a row!",
        )
      }
      delay(950L)
      advanceToNextPlayer(banner = null)
      return
    }

    val movable = LudoEngine.getMovablePawnUids(
      pawns = afterRollState.pawns,
      color = currentPlayer.color,
      dice = rolled,
    )

    if (movable.isEmpty()) {
      _gameState.update {
        it?.copy(
          diceValue = rolled,
          stats = updatedStats,
          movablePawnUids = emptySet(),
          bannerMessage = "NO VALID MOVES",
          statusMessage = "${currentPlayer.name} rolled $rolled — No pawn can move",
        )
      }
      delay(780L)
      advanceToNextPlayer(banner = null)
      return
    }

    val nextSixCount = if (rolled == 6) afterRollState.consecutiveSixes + 1 else 0
    _gameState.update {
      it?.copy(
        diceValue = rolled,
        stats = updatedStats,
        consecutiveSixes = nextSixCount,
        movablePawnUids = movable,
        phase = TurnPhase.SELECTING_PAWN,
        statusMessage = if (currentPlayer.type == PlayerType.BOT) {
          "${currentPlayer.name} rolled $rolled"
        } else {
          "${currentPlayer.name}: Tap a glowing pawn to move $rolled"
        },
      )
    }

    val readyState = _gameState.value ?: return
    if (currentPlayer.type == PlayerType.BOT) {
      delay(420L)
      val chosenUid = LudoEngine.chooseBestBotMove(readyState)
      executeMoveSequence(chosenUid)
    } else if (settings.value.autoMoveSingle &&
      LudoEngine.hasAllMovableSameProgress(readyState.pawns, movable)
    ) {
      delay(260L)
      executeMoveSequence(movable.first())
    }
  }

  private suspend fun executeMoveSequence(pawnUid: Int) {
    val state = _gameState.value ?: return
    if (state.phase != TurnPhase.SELECTING_PAWN) return
    val pawnsBeforeMove = state.pawns
    val movingPawn = pawnsBeforeMove.firstOrNull { it.uid == pawnUid } ?: return
    val dice = state.diceValue
    val currentPlayer = state.currentPlayer
    val soundOn = settings.value.soundEnabled

    _gameState.update {
      it?.copy(
        phase = TurnPhase.ANIMATING_PAWN,
        movablePawnUids = emptySet(),
      )
    }

    // Step-by-step animated hop
    val trajectory = LudoEngine.stepTrajectory(movingPawn.progress, dice)
    for (stepProgress in trajectory) {
      soundEffects.playPawnStep(soundOn)
      _gameState.update { current ->
        current?.copy(
          pawns = current.pawns.map { pawn ->
            if (pawn.uid == pawnUid) pawn.copy(progress = stepProgress) else pawn
          }
        )
      }
      delay(if (trajectory.size == 1) 165L else 100L)
    }

    val outcome = LudoEngine.resolveMove(pawnsBeforeMove, pawnUid, dice)
    val updatedStats = (_gameState.value?.stats ?: emptyMap()).toMutableMap()
    if (outcome.capturedPawns.isNotEmpty()) {
      soundEffects.playCapture(soundOn)
      val prev = updatedStats[currentPlayer.color] ?: PlayerMatchStats()
      updatedStats[currentPlayer.color] = prev.copy(captures = prev.captures + outcome.capturedPawns.size)
    } else if (outcome.reachedHome) {
      soundEffects.playHomeReach(soundOn)
    }

    val banner = when {
      outcome.capturedPawns.isNotEmpty() -> "CAPTURED! BONUS ROLL"
      outcome.reachedHome -> "HOME SAFE! BONUS ROLL"
      dice == 6 -> "ROLLED A 6! BONUS ROLL"
      else -> null
    }

    _gameState.update { current ->
      current?.copy(
        pawns = outcome.updatedPawns,
        stats = updatedStats,
        captureFlashCoord = outcome.captureCoord,
        bannerMessage = banner,
      )
    }

    if (outcome.capturedPawns.isNotEmpty()) {
      delay(420L)
    }

    // Check victory
    if (LudoEngine.hasPlayerFinishedAll(outcome.updatedPawns, currentPlayer.color)) {
      soundEffects.playVictory(soundOn)
      val rankedWinners = buildFinalRankings(
        winnerColor = currentPlayer.color,
        players = state.players,
        pawns = outcome.updatedPawns,
      )
      val finalStats = updatedStats.toMutableMap()
      rankedWinners.forEachIndexed { idx, color ->
        val prev = finalStats[color] ?: PlayerMatchStats()
        finalStats[color] = prev.copy(finishRank = idx + 1)
      }
      _gameState.update { current ->
        current?.copy(
          phase = TurnPhase.GAME_OVER,
          winnersOrder = rankedWinners,
          stats = finalStats,
          captureFlashCoord = null,
          bannerMessage = "${currentPlayer.name} WINS!",
          statusMessage = "${currentPlayer.name} is the Royal Ludo Champion!",
        )
      }
      prefsRepo.recordWinner(currentPlayer.color)
      return
    }

    if (outcome.grantsBonusRoll) {
      _gameState.update { current ->
        current?.copy(
          phase = TurnPhase.WAITING_FOR_ROLL,
          captureFlashCoord = null,
          statusMessage = "${currentPlayer.name} gets a bonus roll!",
        )
      }
      if (currentPlayer.type == PlayerType.BOT) {
        delay(450L)
        performRollFlow()
      }
    } else {
      advanceToNextPlayer(banner = null)
    }
  }

  private suspend fun advanceToNextPlayer(banner: String?) {
    val state = _gameState.value ?: return
    val nextIndex = LudoEngine.nextActivePlayerIndex(
      players = state.players,
      pawns = state.pawns,
      currentIndex = state.currentPlayerIndex,
    )
    val nextPlayer = state.players[nextIndex]
    _gameState.update { current ->
      current?.copy(
        currentPlayerIndex = nextIndex,
        consecutiveSixes = 0,
        movablePawnUids = emptySet(),
        phase = TurnPhase.WAITING_FOR_ROLL,
        captureFlashCoord = null,
        bannerMessage = banner,
        statusMessage = if (nextPlayer.type == PlayerType.BOT) {
          "${nextPlayer.name} is preparing to roll..."
        } else {
          "${nextPlayer.name}'s turn — Tap dice to roll"
        },
      )
    }
    if (nextPlayer.type == PlayerType.BOT) {
      delay(460L)
      performRollFlow()
    }
  }

  private fun buildFinalRankings(
    winnerColor: PlayerColor,
    players: List<PlayerConfig>,
    pawns: List<com.example.domain.Pawn>,
  ): List<PlayerColor> {
    val others = players
      .map { it.color }
      .filter { it != winnerColor }
      .sortedByDescending { color ->
        val teamPawns = pawns.filter { it.color == color }
        val finished = teamPawns.count { it.isFinished }
        val totalProgress = teamPawns.sumOf { if (it.progress < 0) 0 else it.progress + 1 }
        finished * 1000 + totalProgress
      }
    return listOf(winnerColor) + others
  }

  override fun onCleared() {
    super.onCleared()
    turnJob?.cancel()
  }
}
