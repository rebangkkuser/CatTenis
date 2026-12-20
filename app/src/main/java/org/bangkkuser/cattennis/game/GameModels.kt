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

enum class CatAccessory { NONE, BOW, STRIPES, SHADES, CROWN }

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
        accessory = CatAccessory.SHADES,
        stats = CatStats(speed = 1.12f, precision = 1.15f, size = 0.86f),
        racketSkin = RacketSkin.ROYAL,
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
    )

    val all: List<Cat> = listOf(bolinha, mimi, tigrao, luna, rei)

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

fun Cat.toFriendlyMatchConfig(
    scenarioOverride: ScenarioId?,
    racketSkin: RacketSkin = RacketSkin.CLASSIC,
): MatchConfig {
    val difficulty = when (id) {
        "mimi" -> 1.05f
        "tigrao" -> 0.95f
        "luna" -> 1.15f
        "rei" -> 1.3f
        else -> 0.95f
    }
    val defaultScenario = when (id) {
        "mimi" -> ScenarioId.HARD
        "tigrao" -> ScenarioId.CLAY
        "luna" -> ScenarioId.NIGHT
        "rei" -> ScenarioId.NIGHT
        else -> ScenarioId.GRASS
    }
    val friendlyError = when (id) {
        "mimi" -> 0.22f
        "tigrao" -> 0.38f
        "luna" -> 0.41f
        "rei" -> 0.45f
        else -> 0.32f
    }
    return MatchConfig(
        levelIndex = null,
        cat = this,
        scenario = scenarioOverride ?: defaultScenario,
        targetPoints = 5,
        ballSpeed = 820f * difficulty,
        catSpeed = 720f * difficulty,
        catError = friendlyError,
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

fun Cat.isBossLocked(unlockedIndex: Int): Boolean = boss && unlockedIndex < 7
