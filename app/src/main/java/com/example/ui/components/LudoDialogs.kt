package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.domain.LudoGameState
import com.example.domain.PlayerColor
import com.example.domain.PlayerMatchStats
import com.example.ui.theme.FeltCard
import com.example.ui.theme.FeltCardElevated
import com.example.ui.theme.FeltMid
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.LudoBluePrimary
import com.example.ui.theme.LudoGreenPrimary
import com.example.ui.theme.LudoRedPrimary
import com.example.ui.theme.LudoYellowPrimary
import com.example.ui.theme.TextMutedOnDark
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.palette
import kotlin.random.Random

@Composable
fun HowToPlayDialog(
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = FeltMid,
      tonalElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .border(1.5.dp, GoldRoyal.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
    ) {
      Column(
        modifier = Modifier
          .padding(22.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.Casino,
            contentDescription = null,
            tint = GoldRoyal,
            modifier = Modifier.size(28.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = stringResource(R.string.how_to_play),
            style = MaterialTheme.typography.headlineSmall,
            color = TextOnDark,
          )
        }

        RuleRow(
          icon = Icons.Filled.Casino,
          title = "Roll 6 to Enter",
          body = "Roll a 6 to move a pawn out of your Yard onto your colored start square. Rolling a 6 earns a bonus roll — but three 6s in a row forfeits your turn!",
        )
        RuleRow(
          icon = Icons.Filled.Star,
          title = "Captures & Bonus Rolls",
          body = "Land on an opponent's pawn on a normal tile to send it back to their Yard and gain a bonus roll. Safe star and colored start tiles protect all pawns.",
        )
        RuleRow(
          icon = Icons.Filled.Shield,
          title = "Private Home Stretch",
          body = "After completing the outer loop, turn into your colored lane where opponents cannot capture you.",
        )
        RuleRow(
          icon = Icons.Filled.Home,
          title = "Exact Roll to Finish",
          body = "You need an exact dice roll to enter the center crown. First player to get all 4 pawns Home wins the match!",
        )

        Button(
          onClick = onDismiss,
          colors = ButtonDefaults.buttonColors(
            containerColor = GoldRoyal,
            contentColor = Color(0xFF281A00),
          ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
          Text("Got It", style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
private fun RuleRow(
  icon: ImageVector,
  title: String,
  body: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .background(FeltCard)
      .padding(12.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(36.dp)
        .clip(CircleShape)
        .background(GoldRoyal.copy(alpha = 0.16f)),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = GoldRoyal,
        modifier = Modifier.size(20.dp),
      )
    }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = TextOnDark,
      )
      Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = TextMutedOnDark,
      )
    }
  }
}

@Composable
fun ExitMatchDialog(
  onStay: () -> Unit,
  onLeave: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onStay,
    containerColor = FeltMid,
    titleContentColor = TextOnDark,
    textContentColor = TextMutedOnDark,
    title = {
      Text(
        text = stringResource(R.string.exit_match_title),
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Text(
        text = stringResource(R.string.exit_match_message),
        style = MaterialTheme.typography.bodyLarge,
      )
    },
    confirmButton = {
      Button(
        onClick = onLeave,
        colors = ButtonDefaults.buttonColors(
          containerColor = GoldRoyal,
          contentColor = Color(0xFF281A00),
        ),
        modifier = Modifier.testTag("confirm_exit_match_button"),
      ) {
        Text(stringResource(R.string.leave_match))
      }
    },
    dismissButton = {
      TextButton(onClick = onStay) {
        Text(stringResource(R.string.stay_in_match), color = TextOnDark)
      }
    },
  )
}

private data class ConfettiParticle(
  val xFraction: Float,
  val speed: Float,
  val phase: Float,
  val sizeDp: Float,
  val color: Color,
)

@Composable
fun VictoryPodiumDialog(
  gameState: LudoGameState,
  onPlayAgain: () -> Unit,
  onBackToLobby: () -> Unit,
) {
  val winnerColor = gameState.winnersOrder.firstOrNull() ?: gameState.currentPlayer.color
  val winnerConfig = gameState.players.first { it.color == winnerColor }
  val winnerPalette = winnerColor.palette()

  val confettiParticles = remember {
    val palette = listOf(GoldRoyal, LudoRedPrimary, LudoGreenPrimary, LudoYellowPrimary, LudoBluePrimary, Color.White)
    List(36) { idx ->
      ConfettiParticle(
        xFraction = Random(idx * 31 + 7).nextFloat(),
        speed = 0.7f + Random(idx * 17 + 3).nextFloat() * 0.9f,
        phase = Random(idx * 53 + 11).nextFloat(),
        sizeDp = 5f + Random(idx * 19).nextFloat() * 6f,
        color = palette[idx % palette.size],
      )
    }
  }

  val infiniteTransition = rememberInfiniteTransition(label = "confetti")
  val fallProgress by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 3200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "confetti_fall",
  )

  Dialog(onDismissRequest = {}) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(26.dp))
        .background(FeltMid)
        .border(2.dp, GoldRoyal.copy(alpha = 0.8f), RoundedCornerShape(26.dp)),
    ) {
      Canvas(modifier = Modifier.matchParentSize()) {
        confettiParticles.forEach { p ->
          val yFrac = (p.phase + fallProgress * p.speed) % 1f
          drawCircle(
            color = p.color.copy(alpha = 0.65f),
            radius = p.sizeDp,
            center = Offset(p.xFraction * size.width, yFrac * size.height),
          )
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(68.dp)
            .clip(CircleShape)
            .background(winnerPalette.primary)
            .border(3.dp, GoldRoyal, CircleShape),
        ) {
          Icon(
            imageVector = Icons.Filled.EmojiEvents,
            contentDescription = "Winner trophy",
            tint = GoldRoyal,
            modifier = Modifier.size(38.dp),
          )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "${winnerConfig.name} Wins!",
            style = MaterialTheme.typography.headlineMedium,
            color = GoldRoyal,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "All 4 ${winnerColor.displayName} pawns reached Home",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMutedOnDark,
            textAlign = TextAlign.Center,
          )
        }

        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          gameState.winnersOrder.forEachIndexed { idx, color ->
            val player = gameState.players.first { it.color == color }
            val stats = gameState.stats[color] ?: PlayerMatchStats()
            val finishedCount = gameState.pawns.count { it.color == color && it.isFinished }
            val pColor = color.palette().primary

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (idx == 0) FeltCardElevated else FeltCard)
                .border(
                  width = if (idx == 0) 1.5.dp else 1.dp,
                  color = if (idx == 0) GoldRoyal.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.1f),
                  shape = RoundedCornerShape(14.dp),
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "#${idx + 1}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (idx == 0) GoldRoyal else TextMutedOnDark,
                modifier = Modifier.width(30.dp),
              )
              Box(
                modifier = Modifier
                  .size(14.dp)
                  .clip(CircleShape)
                  .background(pColor),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = player.name,
                  style = MaterialTheme.typography.titleMedium,
                  color = TextOnDark,
                )
                Text(
                  text = "$finishedCount/4 home • ${stats.captures} captures • ${stats.sixes} sixes",
                  style = MaterialTheme.typography.labelSmall,
                  color = TextMutedOnDark,
                )
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onBackToLobby,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("victory_lobby_button"),
          ) {
            Text(stringResource(R.string.back_to_lobby), color = TextOnDark)
          }
          Button(
            onClick = onPlayAgain,
            colors = ButtonDefaults.buttonColors(
              containerColor = GoldRoyal,
              contentColor = Color(0xFF281A00),
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("play_again_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Replay,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.play_again))
          }
        }
      }
    }
  }
}
