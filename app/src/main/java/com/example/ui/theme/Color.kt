package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.domain.PlayerColor

// Royal Tabletop Palette (Warm Mahogany, Deep Felt Emerald, Ivory Cream & Antique Gold)
val FeltDeep = Color(0xFF0E2923)
val FeltMid = Color(0xFF143830)
val FeltCard = Color(0xFF1B453B)
val FeltCardElevated = Color(0xFF235448)

val WoodMahogany = Color(0xFF4A2518)
val WoodBorder = Color(0xFF2B130B)
val GoldRoyal = Color(0xFFF2C14E)
val GoldMuted = Color(0xFFD4A036)
val IvoryBoard = Color(0xFFFAF5E8)
val IvoryTile = Color(0xFFFFFDF7)
val TileStroke = Color(0xFFD9CDB8)
val TextOnDark = Color(0xFFFDF8ED)
val TextMutedOnDark = Color(0xFFBBD0C7)
val TextOnLight = Color(0xFF231814)

// Jewel-Toned Player Colors
val LudoRedPrimary = Color(0xFFD92B3A)
val LudoRedLight = Color(0xFFFFE5E8)
val LudoRedDark = Color(0xFF961522)

val LudoGreenPrimary = Color(0xFF159957)
val LudoGreenLight = Color(0xFFE0F7EA)
val LudoGreenDark = Color(0xFF0B6336)

val LudoYellowPrimary = Color(0xFFF0A500)
val LudoYellowLight = Color(0xFFFFF4D6)
val LudoYellowDark = Color(0xFFB37400)

val LudoBluePrimary = Color(0xFF1D6CE0)
val LudoBlueLight = Color(0xFFE2EEFF)
val LudoBlueDark = Color(0xFF0F4499)

data class PlayerPalette(
  val primary: Color,
  val lightTint: Color,
  val darkAccent: Color,
  val onPrimary: Color,
)

fun PlayerColor.palette(): PlayerPalette =
  when (this) {
    PlayerColor.RED -> PlayerPalette(
      primary = LudoRedPrimary,
      lightTint = LudoRedLight,
      darkAccent = LudoRedDark,
      onPrimary = Color.White,
    )
    PlayerColor.GREEN -> PlayerPalette(
      primary = LudoGreenPrimary,
      lightTint = LudoGreenLight,
      darkAccent = LudoGreenDark,
      onPrimary = Color.White,
    )
    PlayerColor.YELLOW -> PlayerPalette(
      primary = LudoYellowPrimary,
      lightTint = LudoYellowLight,
      darkAccent = LudoYellowDark,
      onPrimary = Color(0xFF261A00),
    )
    PlayerColor.BLUE -> PlayerPalette(
      primary = LudoBluePrimary,
      lightTint = LudoBlueLight,
      darkAccent = LudoBlueDark,
      onPrimary = Color.White,
    )
  }
