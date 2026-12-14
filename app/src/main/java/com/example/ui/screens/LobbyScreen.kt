package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CareerStats
import com.example.domain.LudoSettings
import com.example.domain.MatchPreset
import com.example.domain.PlayerColor
import com.example.domain.PlayerConfig
import com.example.domain.PlayerType
import com.example.ui.LobbyUiState
import com.example.ui.components.HowToPlayDialog
import com.example.ui.theme.FeltCard
import com.example.ui.theme.FeltCardElevated
import com.example.ui.theme.FeltDeep
import com.example.ui.theme.FeltMid
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.TextMutedOnDark
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.palette

@Composable
fun LobbyScreen(
  lobbyState: LobbyUiState,
  settings: LudoSettings,
  careerStats: CareerStats,
  hasActiveMatch: Boolean,
  onSelectPreset: (MatchPreset) -> Unit,
  onSelectPlayerCount: (Int) -> Unit,
  onToggleSlotType: (PlayerColor) -> Unit,
  onUpdatePlayerName: (PlayerColor, String) -> Unit,
  onStartMatch: () -> Unit,
  onResumeMatch: () -> Unit,
  onToggleSound: () -> Unit,
  onToggleHaptics: () -> Unit,
  onToggleAutoMove: () -> Unit,
  onShowRules: (Boolean) -> Unit,
) {
  if (lobbyState.showHowToPlay) {
    HowToPlayDialog(onDismiss = { onShowRules(false) })
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(FeltDeep, FeltMid, Color(0xFF0A1D18))
        )
      ),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp)
        .statusBarsPadding()
        .navigationBarsPadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Top Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displaySmall,
            color = GoldRoyal,
          )
          Text(
            text = stringResource(R.string.lobby_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextMutedOnDark,
          )
        }
        IconButton(
          onClick = onToggleSound,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("lobby_sound_toggle"),
        ) {
          Icon(
            imageVector = if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
            contentDescription = if (settings.soundEnabled) "Mute sound" else "Enable sound",
            tint = TextOnDark,
          )
        }
        IconButton(
          onClick = { onShowRules(true) },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("lobby_rules_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
            contentDescription = stringResource(R.string.how_to_play),
            tint = GoldRoyal,
          )
        }
      }

      // Hero Banner Card
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(168.dp)
          .clip(RoundedCornerShape(22.dp))
          .border(1.5.dp, GoldRoyal.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_ludo_banner),
          contentDescription = "Royal Ludo board illustration",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.horizontalGradient(
                colors = listOf(
                  Color(0xE60B211C),
                  Color(0x990B211C),
                  Color(0x330B211C),
                )
              )
            )
            .padding(16.dp),
        ) {
          Column(
            modifier = Modifier.align(Alignment.BottomStart),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = GoldRoyal,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = if (careerStats.totalMatches == 0) {
                  "Ready for your first crown"
                } else {
                  "${careerStats.totalMatches} matches completed"
                },
                style = MaterialTheme.typography.labelLarge,
                color = TextOnDark,
              )
            }

            // Win breakdown chips
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              PlayerColor.entries.forEach { color ->
                val wins = careerStats.winsFor(color)
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .size(8.dp)
                      .clip(CircleShape)
                      .background(color.palette().primary),
                  )
                  Spacer(modifier = Modifier.width(5.dp))
                  Text(
                    text = "$wins",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextOnDark,
                  )
                }
              }
            }
          }
        }
      }

      if (hasActiveMatch) {
        OutlinedButton(
          onClick = onResumeMatch,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("resume_match_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            tint = GoldRoyal,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.resume_match),
            style = MaterialTheme.typography.labelLarge,
            color = GoldRoyal,
          )
        }
      }

      // Game Mode & Player Count Card
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = FeltCard,
        tonalElevation = 4.dp,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Text(
            text = "Game Mode",
            style = MaterialTheme.typography.titleMedium,
            color = TextOnDark,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            ModeOptionCard(
              title = stringResource(R.string.mode_vs_computer),
              subtitle = "Solo vs Smart AI",
              icon = Icons.Filled.SmartToy,
              selected = lobbyState.preset == MatchPreset.VS_COMPUTER,
              onClick = { onSelectPreset(MatchPreset.VS_COMPUTER) },
              modifier = Modifier.weight(1f).testTag("mode_vs_computer"),
            )
            ModeOptionCard(
              title = stringResource(R.string.mode_pass_and_play),
              subtitle = "Friends on 1 device",
              icon = Icons.Filled.Groups,
              selected = lobbyState.preset == MatchPreset.PASS_AND_PLAY,
              onClick = { onSelectPreset(MatchPreset.PASS_AND_PLAY) },
              modifier = Modifier.weight(1f).testTag("mode_pass_and_play"),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Players",
              style = MaterialTheme.typography.titleMedium,
              color = TextOnDark,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(2, 3, 4).forEach { count ->
                val selected = lobbyState.playerCount == count
                FilterChip(
                  selected = selected,
                  onClick = { onSelectPlayerCount(count) },
                  label = {
                    Text(
                      text = "${count}P",
                      style = MaterialTheme.typography.labelLarge,
                    )
                  },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GoldRoyal,
                    selectedLabelColor = Color(0xFF281A00),
                    containerColor = FeltCardElevated,
                    labelColor = TextOnDark,
                  ),
                  modifier = Modifier.testTag("player_count_${count}"),
                )
              }
            }
          }
        }
      }

      // Player Lineup Cards
      val activeColors = lobbyState.activeColors()
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = FeltCard,
        tonalElevation = 4.dp,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Lineup & Names",
              style = MaterialTheme.typography.titleMedium,
              color = TextOnDark,
            )
            Text(
              text = "Tap badge for Human / Bot",
              style = MaterialTheme.typography.labelSmall,
              color = TextMutedOnDark,
            )
          }

          lobbyState.slots.forEach { slot ->
            val enabled = slot.color in activeColors
            PlayerSetupRow(
              config = slot,
              enabled = enabled,
              onToggleType = { onToggleSlotType(slot.color) },
              onNameChange = { onUpdatePlayerName(slot.color, it) },
            )
          }
        }
      }

      // Quick Preferences Strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = settings.hapticsEnabled,
          onClick = onToggleHaptics,
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.Vibration,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          label = { Text("Haptics", style = MaterialTheme.typography.labelMedium) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = FeltCardElevated,
            selectedLabelColor = GoldRoyal,
            selectedLeadingIconColor = GoldRoyal,
            containerColor = FeltCard,
            labelColor = TextMutedOnDark,
          ),
          modifier = Modifier.weight(1f),
        )
        FilterChip(
          selected = settings.autoMoveSingle,
          onClick = onToggleAutoMove,
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.Casino,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          label = { Text("Auto-Move 1", style = MaterialTheme.typography.labelMedium) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = FeltCardElevated,
            selectedLabelColor = GoldRoyal,
            selectedLeadingIconColor = GoldRoyal,
            containerColor = FeltCard,
            labelColor = TextMutedOnDark,
          ),
          modifier = Modifier.weight(1f),
        )
      }

      // Primary Start CTA
      Button(
        onClick = onStartMatch,
        colors = ButtonDefaults.buttonColors(
          containerColor = GoldRoyal,
          contentColor = Color(0xFF281A00),
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(56.dp)
          .testTag("start_match_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.PlayArrow,
          contentDescription = null,
          modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.start_match),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      }

      Spacer(modifier = Modifier.height(8.dp))
    }
  }
}

@Composable
private fun ModeOptionCard(
  title: String,
  subtitle: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(16.dp))
      .background(if (selected) FeltCardElevated else Color.Black.copy(alpha = 0.20f))
      .border(
        width = if (selected) 1.8.dp else 1.dp,
        color = if (selected) GoldRoyal else Color.White.copy(alpha = 0.10f),
        shape = RoundedCornerShape(16.dp),
      )
      .clickable(onClick = onClick)
      .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (selected) GoldRoyal else TextMutedOnDark,
      modifier = Modifier.size(22.dp),
    )
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = TextOnDark,
    )
    Text(
      text = subtitle,
      style = MaterialTheme.typography.labelSmall,
      color = TextMutedOnDark,
    )
  }
}

@Composable
private fun PlayerSetupRow(
  config: PlayerConfig,
  enabled: Boolean,
  onToggleType: () -> Unit,
  onNameChange: (String) -> Unit,
) {
  val palette = config.color.palette()
  val rowAlpha = if (enabled) 1f else 0.36f

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .background(FeltCardElevated.copy(alpha = if (enabled) 0.9f else 0.35f))
      .border(
        width = 1.dp,
        color = if (enabled) palette.primary.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.05f),
        shape = RoundedCornerShape(14.dp),
      )
      .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(
      modifier = Modifier
        .size(22.dp)
        .clip(CircleShape)
        .background(palette.primary.copy(alpha = rowAlpha))
        .border(2.dp, Color.White.copy(alpha = 0.85f * rowAlpha), CircleShape),
    )

    BasicTextField(
      value = config.name,
      onValueChange = { if (enabled) onNameChange(it) },
      enabled = enabled,
      singleLine = true,
      textStyle = MaterialTheme.typography.bodyLarge.copy(
        color = TextOnDark.copy(alpha = rowAlpha),
      ),
      cursorBrush = SolidColor(GoldRoyal),
      modifier = Modifier
        .weight(1f)
        .testTag("player_name_input_${config.color.name.lowercase()}"),
    )

    if (enabled) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(50))
          .background(if (config.type == PlayerType.HUMAN) palette.primary else FeltMid)
          .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
          .clickable(onClick = onToggleType)
          .padding(horizontal = 12.dp, vertical = 8.dp)
          .testTag("toggle_type_${config.color.name.lowercase()}"),
      ) {
        Icon(
          imageVector = if (config.type == PlayerType.HUMAN) Icons.Filled.Person else Icons.Filled.SmartToy,
          contentDescription = null,
          tint = if (config.type == PlayerType.HUMAN) palette.onPrimary else GoldRoyal,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = if (config.type == PlayerType.HUMAN) "Human" else "Bot",
          style = MaterialTheme.typography.labelMedium,
          color = if (config.type == PlayerType.HUMAN) palette.onPrimary else TextOnDark,
        )
      }
    } else {
      Text(
        text = "Off",
        style = MaterialTheme.typography.labelMedium,
        color = TextMutedOnDark.copy(alpha = 0.5f),
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      )
    }
  }
}
