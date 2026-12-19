package org.bangkkuser.cattennis.data

import android.content.Context
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.bangkkuser.cattennis.game.Levels
import org.bangkkuser.cattennis.game.RacketSkin
import org.bangkkuser.cattennis.game.ScenarioId
import org.json.JSONArray
import org.json.JSONObject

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

    fun exportJson(): String {
        val root = JSONObject()
        root.put("app", "CatTennis")
        root.put("version", 1)
        root.put("soundEnabled", soundEnabled)
        root.put("hapticsEnabled", hapticsEnabled)
        root.put("unlockedIndex", unlockedIndex)
        root.put("wonLevels", JSONArray(wonLevels.sorted()))
        root.put("scenarioOverride", scenarioOverride?.name ?: JSONObject.NULL)
        root.put("racketSkin", racketSkin.name)
        return root.toString(2)
    }

    fun importJson(json: String) {
        val root = JSONObject(json)
        require(root.optString("app", "CatTennis") == "CatTennis") {
            "Not a CatTennis backup"
        }

        val newSound = root.optBoolean("soundEnabled", soundEnabled)
        val newHaptics = root.optBoolean("hapticsEnabled", hapticsEnabled)
        val newScenario = if (root.has("scenarioOverride")) {
            if (root.isNull("scenarioOverride")) {
                null
            } else {
                val raw = root.optString("scenarioOverride", "")
                ScenarioId.entries.firstOrNull { it.name == raw }
            }
        } else {
            scenarioOverride
        }
        val newRacket = if (root.has("racketSkin")) {
            val raw = root.optString("racketSkin", "")
            RacketSkin.entries.firstOrNull { it.name == raw } ?: RacketSkin.CLASSIC
        } else {
            racketSkin
        }
        val newWon = root.optJSONArray("wonLevels")?.let { array ->
            buildSet {
                for (index in 0 until array.length()) {
                    val level = array.optInt(index, -1)
                    if (level in 0..Levels.lastIndex) add(level)
                }
            }
        } ?: wonLevels
        var newUnlocked = root.optInt("unlockedIndex", unlockedIndex)
            .coerceIn(0, Levels.lastIndex)
        val derivedUnlocked = ((newWon.maxOrNull() ?: -1) + 1).coerceAtMost(Levels.lastIndex)
        if (newUnlocked < derivedUnlocked) newUnlocked = derivedUnlocked

        soundEnabled = newSound
        hapticsEnabled = newHaptics
        unlockedIndex = newUnlocked
        wonLevels = newWon
        scenarioOverride = newScenario
        racketSkin = newRacket

        prefs.edit()
            .putBoolean(KEY_SOUND, newSound)
            .putBoolean(KEY_HAPTICS, newHaptics)
            .putInt(KEY_UNLOCKED, newUnlocked)
            .putStringSet(KEY_WON, newWon.map { it.toString() }.toSet())
            .putString(KEY_SCENARIO, newScenario?.name.orEmpty())
            .putString(KEY_RACKET, newRacket.name)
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
