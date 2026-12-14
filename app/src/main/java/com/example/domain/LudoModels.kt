package com.example.domain

enum class PlayerColor(
  val displayName: String,
  val startTrackIndex: Int,
) {
  RED("Crimson", 0),
  GREEN("Emerald", 13),
  YELLOW("Amber", 26),
  BLUE("Sapphire", 39),
}

enum class PlayerType {
  HUMAN,
  BOT,
  OFF,
}

enum class MatchPreset {
  VS_COMPUTER,
  PASS_AND_PLAY,
}

data class PlayerConfig(
  val color: PlayerColor,
  val name: String,
  val type: PlayerType,
)

/**
 * Represents a single Ludo pawn.
 *
 * [progress]:
 * - -1: In home yard (base)
 * - 0..50: On the 52-cell main perimeter track
 * - 51..55: On this color's private 5-cell home stretch
 * - 56: Finished inside the center home triangle
 */
data class Pawn(
  val uid: Int,
  val indexInTeam: Int,
  val color: PlayerColor,
  val progress: Int = -1,
) {
  val isInYard: Boolean get() = progress == -1
  val isFinished: Boolean get() = progress == 56
  val isOnMainTrack: Boolean get() = progress in 0..50
  val isOnHomeStretch: Boolean get() = progress in 51..55
}

enum class TurnPhase {
  WAITING_FOR_ROLL,
  ROLLING_DICE,
  SELECTING_PAWN,
  ANIMATING_PAWN,
  GAME_OVER,
}

data class PlayerMatchStats(
  val captures: Int = 0,
  val sixes: Int = 0,
  val finishRank: Int? = null,
)

data class LudoGameState(
  val players: List<PlayerConfig>,
  val pawns: List<Pawn>,
  val currentPlayerIndex: Int = 0,
  val diceValue: Int = 6,
  val phase: TurnPhase = TurnPhase.WAITING_FOR_ROLL,
  val consecutiveSixes: Int = 0,
  val movablePawnUids: Set<Int> = emptySet(),
  val statusMessage: String = "",
  val bannerMessage: String? = null,
  val winnersOrder: List<PlayerColor> = emptyList(),
  val stats: Map<PlayerColor, PlayerMatchStats> = emptyMap(),
  val captureFlashCoord: GridCoord? = null,
) {
  val currentPlayer: PlayerConfig
    get() = players[currentPlayerIndex]
}

data class LudoSettings(
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
  val autoMoveSingle: Boolean = true,
)

data class CareerStats(
  val totalMatches: Int = 0,
  val redWins: Int = 0,
  val greenWins: Int = 0,
  val yellowWins: Int = 0,
  val blueWins: Int = 0,
) {
  fun winsFor(color: PlayerColor): Int =
    when (color) {
      PlayerColor.RED -> redWins
      PlayerColor.GREEN -> greenWins
      PlayerColor.YELLOW -> yellowWins
      PlayerColor.BLUE -> blueWins
    }
}
