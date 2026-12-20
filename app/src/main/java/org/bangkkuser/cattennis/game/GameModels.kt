package org.bangkkuser.cattennis.game

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import org.bangkkuser.cattennis.R

const val WORLD_W = 1000f
const val WORLD_H = 1800f
const val COURT_LEFT = 50f
const val COURT_RIGHT = 950f
const val COURT_TOP = 70f
const val COURT_BOTTOM = 1730f
const val COURT_W = COURT_RIGHT - COURT_LEFT
const val COURT_H = COURT_BOTTOM - COURT_TOP
const val NET_Y = 900f
const val BALL_RADIUS = 30f
const val RACKET_W = 170f
const val RACKET_H = 255f
const val RACKET_HEAD_OFFSET = 58f
const val RACKET_HIT_RADIUS = 100f
const val CAT_RACKET_HIT_RADIUS = 85f
const val CAT_Y = 260f
const val CAT_RACKET_Y = 420f
const val CAT2_Y = WORLD_H - CAT_Y
const val CAT2_RACKET_Y = WORLD_H - CAT_RACKET_Y
const val CAT_BASE_SIZE = 220f
const val CAT_HIT_RADIUS = 95f
const val MAX_BALL_SPEED_MULTIPLIER = 1.4f

enum class ScenarioId(
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    val outerColor: Color,
    val courtColor: Color,
) {
    CLAY(
        titleRes = R.string.scenario_clay,
        descriptionRes = R.string.scenario_clay_desc,
        outerColor = Color(0xFF6E3A22),
        courtColor = Color(0xFFC96A3B),
    ),
    GRASS(
        titleRes = R.string.scenario_grass,
        descriptionRes = R.string.scenario_grass_desc,
        outerColor = Color(0xFF1F4D27),
        courtColor = Color(0xFF3F9142),
    ),
    HARD(
        titleRes = R.string.scenario_hard,
        descriptionRes = R.string.scenario_hard_desc,
        outerColor = Color(0xFF0C2A4A),
        courtColor = Color(0xFF1F5FA8),
    ),
    NIGHT(
        titleRes = R.string.scenario_night,
        descriptionRes = R.string.scenario_night_desc,
        outerColor = Color(0xFF06051A),
        courtColor = Color(0xFF17113F),
    ),
}

enum class CatAccessory { NONE, BOW, STRIPES, VR_HEADSET, CROWN, ANTENNA }

enum class CatSpeech(@StringRes val textRes: Int) {
    READY(R.string.cat_speech_ready),
    GREAT_SHOT(R.string.cat_speech_great_shot),
    NICE_RETURN(R.string.cat_speech_nice_return),
    RALLY(R.string.cat_speech_rally),
    POINT_WON(R.string.cat_speech_point_won),
    POINT_LOST(R.string.cat_speech_point_lost),
    GOOD_GAME(R.string.cat_speech_good_game),
}

enum class RacketSkin(
    @StringRes val nameRes: Int,
    val fileName: String,
) {
    CLASSIC(R.string.racket_classic_name, "racket_classic.png"),
    LIME(R.string.racket_lime_name, "racket_lime.png"),
    SUNSET(R.string.racket_sunset_name, "racket_sunset.png"),
    CANDY(R.string.racket_candy_name, "racket_candy.png"),
    ROYAL(R.string.racket_royal_name, "racket_royal.png"),
    GOLD(R.string.racket_gold_name, "racket_gold.png"),
}

data class CatStats(
    val speed: Float,
    val precision: Float,
    val size: Float,
)

data class Cat(
    val id: String,
    @StringRes val nameRes: Int,
    @StringRes val taglineRes: Int,
    val tint: Color?,
    val accessory: CatAccessory,
    val stats: CatStats,
    val racketSkin: RacketSkin = RacketSkin.CLASSIC,
    val boss: Boolean = false,
    val bossUnlockIndex: Int? = null,
)

object Cats {
    val bolinha = Cat(
        id = "bolinha",
        nameRes = R.string.cat_bolinha_name,
        taglineRes = R.string.cat_bolinha_tagline,
        tint = null,
        accessory = CatAccessory.NONE,
        stats = CatStats(speed = 1.0f, precision = 0.85f, size = 1.0f),
        racketSkin = RacketSkin.CLASSIC,
    )
    val mimi = Cat(
        id = "mimi",
        nameRes = R.string.cat_mimi_name,
        taglineRes = R.string.cat_mimi_tagline,
        tint = Color(0xFFFFA8C8),
        accessory = CatAccessory.BOW,
        stats = CatStats(speed = 1.25f, precision = 0.65f, size = 0.88f),
        racketSkin = RacketSkin.CANDY,
    )
    val tigrao = Cat(
        id = "tigrao",
        nameRes = R.string.cat_tigrao_name,
        taglineRes = R.string.cat_tigrao_tagline,
        tint = Color(0xFFFFB067),
        accessory = CatAccessory.STRIPES,
        stats = CatStats(speed = 0.82f, precision = 0.95f, size = 1.22f),
        racketSkin = RacketSkin.SUNSET,
    )
    val luna = Cat(
        id = "luna",
        nameRes = R.string.cat_luna_name,
        taglineRes = R.string.cat_luna_tagline,
        tint = Color(0xFF9DB7FF),
        accessory = CatAccessory.VR_HEADSET,
        stats = CatStats(speed = 1.12f, precision = 1.15f, size = 0.86f),
        racketSkin = RacketSkin.ROYAL,
    )
    val nuvem = Cat(
        id = "nuvem",
        nameRes = R.string.cat_nuvem_name,
        taglineRes = R.string.cat_nuvem_tagline,
        tint = Color(0xFFBDE7FF),
        accessory = CatAccessory.NONE,
        stats = CatStats(speed = 0.9f, precision = 0.8f, size = 1.3f),
        racketSkin = RacketSkin.CLASSIC,
    )
    val zeca = Cat(
        id = "zeca",
        nameRes = R.string.cat_zeca_name,
        taglineRes = R.string.cat_zeca_tagline,
        tint = Color(0xFFC8F5C0),
        accessory = CatAccessory.STRIPES,
        stats = CatStats(speed = 1.05f, precision = 0.9f, size = 1.0f),
        racketSkin = RacketSkin.CLASSIC,
    )
    val byte = Cat(
        id = "byte",
        nameRes = R.string.cat_byte_name,
        taglineRes = R.string.cat_byte_tagline,
        tint = Color(0xFF8FF7E8),
        accessory = CatAccessory.ANTENNA,
        stats = CatStats(speed = 1.15f, precision = 0.9f, size = 0.95f),
        racketSkin = RacketSkin.LIME,
    )
    val fumaca = Cat(
        id = "fumaca",
        nameRes = R.string.cat_fumaca_name,
        taglineRes = R.string.cat_fumaca_tagline,
        tint = Color(0xFFB0B0B8),
        accessory = CatAccessory.NONE,
        stats = CatStats(speed = 1.35f, precision = 0.7f, size = 0.8f),
        racketSkin = RacketSkin.SUNSET,
    )
    val rei = Cat(
        id = "rei",
        nameRes = R.string.cat_rei_name,
        taglineRes = R.string.cat_rei_tagline,
        tint = Color(0xFFFFD45C),
        accessory = CatAccessory.CROWN,
        stats = CatStats(speed = 1.2f, precision = 1.2f, size = 1.05f),
        racketSkin = RacketSkin.GOLD,
        boss = true,
        bossUnlockIndex = 7,
    )
    val estrela = Cat(
        id = "estrela",
        nameRes = R.string.cat_estrela_name,
        taglineRes = R.string.cat_estrela_tagline,
        tint = Color(0xFFFFE89A),
        accessory = CatAccessory.CROWN,
        stats = CatStats(speed = 1.25f, precision = 1.25f, size = 1.08f),
        racketSkin = RacketSkin.GOLD,
        boss = true,
        bossUnlockIndex = 14,
    )

    val all: List<Cat> = listOf(bolinha, mimi, tigrao, luna, nuvem, zeca, byte, fumaca, rei, estrela)

    fun byId(id: String): Cat = all.firstOrNull { it.id == id } ?: bolinha
}

data class Level(
    val index: Int,
    @StringRes val nameRes: Int,
    val catId: String,
    val scenario: ScenarioId,
    val targetPoints: Int,
    val ballSpeed: Float,
    val catSpeed: Float,
    val catError: Float,
) {
    val number: Int get() = index + 1
    val cat: Cat get() = Cats.byId(catId)
}

object Levels {
    val all: List<Level> = listOf(
        Level(
            index = 0,
            nameRes = R.string.level_1_name,
            catId = "bolinha",
            scenario = ScenarioId.CLAY,
            targetPoints = 3,
            ballSpeed = 760f,
            catSpeed = 620f,
            catError = 0.40f,
        ),
        Level(
            index = 1,
            nameRes = R.string.level_2_name,
            catId = "bolinha",
            scenario = ScenarioId.GRASS,
            targetPoints = 3,
            ballSpeed = 820f,
            catSpeed = 690f,
            catError = 0.36f,
        ),
        Level(
            index = 2,
            nameRes = R.string.level_3_name,
            catId = "mimi",
            scenario = ScenarioId.HARD,
            targetPoints = 4,
            ballSpeed = 880f,
            catSpeed = 800f,
            catError = 0.26f,
        ),
        Level(
            index = 3,
            nameRes = R.string.level_4_name,
            catId = "luna",
            scenario = ScenarioId.NIGHT,
            targetPoints = 5,
            ballSpeed = 940f,
            catSpeed = 830f,
            catError = 0.38f,
        ),
        Level(
            index = 4,
            nameRes = R.string.level_5_name,
            catId = "tigrao",
            scenario = ScenarioId.CLAY,
            targetPoints = 5,
            ballSpeed = 920f,
            catSpeed = 700f,
            catError = 0.40f,
        ),
        Level(
            index = 5,
            nameRes = R.string.level_6_name,
            catId = "mimi",
            scenario = ScenarioId.NIGHT,
            targetPoints = 5,
            ballSpeed = 1000f,
            catSpeed = 900f,
            catError = 0.22f,
        ),
        Level(
            index = 6,
            nameRes = R.string.level_7_name,
            catId = "luna",
            scenario = ScenarioId.GRASS,
            targetPoints = 6,
            ballSpeed = 1060f,
            catSpeed = 940f,
            catError = 0.35f,
        ),
        Level(
            index = 7,
            nameRes = R.string.level_8_name,
            catId = "rei",
            scenario = ScenarioId.NIGHT,
            targetPoints = 7,
            ballSpeed = 1120f,
            catSpeed = 1050f,
            catError = 0.40f,
        ),
        Level(
            index = 8,
            nameRes = R.string.level_9_name,
            catId = "nuvem",
            scenario = ScenarioId.HARD,
            targetPoints = 5,
            ballSpeed = 1020f,
            catSpeed = 780f,
            catError = 0.36f,
        ),
        Level(
            index = 9,
            nameRes = R.string.level_10_name,
            catId = "zeca",
            scenario = ScenarioId.GRASS,
            targetPoints = 5,
            ballSpeed = 1060f,
            catSpeed = 860f,
            catError = 0.33f,
        ),
        Level(
            index = 10,
            nameRes = R.string.level_11_name,
            catId = "byte",
            scenario = ScenarioId.HARD,
            targetPoints = 6,
            ballSpeed = 1100f,
            catSpeed = 930f,
            catError = 0.32f,
        ),
        Level(
            index = 11,
            nameRes = R.string.level_12_name,
            catId = "fumaca",
            scenario = ScenarioId.NIGHT,
            targetPoints = 6,
            ballSpeed = 1140f,
            catSpeed = 1030f,
            catError = 0.24f,
        ),
        Level(
            index = 12,
            nameRes = R.string.level_13_name,
            catId = "luna",
            scenario = ScenarioId.NIGHT,
            targetPoints = 6,
            ballSpeed = 1110f,
            catSpeed = 1000f,
            catError = 0.34f,
        ),
        Level(
            index = 13,
            nameRes = R.string.level_14_name,
            catId = "tigrao",
            scenario = ScenarioId.CLAY,
            targetPoints = 6,
            ballSpeed = 1120f,
            catSpeed = 820f,
            catError = 0.38f,
        ),
        Level(
            index = 14,
            nameRes = R.string.level_15_name,
            catId = "estrela",
            scenario = ScenarioId.NIGHT,
            targetPoints = 7,
            ballSpeed = 1160f,
            catSpeed = 1100f,
            catError = 0.42f,
        ),
    )

    val lastIndex: Int get() = all.lastIndex
}

data class MatchConfig(
    val levelIndex: Int?,
    val cat: Cat,
    val scenario: ScenarioId,
    val targetPoints: Int,
    val ballSpeed: Float,
    val catSpeed: Float,
    val catError: Float,
    val cat2: Cat? = null,
    val cat2Speed: Float = catSpeed,
    val cat2Error: Float = catError,
    val playerRacketSkin: RacketSkin = RacketSkin.CLASSIC,
    val manualCat: Boolean = false,
    val demo: Boolean = false,
)

fun Level.toMatchConfig(
    scenarioOverride: ScenarioId?,
    racketSkin: RacketSkin = RacketSkin.CLASSIC,
): MatchConfig = MatchConfig(
    levelIndex = index,
    cat = cat,
    scenario = scenarioOverride ?: scenario,
    targetPoints = targetPoints,
    ballSpeed = ballSpeed,
    catSpeed = catSpeed,
    catError = catError,
    playerRacketSkin = racketSkin,
)

fun Cat.friendlyDifficulty(): Float = when (id) {
    "mimi" -> 1.05f
    "tigrao" -> 0.95f
    "luna" -> 1.15f
    "nuvem" -> 0.95f
    "zeca" -> 1.0f
    "byte" -> 1.05f
    "fumaca" -> 1.1f
    "rei" -> 1.3f
    "estrela" -> 1.3f
    else -> 0.95f
}

fun Cat.defaultFriendlyScenario(): ScenarioId = when (id) {
    "mimi" -> ScenarioId.HARD
    "tigrao" -> ScenarioId.CLAY
    "luna" -> ScenarioId.NIGHT
    "nuvem" -> ScenarioId.HARD
    "zeca" -> ScenarioId.GRASS
    "byte" -> ScenarioId.HARD
    "fumaca" -> ScenarioId.NIGHT
    "rei" -> ScenarioId.NIGHT
    "estrela" -> ScenarioId.NIGHT
    else -> ScenarioId.GRASS
}

fun Cat.friendlyError(): Float = when (id) {
    "mimi" -> 0.22f
    "tigrao" -> 0.38f
    "luna" -> 0.41f
    "nuvem" -> 0.36f
    "zeca" -> 0.33f
    "byte" -> 0.32f
    "fumaca" -> 0.24f
    "rei" -> 0.45f
    "estrela" -> 0.42f
    else -> 0.32f
}

fun Cat.toFriendlyMatchConfig(
    scenarioOverride: ScenarioId?,
    racketSkin: RacketSkin = RacketSkin.CLASSIC,
    targetPoints: Int = 5,
): MatchConfig {
    val difficulty = friendlyDifficulty()
    return MatchConfig(
        levelIndex = null,
        cat = this,
        scenario = scenarioOverride ?: defaultFriendlyScenario(),
        targetPoints = targetPoints,
        ballSpeed = 820f * difficulty,
        catSpeed = 720f * difficulty,
        catError = friendlyError(),
        playerRacketSkin = racketSkin,
    )
}

fun catVsCatMatchConfig(
    first: Cat,
    second: Cat,
    scenarioOverride: ScenarioId?,
    racketSkin: RacketSkin = RacketSkin.CLASSIC,
    targetPoints: Int = 5,
): MatchConfig {
    val averageDifficulty = (first.friendlyDifficulty() + second.friendlyDifficulty()) / 2f
    return MatchConfig(
        levelIndex = null,
        cat = first,
        scenario = scenarioOverride ?: first.defaultFriendlyScenario(),
        targetPoints = targetPoints,
        ballSpeed = 820f * averageDifficulty,
        catSpeed = 720f * first.friendlyDifficulty(),
        catError = first.friendlyError(),
        cat2 = second,
        cat2Speed = 720f * second.friendlyDifficulty(),
        cat2Error = second.friendlyError(),
        playerRacketSkin = racketSkin,
    )
}

fun demoMatchConfig(
    scenarioOverride: ScenarioId?,
    racketSkin: RacketSkin,
): MatchConfig = MatchConfig(
    levelIndex = null,
    cat = Cats.mimi,
    scenario = scenarioOverride ?: ScenarioId.HARD,
    targetPoints = 5,
    ballSpeed = 760f,
    catSpeed = 2200f,
    catError = 0f,
    playerRacketSkin = racketSkin,
    manualCat = true,
    demo = true,
)

fun Cat.isBossLocked(unlockedIndex: Int): Boolean = bossUnlockIndex?.let { unlockedIndex < it } == true
