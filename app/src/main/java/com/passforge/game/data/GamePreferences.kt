package com.passforge.game.data

import android.content.Context
import com.passforge.game.engine.GameSettings
import com.passforge.game.engine.GameStats
import com.passforge.game.engine.ThemeMode

data class SavedSession(
    val password: String,
    val unlockedCount: Int,
    val seed: Long,
    val elapsedSeconds: Int,
    val hintsRevealed: Set<Int>
)

class GamePreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSession(): SavedSession? {
        if (!prefs.contains(KEY_SEED)) return null
        val seed = prefs.getLong(KEY_SEED, System.currentTimeMillis())
        val password = prefs.getString(KEY_PASSWORD, "") ?: ""
        val unlocked = prefs.getInt(KEY_UNLOCKED, 1).coerceIn(1, 32)
        val elapsed = prefs.getInt(KEY_ELAPSED, 0).coerceAtLeast(0)
        val hintsRaw = prefs.getStringSet(KEY_HINTS, emptySet()) ?: emptySet()
        val hints = hintsRaw.mapNotNull { it.toIntOrNull() }.toSet()
        return SavedSession(password, unlocked, seed, elapsed, hints)
    }

    fun saveSession(
        password: String,
        unlockedCount: Int,
        seed: Long,
        elapsedSeconds: Int,
        hintsRevealed: Set<Int>
    ) {
        prefs.edit()
            .putString(KEY_PASSWORD, password)
            .putInt(KEY_UNLOCKED, unlockedCount)
            .putLong(KEY_SEED, seed)
            .putInt(KEY_ELAPSED, elapsedSeconds)
            .putStringSet(KEY_HINTS, hintsRevealed.map { it.toString() }.toSet())
            .apply()
    }

    fun loadStats(): GameStats {
        val wins = prefs.getInt(KEY_WINS, 0)
        val bestTime = if (prefs.contains(KEY_BEST_TIME)) prefs.getInt(KEY_BEST_TIME, 0) else null
        val bestRule = prefs.getInt(KEY_BEST_RULE, 1).coerceIn(1, 32)
        val fewestHints = if (prefs.contains(KEY_FEWEST_HINTS)) prefs.getInt(KEY_FEWEST_HINTS, 0) else null
        return GameStats(wins, bestTime, bestRule, fewestHints)
    }

    fun saveStats(stats: GameStats) {
        val editor = prefs.edit()
            .putInt(KEY_WINS, stats.gamesWon)
            .putInt(KEY_BEST_RULE, stats.bestRuleReached)
        if (stats.bestTimeSeconds != null) {
            editor.putInt(KEY_BEST_TIME, stats.bestTimeSeconds)
        }
        if (stats.fewestHintsOnWin != null) {
            editor.putInt(KEY_FEWEST_HINTS, stats.fewestHintsOnWin)
        }
        editor.apply()
    }

    fun loadSettings(): GameSettings {
        val themeName = prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name)
        val themeMode = ThemeMode.entries.firstOrNull { it.name == themeName } ?: ThemeMode.SYSTEM
        val sound = prefs.getBoolean(KEY_SOUND, true)
        val haptics = prefs.getBoolean(KEY_HAPTICS, true)
        return GameSettings(themeMode, sound, haptics)
    }

    fun saveSettings(settings: GameSettings) {
        prefs.edit()
            .putString(KEY_THEME, settings.themeMode.name)
            .putBoolean(KEY_SOUND, settings.soundEnabled)
            .putBoolean(KEY_HAPTICS, settings.hapticsEnabled)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "passforge_prefs"
        private const val KEY_SEED = "session_seed"
        private const val KEY_PASSWORD = "session_password"
        private const val KEY_UNLOCKED = "session_unlocked"
        private const val KEY_ELAPSED = "session_elapsed"
        private const val KEY_HINTS = "session_hints"
        private const val KEY_WINS = "stats_wins"
        private const val KEY_BEST_TIME = "stats_best_time"
        private const val KEY_BEST_RULE = "stats_best_rule"
        private const val KEY_FEWEST_HINTS = "stats_fewest_hints"
        private const val KEY_THEME = "settings_theme"
        private const val KEY_SOUND = "settings_sound"
        private const val KEY_HAPTICS = "settings_haptics"
    }
}
