package com.example

import com.example.domain.LudoBoardGeometry
import com.example.domain.LudoEngine
import com.example.domain.Pawn
import com.example.domain.PlayerColor
import com.example.domain.PlayerConfig
import com.example.domain.PlayerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LudoEngineTest {

  @Test
  fun `main track has 52 unique cells and 8 safe zones`() {
    assertEquals(52, LudoBoardGeometry.MAIN_TRACK.size)
    assertEquals(52, LudoBoardGeometry.MAIN_TRACK.distinct().size)
    assertEquals(8, LudoBoardGeometry.SAFE_TRACK_INDICES.size)
  }

  @Test
  fun `pawn in yard can only move on roll of 6`() {
    val pawn = Pawn(uid = 0, indexInTeam = 0, color = PlayerColor.RED, progress = -1)
    for (dice in 1..5) {
      assertFalse(LudoEngine.canPawnMove(pawn, dice))
    }
    assertTrue(LudoEngine.canPawnMove(pawn, 6))
  }

  @Test
  fun `exact roll required to enter home finish`() {
    val pawn = Pawn(uid = 0, indexInTeam = 0, color = PlayerColor.RED, progress = 53)
    assertTrue(LudoEngine.canPawnMove(pawn, 3))
    assertFalse(LudoEngine.canPawnMove(pawn, 4))
  }

  @Test
  fun `capture sends opponent back to yard and grants bonus roll`() {
    // Red at progress 1 (global 1), rolls 3 -> lands at global 4 (non-safe)
    // Green start is 13; global 4 for Green is progress (52 + 4 - 13) = 43
    val redPawn = Pawn(uid = 0, indexInTeam = 0, color = PlayerColor.RED, progress = 1)
    val greenPawn = Pawn(uid = 4, indexInTeam = 0, color = PlayerColor.GREEN, progress = 43)

    val outcome = LudoEngine.resolveMove(
      pawns = listOf(redPawn, greenPawn),
      movingPawnUid = 0,
      dice = 3,
    )

    assertEquals(4, outcome.movedPawn.progress)
    assertEquals(1, outcome.capturedPawns.size)
    assertEquals(-1, outcome.updatedPawns.first { it.uid == 4 }.progress)
    assertTrue(outcome.grantsBonusRoll)
  }

  @Test
  fun `safe star tile protects opponent pawn from capture`() {
    // Global index 8 is a star tile -> Red progress 8; Green start 13, so Green progress 47 -> (13+47)%52 = 8
    val redPawn = Pawn(uid = 0, indexInTeam = 0, color = PlayerColor.RED, progress = 5)
    val greenPawn = Pawn(uid = 4, indexInTeam = 0, color = PlayerColor.GREEN, progress = 47)

    val outcome = LudoEngine.resolveMove(
      pawns = listOf(redPawn, greenPawn),
      movingPawnUid = 0,
      dice = 3,
    )

    assertEquals(8, outcome.movedPawn.progress)
    assertTrue(outcome.capturedPawns.isEmpty())
    assertEquals(47, outcome.updatedPawns.first { it.uid == 4 }.progress)
    assertFalse(outcome.grantsBonusRoll)
  }

  @Test
  fun `bot prefers capture move over ordinary advance`() {
    val players = listOf(
      PlayerConfig(PlayerColor.RED, "Bot", PlayerType.BOT),
      PlayerConfig(PlayerColor.GREEN, "Human", PlayerType.HUMAN),
    )
    // Pawn 0 can capture Green at global 4; Pawn 1 is at progress 10 and would just move to 13
    val red0 = Pawn(uid = 0, indexInTeam = 0, color = PlayerColor.RED, progress = 1)
    val red1 = Pawn(uid = 1, indexInTeam = 1, color = PlayerColor.RED, progress = 10)
    val green0 = Pawn(uid = 4, indexInTeam = 0, color = PlayerColor.GREEN, progress = 43)

    val state = LudoEngine.createInitialState(players).copy(
      pawns = listOf(red0, red1, green0),
      diceValue = 3,
      movablePawnUids = setOf(0, 1),
    )

    val chosen = LudoEngine.chooseBestBotMove(state)
    assertEquals(0, chosen)
  }
}
