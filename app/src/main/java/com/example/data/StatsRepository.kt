package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.Difficulty
import com.example.model.GameStats

/** Lưu trữ thống kê thắng/thua/hòa theo từng độ khó hoàn toàn offline bằng SharedPreferences. */
interface StatsRepository {
  fun loadAllStats(): Map<Difficulty, GameStats>

  fun recordWin(difficulty: Difficulty): Map<Difficulty, GameStats>

  fun recordLoss(difficulty: Difficulty): Map<Difficulty, GameStats>

  fun recordDraw(difficulty: Difficulty): Map<Difficulty, GameStats>

  fun resetAll(): Map<Difficulty, GameStats>
}

class SharedPrefsStatsRepository(context: Context) : StatsRepository {
  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  override fun loadAllStats(): Map<Difficulty, GameStats> =
    Difficulty.entries.associateWith { difficulty ->
      GameStats(
        wins = prefs.getInt(key(difficulty, SUFFIX_WINS), 0),
        losses = prefs.getInt(key(difficulty, SUFFIX_LOSSES), 0),
        draws = prefs.getInt(key(difficulty, SUFFIX_DRAWS), 0),
      )
    }

  override fun recordWin(difficulty: Difficulty): Map<Difficulty, GameStats> {
    increment(key(difficulty, SUFFIX_WINS))
    return loadAllStats()
  }

  override fun recordLoss(difficulty: Difficulty): Map<Difficulty, GameStats> {
    increment(key(difficulty, SUFFIX_LOSSES))
    return loadAllStats()
  }

  override fun recordDraw(difficulty: Difficulty): Map<Difficulty, GameStats> {
    increment(key(difficulty, SUFFIX_DRAWS))
    return loadAllStats()
  }

  override fun resetAll(): Map<Difficulty, GameStats> {
    prefs.edit().clear().apply()
    return loadAllStats()
  }

  private fun increment(prefKey: String) {
    val current = prefs.getInt(prefKey, 0)
    prefs.edit().putInt(prefKey, current + 1).apply()
  }

  private fun key(difficulty: Difficulty, suffix: String): String =
    "stats_${difficulty.storageKey}_$suffix"

  companion object {
    private const val PREFS_NAME = "co_caro_ai_stats"
    private const val SUFFIX_WINS = "wins"
    private const val SUFFIX_LOSSES = "losses"
    private const val SUFFIX_DRAWS = "draws"
  }
}
