package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.PlayerColor
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.IvoryTile
import com.example.ui.theme.palette

@Composable
fun TactileDice(
  value: Int,
  isRolling: Boolean,
  canRoll: Boolean,
  activeColor: PlayerColor,
  onRoll: () -> Unit,
  modifier: Modifier = Modifier,
  size: Dp = 74.dp,
) {
  val palette = activeColor.palette()
  val infiniteTransition = rememberInfiniteTransition(label = "dice_pulse")

  val readyPulse by infiniteTransition.animateFloat(
    initialValue = 1f,
    targetValue = 1.08f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 680),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "ready_pulse",
  )

  val rollSpin by infiniteTransition.animateFloat(
    initialValue = -16f,
    targetValue = 16f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 120, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "roll_spin",
  )

  val scale by animateFloatAsState(
    targetValue = when {
      isRolling -> 1.12f
      canRoll -> readyPulse
      else -> 0.96f
    },
    animationSpec = spring(stiffness = 500f),
    label = "dice_scale",
  )

  val rotation = if (isRolling) rollSpin else 0f

  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .minimumInteractiveComponentSize()
      .size(size + 14.dp)
      .clip(RoundedCornerShape(22.dp))
      .then(
        if (canRoll) {
          Modifier
            .background(palette.primary.copy(alpha = 0.20f))
            .border(2.dp, GoldRoyal.copy(alpha = 0.85f), RoundedCornerShape(22.dp))
        } else {
          Modifier
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
        }
      )
      .clickable(
        enabled = canRoll,
        role = Role.Button,
        onClick = onRoll,
      )
      .semantics {
        contentDescription = if (canRoll) "Roll dice" else "Dice showing $value"
      }
      .testTag("roll_dice_button")
      .padding(7.dp),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
          rotationZ = rotation
        }
        .shadow(elevation = 10.dp, shape = RoundedCornerShape(16.dp))
        .clip(RoundedCornerShape(16.dp))
        .background(
          Brush.linearGradient(
            colors = listOf(Color.White, IvoryTile, Color(0xFFEDE2CC))
          )
        )
        .border(1.5.dp, Color(0xFFD0C0A4), RoundedCornerShape(16.dp)),
    ) {
      Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
        val w = this.size.width
        val h = this.size.height
        val pipRadius = w * 0.115f
        val pipColor = if (value == 1 || value == 6) palette.primary else Color(0xFF261C17)

        val positions = pipCoordinates(value, w, h)
        // Subtle inner bevel highlight
        drawRoundRect(
          color = Color.White.copy(alpha = 0.45f),
          topLeft = Offset(0f, 0f),
          size = Size(w, h),
          cornerRadius = CornerRadius(12f, 12f),
        )
        positions.forEach { center ->
          drawCircle(
            color = Color.Black.copy(alpha = 0.18f),
            radius = pipRadius * 1.04f,
            center = Offset(center.x, center.y + 2f),
          )
          drawCircle(
            color = pipColor,
            radius = pipRadius,
            center = center,
          )
        }
      }
    }
  }
}

private fun pipCoordinates(value: Int, w: Float, h: Float): List<Offset> {
  val left = w * 0.22f
  val midX = w * 0.50f
  val right = w * 0.78f
  val top = h * 0.22f
  val midY = h * 0.50f
  val bottom = h * 0.78f

  return when (value) {
    1 -> listOf(Offset(midX, midY))
    2 -> listOf(Offset(left, top), Offset(right, bottom))
    3 -> listOf(Offset(left, top), Offset(midX, midY), Offset(right, bottom))
    4 -> listOf(
      Offset(left, top), Offset(right, top),
      Offset(left, bottom), Offset(right, bottom),
    )
    5 -> listOf(
      Offset(left, top), Offset(right, top),
      Offset(midX, midY),
      Offset(left, bottom), Offset(right, bottom),
    )
    else -> listOf(
      Offset(left, top), Offset(right, top),
      Offset(left, midY), Offset(right, midY),
      Offset(left, bottom), Offset(right, bottom),
    )
  }
}
