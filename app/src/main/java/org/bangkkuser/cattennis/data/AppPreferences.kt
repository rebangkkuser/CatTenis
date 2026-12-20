package org.bangkkuser.cattennis.data

import android.content.Context
import android.util.Xml
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.bangkkuser.cattennis.game.Levels
import org.bangkkuser.cattennis.game.RacketSkin
import org.bangkkuser.cattennis.game.ScenarioId
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader

@Stable
class AppPreferences(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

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

    var language by mutableStateOf(loadLanguage())
        private set

    var friendlyPoints by mutableStateOf(loadFriendlyPoints())
        private set

    var matchesPlayed by mutableStateOf(prefs.getInt(KEY_MATCHES, 0).coerceAtLeast(0))
        private set

    var matchesWon by mutableStateOf(prefs.getInt(KEY_WINS, 0).coerceAtLeast(0))
        private set

    var matchesLost by mutableStateOf(prefs.getInt(KEY_LOSSES, 0).coerceAtLeast(0))
        private set

    var pointsFor by mutableStateOf(prefs.getInt(KEY_POINTS_FOR, 0).coerceAtLeast(0))
        private set

    var pointsAgainst by mutableStateOf(prefs.getInt(KEY_POINTS_AGAINST, 0).coerceAtLeast(0))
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

    fun updateLanguage(value: String) {
        val canonical = canonicalLanguage(value) ?: LANGUAGE_AUTO
        language = canonical
        prefs.edit().putString(KEY_LANGUAGE, canonical).apply()
    }

    fun updateFriendlyPoints(value: Int) {
        val normalized = normalizeFriendlyPoints(value)
        friendlyPoints = normalized
        prefs.edit().putInt(KEY_FRIENDLY_POINTS, normalized).apply()
    }

    fun recordMatch(playerWon: Boolean, playerPoints: Int, catPoints: Int) {
        matchesPlayed += 1
        if (playerWon) matchesWon += 1 else matchesLost += 1
        pointsFor += playerPoints.coerceAtLeast(0)
        pointsAgainst += catPoints.coerceAtLeast(0)
        prefs.edit()
            .putInt(KEY_MATCHES, matchesPlayed)
            .putInt(KEY_WINS, matchesWon)
            .putInt(KEY_LOSSES, matchesLost)
            .putInt(KEY_POINTS_FOR, pointsFor)
            .putInt(KEY_POINTS_AGAINST, pointsAgainst)
            .apply()
    }

    fun resetStats() {
        matchesPlayed = 0
        matchesWon = 0
        matchesLost = 0
        pointsFor = 0
        pointsAgainst = 0
        prefs.edit()
            .remove(KEY_MATCHES)
            .remove(KEY_WINS)
            .remove(KEY_LOSSES)
            .remove(KEY_POINTS_FOR)
            .remove(KEY_POINTS_AGAINST)
            .apply()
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
        root.put("version", 2)
        root.put("soundEnabled", soundEnabled)
        root.put("hapticsEnabled", hapticsEnabled)
        root.put("unlockedIndex", unlockedIndex)
        root.put("wonLevels", JSONArray(wonLevels.sorted()))
        root.put("scenarioOverride", scenarioOverride?.name ?: JSONObject.NULL)
        root.put("racketSkin", racketSkin.name)
        root.put("language", language)
        root.put("friendlyPoints", friendlyPoints)
        root.put("matchesPlayed", matchesPlayed)
        root.put("matchesWon", matchesWon)
        root.put("matchesLost", matchesLost)
        root.put("pointsFor", pointsFor)
        root.put("pointsAgainst", pointsAgainst)
        return root.toString(2)
    }

    fun exportXml(): String = buildString {
        append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n")
        append("<cattennis version=\"2\">\n")
        append("  <soundEnabled>").append(soundEnabled).append("</soundEnabled>\n")
        append("  <hapticsEnabled>").append(hapticsEnabled).append("</hapticsEnabled>\n")
        append("  <unlockedIndex>").append(unlockedIndex).append("</unlockedIndex>\n")
        append("  <wonLevels>\n")
        for (level in wonLevels.sorted()) {
            append("    <level>").append(level).append("</level>\n")
        }
        append("  </wonLevels>\n")
        append("  <scenarioOverride>").append(scenarioOverride?.name.orEmpty()).append("</scenarioOverride>\n")
        append("  <racketSkin>").append(racketSkin.name).append("</racketSkin>\n")
        append("  <language>").append(language).append("</language>\n")
        append("  <friendlyPoints>").append(friendlyPoints).append("</friendlyPoints>\n")
        append("  <matchesPlayed>").append(matchesPlayed).append("</matchesPlayed>\n")
        append("  <matchesWon>").append(matchesWon).append("</matchesWon>\n")
        append("  <matchesLost>").append(matchesLost).append("</matchesLost>\n")
        append("  <pointsFor>").append(pointsFor).append("</pointsFor>\n")
        append("  <pointsAgainst>").append(pointsAgainst).append("</pointsAgainst>\n")
        append("</cattennis>\n")
    }

    fun importBackup(content: String) {
        val trimmed = content.trimStart('\uFEFF', ' ', '\t', '\n', '\r')
        when {
            trimmed.startsWith("{") -> importJson(trimmed)
            trimmed.startsWith("<") -> importXml(trimmed)
            else -> error("Unsupported backup format")
        }
    }

    fun importJson(json: String) {
        val root = JSONObject(json)
        require(root.optString("app", "CatTennis") == "CatTennis") {
            "Not a CatTennis backup"
        }

        val hasScenario = root.has("scenarioOverride")
        val scenario = if (hasScenario && !root.isNull("scenarioOverride")) {
            val raw = root.optString("scenarioOverride", "")
            ScenarioId.entries.firstOrNull { it.name == raw }
        } else {
            null
        }
        val newWon = if (root.has("wonLevels")) {
            root.optJSONArray("wonLevels")?.let { array ->
                buildSet {
                    for (index in 0 until array.length()) {
                        val level = array.optInt(index, -1)
                        if (level in 0..Levels.lastIndex) add(level)
                    }
                }
            } ?: wonLevels
        } else {
            null
        }
        val data = BackupData(
            soundEnabled = if (root.has("soundEnabled")) root.optBoolean("soundEnabled") else null,
            hapticsEnabled = if (root.has("hapticsEnabled")) root.optBoolean("hapticsEnabled") else null,
            unlockedIndex = if (root.has("unlockedIndex")) root.optInt("unlockedIndex") else null,
            wonLevels = newWon,
            hasScenarioOverride = hasScenario,
            scenarioOverride = scenario,
            racketSkin = if (root.has("racketSkin")) {
                val raw = root.optString("racketSkin", "")
                RacketSkin.entries.firstOrNull { it.name == raw } ?: RacketSkin.CLASSIC
            } else {
                null
            },
            language = if (root.has("language")) canonicalLanguage(root.optString("language")) else null,
            friendlyPoints = if (root.has("friendlyPoints")) {
                normalizeFriendlyPoints(root.optInt("friendlyPoints", friendlyPoints))
            } else {
                null
            },
            matchesPlayed = if (root.has("matchesPlayed")) {
                root.optInt("matchesPlayed", 0).coerceAtLeast(0)
            } else {
                null
            },
            matchesWon = if (root.has("matchesWon")) {
                root.optInt("matchesWon", 0).coerceAtLeast(0)
            } else {
                null
            },
            matchesLost = if (root.has("matchesLost")) {
                root.optInt("matchesLost", 0).coerceAtLeast(0)
            } else {
                null
            },
            pointsFor = if (root.has("pointsFor")) {
                root.optInt("pointsFor", 0).coerceAtLeast(0)
            } else {
                null
            },
            pointsAgainst = if (root.has("pointsAgainst")) {
                root.optInt("pointsAgainst", 0).coerceAtLeast(0)
            } else {
                null
            },
        )
        applyBackup(data)
    }

    fun importXml(xml: String) {
        val parser = Xml.newPullParser()
        parser.setInput(StringReader(xml))

        var rootSeen = false
        var sound: Boolean? = null
        var haptics: Boolean? = null
        var unlocked: Int? = null
        var won: Set<Int>? = null
        var hasScenario = false
        var scenario: ScenarioId? = null
        var racket: RacketSkin? = null
        var languageValue: String? = null
        var friendly: Int? = null
        var played: Int? = null
        var wins: Int? = null
        var losses: Int? = null
        var pf: Int? = null
        var pa: Int? = null

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "cattennis" -> rootSeen = true
                    "soundEnabled" -> sound = parser.nextText().trim().toBooleanStrictOrNull()
                    "hapticsEnabled" -> haptics = parser.nextText().trim().toBooleanStrictOrNull()
                    "unlockedIndex" -> unlocked = parser.nextText().trim().toIntOrNull()
                    "wonLevels" -> won = readWonLevels(parser)
                    "scenarioOverride" -> {
                        hasScenario = true
                        val raw = parser.nextText().trim()
                        scenario = ScenarioId.entries.firstOrNull { it.name == raw }
                    }
                    "racketSkin" -> {
                        val raw = parser.nextText().trim()
                        racket = RacketSkin.entries.firstOrNull { it.name == raw } ?: RacketSkin.CLASSIC
                    }
                    "language" -> languageValue = canonicalLanguage(parser.nextText().trim())
                    "friendlyPoints" -> {
                        friendly = parser.nextText().trim().toIntOrNull()
                            ?.let { normalizeFriendlyPoints(it) }
                    }
                    "matchesPlayed" -> played = parser.nextText().trim().toIntOrNull()?.coerceAtLeast(0)
                    "matchesWon" -> wins = parser.nextText().trim().toIntOrNull()?.coerceAtLeast(0)
                    "matchesLost" -> losses = parser.nextText().trim().toIntOrNull()?.coerceAtLeast(0)
                    "pointsFor" -> pf = parser.nextText().trim().toIntOrNull()?.coerceAtLeast(0)
                    "pointsAgainst" -> pa = parser.nextText().trim().toIntOrNull()?.coerceAtLeast(0)
                }
            }
            event = parser.next()
        }
        require(rootSeen) { "Not a CatTennis backup" }

        applyBackup(
            BackupData(
                soundEnabled = sound,
                hapticsEnabled = haptics,
                unlockedIndex = unlocked,
                wonLevels = won,
                hasScenarioOverride = hasScenario,
                scenarioOverride = scenario,
                racketSkin = racket,
                language = languageValue,
                friendlyPoints = friendly,
                matchesPlayed = played,
                matchesWon = wins,
                matchesLost = losses,
                pointsFor = pf,
                pointsAgainst = pa,
            ),
        )
    }

    private fun readWonLevels(parser: XmlPullParser): Set<Int> {
        val levels = mutableSetOf<Int>()
        while (true) {
            val event = parser.next()
            if (event == XmlPullParser.END_DOCUMENT) break
            if (event == XmlPullParser.END_TAG && parser.name == "wonLevels") break
            if (event == XmlPullParser.START_TAG && parser.name == "level") {
                val level = parser.nextText().trim().toIntOrNull()
                if (level != null && level in 0..Levels.lastIndex) levels.add(level)
            }
        }
        return levels
    }

    private fun applyBackup(data: BackupData) {
        val newSound = data.soundEnabled ?: soundEnabled
        val newHaptics = data.hapticsEnabled ?: hapticsEnabled
        val newScenario = if (data.hasScenarioOverride) data.scenarioOverride else scenarioOverride
        val newRacket = data.racketSkin ?: racketSkin
        val newLanguage = data.language ?: language
        val newFriendly = data.friendlyPoints ?: friendlyPoints
        val newWon = data.wonLevels ?: wonLevels
        var newUnlocked = (data.unlockedIndex ?: unlockedIndex)
            .coerceIn(0, Levels.lastIndex)
        val derivedUnlocked = ((newWon.maxOrNull() ?: -1) + 1).coerceAtMost(Levels.lastIndex)
        if (newUnlocked < derivedUnlocked) newUnlocked = derivedUnlocked
        val newPlayed = data.matchesPlayed ?: matchesPlayed
        val newWins = data.matchesWon ?: matchesWon
        val newLosses = data.matchesLost ?: matchesLost
        val newPointsFor = data.pointsFor ?: pointsFor
        val newPointsAgainst = data.pointsAgainst ?: pointsAgainst

        soundEnabled = newSound
        hapticsEnabled = newHaptics
        unlockedIndex = newUnlocked
        wonLevels = newWon
        scenarioOverride = newScenario
        racketSkin = newRacket
        language = newLanguage
        friendlyPoints = newFriendly
        matchesPlayed = newPlayed
        matchesWon = newWins
        matchesLost = newLosses
        pointsFor = newPointsFor
        pointsAgainst = newPointsAgainst

        prefs.edit()
            .putBoolean(KEY_SOUND, newSound)
            .putBoolean(KEY_HAPTICS, newHaptics)
            .putInt(KEY_UNLOCKED, newUnlocked)
            .putStringSet(KEY_WON, newWon.map { it.toString() }.toSet())
            .putString(KEY_SCENARIO, newScenario?.name.orEmpty())
            .putString(KEY_RACKET, newRacket.name)
            .putString(KEY_LANGUAGE, newLanguage)
            .putInt(KEY_FRIENDLY_POINTS, newFriendly)
            .putInt(KEY_MATCHES, newPlayed)
            .putInt(KEY_WINS, newWins)
            .putInt(KEY_LOSSES, newLosses)
            .putInt(KEY_POINTS_FOR, newPointsFor)
            .putInt(KEY_POINTS_AGAINST, newPointsAgainst)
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

    private fun loadLanguage(): String =
        canonicalLanguage(prefs.getString(KEY_LANGUAGE, LANGUAGE_AUTO)) ?: LANGUAGE_AUTO

    private fun loadFriendlyPoints(): Int =
        normalizeFriendlyPoints(prefs.getInt(KEY_FRIENDLY_POINTS, 5))

    private data class BackupData(
        val soundEnabled: Boolean? = null,
        val hapticsEnabled: Boolean? = null,
        val unlockedIndex: Int? = null,
        val wonLevels: Set<Int>? = null,
        val hasScenarioOverride: Boolean = false,
        val scenarioOverride: ScenarioId? = null,
        val racketSkin: RacketSkin? = null,
        val language: String? = null,
        val friendlyPoints: Int? = null,
        val matchesPlayed: Int? = null,
        val matchesWon: Int? = null,
        val matchesLost: Int? = null,
        val pointsFor: Int? = null,
        val pointsAgainst: Int? = null,
    )

    companion object {
        const val PREFS_NAME = "cat_tennis_prefs"
        const val KEY_LANGUAGE = "language"
        const val LANGUAGE_AUTO = "auto"
        const val LANGUAGE_EN = "en"
        const val LANGUAGE_PT_BR = "pt-BR"
        const val LANGUAGE_PT_PT = "pt-PT"
        val SUPPORTED_LANGUAGES = listOf(LANGUAGE_AUTO, LANGUAGE_EN, LANGUAGE_PT_BR, LANGUAGE_PT_PT)

        fun canonicalLanguage(raw: String?): String? = when (raw?.trim()?.lowercase()) {
            "auto" -> LANGUAGE_AUTO
            "en" -> LANGUAGE_EN
            "pt-br", "pt_br", "ptbr" -> LANGUAGE_PT_BR
            "pt-pt", "pt_pt", "ptpt" -> LANGUAGE_PT_PT
            else -> null
        }

        private fun normalizeFriendlyPoints(value: Int): Int =
            if (value in 1..15) value else 5

        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_UNLOCKED = "unlocked_index"
        private const val KEY_WON = "won_levels"
        private const val KEY_SCENARIO = "scenario_override"
        private const val KEY_RACKET = "racket_skin"
        private const val KEY_FRIENDLY_POINTS = "friendly_points"
        private const val KEY_MATCHES = "stats_matches"
        private const val KEY_WINS = "stats_wins"
        private const val KEY_LOSSES = "stats_losses"
        private const val KEY_POINTS_FOR = "stats_points_for"
        private const val KEY_POINTS_AGAINST = "stats_points_against"
    }
}
