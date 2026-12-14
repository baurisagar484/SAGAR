package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RoyalBoardColorScheme = darkColorScheme(
  primary = GoldRoyal,
  onPrimary = Color(0xFF281A00),
  primaryContainer = FeltCardElevated,
  onPrimaryContainer = GoldRoyal,
  secondary = LudoGreenPrimary,
  onSecondary = Color.White,
  secondaryContainer = FeltCard,
  onSecondaryContainer = TextOnDark,
  tertiary = LudoRedPrimary,
  onTertiary = Color.White,
  background = FeltDeep,
  onBackground = TextOnDark,
  surface = FeltMid,
  onSurface = TextOnDark,
  surfaceVariant = FeltCard,
  onSurfaceVariant = TextMutedOnDark,
  outline = GoldMuted.copy(alpha = 0.45f),
)

@Composable
fun RoyalLudoTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = RoyalBoardColorScheme,
    typography = RoyalLudoTypography,
    content = content,
  )
}
