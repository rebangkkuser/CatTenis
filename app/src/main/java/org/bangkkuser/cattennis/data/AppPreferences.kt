package org.bangkkuser.cattennis.data

import android.content.Context
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.bangkkuser.cattennis.game.Levels
import org.bangkkuser.cattennis.game.RacketSkin
import org.bangkkuser.cattennis.game.ScenarioId

@Stable
class AppPreferences(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("cat_tennis_prefs", Context.MODE_PRIVATE)

    var soundEnabled by mutableStateOf(prefs.getBoolean(KEY_SOUND, true))
        private set

    var hapticsEnabled by mutableStateOf(prefs.getBoolean(KEY_HAPTICS, true))
        private set

    var unlockedIndex by mutableStateOf(
        prefs.getInt(KEY_UNLOCKED, 0).coerceIn(0, Levels.lastIndex),
    )
        private set

    var wonLevels by mutableStateOf(loadWonLevels())
        private set

    var scenarioOverride by mutableStateOf(loadScenarioOverride())
        private set

    var racketSkin by mutableStateOf(loadRacketSkin())
        private set

    fun updateSoundEnabled(value: Boolean) {
        soundEnabled = value
        prefs.edit().putBoolean(KEY_SOUND, value).apply()
    }

    fun updateHapticsEnabled(value: Boolean) {
        hapticsEnabled = value
        prefs.edit().putBoolean(KEY_HAPTICS, value).apply()
    }

    fun updateScenarioOverride(value: ScenarioId?) {
        scenarioOverride = value
        prefs.edit().putString(KEY_SCENARIO, value?.name.orEmpty()).apply()
    }

    fun updateRacketSkin(value: RacketSkin) {
        racketSkin = value
        prefs.edit().putString(KEY_RACKET, value.name).apply()
    }

    fun isLevelUnlocked(index: Int): Boolean = index <= unlockedIndex

    fun isLevelWon(index: Int): Boolean = index in wonLevels

    fun markLevelWon(index: Int) {
        val updatedWon = wonLevels + index
        val updatedUnlocked = maxOf(unlockedIndex, minOf(index + 1, Levels.lastIndex))
        wonLevels = updatedWon
        unlockedIndex = updatedUnlocked
        prefs.edit()
            .putStringSet(KEY_WON, updatedWon.map { it.toString() }.toSet())
            .putInt(KEY_UNLOCKED, updatedUnlocked)
            .apply()
    }

    fun resetProgress() {
        unlockedIndex = 0
        wonLevels = emptySet()
        prefs.edit()
            .remove(KEY_UNLOCKED)
            .remove(KEY_WON)
            .apply()
    }

    private fun loadWonLevels(): Set<Int> =
        prefs.getStringSet(KEY_WON, emptySet())
            .orEmpty()
            .mapNotNull { it.toIntOrNull() }
            .toSet()

    private fun loadScenarioOverride(): ScenarioId? {
        val raw = prefs.getString(KEY_SCENARIO, null) ?: return null
        return ScenarioId.entries.firstOrNull { it.name == raw }
    }

    private fun loadRacketSkin(): RacketSkin {
        val raw = prefs.getString(KEY_RACKET, null) ?: return RacketSkin.CLASSIC
        return RacketSkin.entries.firstOrNull { it.name == raw } ?: RacketSkin.CLASSIC
    }

    private companion object {
        const val KEY_SOUND = "sound_enabled"
        const val KEY_HAPTICS = "haptics_enabled"
        const val KEY_UNLOCKED = "unlocked_index"
        const val KEY_WON = "won_levels"
        const val KEY_SCENARIO = "scenario_override"
        const val KEY_RACKET = "racket_skin"
    }
}
