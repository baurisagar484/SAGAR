package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.CareerStats
import com.example.domain.LudoSettings
import com.example.domain.PlayerColor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ludoDataStore by preferencesDataStore(name = "royal_ludo_prefs")

class LudoPreferencesRepository(private val context: Context) {

  private object Keys {
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    val AUTO_MOVE_SINGLE = booleanPreferencesKey("auto_move_single")
    val TOTAL_MATCHES = intPreferencesKey("total_matches")
    val RED_WINS = intPreferencesKey("red_wins")
    val GREEN_WINS = intPreferencesKey("green_wins")
    val YELLOW_WINS = intPreferencesKey("yellow_wins")
    val BLUE_WINS = intPreferencesKey("blue_wins")
  }

  val settingsFlow: Flow<LudoSettings> =
    context.ludoDataStore.data.map { prefs ->
      LudoSettings(
        soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
        hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
        autoMoveSingle = prefs[Keys.AUTO_MOVE_SINGLE] ?: true,
      )
    }

  val careerStatsFlow: Flow<CareerStats> =
    context.ludoDataStore.data.map { prefs ->
      CareerStats(
        totalMatches = prefs[Keys.TOTAL_MATCHES] ?: 0,
        redWins = prefs[Keys.RED_WINS] ?: 0,
        greenWins = prefs[Keys.GREEN_WINS] ?: 0,
        yellowWins = prefs[Keys.YELLOW_WINS] ?: 0,
        blueWins = prefs[Keys.BLUE_WINS] ?: 0,
      )
    }

  suspend fun setSoundEnabled(enabled: Boolean) {
    context.ludoDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
  }

  suspend fun setHapticsEnabled(enabled: Boolean) {
    context.ludoDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
  }

  suspend fun setAutoMoveSingle(enabled: Boolean) {
    context.ludoDataStore.edit { it[Keys.AUTO_MOVE_SINGLE] = enabled }
  }

  suspend fun recordWinner(winner: PlayerColor) {
    context.ludoDataStore.edit { prefs ->
      prefs[Keys.TOTAL_MATCHES] = (prefs[Keys.TOTAL_MATCHES] ?: 0) + 1
      val winKey = when (winner) {
        PlayerColor.RED -> Keys.RED_WINS
        PlayerColor.GREEN -> Keys.GREEN_WINS
        PlayerColor.YELLOW -> Keys.YELLOW_WINS
        PlayerColor.BLUE -> Keys.BLUE_WINS
      }
      prefs[winKey] = (prefs[winKey] ?: 0) + 1
    }
  }
}
