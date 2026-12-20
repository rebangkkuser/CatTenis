package org.bangkkuser.cattennis.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.isActive
import org.bangkkuser.cattennis.R
import org.bangkkuser.cattennis.game.GameEngine
import org.bangkkuser.cattennis.game.GameUiState
import org.bangkkuser.cattennis.game.HapticKind
import org.bangkkuser.cattennis.game.Levels
import org.bangkkuser.cattennis.game.MatchConfig
import org.bangkkuser.cattennis.game.MatchPhase
import org.bangkkuser.cattennis.game.PointBanner
import org.bangkkuser.cattennis.game.WORLD_H
import org.bangkkuser.cattennis.game.WORLD_W
import org.bangkkuser.cattennis.game.Winner
import org.bangkkuser.cattennis.game.drawGame
import org.bangkkuser.cattennis.ui.LocalGameAssets
import org.bangkkuser.cattennis.ui.LocalPrefs
import org.bangkkuser.cattennis.ui.LocalSound
import org.bangkkuser.cattennis.ui.components.CatImage
import org.bangkkuser.cattennis.ui.components.rememberClick
import kotlin.math.min

@Composable
fun GameScreen(
    config: MatchConfig,
    onExit: () -> Unit,
    onNextLevel: (() -> Unit)?,
    onWinLevel: (Int) -> Unit,
) {
    val assets = LocalGameAssets.current
    val sound = LocalSound.current
    val prefs = LocalPrefs.current
    val haptic = LocalHapticFeedback.current

    var paused by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }

    val engine = remember(config, attempt) {
        GameEngine(
            config = config,
            onSound = { event -> sound.play(event, prefs.soundEnabled) },
            onHaptic = { kind ->
                if (prefs.hapticsEnabled) {
                    val feedback = if (kind == HapticKind.STRONG) {
                        HapticFeedbackType.LongPress
                    } else {
                        HapticFeedbackType.TextHandleMove
                    }
                    haptic.performHapticFeedback(feedback)
                }
            },
        )
    }

    val frameTick = remember { mutableLongStateOf(0L) }

    LaunchedEffect(engine, paused) {
        var lastFrame = withFrameNanos { it }
        while (isActive) {
            withFrameNanos { frameTime ->
                val dt = ((frameTime - lastFrame) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastFrame = frameTime
                if (!paused) {
                    engine.update(dt)
                    frameTick.longValue++
                }
            }
        }
    }

    val ui = engine.uiState
    val topSpeechText = ui.catSpeech?.let { stringResource(it.textRes) }
    val bottomSpeechText = ui.cat2Speech?.let { stringResource(it.textRes) }

    LaunchedEffect(ui.winner, config.levelIndex, engine) {
        val winner = ui.winner
        if (winner != null) {
            if (winner == Winner.PLAYER && config.levelIndex != null) {
                onWinLevel(config.levelIndex)
            }
            if (config.cat2 == null && !config.demo) {
                prefs.recordMatch(
                    playerWon = winner == Winner.PLAYER,
                    playerPoints = engine.playerScore,
                    catPoints = engine.catScore,
                )
            }
        }
    }

    BackHandler {
        when {
            paused -> paused = false
            ui.phase == MatchPhase.FINISHED -> onExit()
            else -> paused = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(config.scenario.outerColor),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(engine) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val scale = min(size.width / WORLD_W, size.height / WORLD_H)
                            val offsetX = (size.width - WORLD_W * scale) / 2f
                            val offsetY = (size.height - WORLD_H * scale) / 2f
                            for (change in event.changes) {
                                if (change.pressed) {
                                    engine.onPointer(
                                        worldX = (change.position.x - offsetX) / scale,
                                        worldY = (change.position.y - offsetY) / scale,
                                    )
                                    change.consume()
                                }
                            }
                        }
                    }
                },
        ) {
            frameTick.longValue
            drawGame(engine, assets, topSpeechText, bottomSpeechText)
        }

        GameHud(
            ui = ui,
            config = config,
            onPause = { paused = true },
        )

        if (paused && ui.phase != MatchPhase.FINISHED) {
            PauseDialog(
                onResume = { paused = false },
                onRestart = {
                    paused = false
                    attempt++
                },
                onExit = onExit,
            )
        }

        if (ui.phase == MatchPhase.FINISHED && ui.winner != null) {
            val canNext = ui.winner == Winner.PLAYER &&
                config.levelIndex != null &&
                config.levelIndex < Levels.lastIndex &&
                onNextLevel != null
            val campaignComplete = ui.winner == Winner.PLAYER &&
                config.levelIndex == Levels.lastIndex &&
                config.cat2 == null
            GameOverDialog(
                ui = ui,
                config = config,
                canNext = canNext,
                campaignComplete = campaignComplete,
                onNext = { onNextLevel?.invoke() },
                onRetry = { attempt++ },
                onExit = onExit,
            )
        }
    }
}

@Composable
private fun BoxScope.GameHud(
    ui: GameUiState,
    config: MatchConfig,
    onPause: () -> Unit,
) {
    val click = rememberClick()
    val secondCat = config.cat2
    val bottomLabel = if (secondCat != null) {
        stringResource(secondCat.nameRes)
    } else {
        stringResource(R.string.game_your_points)
    }
    val topLabel = if (secondCat != null) {
        stringResource(config.cat.nameRes)
    } else {
        stringResource(R.string.game_cat_points)
    }
    Box(modifier = Modifier.matchParentSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .systemBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Surface(
                modifier = Modifier.align(Alignment.TopCenter),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                tonalElevation = 3.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = bottomLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = ui.playerScore.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "–",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(R.string.game_target, ui.targetPoints),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = topLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = ui.catScore.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                }
            }

            IconButton(
                onClick = {
                    click()
                    onPause()
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(44.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        shape = CircleShape,
                    ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Pause,
                    contentDescription = stringResource(R.string.cd_pause),
                )
            }
        }

        val matchTitle = when {
            secondCat != null -> stringResource(R.string.cat_vs_cat_title)
            config.demo -> stringResource(R.string.game_demo_title)
            config.levelIndex != null -> {
                val level = Levels.all.getOrNull(config.levelIndex)
                if (level != null) stringResource(level.nameRes) else stringResource(R.string.game_friendly_title)
            }
            else -> stringResource(R.string.game_friendly_title)
        }
        val catName = stringResource(config.cat.nameRes)
        val subtitle = if (secondCat != null) {
            stringResource(
                R.string.game_cat_vs_cat_matchup,
                catName,
                stringResource(secondCat.nameRes),
            )
        } else {
            "$matchTitle · ${stringResource(R.string.game_vs, catName)}"
        }
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .systemBarsPadding()
                .padding(top = 72.dp),
            shape = RoundedCornerShape(14.dp),
            color = Color.Black.copy(alpha = 0.32f),
        ) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }

        if (ui.phase == MatchPhase.COUNTDOWN) {
            Surface(
                modifier = Modifier.align(Alignment.Center),
                shape = RoundedCornerShape(28.dp),
                color = Color.Black.copy(alpha = 0.38f),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.game_countdown_ready),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = ui.countdown?.toString().orEmpty(),
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Black,
                        fontSize = 96.sp,
                        color = Color(0xFFC6F06A),
                    )
                }
            }
        }

        if (ui.showGo && ui.phase == MatchPhase.PLAYING) {
            Surface(
                modifier = Modifier.align(Alignment.Center),
                shape = RoundedCornerShape(24.dp),
                color = Color.Black.copy(alpha = 0.32f),
            ) {
                Text(
                    text = stringResource(R.string.game_countdown_go),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFC6F06A),
                    modifier = Modifier.padding(horizontal = 30.dp, vertical = 12.dp),
                )
            }
        }

        if (ui.phase == MatchPhase.POINT_PAUSE && ui.banner != null) {
            val bannerText = if (secondCat != null) {
                val scorerName = stringResource(
                    if (ui.banner == PointBanner.PLAYER) secondCat.nameRes else config.cat.nameRes,
                )
                stringResource(R.string.game_point_for, scorerName)
            } else {
                when (ui.banner) {
                    PointBanner.PLAYER -> stringResource(R.string.game_point_player)
                    PointBanner.CAT -> stringResource(R.string.game_point_cat)
                    null -> ""
                }
            }
            Surface(
                modifier = Modifier.align(Alignment.Center),
                shape = RoundedCornerShape(22.dp),
                color = Color.Black.copy(alpha = 0.45f),
            ) {
                Text(
                    text = bannerText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                )
            }
        }

        if (ui.phase == MatchPhase.COUNTDOWN) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .systemBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color.Black.copy(alpha = 0.36f),
            ) {
                val hintRes = when {
                    secondCat != null -> R.string.game_cat_vs_cat_hint
                    config.demo -> R.string.game_demo_hint
                    else -> R.string.game_drag_hint
                }
                Text(
                    text = stringResource(hintRes),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun PauseDialog(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onExit: () -> Unit,
) {
    val click = rememberClick()
    Dialog(onDismissRequest = onResume) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.game_paused),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.game_paused_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = {
                        click()
                        onResume()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(stringResource(R.string.game_resume))
                }
                Spacer(Modifier.height(8.dp))
                FilledTonalButton(
                    onClick = {
                        click()
                        onRestart()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(stringResource(R.string.game_restart))
                }
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = {
                        click()
                        onExit()
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.game_quit))
                }
            }
        }
    }
}

@Composable
private fun GameOverDialog(
    ui: GameUiState,
    config: MatchConfig,
    canNext: Boolean,
    campaignComplete: Boolean,
    onNext: () -> Unit,
    onRetry: () -> Unit,
    onExit: () -> Unit,
) {
    val click = rememberClick()
    val playerWon = ui.winner == Winner.PLAYER
    val secondCat = config.cat2
    val catName = stringResource(config.cat.nameRes)
    val winnerCat = if (secondCat != null) {
        if (playerWon) secondCat else config.cat
    } else {
        config.cat
    }
    val winnerName = stringResource(winnerCat.nameRes)
    val title = when {
        campaignComplete -> stringResource(R.string.game_campaign_complete)
        secondCat != null -> stringResource(R.string.game_you_lose, winnerName)
        playerWon -> stringResource(R.string.game_you_win)
        else -> stringResource(R.string.game_you_lose, catName)
    }
    val exitLabel = when {
        secondCat != null -> stringResource(R.string.game_change_cats)
        config.levelIndex != null -> stringResource(R.string.game_back_to_levels)
        else -> stringResource(R.string.game_back_to_menu)
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 5.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CatImage(
                    cat = winnerCat,
                    modifier = Modifier.size(104.dp),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    color = if (campaignComplete || playerWon || secondCat != null) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    textAlign = TextAlign.Center,
                )
                if (campaignComplete) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.game_campaign_complete_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.game_final_score, ui.playerScore, ui.catScore),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Black,
                )
                if (playerWon && config.levelIndex != null && canNext) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.game_unlocked),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.height(18.dp))
                if (playerWon && canNext) {
                    Button(
                        onClick = {
                            click()
                            onNext()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.game_next_level),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    FilledTonalButton(
                        onClick = {
                            click()
                            onRetry()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(stringResource(R.string.game_retry))
                    }
                } else {
                    Button(
                        onClick = {
                            click()
                            onRetry()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.game_retry),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = {
                        click()
                        onExit()
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(exitLabel)
                }
            }
        }
    }
}
