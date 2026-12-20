package org.bangkkuser.cattennis

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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

@Composable
fun CatTennisApp(assets: GameAssets) {
    val context = LocalContext.current
    val prefs = remember(context) { AppPreferences(context) }
    val sound = remember(context) { SoundManager(context) }

    DisposableEffect(sound) {
        onDispose { sound.release() }
    }

    var screen by remember { mutableStateOf<AppScreen>(AppScreen.Home) }

    CompositionLocalProvider(
        LocalGameAssets provides assets,
        LocalSound provides sound,
        LocalPrefs provides prefs,
    ) {
        BackHandler(
            enabled = screen != AppScreen.Home && screen !is AppScreen.Game,
        ) {
            screen = AppScreen.Home
        }

        when (val current = screen) {
            AppScreen.Home -> HomeScreen(
                prefs = prefs,
                onContinue = {
                    val level = Levels.all[prefs.unlockedIndex.coerceIn(0, Levels.lastIndex)]
                    screen = AppScreen.Game(
                        config = level.toMatchConfig(prefs.scenarioOverride, prefs.racketSkin),
                        returnTo = AppScreen.Home,
                    )
                },
                onOpenLevels = { screen = AppScreen.Levels },
                onOpenCats = { screen = AppScreen.Cats },
                onOpenScenarios = { screen = AppScreen.Scenarios },
                onOpenRackets = { screen = AppScreen.Rackets },
                onOpenSettings = { screen = AppScreen.Settings },
                onOpenAbout = { screen = AppScreen.About },
                onOpenCatVsCat = { screen = AppScreen.CatVsCat },
                onOpenDemo = {
                    screen = AppScreen.Game(
                        config = demoMatchConfig(prefs.scenarioOverride, prefs.racketSkin),
                        returnTo = AppScreen.Home,
                    )
                },
            )

            AppScreen.Levels -> LevelsScreen(
                prefs = prefs,
                onBack = { screen = AppScreen.Home },
                onPlayLevel = { level: Level ->
                    screen = AppScreen.Game(
                        config = level.toMatchConfig(prefs.scenarioOverride, prefs.racketSkin),
                        returnTo = AppScreen.Levels,
                    )
                },
            )

            AppScreen.Cats -> CatsScreen(
                prefs = prefs,
                onBack = { screen = AppScreen.Home },
                onChallenge = { cat: Cat ->
                    screen = AppScreen.Game(
                        config = cat.toFriendlyMatchConfig(
                            scenarioOverride = prefs.scenarioOverride,
                            racketSkin = prefs.racketSkin,
                            targetPoints = prefs.friendlyPoints,
                        ),
                        returnTo = AppScreen.Cats,
                    )
                },
            )

            AppScreen.CatVsCat -> CatVsCatScreen(
                prefs = prefs,
                onBack = { screen = AppScreen.Home },
                onStart = { first, second, points ->
                    screen = AppScreen.Game(
                        config = catVsCatMatchConfig(
                            first = first,
                            second = second,
                            scenarioOverride = prefs.scenarioOverride,
                            racketSkin = prefs.racketSkin,
                            targetPoints = points,
                        ),
                        returnTo = AppScreen.CatVsCat,
                    )
                },
            )

            AppScreen.Scenarios -> ScenariosScreen(
                prefs = prefs,
                onBack = { screen = AppScreen.Home },
            )

            AppScreen.Rackets -> RacketsScreen(
                prefs = prefs,
                onBack = { screen = AppScreen.Home },
            )

            AppScreen.Settings -> SettingsScreen(
                prefs = prefs,
                onBack = { screen = AppScreen.Home },
            )

            AppScreen.About -> AboutScreen(
                onBack = { screen = AppScreen.Home },
            )

            is AppScreen.Game -> {
                val config = current.config
                val nextLevel = config.levelIndex?.let { index ->
                    Levels.all.getOrNull(index + 1)
                }
                val onNextLevel: (() -> Unit)? = nextLevel?.let { next ->
                    {
                        screen = AppScreen.Game(
                            config = next.toMatchConfig(prefs.scenarioOverride, prefs.racketSkin),
                            returnTo = current.returnTo,
                        )
                    }
                }
                GameScreen(
                    config = config,
                    onExit = { screen = current.returnTo },
                    onNextLevel = onNextLevel,
                    onWinLevel = { index -> prefs.markLevelWon(index) },
                )
            }
        }
    }
}
