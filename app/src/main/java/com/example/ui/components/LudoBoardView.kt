package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.domain.FloatCoord
import com.example.domain.GridCoord
import com.example.domain.LudoBoardGeometry
import com.example.domain.Pawn
import com.example.domain.PlayerColor
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.IvoryBoard
import com.example.ui.theme.IvoryTile
import com.example.ui.theme.TileStroke
import com.example.ui.theme.WoodBorder
import com.example.ui.theme.WoodMahogany
import com.example.ui.theme.palette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun LudoBoardView(
  pawns: List<Pawn>,
  movablePawnUids: Set<Int>,
  captureFlashCoord: GridCoord?,
  onPawnTap: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "pawn_halo")
  val haloPulse by infiniteTransition.animateFloat(
    initialValue = 0.85f,
    targetValue = 1.25f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 560),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "halo_pulse",
  )

  Box(
    modifier = modifier
      .aspectRatio(1f)
      .shadow(16.dp, RoundedCornerShape(22.dp))
      .clip(RoundedCornerShape(22.dp))
      .background(
        Brush.linearGradient(listOf(WoodMahogany, WoodBorder))
      )
      .border(2.dp, GoldRoyal.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
      .padding(8.dp),
  ) {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .clip(RoundedCornerShape(14.dp))
        .background(IvoryBoard)
        .border(1.5.dp, WoodBorder, RoundedCornerShape(14.dp)),
    ) {
      val boardWidthPx = constraints.maxWidth.toFloat()
      val cellPx = boardWidthPx / 15f
      val density = LocalDensity.current

      // Static & flash board canvas
      Canvas(modifier = Modifier.fillMaxSize()) {
        val cell = size.width / 15f
        drawBoardGrid(cell)
        if (captureFlashCoord != null) {
          val cx = (captureFlashCoord.col + 0.5f) * cell
          val cy = (captureFlashCoord.row + 0.5f) * cell
          drawCircle(
            color = GoldRoyal.copy(alpha = 0.55f),
            radius = cell * 0.88f,
            center = Offset(cx, cy),
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = cell * 0.52f,
            center = Offset(cx, cy),
            style = Stroke(width = 3f),
          )
        }
      }

      // Compute stacked pawn offsets so multiple pawns on the same square never fully hide each other
      val coordByUid = remember(pawns) {
        val baseMap = pawns.associate { it.uid to LudoBoardGeometry.floatCoordFor(it) }
        val grouped = pawns.groupBy { pawn ->
          val c = baseMap.getValue(pawn.uid)
          Pair((c.x * 10f).roundToInt(), (c.y * 10f).roundToInt())
        }
        val result = mutableMapOf<Int, Pair<FloatCoord, Float>>()
        grouped.values.forEach { group ->
          if (group.size == 1) {
            val pawn = group.first()
            result[pawn.uid] = Pair(baseMap.getValue(pawn.uid), 1f)
          } else {
            val count = group.size
            val scaleFactor = if (count <= 2) 0.82f else 0.72f
            val spread = 0.21f
            group.forEachIndexed { idx, pawn ->
              val angle = (2.0 * PI * idx / count) - PI / 4.0
              val base = baseMap.getValue(pawn.uid)
              val adjusted = FloatCoord(
                x = base.x + (cos(angle) * spread).toFloat(),
                y = base.y + (sin(angle) * spread).toFloat(),
              )
              result[pawn.uid] = Pair(adjusted, scaleFactor)
            }
          }
        }
        result
      }

      // Draw non-movable pawns first, then movable pawns on top for clear layering & tap priority
      val sortedPawns = remember(pawns, movablePawnUids) {
        pawns.sortedBy { if (it.uid in movablePawnUids) 1 else 0 }
      }

      sortedPawns.forEach { pawn ->
        val (targetCoord, stackScale) = coordByUid.getValue(pawn.uid)
        val isMovable = pawn.uid in movablePawnUids

        val animX by animateFloatAsState(
          targetValue = targetCoord.x,
          animationSpec = spring(dampingRatio = 0.74f, stiffness = 560f),
          label = "pawn_x_${pawn.uid}",
        )
        val animY by animateFloatAsState(
          targetValue = targetCoord.y,
          animationSpec = spring(dampingRatio = 0.74f, stiffness = 560f),
          label = "pawn_y_${pawn.uid}",
        )

        val tapBoxPx = maxOf(cellPx * 1.45f, with(density) { 48.dp.toPx() })
        val tapBoxDp = with(density) { tapBoxPx.toDp() }
        val pawnVisualSizeDp = with(density) {
          (cellPx * 0.78f * stackScale * (if (isMovable) 1.12f else 1f)).toDp()
        }

        val offsetX = (animX * cellPx - tapBoxPx / 2f).roundToInt()
        val offsetY = (animY * cellPx - tapBoxPx / 2f).roundToInt()

        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .offset { IntOffset(offsetX, offsetY) }
            .size(tapBoxDp)
            .then(
              if (isMovable) {
                Modifier.clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                  role = Role.Button,
                  onClick = { onPawnTap(pawn.uid) },
                )
              } else {
                Modifier
              }
            )
            .semantics {
              contentDescription = "${pawn.color.displayName} pawn ${pawn.indexInTeam + 1}" +
                if (isMovable) ", movable" else ""
            }
            .testTag("pawn_${pawn.uid}"),
        ) {
          if (isMovable) {
            Box(
              modifier = Modifier
                .size(pawnVisualSizeDp * haloPulse * 1.24f)
                .clip(CircleShape)
                .background(GoldRoyal.copy(alpha = 0.38f))
                .border(2.dp, Color.White, CircleShape),
            )
          }

          PawnTokenGraphic(
            color = pawn.color,
            isMovable = isMovable,
            modifier = Modifier.size(pawnVisualSizeDp),
          )
        }
      }
    }
  }
}

@Composable
private fun PawnTokenGraphic(
  color: PlayerColor,
  isMovable: Boolean,
  modifier: Modifier = Modifier,
) {
  val palette = color.palette()
  Canvas(modifier = modifier) {
    val r = size.minDimension / 2f
    val c = Offset(size.width / 2f, size.height / 2f)

    // Ground shadow
    drawCircle(
      color = Color.Black.copy(alpha = if (isMovable) 0.40f else 0.28f),
      radius = r * 0.96f,
      center = Offset(c.x, c.y + r * 0.14f),
    )

    // Outer white ring base
    drawCircle(
      color = Color.White,
      radius = r * 0.94f,
      center = c,
    )

    // Colored bevelled body
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(palette.lightTint, palette.primary, palette.darkAccent),
        center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
        radius = r * 1.25f,
      ),
      radius = r * 0.80f,
      center = c,
    )

    // Inner raised cap
    drawCircle(
      color = palette.darkAccent.copy(alpha = 0.55f),
      radius = r * 0.44f,
      center = c,
      style = Stroke(width = (r * 0.12f).coerceAtLeast(1.5f)),
    )

    // Specular highlight dot
    drawCircle(
      color = Color.White.copy(alpha = 0.68f),
      radius = r * 0.22f,
      center = Offset(c.x - r * 0.24f, c.y - r * 0.24f),
    )
  }
}

private fun DrawScope.drawBoardGrid(cell: Float) {
  // 1. Base ivory grid tiles
  for (row in 0 until 15) {
    for (col in 0 until 15) {
      val inYard = (row < 6 && col < 6) ||
        (row < 6 && col >= 9) ||
        (row >= 9 && col < 6) ||
        (row >= 9 && col >= 9)
      val inCenter = row in 6..8 && col in 6..8
      if (inYard || inCenter) continue

      val fill = resolveTileColor(row, col)
      val topLeft = Offset(col * cell, row * cell)
      drawRect(color = fill, topLeft = topLeft, size = Size(cell, cell))
      drawRect(
        color = TileStroke,
        topLeft = topLeft,
        size = Size(cell, cell),
        style = Stroke(width = 1.2f),
      )
    }
  }

  // 2. Draw 4 Corner Yards
  drawYard(color = PlayerColor.RED, topLeftRow = 0, topLeftCol = 0, cell = cell)
  drawYard(color = PlayerColor.GREEN, topLeftRow = 0, topLeftCol = 9, cell = cell)
  drawYard(color = PlayerColor.YELLOW, topLeftRow = 9, topLeftCol = 9, cell = cell)
  drawYard(color = PlayerColor.BLUE, topLeftRow = 9, topLeftCol = 0, cell = cell)

  // 3. Draw Safe Star icons on the 4 star cells + start arrows on the 4 start cells
  LudoBoardGeometry.STAR_INDICES.forEach { idx ->
    val coord = LudoBoardGeometry.MAIN_TRACK[idx]
    drawStarIcon(
      center = Offset((coord.col + 0.5f) * cell, (coord.row + 0.5f) * cell),
      outerRadius = cell * 0.34f,
      color = Color(0xFFB5935A),
    )
  }

  LudoBoardGeometry.START_INDICES.forEach { (color, idx) ->
    val coord = LudoBoardGeometry.MAIN_TRACK[idx]
    drawStarIcon(
      center = Offset((coord.col + 0.5f) * cell, (coord.row + 0.5f) * cell),
      outerRadius = cell * 0.32f,
      color = Color.White.copy(alpha = 0.92f),
    )
  }

  // 4. Center 3x3 Home Finish Triangles
  val leftX = 6f * cell
  val rightX = 9f * cell
  val topY = 6f * cell
  val bottomY = 9f * cell
  val center = Offset(7.5f * cell, 7.5f * cell)

  drawHomeTriangle(
    p1 = Offset(leftX, topY),
    p2 = Offset(leftX, bottomY),
    center = center,
    color = PlayerColor.RED.palette().primary,
  )
  drawHomeTriangle(
    p1 = Offset(leftX, topY),
    p2 = Offset(rightX, topY),
    center = center,
    color = PlayerColor.GREEN.palette().primary,
  )
  drawHomeTriangle(
    p1 = Offset(rightX, topY),
    p2 = Offset(rightX, bottomY),
    center = center,
    color = PlayerColor.YELLOW.palette().primary,
  )
  drawHomeTriangle(
    p1 = Offset(leftX, bottomY),
    p2 = Offset(rightX, bottomY),
    center = center,
    color = PlayerColor.BLUE.palette().primary,
  )

  // Center crown medallion
  drawCircle(
    color = IvoryTile,
    radius = cell * 0.42f,
    center = center,
  )
  drawCircle(
    color = GoldRoyal,
    radius = cell * 0.42f,
    center = center,
    style = Stroke(width = 2.5f),
  )
  drawStarIcon(
    center = center,
    outerRadius = cell * 0.25f,
    color = GoldRoyal,
  )
}

private fun resolveTileColor(row: Int, col: Int): Color {
  // Start cells
  if (row == 6 && col == 1) return PlayerColor.RED.palette().primary
  if (row == 1 && col == 8) return PlayerColor.GREEN.palette().primary
  if (row == 8 && col == 13) return PlayerColor.YELLOW.palette().primary
  if (row == 13 && col == 6) return PlayerColor.BLUE.palette().primary

  // Home stretches
  if (row == 7 && col in 1..5) return PlayerColor.RED.palette().primary.copy(alpha = 0.85f)
  if (col == 7 && row in 1..5) return PlayerColor.GREEN.palette().primary.copy(alpha = 0.85f)
  if (row == 7 && col in 9..13) return PlayerColor.YELLOW.palette().primary.copy(alpha = 0.85f)
  if (col == 7 && row in 9..13) return PlayerColor.BLUE.palette().primary.copy(alpha = 0.85f)

  // Star cells subtle warm tint
  val coord = GridCoord(row, col)
  val isStar = LudoBoardGeometry.STAR_INDICES.any { LudoBoardGeometry.MAIN_TRACK[it] == coord }
  if (isStar) return Color(0xFFF6EED9)

  return IvoryTile
}

private fun DrawScope.drawYard(
  color: PlayerColor,
  topLeftRow: Int,
  topLeftCol: Int,
  cell: Float,
) {
  val palette = color.palette()
  val origin = Offset(topLeftCol * cell, topLeftRow * cell)
  val yardSize = Size(6f * cell, 6f * cell)

  drawRect(color = palette.primary, topLeft = origin, size = yardSize)
  drawRect(
    color = palette.darkAccent,
    topLeft = origin,
    size = yardSize,
    style = Stroke(width = 2f),
  )

  val innerMargin = 0.9f * cell
  val innerTopLeft = Offset(origin.x + innerMargin, origin.y + innerMargin)
  val innerSize = Size(4.2f * cell, 4.2f * cell)
  drawRoundRect(
    color = IvoryTile,
    topLeft = innerTopLeft,
    size = innerSize,
    cornerRadius = CornerRadius(cell * 0.55f, cell * 0.55f),
  )
  drawRoundRect(
    color = palette.darkAccent.copy(alpha = 0.35f),
    topLeft = innerTopLeft,
    size = innerSize,
    cornerRadius = CornerRadius(cell * 0.55f, cell * 0.55f),
    style = Stroke(width = 1.8f),
  )

  LudoBoardGeometry.YARD_SLOT_COORDS.getValue(color).forEach { slot ->
    val center = Offset(slot.x * cell, slot.y * cell)
    drawCircle(
      color = palette.lightTint,
      radius = cell * 0.54f,
      center = center,
    )
    drawCircle(
      color = palette.primary,
      radius = cell * 0.54f,
      center = center,
      style = Stroke(width = 2.4f),
    )
  }
}

private fun DrawScope.drawHomeTriangle(
  p1: Offset,
  p2: Offset,
  center: Offset,
  color: Color,
) {
  val path = Path().apply {
    moveTo(p1.x, p1.y)
    lineTo(p2.x, p2.y)
    lineTo(center.x, center.y)
    close()
  }
  drawPath(path = path, color = color)
  drawPath(path = path, color = TileStroke, style = Stroke(width = 1.6f))
}

private fun DrawScope.drawStarIcon(
  center: Offset,
  outerRadius: Float,
  color: Color,
) {
  val innerRadius = outerRadius * 0.44f
  val path = Path()
  for (i in 0 until 10) {
    val radius = if (i % 2 == 0) outerRadius else innerRadius
    val angle = -PI / 2.0 + i * PI / 5.0
    val px = center.x + (cos(angle) * radius).toFloat()
    val py = center.y + (sin(angle) * radius).toFloat()
    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
  }
  path.close()
  drawPath(path = path, color = color)
}
