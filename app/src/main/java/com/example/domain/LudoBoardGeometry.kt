package com.example.domain

data class GridCoord(val row: Int, val col: Int)

data class FloatCoord(val x: Float, val y: Float)

object LudoBoardGeometry {

  /**
   * 52-cell clockwise main perimeter track on a 15x15 Ludo board (rows 0..14, cols 0..14).
   * Index 0 is Red's start tile (6, 1).
   */
  val MAIN_TRACK: List<GridCoord> = listOf(
    // 0..4: Red arm top row moving right
    GridCoord(6, 1), GridCoord(6, 2), GridCoord(6, 3), GridCoord(6, 4), GridCoord(6, 5),
    // 5..10: Top arm left column moving up
    GridCoord(5, 6), GridCoord(4, 6), GridCoord(3, 6), GridCoord(2, 6), GridCoord(1, 6), GridCoord(0, 6),
    // 11: Top middle turn
    GridCoord(0, 7),
    // 12..17: Top arm right column moving down (13 is Green start)
    GridCoord(0, 8), GridCoord(1, 8), GridCoord(2, 8), GridCoord(3, 8), GridCoord(4, 8), GridCoord(5, 8),
    // 18..23: Right arm top row moving right
    GridCoord(6, 9), GridCoord(6, 10), GridCoord(6, 11), GridCoord(6, 12), GridCoord(6, 13), GridCoord(6, 14),
    // 24: Right middle turn
    GridCoord(7, 14),
    // 25..30: Right arm bottom row moving left (26 is Yellow start)
    GridCoord(8, 14), GridCoord(8, 13), GridCoord(8, 12), GridCoord(8, 11), GridCoord(8, 10), GridCoord(8, 9),
    // 31..36: Bottom arm right column moving down
    GridCoord(9, 8), GridCoord(10, 8), GridCoord(11, 8), GridCoord(12, 8), GridCoord(13, 8), GridCoord(14, 8),
    // 37: Bottom middle turn
    GridCoord(14, 7),
    // 38..43: Bottom arm left column moving up (39 is Blue start)
    GridCoord(14, 6), GridCoord(13, 6), GridCoord(12, 6), GridCoord(11, 6), GridCoord(10, 6), GridCoord(9, 6),
    // 44..49: Left arm bottom row moving left
    GridCoord(8, 5), GridCoord(8, 4), GridCoord(8, 3), GridCoord(8, 2), GridCoord(8, 1), GridCoord(8, 0),
    // 50: Left middle turn
    GridCoord(7, 0),
    // 51: Left arm corner before Red start
    GridCoord(6, 0),
  )

  val START_INDICES: Map<PlayerColor, Int> = mapOf(
    PlayerColor.RED to 0,
    PlayerColor.GREEN to 13,
    PlayerColor.YELLOW to 26,
    PlayerColor.BLUE to 39,
  )

  val STAR_INDICES: Set<Int> = setOf(8, 21, 34, 47)

  val SAFE_TRACK_INDICES: Set<Int> = START_INDICES.values.toSet() + STAR_INDICES

  val HOME_STRETCH: Map<PlayerColor, List<GridCoord>> = mapOf(
    PlayerColor.RED to listOf(
      GridCoord(7, 1), GridCoord(7, 2), GridCoord(7, 3), GridCoord(7, 4), GridCoord(7, 5)
    ),
    PlayerColor.GREEN to listOf(
      GridCoord(1, 7), GridCoord(2, 7), GridCoord(3, 7), GridCoord(4, 7), GridCoord(5, 7)
    ),
    PlayerColor.YELLOW to listOf(
      GridCoord(7, 13), GridCoord(7, 12), GridCoord(7, 11), GridCoord(7, 10), GridCoord(7, 9)
    ),
    PlayerColor.BLUE to listOf(
      GridCoord(13, 7), GridCoord(12, 7), GridCoord(11, 7), GridCoord(10, 7), GridCoord(9, 7)
    ),
  )

  /**
   * Centers of the 4 circular pawn pads inside each 6x6 corner yard,
   * expressed in grid-cell coordinates (0f..15f).
   */
  val YARD_SLOT_COORDS: Map<PlayerColor, List<FloatCoord>> = mapOf(
    PlayerColor.RED to listOf(
      FloatCoord(2.05f, 2.05f), FloatCoord(3.95f, 2.05f),
      FloatCoord(2.05f, 3.95f), FloatCoord(3.95f, 3.95f),
    ),
    PlayerColor.GREEN to listOf(
      FloatCoord(11.05f, 2.05f), FloatCoord(12.95f, 2.05f),
      FloatCoord(11.05f, 3.95f), FloatCoord(12.95f, 3.95f),
    ),
    PlayerColor.YELLOW to listOf(
      FloatCoord(11.05f, 11.05f), FloatCoord(12.95f, 11.05f),
      FloatCoord(11.05f, 12.95f), FloatCoord(12.95f, 12.95f),
    ),
    PlayerColor.BLUE to listOf(
      FloatCoord(2.05f, 11.05f), FloatCoord(3.95f, 11.05f),
      FloatCoord(2.05f, 12.95f), FloatCoord(3.95f, 12.95f),
    ),
  )

  /**
   * Positions inside each player's home finish triangle (center 3x3 spans 6f..9f).
   */
  val FINISH_SLOT_COORDS: Map<PlayerColor, List<FloatCoord>> = mapOf(
    PlayerColor.RED to listOf(
      FloatCoord(6.48f, 7.12f), FloatCoord(6.48f, 7.88f),
      FloatCoord(6.88f, 7.50f), FloatCoord(6.28f, 7.50f),
    ),
    PlayerColor.GREEN to listOf(
      FloatCoord(7.12f, 6.48f), FloatCoord(7.88f, 6.48f),
      FloatCoord(7.50f, 6.88f), FloatCoord(7.50f, 6.28f),
    ),
    PlayerColor.YELLOW to listOf(
      FloatCoord(8.52f, 7.12f), FloatCoord(8.52f, 7.88f),
      FloatCoord(8.12f, 7.50f), FloatCoord(8.72f, 7.50f),
    ),
    PlayerColor.BLUE to listOf(
      FloatCoord(7.12f, 8.52f), FloatCoord(7.88f, 8.52f),
      FloatCoord(7.50f, 8.12f), FloatCoord(7.50f, 8.72f),
    ),
  )

  fun globalTrackIndex(color: PlayerColor, progress: Int): Int? {
    if (progress !in 0..50) return null
    return (color.startTrackIndex + progress) % MAIN_TRACK.size
  }

  fun isSafeTrackIndex(globalIndex: Int): Boolean = globalIndex in SAFE_TRACK_INDICES

  fun gridCoordFor(color: PlayerColor, progress: Int): GridCoord? =
    when (progress) {
      in 0..50 -> MAIN_TRACK[globalTrackIndex(color, progress)!!]
      in 51..55 -> HOME_STRETCH[color]?.get(progress - 51)
      else -> null
    }

  fun floatCoordFor(pawn: Pawn): FloatCoord =
    when (pawn.progress) {
      -1 -> YARD_SLOT_COORDS.getValue(pawn.color)[pawn.indexInTeam]
      56 -> FINISH_SLOT_COORDS.getValue(pawn.color)[pawn.indexInTeam]
      else -> {
        val cell = gridCoordFor(pawn.color, pawn.progress)
          ?: error("Invalid progress ${pawn.progress}")
        FloatCoord(cell.col + 0.5f, cell.row + 0.5f)
      }
    }
}
