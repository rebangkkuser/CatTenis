package org.bangkkuser.cattennis

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import org.bangkkuser.cattennis.audio.SoundManager
import org.bangkkuser.cattennis.data.AppPreferences
import org.bangkkuser.cattennis.game.Cat
import org.bangkkuser.cattennis.game.Level
import org.bangkkuser.cattennis.game.Levels
import org.bangkkuser.cattennis.game.MatchConfig
import org.bangkkuser.cattennis.game.catVsCatMatchConfig
import org.bangkkuser.cattennis.game.demoMatchConfig
import org.bangkkuser.cattennis.game.toFriendlyMatchConfig
import org.bangkkuser.cattennis.game.toMatchConfig
import org.bangkkuser.cattennis.ui.LocalGameAssets
import org.bangkkuser.cattennis.ui.LocalPrefs
import org.bangkkuser.cattennis.ui.LocalSound
import org.bangkkuser.cattennis.ui.screens.AboutScreen
import org.bangkkuser.cattennis.ui.screens.CatVsCatScreen
import org.bangkkuser.cattennis.ui.screens.CatsScreen
import org.bangkkuser.cattennis.ui.screens.GameScreen
import org.bangkkuser.cattennis.ui.screens.HomeScreen
import org.bangkkuser.cattennis.ui.screens.LevelsScreen
import org.bangkkuser.cattennis.ui.screens.RacketsScreen
import org.bangkkuser.cattennis.ui.screens.ScenariosScreen
import org.bangkkuser.cattennis.ui.screens.SettingsScreen

private sealed interface AppScreen {
    data object Home : AppScreen
    data object Levels : AppScreen
    data object Cats : AppScreen
    data object CatVsCat : AppScreen
    data object Scenarios : AppScreen
    data object Rackets : AppScreen
    data object Settings : AppScreen
    data object About : AppScreen
    data class Game(val config: MatchConfig, val returnTo: AppScreen) : AppScreen
}

private fun AppScreen.routeName(): String = when (this) {
    AppScreen.Home -> "home"
    AppScreen.Levels -> "levels"
    AppScreen.Cats -> "cats"
    AppScreen.CatVsCat -> "cat_vs_cat"
    AppScreen.Scenarios -> "scenarios"
    AppScreen.Rackets -> "rackets"
    AppScreen.Settings -> "settings"
    AppScreen.About -> "about"
    is AppScreen.Game -> "home"
}

private fun screenForRoute(route: String): AppScreen = when (route) {
    "levels" -> AppScreen.Levels
    "cats" -> AppScreen.Cats
    "cat_vs_cat" -> AppScreen.CatVsCat
    "scenarios" -> AppScreen.Scenarios
    "rackets" -> AppScreen.Rackets
    "settings" -> AppScreen.Settings
    "about" -> AppScreen.About
    else -> AppScreen.Home
}

@Composable
fun CatTennisApp(assets: GameAssets) {
    val context = LocalContext.current
    val prefs = remember(context) { AppPreferences(context) }
    val sound = remember(context) { SoundManager(context) }

    DisposableEffect(sound) {
        onDispose { sound.release() }
    }

    var savedRoute by rememberSaveable { mutableStateOf("home") }
    var screen by remember { mutableStateOf(screenForRoute(savedRoute)) }

    fun navigate(target: AppScreen) {
        screen = target
        savedRoute = target.routeName()
    }

    CompositionLocalProvider(
        LocalGameAssets provides assets,
        LocalSound provides sound,
        LocalPrefs provides prefs,
    ) {
        BackHandler(
            enabled = screen != AppScreen.Home && screen !is AppScreen.Game,
        ) {
            navigate(AppScreen.Home)
        }

        when (val current = screen) {
            AppScreen.Home -> HomeScreen(
                prefs = prefs,
                onContinue = {
                    val level = Levels.all[prefs.unlockedIndex.coerceIn(0, Levels.lastIndex)]
                    navigate(
                        AppScreen.Game(
                            config = level.toMatchConfig(prefs.scenarioOverride, prefs.racketSkin),
                            returnTo = AppScreen.Home,
                        ),
                    )
                },
                onOpenLevels = { navigate(AppScreen.Levels) },
                onOpenCats = { navigate(AppScreen.Cats) },
                onOpenScenarios = { navigate(AppScreen.Scenarios) },
                onOpenRackets = { navigate(AppScreen.Rackets) },
                onOpenSettings = { navigate(AppScreen.Settings) },
                onOpenAbout = { navigate(AppScreen.About) },
                onOpenCatVsCat = { navigate(AppScreen.CatVsCat) },
                onOpenDemo = {
                    navigate(
                        AppScreen.Game(
                            config = demoMatchConfig(prefs.scenarioOverride, prefs.racketSkin),
                            returnTo = AppScreen.Home,
                        ),
                    )
                },
            )

            AppScreen.Levels -> LevelsScreen(
                prefs = prefs,
                onBack = { navigate(AppScreen.Home) },
                onPlayLevel = { level: Level ->
                    navigate(
                        AppScreen.Game(
                            config = level.toMatchConfig(prefs.scenarioOverride, prefs.racketSkin),
                            returnTo = AppScreen.Levels,
                        ),
                    )
                },
            )

            AppScreen.Cats -> CatsScreen(
                prefs = prefs,
                onBack = { navigate(AppScreen.Home) },
                onChallenge = { cat: Cat ->
                    navigate(
                        AppScreen.Game(
                            config = cat.toFriendlyMatchConfig(
                                scenarioOverride = prefs.scenarioOverride,
                                racketSkin = prefs.racketSkin,
                                targetPoints = prefs.friendlyPoints,
                            ),
                            returnTo = AppScreen.Cats,
                        ),
                    )
                },
            )

            AppScreen.CatVsCat -> CatVsCatScreen(
                prefs = prefs,
                onBack = { navigate(AppScreen.Home) },
                onStart = { first, second, points ->
                    navigate(
                        AppScreen.Game(
                            config = catVsCatMatchConfig(
                                first = first,
                                second = second,
                                scenarioOverride = prefs.scenarioOverride,
                                racketSkin = prefs.racketSkin,
                                targetPoints = points,
                            ),
                            returnTo = AppScreen.CatVsCat,
                        ),
                    )
                },
            )

            AppScreen.Scenarios -> ScenariosScreen(
                prefs = prefs,
                onBack = { navigate(AppScreen.Home) },
            )

            AppScreen.Rackets -> RacketsScreen(
                prefs = prefs,
                onBack = { navigate(AppScreen.Home) },
            )

            AppScreen.Settings -> SettingsScreen(
                prefs = prefs,
                onBack = { navigate(AppScreen.Home) },
            )

            AppScreen.About -> AboutScreen(
                onBack = { navigate(AppScreen.Home) },
            )

            is AppScreen.Game -> {
                val config = current.config
                val nextLevel = config.levelIndex?.let { index ->
                    Levels.all.getOrNull(index + 1)
                }
                val onNextLevel: (() -> Unit)? = nextLevel?.let { next ->
                    {
                        navigate(
                            AppScreen.Game(
                                config = next.toMatchConfig(prefs.scenarioOverride, prefs.racketSkin),
                                returnTo = current.returnTo,
                            ),
                        )
                    }
                }
                GameScreen(
                    config = config,
                    onExit = { navigate(current.returnTo) },
                    onNextLevel = onNextLevel,
                    onWinLevel = { index -> prefs.markLevelWon(index) },
                )
            }
        }
    }
}
