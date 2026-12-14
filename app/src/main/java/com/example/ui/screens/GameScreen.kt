package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.LudoGameState
import com.example.domain.LudoSettings
import com.example.domain.PlayerColor
import com.example.domain.PlayerConfig
import com.example.domain.PlayerType
import com.example.domain.TurnPhase
import com.example.ui.components.ExitMatchDialog
import com.example.ui.components.HowToPlayDialog
import com.example.ui.components.LudoBoardView
import com.example.ui.components.TactileDice
import com.example.ui.components.VictoryPodiumDialog
import com.example.ui.theme.FeltCard
import com.example.ui.theme.FeltCardElevated
import com.example.ui.theme.FeltDeep
import com.example.ui.theme.FeltMid
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.TextMutedOnDark
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.palette

@Composable
fun GameScreen(
  gameState: LudoGameState,
  settings: LudoSettings,
  onRollDice: () -> Unit,
  onPawnTap: (Int) -> Unit,
  onRestartMatch: () -> Unit,
  onExitToLobby: () -> Unit,
  onToggleSound: () -> Unit,
) {
  var showExitConfirm by remember { mutableStateOf(false) }
  var showRules by remember { mutableStateOf(false) }
  val haptics = LocalHapticFeedback.current

  // Haptic cue on capture flash or dice roll start
  LaunchedEffect(gameState.captureFlashCoord) {
    if (gameState.captureFlashCoord != null && settings.hapticsEnabled) {
      haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }
  }

  BackHandler(enabled = gameState.phase != TurnPhase.GAME_OVER) {
    showExitConfirm = true
  }

  if (showExitConfirm) {
    ExitMatchDialog(
      onStay = { showExitConfirm = false },
      onLeave = {
        showExitConfirm = false
        onExitToLobby()
      },
    )
  }

  if (showRules) {
    HowToPlayDialog(onDismiss = { showRules = false })
  }

  if (gameState.phase == TurnPhase.GAME_OVER) {
    VictoryPodiumDialog(
      gameState = gameState,
      onPlayAgain = onRestartMatch,
      onBackToLobby = onExitToLobby,
    )
  }

  val handleDiceRoll = {
    if (settings.hapticsEnabled) {
      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    onRollDice()
  }

  val handlePawnTap: (Int) -> Unit = { uid ->
    if (settings.hapticsEnabled) {
      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    onPawnTap(uid)
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(FeltDeep, FeltMid, Color(0xFF0A1D18))
        )
      )
      .statusBarsPadding()
      .navigationBarsPadding(),
  ) {
    val isWideLayout = maxWidth > maxHeight && maxWidth >= 620.dp

    if (isWideLayout) {
      // Tablet / Landscape split layout
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        ) {
          LudoBoardView(
            pawns = gameState.pawns,
            movablePawnUids = gameState.movablePawnUids,
            captureFlashCoord = gameState.captureFlashCoord,
            onPawnTap = handlePawnTap,
            modifier = Modifier.fillMaxHeight(0.95f),
          )
        }

        Column(
          modifier = Modifier
            .width(330.dp)
            .fillMaxHeight(),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          GameTopBar(
            soundEnabled = settings.soundEnabled,
            onBackClick = {
              if (gameState.phase == TurnPhase.GAME_OVER) onExitToLobby() else showExitConfirm = true
            },
            onRestartClick = onRestartMatch,
            onToggleSound = onToggleSound,
            onRulesClick = { showRules = true },
          )

          PlayerCardsGrid(gameState = gameState)

          TurnBannerStrip(bannerMessage = gameState.bannerMessage)

          DiceDock(
            gameState = gameState,
            onRollDice = handleDiceRoll,
          )
        }
      }
    } else {
      // Portrait Handheld layout
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 560.dp)
          .align(Alignment.Center)
          .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        GameTopBar(
          soundEnabled = settings.soundEnabled,
          onBackClick = {
            if (gameState.phase == TurnPhase.GAME_OVER) onExitToLobby() else showExitConfirm = true
          },
          onRestartClick = onRestartMatch,
          onToggleSound = onToggleSound,
          onRulesClick = { showRules = true },
        )

        // Top Player Row (Red & Green)
        PlayerPairRow(
          leftColor = PlayerColor.RED,
          rightColor = PlayerColor.GREEN,
          gameState = gameState,
        )

        // Center 15x15 Ludo Board with floating event banner
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f, fill = false)
            .padding(vertical = 4.dp),
        ) {
          LudoBoardView(
            pawns = gameState.pawns,
            movablePawnUids = gameState.movablePawnUids,
            captureFlashCoord = gameState.captureFlashCoord,
            onPawnTap = handlePawnTap,
            modifier = Modifier.fillMaxWidth(),
          )

          androidx.compose.animation.AnimatedVisibility(
            visible = gameState.bannerMessage != null && gameState.phase != TurnPhase.GAME_OVER,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
          ) {
            gameState.bannerMessage?.let { msg ->
              Surface(
                color = Color(0xE618120B),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                  .border(1.5.dp, GoldRoyal, RoundedCornerShape(50)),
              ) {
                Text(
                  text = msg,
                  style = MaterialTheme.typography.labelLarge,
                  color = GoldRoyal,
                  modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                )
              }
            }
          }
        }

        // Bottom Player Row (Blue & Yellow)
        PlayerPairRow(
          leftColor = PlayerColor.BLUE,
          rightColor = PlayerColor.YELLOW,
          gameState = gameState,
        )

        // Tactile Dice Dock
        DiceDock(
          gameState = gameState,
          onRollDice = handleDiceRoll,
        )
      }
    }
  }
}

@Composable
private fun GameTopBar(
  soundEnabled: Boolean,
  onBackClick: () -> Unit,
  onRestartClick: () -> Unit,
  onToggleSound: () -> Unit,
  onRulesClick: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    IconButton(
      onClick = onBackClick,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("game_back_button"),
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
        contentDescription = "Back to lobby",
        tint = TextOnDark,
      )
    }

    Text(
      text = "Royal Ludo",
      style = MaterialTheme.typography.headlineSmall,
      color = GoldRoyal,
      modifier = Modifier.weight(1f),
    )

    IconButton(
      onClick = onRestartClick,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("game_restart_button"),
    ) {
      Icon(
        imageVector = Icons.Filled.Replay,
        contentDescription = "Restart match",
        tint = TextOnDark,
      )
    }

    IconButton(
      onClick = onToggleSound,
      modifier = Modifier.minimumInteractiveComponentSize(),
    ) {
      Icon(
        imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
        contentDescription = if (soundEnabled) "Mute sound" else "Enable sound",
        tint = TextOnDark,
      )
    }

    IconButton(
      onClick = onRulesClick,
      modifier = Modifier.minimumInteractiveComponentSize(),
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
        contentDescription = "How to play",
        tint = GoldRoyal,
      )
    }
  }
}

@Composable
private fun PlayerPairRow(
  leftColor: PlayerColor,
  rightColor: PlayerColor,
  gameState: LudoGameState,
) {
  val leftPlayer = gameState.players.firstOrNull { it.color == leftColor }
  val rightPlayer = gameState.players.firstOrNull { it.color == rightColor }

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    if (leftPlayer != null) {
      PlayerCornerCard(
        player = leftPlayer,
        gameState = gameState,
        modifier = Modifier.weight(1f),
      )
    } else {
      Spacer(modifier = Modifier.weight(1f))
    }

    if (rightPlayer != null) {
      PlayerCornerCard(
        player = rightPlayer,
        gameState = gameState,
        modifier = Modifier.weight(1f),
      )
    } else {
      Spacer(modifier = Modifier.weight(1f))
    }
  }
}

@Composable
private fun PlayerCardsGrid(gameState: LudoGameState) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    PlayerPairRow(PlayerColor.RED, PlayerColor.GREEN, gameState)
    PlayerPairRow(PlayerColor.BLUE, PlayerColor.YELLOW, gameState)
  }
}

@Composable
private fun PlayerCornerCard(
  player: PlayerConfig,
  gameState: LudoGameState,
  modifier: Modifier = Modifier,
) {
  val isActive = gameState.currentPlayer.color == player.color &&
    gameState.phase != TurnPhase.GAME_OVER
  val palette = player.color.palette()
  val teamPawns = gameState.pawns.filter { it.color == player.color }

  Row(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .background(if (isActive) FeltCardElevated else FeltCard.copy(alpha = 0.72f))
      .border(
        width = if (isActive) 2.dp else 1.dp,
        color = if (isActive) GoldRoyal else palette.primary.copy(alpha = 0.35f),
        shape = RoundedCornerShape(14.dp),
      )
      .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(28.dp)
        .clip(CircleShape)
        .background(palette.primary),
    ) {
      Icon(
        imageVector = if (player.type == PlayerType.HUMAN) Icons.Filled.Person else Icons.Filled.SmartToy,
        contentDescription = null,
        tint = palette.onPrimary,
        modifier = Modifier.size(16.dp),
      )
    }

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = player.name,
        style = MaterialTheme.typography.labelLarge,
        color = if (isActive) TextOnDark else TextMutedOnDark,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(top = 3.dp),
      ) {
        teamPawns.forEach { pawn ->
          val dotColor = when {
            pawn.isFinished -> GoldRoyal
            !pawn.isInYard -> palette.primary
            else -> Color.White.copy(alpha = 0.22f)
          }
          Box(
            modifier = Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(dotColor),
          )
        }
      }
    }
  }
}

@Composable
private fun TurnBannerStrip(bannerMessage: String?) {
  AnimatedVisibility(visible = bannerMessage != null) {
    if (bannerMessage != null) {
      Surface(
        color = FeltCardElevated,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, GoldRoyal.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
      ) {
        Text(
          text = bannerMessage,
          style = MaterialTheme.typography.labelLarge,
          color = GoldRoyal,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
      }
    }
  }
}

@Composable
private fun DiceDock(
  gameState: LudoGameState,
  onRollDice: () -> Unit,
) {
  val current = gameState.currentPlayer
  val palette = current.color.palette()
  val canHumanRoll = gameState.phase == TurnPhase.WAITING_FOR_ROLL && current.type == PlayerType.HUMAN
  val isRolling = gameState.phase == TurnPhase.ROLLING_DICE

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = FeltCard,
    tonalElevation = 6.dp,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.5.dp, palette.primary.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(
            modifier = Modifier
              .size(10.dp)
              .clip(CircleShape)
              .background(palette.primary),
          )
          Text(
            text = current.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextOnDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = gameState.statusMessage,
          style = MaterialTheme.typography.bodyMedium,
          color = if (canHumanRoll) GoldRoyal else TextMutedOnDark,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.testTag("turn_status_text"),
        )
      }

      TactileDice(
        value = gameState.diceValue,
        isRolling = isRolling,
        canRoll = canHumanRoll,
        activeColor = current.color,
        onRoll = onRollDice,
      )
    }
  }
}
