package com.example.domain

data class MoveOutcome(
  val updatedPawns: List<Pawn>,
  val movedPawn: Pawn,
  val capturedPawns: List<Pawn>,
  val reachedHome: Boolean,
  val grantsBonusRoll: Boolean,
  val captureCoord: GridCoord?,
)

object LudoEngine {

  const val HOME_PROGRESS = 56

  fun createInitialState(players: List<PlayerConfig>): LudoGameState {
    require(players.size in 2..4) { "Ludo requires 2 to 4 players" }
    val pawns = players.flatMap { config ->
      (0 until 4).map { idx ->
        Pawn(
          uid = config.color.ordinal * 4 + idx,
          indexInTeam = idx,
          color = config.color,
          progress = -1,
        )
      }
    }
    val stats = players.associate { it.color to PlayerMatchStats() }
    val first = players.first()
    return LudoGameState(
      players = players,
      pawns = pawns,
      currentPlayerIndex = 0,
      diceValue = 6,
      phase = TurnPhase.WAITING_FOR_ROLL,
      consecutiveSixes = 0,
      movablePawnUids = emptySet(),
      statusMessage = "${first.name}'s turn — Tap dice to roll",
      stats = stats,
    )
  }

  fun canPawnMove(pawn: Pawn, dice: Int): Boolean {
    if (dice !in 1..6) return false
    return when {
      pawn.progress == -1 -> dice == 6
      pawn.progress in 0 until HOME_PROGRESS -> pawn.progress + dice <= HOME_PROGRESS
      else -> false
    }
  }

  fun targetProgress(currentProgress: Int, dice: Int): Int =
    if (currentProgress == -1) 0 else currentProgress + dice

  fun getMovablePawnUids(
    pawns: List<Pawn>,
    color: PlayerColor,
    dice: Int,
  ): Set<Int> =
    pawns
      .filter { it.color == color && canPawnMove(it, dice) }
      .map { it.uid }
      .toSet()

  fun stepTrajectory(fromProgress: Int, dice: Int): List<Int> {
    if (fromProgress == -1) return listOf(0)
    val toProgress = fromProgress + dice
    return ((fromProgress + 1)..toProgress).toList()
  }

  fun resolveMove(
    pawns: List<Pawn>,
    movingPawnUid: Int,
    dice: Int,
  ): MoveOutcome {
    val movingPawn = pawns.first { it.uid == movingPawnUid }
    val newProgress = targetProgress(movingPawn.progress, dice)
    val updatedMoving = movingPawn.copy(progress = newProgress)

    val destGlobalIdx = LudoBoardGeometry.globalTrackIndex(movingPawn.color, newProgress)
    val isSafeDest = destGlobalIdx == null || LudoBoardGeometry.isSafeTrackIndex(destGlobalIdx)

    val capturedPawns = if (!isSafeDest) {
      pawns.filter { other ->
        other.color != movingPawn.color &&
          LudoBoardGeometry.globalTrackIndex(other.color, other.progress) == destGlobalIdx
      }
    } else {
      emptyList()
    }

    val capturedUids = capturedPawns.map { it.uid }.toSet()
    val updatedList = pawns.map { pawn ->
      when {
        pawn.uid == movingPawnUid -> updatedMoving
        pawn.uid in capturedUids -> pawn.copy(progress = -1)
        else -> pawn
      }
    }

    val reachedHome = newProgress == HOME_PROGRESS
    val grantsBonusRoll = dice == 6 || capturedPawns.isNotEmpty() || reachedHome
    val captureCoord = if (capturedPawns.isNotEmpty()) {
      LudoBoardGeometry.gridCoordFor(movingPawn.color, newProgress)
    } else {
      null
    }

    return MoveOutcome(
      updatedPawns = updatedList,
      movedPawn = updatedMoving,
      capturedPawns = capturedPawns,
      reachedHome = reachedHome,
      grantsBonusRoll = grantsBonusRoll,
      captureCoord = captureCoord,
    )
  }

  fun nextActivePlayerIndex(
    players: List<PlayerConfig>,
    pawns: List<Pawn>,
    currentIndex: Int,
  ): Int {
    val total = players.size
    for (offset in 1..total) {
      val candidate = (currentIndex + offset) % total
      val color = players[candidate].color
      val hasUnfinished = pawns.any { it.color == color && !it.isFinished }
      if (hasUnfinished) return candidate
    }
    return currentIndex
  }

  fun hasPlayerFinishedAll(pawns: List<Pawn>, color: PlayerColor): Boolean =
    pawns.filter { it.color == color }.all { it.isFinished }

  /**
   * Evaluates all legal moves for the current AI bot and selects the strongest tactical choice.
   */
  fun chooseBestBotMove(state: LudoGameState): Int {
    val movable = state.pawns.filter { it.uid in state.movablePawnUids }
    if (movable.size <= 1) return movable.first().uid

    val dice = state.diceValue
    val color = state.currentPlayer.color

    return movable.maxByOrNull { pawn ->
      scoreMove(pawn = pawn, dice = dice, allPawns = state.pawns, myColor = color)
    }?.uid ?: movable.first().uid
  }

  private fun scoreMove(
    pawn: Pawn,
    dice: Int,
    allPawns: List<Pawn>,
    myColor: PlayerColor,
  ): Int {
    val nextProgress = targetProgress(pawn.progress, dice)
    var score = 0

    // 1. Finishing a pawn in Home is highest priority
    if (nextProgress == HOME_PROGRESS) {
      score += 1200
    }

    // 2. Entering Home Stretch (safe from capture forever)
    if (pawn.progress <= 50 && nextProgress in 51..55) {
      score += 480
    }

    // 3. Bringing a pawn out of the Yard
    if (pawn.progress == -1 && nextProgress == 0) {
      score += 550
    }

    val destGlobal = LudoBoardGeometry.globalTrackIndex(myColor, nextProgress)
    val currGlobal = LudoBoardGeometry.globalTrackIndex(myColor, pawn.progress)

    // 4. Capturing an opponent pawn
    if (destGlobal != null && !LudoBoardGeometry.isSafeTrackIndex(destGlobal)) {
      val victims = allPawns.filter {
        it.color != myColor && LudoBoardGeometry.globalTrackIndex(it.color, it.progress) == destGlobal
      }
      if (victims.isNotEmpty()) {
        score += 850 + victims.maxOf { it.progress } * 4
      }
    }

    // 5. Landing on a safe square
    if (destGlobal != null && LudoBoardGeometry.isSafeTrackIndex(destGlobal)) {
      score += 240
    }

    // 6. Risk assessment: leaving a safe tile or moving into opponent firing range (1..6 behind)
    val currentlySafe = pawn.progress == -1 ||
      pawn.progress >= 51 ||
      (currGlobal != null && LudoBoardGeometry.isSafeTrackIndex(currGlobal))

    if (!currentlySafe && currGlobal != null && isThreatenedAt(currGlobal, myColor, allPawns)) {
      score += 170 // Escape danger
    }

    if (destGlobal != null && !LudoBoardGeometry.isSafeTrackIndex(destGlobal)) {
      if (isThreatenedAt(destGlobal, myColor, allPawns)) {
        score -= (140 + nextProgress * 2) // Risky to expose a high-progress pawn
      } else if (currentlySafe) {
        score -= 40 // Slight preference to hold safe square unless gaining lead
      }
    }

    // 7. Prefer advancing the most progressed pawn as tie-breaker
    score += nextProgress * 3
    return score
  }

  private fun isThreatenedAt(
    targetGlobalIdx: Int,
    myColor: PlayerColor,
    allPawns: List<Pawn>,
  ): Boolean {
    return allPawns.any { enemy ->
      if (enemy.color == myColor || !enemy.isOnMainTrack) return@any false
      val enemyGlobal = LudoBoardGeometry.globalTrackIndex(enemy.color, enemy.progress) ?: return@any false
      val distance = (targetGlobalIdx - enemyGlobal + 52) % 52
      distance in 1..6 && enemy.progress + distance <= 50
    }
  }

  fun hasAllMovableSameProgress(pawns: List<Pawn>, movableUids: Set<Int>): Boolean {
    if (movableUids.size <= 1) return movableUids.size == 1
    val progresses = pawns.filter { it.uid in movableUids }.map { it.progress }.distinct()
    return progresses.size == 1
  }
}
