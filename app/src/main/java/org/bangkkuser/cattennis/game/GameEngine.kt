package org.bangkkuser.cattennis.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import org.bangkkuser.cattennis.audio.SoundEvent
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

enum class MatchPhase { COUNTDOWN, PLAYING, POINT_PAUSE, FINISHED }
enum class Winner { PLAYER, CAT }
enum class PointBanner { PLAYER, CAT }
enum class HapticKind { LIGHT, STRONG }

data class GameUiState(
    val playerScore: Int = 0,
    val catScore: Int = 0,
    val phase: MatchPhase = MatchPhase.COUNTDOWN,
    val countdown: Int? = null,
    val showGo: Boolean = false,
    val banner: PointBanner? = null,
    val winner: Winner? = null,
    val targetPoints: Int = 0,
    val catSpeech: CatSpeech? = null,
    val cat2Speech: CatSpeech? = null,
)

class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val color: Color,
    val size: Float,
)

class GameEngine(
    val config: MatchConfig,
    private val onSound: (SoundEvent) -> Unit,
    private val onHaptic: (HapticKind) -> Unit,
) {
    var uiState by mutableStateOf(
        GameUiState(phase = MatchPhase.COUNTDOWN, countdown = 3, targetPoints = config.targetPoints),
    )
        private set

    var playerScore = 0
        private set
    var catScore = 0
        private set

    var time = 0f
    var ballX = WORLD_W / 2f
    var ballY = NET_Y
    var ballVx = 0f
    var ballVy = 0f
    var ballVisible = false
    var ballRotation = 0f

    var racketX = WORLD_W / 2f
    var racketY = 1480f
    var racketVx = 0f
    var racketTilt = 0f

    var catX = WORLD_W / 2f
    var catY = CAT_Y
    var catRacketY = CAT_RACKET_Y
    var catVx = 0f
    var catTilt = 0f

    var racketHitFlash = 0f
    var catHitFlash = 0f
    var catRacketHitFlash = 0f
    var bottomCatHitFlash = 0f
    var shakeTime = 0f
    var shakeStrength = 0f

    val trailX = FloatArray(TRAIL_LENGTH) { WORLD_W / 2f }
    val trailY = FloatArray(TRAIL_LENGTH) { NET_Y }
    val particles = mutableListOf<Particle>()

    private val random = Random(System.nanoTime())
    private var targetRacketX = WORLD_W / 2f
    private var targetRacketY = 1480f
    private var phaseTimer = 2.2f
    private var serveUp = false
    private var goTimer = 0f
    private var hitCooldown = 0f
    private var bounceCooldown = 0f
    private var meowCooldown = 0f
    private var catReactionTimer = 0f
    private var catTargetX = WORLD_W / 2f
    private var targetCatRacketY = CAT_RACKET_Y
    private var cat2ReactionTimer = 0f
    private var cat2TargetX = WORLD_W / 2f
    private var catSpeechTimer = 0f
    private var cat2SpeechTimer = 0f
    private var speechCooldown = 0f
    private var rallyHits = 0

    init {
        if (config.cat2 != null) {
            racketY = CAT2_RACKET_Y
            targetRacketY = CAT2_RACKET_Y
        }
    }

    fun update(dt: Float) {
        val step = dt.coerceIn(0f, 0.05f)
        if (step <= 0f) return

        time += step
        racketHitFlash = (racketHitFlash - step).coerceAtLeast(0f)
        catHitFlash = (catHitFlash - step).coerceAtLeast(0f)
        catRacketHitFlash = (catRacketHitFlash - step).coerceAtLeast(0f)
        bottomCatHitFlash = (bottomCatHitFlash - step).coerceAtLeast(0f)
        hitCooldown = (hitCooldown - step).coerceAtLeast(0f)
        bounceCooldown = (bounceCooldown - step).coerceAtLeast(0f)
        meowCooldown = (meowCooldown - step).coerceAtLeast(0f)
        speechCooldown = (speechCooldown - step).coerceAtLeast(0f)
        if (catSpeechTimer > 0f) {
            catSpeechTimer -= step
            if (catSpeechTimer <= 0f && uiState.catSpeech != null) {
                updateUi(catSpeech = null)
            }
        }
        if (cat2SpeechTimer > 0f) {
            cat2SpeechTimer -= step
            if (cat2SpeechTimer <= 0f && uiState.cat2Speech != null) {
                updateUi(cat2Speech = null)
            }
        }
        if (shakeTime > 0f) shakeTime = (shakeTime - step).coerceAtLeast(0f)

        if (goTimer > 0f) {
            goTimer -= step
            if (goTimer <= 0f && uiState.showGo) updateUi(showGo = false)
        }

        updateParticles(step)
        if (config.cat2 == null) {
            updateRacket(step)
        } else {
            updateBottomCatAI(step)
        }
        updateCat(step)

        when (uiState.phase) {
            MatchPhase.COUNTDOWN -> updateCountdown(step)
            MatchPhase.PLAYING -> {
                if (ballVisible) {
                    updateBall(step)
                    if (ballVisible) pushTrail()
                }
            }
            MatchPhase.POINT_PAUSE -> {
                phaseTimer -= step
                if (phaseTimer <= 0f) {
                    launchServe()
                    updateUi(phase = MatchPhase.PLAYING, banner = null)
                }
            }
            MatchPhase.FINISHED -> Unit
        }
    }

    fun movePlayerTarget(worldX: Float, worldY: Float) {
        if (uiState.phase == MatchPhase.FINISHED) return
        targetRacketX = worldX.coerceIn(
            COURT_LEFT + RACKET_W * 0.5f + 5f,
            COURT_RIGHT - RACKET_W * 0.5f - 5f,
        )
        targetRacketY = worldY.coerceIn(NET_Y + 160f, COURT_BOTTOM - 60f)
    }

    fun onPointer(worldX: Float, worldY: Float) {
        if (config.cat2 != null) return
        if (config.manualCat && worldY < NET_Y) {
            moveCatTarget(worldX, worldY)
        } else {
            movePlayerTarget(worldX, worldY)
        }
    }

    private fun moveCatTarget(worldX: Float, worldY: Float) {
        if (uiState.phase == MatchPhase.FINISHED) return
        val half = 110f * config.cat.stats.size + 10f
        catTargetX = worldX.coerceIn(COURT_LEFT + half, COURT_RIGHT - half)
        targetCatRacketY = worldY.coerceIn(
            COURT_TOP + RACKET_H * 0.5f,
            NET_Y - RACKET_H * 0.5f,
        )
    }

    private fun updateUi(
        phase: MatchPhase = uiState.phase,
        countdown: Int? = uiState.countdown,
        showGo: Boolean = uiState.showGo,
        banner: PointBanner? = uiState.banner,
        winner: Winner? = uiState.winner,
        catSpeech: CatSpeech? = uiState.catSpeech,
        cat2Speech: CatSpeech? = uiState.cat2Speech,
    ) {
        uiState = GameUiState(
            playerScore = playerScore,
            catScore = catScore,
            phase = phase,
            countdown = countdown,
            showGo = showGo,
            banner = banner,
            winner = winner,
            targetPoints = config.targetPoints,
            catSpeech = catSpeech,
            cat2Speech = cat2Speech,
        )
    }

    private fun catSay(speech: CatSpeech, duration: Float = 1.8f) {
        catSpeechTimer = duration
        if (uiState.catSpeech != speech) updateUi(catSpeech = speech)
    }

    private fun cat2Say(speech: CatSpeech, duration: Float = 1.8f) {
        cat2SpeechTimer = duration
        if (uiState.cat2Speech != speech) updateUi(cat2Speech = speech)
    }

    private fun registerRallyHit(hitterIsTopCat: Boolean) {
        rallyHits++
        if (uiState.phase != MatchPhase.PLAYING) return
        if (rallyHits == 8) {
            speechCooldown = 2.6f
            if (hitterIsTopCat && config.cat2 != null) {
                cat2Say(CatSpeech.RALLY, 1.9f)
            } else {
                catSay(CatSpeech.RALLY, 1.9f)
            }
            return
        }
        if (speechCooldown > 0f) return
        val praise = if (random.nextBoolean()) CatSpeech.GREAT_SHOT else CatSpeech.NICE_RETURN
        if (hitterIsTopCat) {
            if (config.cat2 == null) return
            cat2Say(praise, 1.7f)
        } else {
            catSay(praise, 1.7f)
        }
        speechCooldown = 3.2f
    }

    private fun updateCountdown(step: Float) {
        phaseTimer -= step
        if (phaseTimer <= 0f) {
            serveUp = false
            launchServe()
            updateUi(phase = MatchPhase.PLAYING, countdown = null, showGo = true, banner = null)
            goTimer = 0.55f
            speechCooldown = 1.0f
            catSay(CatSpeech.READY, 1.3f)
            return
        }
        val number = ceil(phaseTimer).toInt().coerceAtLeast(1)
        if (number != uiState.countdown) updateUi(countdown = number)
    }

    private fun updateRacket(step: Float) {
        val prevX = racketX
        val follow = 1f - exp(-20f * step)
        racketX += (targetRacketX - racketX) * follow
        racketY += (targetRacketY - racketY) * follow
        val rawVx = (racketX - prevX) / step
        racketVx += (rawVx - racketVx) * 0.5f
        racketTilt = (racketVx * 0.012f).coerceIn(-14f, 14f)
    }

    private fun updateBottomCatAI(step: Float) {
        val cat = config.cat2 ?: return
        val half = 110f * cat.stats.size
        val reactionInterval = (0.26f - 0.12f * cat.stats.precision).coerceAtLeast(0.07f)
        cat2ReactionTimer -= step
        if (cat2ReactionTimer <= 0f) {
            cat2ReactionTimer = reactionInterval
            val target = when {
                uiState.phase == MatchPhase.PLAYING && ballVisible && ballVy > 0f -> {
                    val predicted = predictBallXAtY(
                        ballX,
                        ballY,
                        ballVx,
                        ballVy,
                        CAT2_RACKET_Y - RACKET_HEAD_OFFSET,
                    )
                    val effectiveError = config.cat2Error / cat.stats.precision
                    val error = (random.nextFloat() * 2f - 1f) * effectiveError * 450f
                    predicted + error
                }
                uiState.phase == MatchPhase.PLAYING && ballVisible && ballVy < 0f -> {
                    WORLD_W / 2f + sin(time * 1.4f + 1.7f) * 50f
                }
                else -> WORLD_W / 2f
            }
            cat2TargetX = target.coerceIn(
                COURT_LEFT + half + 10f,
                COURT_RIGHT - half - 10f,
            )
        }

        val maxSpeed = config.cat2Speed * cat.stats.speed
        val prevX = racketX
        racketX += (cat2TargetX - racketX).coerceIn(-maxSpeed * step, maxSpeed * step)
        racketX = racketX.coerceIn(COURT_LEFT + half + 10f, COURT_RIGHT - half - 10f)
        racketY += (CAT2_RACKET_Y - racketY).coerceIn(-maxSpeed * step, maxSpeed * step)
        val rawVx = (racketX - prevX) / step
        racketVx += (rawVx - racketVx) * 0.5f
        racketTilt = (racketVx * 0.012f).coerceIn(-14f, 14f)
    }

    private fun updateCat(step: Float) {
        val cat = config.cat
        val half = 110f * cat.stats.size
        if (config.manualCat) {
            val maxSpeed = 2400f
            val prevX = catX
            catX += (catTargetX - catX).coerceIn(-maxSpeed * step, maxSpeed * step)
            catX = catX.coerceIn(COURT_LEFT + half + 10f, COURT_RIGHT - half - 10f)
            catRacketY += (targetCatRacketY - catRacketY)
                .coerceIn(-maxSpeed * step, maxSpeed * step)
            catRacketY = catRacketY.coerceIn(
                COURT_TOP + RACKET_H * 0.5f,
                NET_Y - RACKET_H * 0.5f,
            )
            catVx = (catX - prevX) / step
            catTilt = (catVx * 0.012f).coerceIn(-10f, 10f)
            val bodyTarget = (catRacketY - 160f).coerceIn(120f, 680f)
            catY += (bodyTarget - catY) * (1f - exp(-16f * step))
            return
        }

        val reactionInterval = (0.26f - 0.12f * cat.stats.precision).coerceAtLeast(0.07f)
        catReactionTimer -= step
        if (catReactionTimer <= 0f) {
            catReactionTimer = reactionInterval
            val target = when {
                uiState.phase == MatchPhase.PLAYING && ballVisible && ballVy < 0f -> {
                    val predicted = predictBallXAtY(
                        ballX,
                        ballY,
                        ballVx,
                        ballVy,
                        CAT_RACKET_Y + RACKET_HEAD_OFFSET,
                    )
                    val effectiveError = config.catError / cat.stats.precision
                    val error = (random.nextFloat() * 2f - 1f) * effectiveError * 450f
                    predicted + error
                }
                uiState.phase == MatchPhase.PLAYING && ballVisible && ballVy > 0f -> {
                    WORLD_W / 2f + sin(time * 1.4f) * 50f
                }
                else -> WORLD_W / 2f
            }
            catTargetX = target.coerceIn(
                COURT_LEFT + half + 10f,
                COURT_RIGHT - half - 10f,
            )
        }

        val maxSpeed = config.catSpeed * cat.stats.speed
        val prevX = catX
        catX += (catTargetX - catX).coerceIn(-maxSpeed * step, maxSpeed * step)
        catX = catX.coerceIn(COURT_LEFT + half + 10f, COURT_RIGHT - half - 10f)
        catRacketY += (CAT_RACKET_Y - catRacketY).coerceIn(-maxSpeed * step, maxSpeed * step)
        catVx = (catX - prevX) / step
        catTilt = (catVx * 0.012f).coerceIn(-10f, 10f)
        catY += (CAT_Y - catY) * (1f - exp(-16f * step))
    }

    private fun updateParticles(step: Float) {
        val iterator = particles.iterator()
        while (iterator.hasNext()) {
            val p = iterator.next()
            p.x += p.vx * step
            p.y += p.vy * step
            p.vy += 700f * step
            p.life -= step
            if (p.life <= 0f) iterator.remove()
        }
    }

    private fun updateBall(step: Float) {
        val subSteps = ceil(step / 0.008f).toInt().coerceAtLeast(1)
        val subStep = step / subSteps
        repeat(subSteps) {
            if (!ballVisible) return
            integrateBall(subStep)
        }
    }

    private fun integrateBall(dt: Float) {
        ballX += ballVx * dt
        ballY += ballVy * dt
        ballRotation += ballVx * dt * 0.16f

        val minX = COURT_LEFT + BALL_RADIUS
        val maxX = COURT_RIGHT - BALL_RADIUS
        if (ballX < minX) {
            ballX = minX
            ballVx = abs(ballVx)
            onWallBounce()
        } else if (ballX > maxX) {
            ballX = maxX
            ballVx = -abs(ballVx)
            onWallBounce()
        }

        if (ballY < COURT_TOP - BALL_RADIUS) {
            onBallOut(Winner.PLAYER)
            return
        }
        if (ballY > COURT_BOTTOM + BALL_RADIUS) {
            onBallOut(Winner.CAT)
            return
        }

        if (hitCooldown <= 0f) {
            if (ballVy > 0f) {
                checkRacketCollision()
            } else if (ballVy < 0f && ballVisible) {
                checkCatCollision()
            }
        }
    }

    private fun onWallBounce() {
        if (bounceCooldown > 0f) return
        bounceCooldown = 0.05f
        onSound(SoundEvent.BOUNCE)
        spawnBurst(ballX, ballY, Color(0xFFD4FF5A), 4, speedScale = 0.6f)
    }

    private fun checkRacketCollision() {
        val bottomCat = config.cat2
        if (bottomCat != null) {
            checkBottomCatCollision(bottomCat)
            return
        }
        val headX = racketX
        val headY = racketY - RACKET_HEAD_OFFSET
        val dx = ballX - headX
        val dy = ballY - headY
        val hitDist = RACKET_HIT_RADIUS + BALL_RADIUS
        if (dx * dx + dy * dy > hitDist * hitDist) return

        racketHitFlash = 0.25f
        hitCooldown = 0.09f
        val offset = ((ballX - headX) / RACKET_HIT_RADIUS).coerceIn(-1f, 1f)
        var angle = offset * 0.95f + (racketVx / 2600f).coerceIn(-0.35f, 0.35f)
        angle = angle.coerceIn(-1.05f, 1.05f)
        val currentSpeed = hypot(ballVx, ballVy)
        val speed = (currentSpeed * 1.03f + 12f)
            .coerceAtMost(config.ballSpeed * MAX_BALL_SPEED_MULTIPLIER)
        ballVx = sin(angle) * speed
        ballVy = -cos(angle) * speed
        ballY = headY - RACKET_HIT_RADIUS - 2f
        ballX = ballX.coerceIn(COURT_LEFT + BALL_RADIUS, COURT_RIGHT - BALL_RADIUS)

        spawnBurst(ballX, ballY, Color(0xFFC6F06A), 10)
        onSound(SoundEvent.RACKET_HIT)
        onHaptic(HapticKind.LIGHT)
        registerRallyHit(hitterIsTopCat = false)
        shakeTime = 0.08f
        shakeStrength = 3f
    }

    private fun checkBottomCatCollision(cat: Cat) {
        val hitRadius = CAT_RACKET_HIT_RADIUS * cat.stats.size
        val headX = racketX
        val headY = racketY - RACKET_HEAD_OFFSET
        val dx = ballX - headX
        val dy = ballY - headY
        val hitDist = hitRadius + BALL_RADIUS
        if (dx * dx + dy * dy > hitDist * hitDist) return

        racketHitFlash = 0.25f
        bottomCatHitFlash = 0.25f
        hitCooldown = 0.09f
        val offset = ((ballX - headX) / hitRadius).coerceIn(-1f, 1f)
        val effectiveError = config.cat2Error / cat.stats.precision
        val error = (random.nextFloat() * 2f - 1f) * effectiveError
        val angle = (offset * 0.85f + error).coerceIn(-1.0f, 1.0f)
        val currentSpeed = hypot(ballVx, ballVy)
        val speed = (currentSpeed * 1.015f + 8f)
            .coerceAtMost(config.ballSpeed * MAX_BALL_SPEED_MULTIPLIER)
        ballVx = sin(angle) * speed
        ballVy = -cos(angle) * speed
        ballY = headY - hitRadius - BALL_RADIUS - 2f
        ballX = ballX.coerceIn(COURT_LEFT + BALL_RADIUS, COURT_RIGHT - BALL_RADIUS)

        spawnBurst(ballX, ballY, cat.tint ?: Color(0xFFFFD45C), 8)
        onSound(SoundEvent.CAT_HIT)
        if (meowCooldown <= 0f) {
            onSound(SoundEvent.MEOW)
            meowCooldown = 1.5f
        }
        onHaptic(HapticKind.LIGHT)
        registerRallyHit(hitterIsTopCat = false)
        shakeTime = 0.06f
        shakeStrength = 2.5f
    }

    private fun checkCatCollision() {
        val hitRadius = CAT_RACKET_HIT_RADIUS * config.cat.stats.size
        val headX = catX
        val headY = catRacketY + RACKET_HEAD_OFFSET
        val dx = ballX - headX
        val dy = ballY - headY
        val hitDist = hitRadius + BALL_RADIUS
        if (dx * dx + dy * dy > hitDist * hitDist) return

        catHitFlash = 0.25f
        catRacketHitFlash = 0.25f
        hitCooldown = 0.09f
        val offset = ((ballX - headX) / hitRadius).coerceIn(-1f, 1f)
        val effectiveError = config.catError / config.cat.stats.precision
        val error = (random.nextFloat() * 2f - 1f) * effectiveError
        val angle = (offset * 0.85f + error).coerceIn(-1.0f, 1.0f)
        val currentSpeed = hypot(ballVx, ballVy)
        val speed = (currentSpeed * 1.015f + 8f)
            .coerceAtMost(config.ballSpeed * MAX_BALL_SPEED_MULTIPLIER)
        ballVx = sin(angle) * speed
        ballVy = cos(angle) * speed
        ballY = headY + hitRadius + BALL_RADIUS + 2f
        ballX = ballX.coerceIn(COURT_LEFT + BALL_RADIUS, COURT_RIGHT - BALL_RADIUS)

        spawnBurst(ballX, ballY, Color.White, 8)
        onSound(SoundEvent.CAT_HIT)
        if (meowCooldown <= 0f) {
            onSound(SoundEvent.MEOW)
            meowCooldown = 1.5f
        }
        onHaptic(HapticKind.LIGHT)
        registerRallyHit(hitterIsTopCat = true)
        shakeTime = 0.06f
        shakeStrength = 2.5f
    }

    private fun onBallOut(winner: Winner) {
        ballVisible = false
        ballVx = 0f
        ballVy = 0f
        shakeTime = 0.25f
        shakeStrength = 7f

        val scorerColor = if (winner == Winner.PLAYER) {
            config.cat2?.tint ?: Color(0xFFC6F06A)
        } else {
            config.cat.tint ?: Color(0xFFFFB86B)
        }
        spawnBurst(
            ballX.coerceIn(COURT_LEFT, COURT_RIGHT),
            ballY.coerceIn(COURT_TOP, COURT_BOTTOM),
            scorerColor,
            18,
        )

        if (winner == Winner.PLAYER) {
            playerScore++
            serveUp = true
        } else {
            catScore++
            serveUp = false
        }

        val matchWinner = when {
            playerScore >= config.targetPoints -> Winner.PLAYER
            catScore >= config.targetPoints -> Winner.CAT
            else -> null
        }

        if (matchWinner != null) {
            finishMatch(matchWinner)
        } else {
            phaseTimer = 1.05f
            onSound(SoundEvent.SCORE)
            onHaptic(HapticKind.LIGHT)
            updateUi(
                phase = MatchPhase.POINT_PAUSE,
                banner = if (winner == Winner.PLAYER) PointBanner.PLAYER else PointBanner.CAT,
                countdown = null,
                showGo = false,
            )
            if (winner == Winner.PLAYER) {
                if (config.cat2 != null) {
                    cat2Say(CatSpeech.POINT_WON, 1.15f)
                    catSay(CatSpeech.POINT_LOST, 1.15f)
                } else {
                    catSay(CatSpeech.POINT_LOST, 1.15f)
                }
            } else {
                catSay(CatSpeech.POINT_WON, 1.15f)
                if (config.cat2 != null) cat2Say(CatSpeech.POINT_LOST, 1.15f)
            }
        }
    }

    private fun finishMatch(winner: Winner) {
        updateUi(
            phase = MatchPhase.FINISHED,
            winner = winner,
            countdown = null,
            showGo = false,
            banner = null,
        )
        catSay(CatSpeech.GOOD_GAME, 2.4f)
        if (config.cat2 != null) cat2Say(CatSpeech.GOOD_GAME, 2.4f)
        onSound(if (winner == Winner.PLAYER) SoundEvent.WIN else SoundEvent.LOSE)
        onHaptic(HapticKind.STRONG)
        spawnBurst(
            WORLD_W / 2f,
            NET_Y,
            if (winner == Winner.PLAYER) Color(0xFFC6F06A) else Color(0xFFFF8A65),
            36,
        )
    }

    private fun launchServe() {
        rallyHits = 0
        ballX = WORLD_W / 2f
        ballY = NET_Y
        val speed = config.ballSpeed
        val angle = (random.nextFloat() * 2f - 1f) * 0.32f
        ballVx = sin(angle) * speed
        ballVy = if (serveUp) -cos(angle) * speed else cos(angle) * speed
        ballRotation = 0f
        ballVisible = true
        clearTrail()
    }

    private fun clearTrail() {
        for (i in 0 until TRAIL_LENGTH) {
            trailX[i] = ballX
            trailY[i] = ballY
        }
    }

    private fun pushTrail() {
        for (i in TRAIL_LENGTH - 1 downTo 1) {
            trailX[i] = trailX[i - 1]
            trailY[i] = trailY[i - 1]
        }
        trailX[0] = ballX
        trailY[0] = ballY
    }

    private fun spawnBurst(
        x: Float,
        y: Float,
        color: Color,
        count: Int,
        speedScale: Float = 1f,
    ) {
        repeat(count) { index ->
            val angle = random.nextFloat() * 2f * Math.PI.toFloat()
            val speed = (120f + random.nextFloat() * 380f) * speedScale
            val life = 0.25f + random.nextFloat() * 0.35f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    life = life,
                    maxLife = life,
                    color = if (index % 3 == 0) Color.White else color,
                    size = 5f + random.nextFloat() * 7f,
                ),
            )
        }
        if (particles.size > MAX_PARTICLES) {
            repeat(particles.size - MAX_PARTICLES) { particles.removeAt(0) }
        }
    }

    private fun predictBallXAtY(
        x0: Float,
        y0: Float,
        vx: Float,
        vy: Float,
        targetY: Float,
    ): Float {
        if (vy >= 0f || abs(vy) < 1f) return x0
        val t = ((y0 - targetY) / -vy).coerceAtLeast(0f)
        val minX = COURT_LEFT + BALL_RADIUS
        val maxX = COURT_RIGHT - BALL_RADIUS
        val span = maxX - minX
        if (span <= 0f) return WORLD_W / 2f
        val raw = x0 + vx * t
        val period = 2f * span
        var rel = (raw - minX) % period
        if (rel < 0f) rel += period
        return if (rel <= span) minX + rel else minX + (period - rel)
    }

    private companion object {
        const val TRAIL_LENGTH = 12
        const val MAX_PARTICLES = 140
    }
}
