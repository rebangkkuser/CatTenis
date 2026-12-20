package org.bangkkuser.cattennis.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import org.bangkkuser.cattennis.GameAssets
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

fun DrawScope.drawGame(
    engine: GameEngine,
    assets: GameAssets,
    topSpeech: String? = null,
    bottomSpeech: String? = null,
) {
    val scale = min(size.width / WORLD_W, size.height / WORLD_H)
    val offsetX = (size.width - WORLD_W * scale) / 2f
    val offsetY = (size.height - WORLD_H * scale) / 2f
    val scenario = engine.config.scenario

    drawRect(color = scenario.outerColor)
    withTransform({
        translate(offsetX, offsetY)
        scale(scale, scale, pivot = Offset.Zero)
    }) {
        drawWorld(engine, assets, topSpeech, bottomSpeech)
    }
}

private fun DrawScope.drawWorld(
    engine: GameEngine,
    assets: GameAssets,
    topSpeech: String?,
    bottomSpeech: String?,
) {
    val scenario = engine.config.scenario
    drawRect(scenario.outerColor, Offset.Zero, Size(WORLD_W, WORLD_H))
    drawScenarioBackground(engine, scenario)
    drawCourtLines(scenario)
    drawNet(scenario)

    val shakeProgress = if (engine.shakeTime > 0f) engine.shakeTime / 0.25f else 0f
    val shakeX = sin(engine.time * 130f) * engine.shakeStrength * shakeProgress
    val shakeY = sin(engine.time * 170f + 1.3f) * engine.shakeStrength * 0.6f * shakeProgress

    withTransform({
        translate(shakeX, shakeY)
    }) {
        drawTrail(engine, scenario)
        drawShadows(engine)
        drawCat(engine, assets)
        drawCatRacket(engine, assets)
        if (engine.config.cat2 != null) {
            drawBottomCat(engine, assets)
            drawBottomCatRacket(engine, assets)
        } else {
            drawRacket(engine, assets)
        }
        drawBall(engine, assets, scenario)
        drawParticles(engine)
    }

    drawSpeechBubbles(engine, topSpeech, bottomSpeech)
}

private fun DrawScope.drawSpeechBubbles(
    engine: GameEngine,
    topSpeech: String?,
    bottomSpeech: String?,
) {
    if (topSpeech != null) {
        val size = CAT_BASE_SIZE * engine.config.cat.stats.size
        drawSpeechBubble(
            text = topSpeech,
            catX = engine.catX,
            centerY = engine.catY + size * 0.34f,
            catSize = size,
        )
    }
    val bottomCat = engine.config.cat2
    if (bottomSpeech != null && bottomCat != null) {
        val size = CAT_BASE_SIZE * bottomCat.stats.size
        drawSpeechBubble(
            text = bottomSpeech,
            catX = engine.racketX,
            centerY = CAT2_Y - size * 0.05f,
            catSize = size,
        )
    }
}

private fun DrawScope.drawSpeechBubble(
    text: String,
    catX: Float,
    centerY: Float,
    catSize: Float,
) {
    val textPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(26, 29, 34)
        textSize = 30f
        typeface = android.graphics.Typeface.create(
            android.graphics.Typeface.DEFAULT,
            android.graphics.Typeface.BOLD,
        )
    }
    val padding = 22f
    val tailHeight = 22f
    val gap = 6f
    val halfCat = catSize * 0.5f
    val rightSpace = COURT_RIGHT - 10f - (catX + halfCat + tailHeight + gap)
    val leftSpace = (catX - halfCat - tailHeight - gap) - (COURT_LEFT + 10f)
    val placeRight = rightSpace >= leftSpace
    val available = (if (placeRight) rightSpace else leftSpace).coerceAtLeast(120f)
    val maxTextWidth = (min(360f, available) - padding * 2f).coerceAtLeast(110f)
    val lines = wrapSpeechText(text, textPaint, maxTextWidth)
    val maxLineWidth = lines.maxOfOrNull { textPaint.measureText(it) } ?: 0f
    val bubbleWidth = maxLineWidth + padding * 2f
    val metrics = textPaint.fontMetrics
    val lineHeight = metrics.descent - metrics.ascent + 6f
    val bubbleHeight = lineHeight * lines.size + padding * 2f - 6f
    val centerYClamped = centerY.coerceIn(
        COURT_TOP + bubbleHeight / 2f + 8f,
        COURT_BOTTOM - bubbleHeight / 2f - 8f,
    )
    val top = centerYClamped - bubbleHeight / 2f
    val left = if (placeRight) {
        (catX + halfCat + tailHeight + gap).coerceAtMost(COURT_RIGHT - 10f - bubbleWidth)
    } else {
        (catX - halfCat - tailHeight - gap - bubbleWidth).coerceAtLeast(COURT_LEFT + 10f)
    }
    val right = left + bubbleWidth
    val bottom = top + bubbleHeight

    val fillPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(246, 255, 253, 245)
        style = android.graphics.Paint.Style.FILL
    }
    val strokePaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(26, 29, 34)
        style = android.graphics.Paint.Style.STROKE
        strokeWidth = 4f
    }
    val canvas = drawContext.canvas.nativeCanvas
    val rect = android.graphics.RectF(left, top, right, bottom)
    canvas.drawRoundRect(rect, 24f, 24f, fillPaint)
    canvas.drawRoundRect(rect, 24f, 24f, strokePaint)

    val tail = android.graphics.Path()
    if (placeRight) {
        tail.moveTo(left, centerYClamped - 13f)
        tail.lineTo(left - tailHeight, centerYClamped)
        tail.lineTo(left, centerYClamped + 13f)
    } else {
        tail.moveTo(right, centerYClamped - 13f)
        tail.lineTo(right + tailHeight, centerYClamped)
        tail.lineTo(right, centerYClamped + 13f)
    }
    tail.close()
    canvas.drawPath(tail, fillPaint)
    canvas.drawPath(tail, strokePaint)
    canvas.drawLine(
        if (placeRight) left else right,
        centerYClamped - 12f,
        if (placeRight) left else right,
        centerYClamped + 12f,
        fillPaint,
    )

    var baseline = top + padding - metrics.ascent
    for (line in lines) {
        canvas.drawText(line, left + padding, baseline, textPaint)
        baseline += lineHeight
    }
}

private fun wrapSpeechText(
    text: String,
    paint: android.graphics.Paint,
    maxWidth: Float,
): List<String> {
    val words = text.split(" ").filter { it.isNotEmpty() }
    if (words.isEmpty()) return listOf("")
    val lines = mutableListOf<String>()
    var current = ""
    for (word in words) {
        val candidate = if (current.isEmpty()) word else "$current $word"
        if (current.isNotEmpty() && paint.measureText(candidate) > maxWidth) {
            lines.add(current)
            current = word
        } else {
            current = candidate
        }
    }
    if (current.isNotEmpty()) lines.add(current)
    return lines
}

private fun DrawScope.drawScenarioBackground(engine: GameEngine, scenario: ScenarioId) {
    val courtTopLeft = Offset(COURT_LEFT, COURT_TOP)
    val courtSize = Size(COURT_W, COURT_H)

    when (scenario) {
        ScenarioId.CLAY -> {
            drawRect(scenario.courtColor, courtTopLeft, courtSize)
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x22FFE0C2), Color.Transparent),
                    center = Offset(WORLD_W / 2f, NET_Y),
                    radius = 900f,
                ),
                topLeft = courtTopLeft,
                size = courtSize,
            )
            for (speckle in ClaySpeckles) {
                drawCircle(
                    color = Color(0xFFFFE4CC).copy(alpha = speckle.alpha),
                    radius = speckle.radius,
                    center = Offset(speckle.x, speckle.y),
                )
            }
        }

        ScenarioId.GRASS -> {
            drawRect(scenario.courtColor, courtTopLeft, courtSize)
            val stripes = 12
            val stripeHeight = COURT_H / stripes
            for (i in 0 until stripes) {
                val color = if (i % 2 == 0) {
                    Color.White.copy(alpha = 0.05f)
                } else {
                    Color.Black.copy(alpha = 0.04f)
                }
                drawRect(
                    color = color,
                    topLeft = Offset(COURT_LEFT, COURT_TOP + i * stripeHeight),
                    size = Size(COURT_W, stripeHeight + 1f),
                )
            }
            for (flower in GrassFlowers) {
                drawCircle(
                    color = Color(0xFFFFF3B0).copy(alpha = flower.alpha),
                    radius = flower.radius,
                    center = Offset(flower.x, flower.y),
                )
            }
        }

        ScenarioId.HARD -> {
            drawRect(scenario.courtColor, courtTopLeft, courtSize)
            drawRect(
                color = Color(0xFF2C70BC),
                topLeft = Offset(COURT_LEFT + 100f, COURT_TOP),
                size = Size(COURT_W - 200f, COURT_H),
            )
            drawRect(
                color = Color.White.copy(alpha = 0.04f),
                topLeft = Offset(COURT_LEFT, NET_Y - 160f),
                size = Size(COURT_W, 320f),
            )
        }

        ScenarioId.NIGHT -> {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF0B0826), Color(0xFF1B1250), Color(0xFF0B0826)),
                    start = Offset(0f, 0f),
                    end = Offset(0f, WORLD_H),
                ),
                topLeft = Offset.Zero,
                size = Size(WORLD_W, WORLD_H),
            )
            drawRect(scenario.courtColor.copy(alpha = 0.92f), courtTopLeft, courtSize)
            for (star in NightStars) {
                val twinkle = 0.55f + 0.45f * sin(engine.time * star.speed + star.phase)
                drawCircle(
                    color = Color.White.copy(alpha = star.alpha * twinkle),
                    radius = star.radius,
                    center = Offset(star.x, star.y),
                )
            }
        }
    }
}

private fun DrawScope.drawCourtLines(scenario: ScenarioId) {
    val night = scenario == ScenarioId.NIGHT
    val lineColor = if (night) Color(0xFF63F2FF) else Color(0xFFFFF7E8).copy(alpha = 0.92f)
    val lineWidth = 9f
    if (night) {
        drawCourtGeometry(Color(0xFF63F2FF).copy(alpha = 0.18f), lineWidth * 3.2f)
    }
    drawCourtGeometry(lineColor, lineWidth)
}

private fun DrawScope.drawCourtGeometry(color: Color, width: Float) {
    drawRect(
        color = color,
        topLeft = Offset(COURT_LEFT, COURT_TOP),
        size = Size(COURT_W, COURT_H),
        style = Stroke(width = width, join = StrokeJoin.Round),
    )

    val singlesInset = 100f
    val singlesLeft = COURT_LEFT + singlesInset
    val singlesRight = COURT_RIGHT - singlesInset
    drawLine(color, Offset(singlesLeft, COURT_TOP), Offset(singlesLeft, COURT_BOTTOM), width, StrokeCap.Round)
    drawLine(color, Offset(singlesRight, COURT_TOP), Offset(singlesRight, COURT_BOTTOM), width, StrokeCap.Round)

    val serviceOffset = 330f
    drawLine(
        color,
        Offset(singlesLeft, NET_Y - serviceOffset),
        Offset(singlesRight, NET_Y - serviceOffset),
        width,
        StrokeCap.Round,
    )
    drawLine(
        color,
        Offset(singlesLeft, NET_Y + serviceOffset),
        Offset(singlesRight, NET_Y + serviceOffset),
        width,
        StrokeCap.Round,
    )

    drawLine(color, Offset(WORLD_W / 2f, NET_Y - serviceOffset), Offset(WORLD_W / 2f, NET_Y), width, StrokeCap.Round)
    drawLine(color, Offset(WORLD_W / 2f, NET_Y), Offset(WORLD_W / 2f, NET_Y + serviceOffset), width, StrokeCap.Round)

    drawLine(color, Offset(WORLD_W / 2f, COURT_TOP), Offset(WORLD_W / 2f, COURT_TOP + 28f), width, StrokeCap.Round)
    drawLine(color, Offset(WORLD_W / 2f, COURT_BOTTOM), Offset(WORLD_W / 2f, COURT_BOTTOM - 28f), width, StrokeCap.Round)
}

private fun DrawScope.drawNet(scenario: ScenarioId) {
    val night = scenario == ScenarioId.NIGHT
    val netLeft = COURT_LEFT - 18f
    val netRight = COURT_RIGHT + 18f
    val bandColor = if (night) {
        Color(0xFFD64BFF).copy(alpha = 0.85f)
    } else {
        Color(0xFF1A1D22).copy(alpha = 0.88f)
    }

    drawRect(
        color = Color.Black.copy(alpha = 0.22f),
        topLeft = Offset(netLeft, NET_Y - 6f),
        size = Size(netRight - netLeft, 34f),
    )
    drawRect(
        color = bandColor,
        topLeft = Offset(netLeft, NET_Y - 12f),
        size = Size(netRight - netLeft, 24f),
    )

    val meshColor = Color.White.copy(alpha = if (night) 0.28f else 0.22f)
    var meshX = netLeft + 12f
    while (meshX < netRight) {
        drawLine(meshColor, Offset(meshX, NET_Y - 10f), Offset(meshX, NET_Y + 10f), 2f)
        meshX += 28f
    }

    drawLine(
        color = Color.White.copy(alpha = 0.9f),
        start = Offset(netLeft, NET_Y - 12f),
        end = Offset(netRight, NET_Y - 12f),
        strokeWidth = 5f,
        cap = StrokeCap.Round,
    )
    drawCircle(Color(0xFF1A1D22), 14f, Offset(netLeft, NET_Y))
    drawCircle(Color(0xFF1A1D22), 14f, Offset(netRight, NET_Y))
    drawCircle(Color.White.copy(alpha = 0.85f), 7f, Offset(netLeft, NET_Y))
    drawCircle(Color.White.copy(alpha = 0.85f), 7f, Offset(netRight, NET_Y))
}

private fun DrawScope.drawTrail(engine: GameEngine, scenario: ScenarioId) {
    if (!engine.ballVisible || engine.uiState.phase != MatchPhase.PLAYING) return
    val night = scenario == ScenarioId.NIGHT
    val baseColor = if (night) Color(0xFFB9FF4D) else Color(0xFFD4FF5A)
    val count = engine.trailX.size
    for (i in 0 until count) {
        val fraction = 1f - i / count.toFloat()
        val alpha = fraction * (if (night) 0.45f else 0.28f)
        if (alpha <= 0.01f) continue
        drawCircle(
            color = baseColor.copy(alpha = alpha),
            radius = BALL_RADIUS * fraction * 0.9f,
            center = Offset(engine.trailX[i], engine.trailY[i]),
        )
    }
}

private fun DrawScope.drawShadows(engine: GameEngine) {
    val catSize = CAT_BASE_SIZE * engine.config.cat.stats.size
    drawOval(
        color = Color.Black.copy(alpha = 0.22f),
        topLeft = Offset(engine.catX - catSize * 0.48f, engine.catY + catSize * 0.32f),
        size = Size(catSize * 0.96f, catSize * 0.3f),
    )
    drawOval(
        color = Color.Black.copy(alpha = 0.18f),
        topLeft = Offset(engine.catX - RACKET_W * 0.4f, engine.catRacketY + 70f),
        size = Size(RACKET_W * 0.8f, 36f),
    )
    engine.config.cat2?.let { bottomCat ->
        val bottomSize = CAT_BASE_SIZE * bottomCat.stats.size
        drawOval(
            color = Color.Black.copy(alpha = 0.22f),
            topLeft = Offset(engine.racketX - bottomSize * 0.48f, CAT2_Y + bottomSize * 0.32f),
            size = Size(bottomSize * 0.96f, bottomSize * 0.3f),
        )
    }
    drawOval(
        color = Color.Black.copy(alpha = 0.2f),
        topLeft = Offset(engine.racketX - RACKET_W * 0.42f, engine.racketY + 80f),
        size = Size(RACKET_W * 0.84f, 40f),
    )
    if (engine.ballVisible) {
        drawOval(
            color = Color.Black.copy(alpha = 0.2f),
            topLeft = Offset(
                engine.ballX - BALL_RADIUS * 0.9f + 6f,
                engine.ballY - BALL_RADIUS * 0.75f + 12f,
            ),
            size = Size(BALL_RADIUS * 1.8f, BALL_RADIUS * 1.5f),
        )
    }
}

private fun DrawScope.drawCat(engine: GameEngine, assets: GameAssets) {
    val cat = engine.config.cat
    val size = CAT_BASE_SIZE * cat.stats.size
    val cx = engine.catX
    val cy = engine.catY
    val flash = (engine.catHitFlash / 0.25f).coerceIn(0f, 1f)
    val squash = 1f + flash * 0.07f

    withTransform({
        translate(cx, cy)
        rotate(engine.catTilt, pivot = Offset.Zero)
        scale(squash, squash, pivot = Offset.Zero)
        translate(-cx, -cy)
    }) {
        val dstW = size.roundToInt()
        val dstH = (size * assets.cat.height / assets.cat.width).roundToInt()
        drawImage(
            image = assets.cat,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(assets.cat.width, assets.cat.height),
            dstOffset = IntOffset((cx - dstW / 2f).roundToInt(), (cy - dstH / 2f).roundToInt()),
            dstSize = IntSize(dstW, dstH),
            filterQuality = FilterQuality.Medium,
            colorFilter = cat.tint?.let { ColorFilter.tint(it, BlendMode.Modulate) },
        )
        drawCatAccessory(cat.accessory, cx, cy, size)
    }

    if (flash > 0f) {
        drawCircle(
            color = Color(0xFFFFF59D).copy(alpha = flash * 0.6f),
            radius = CAT_HIT_RADIUS * cat.stats.size + 20f,
            center = Offset(cx, cy),
            style = Stroke(width = 6f),
        )
    }
}

fun DrawScope.drawCatAccessory(
    accessory: CatAccessory,
    cx: Float,
    cy: Float,
    size: Float,
) {
    when (accessory) {
        CatAccessory.NONE -> Unit

        CatAccessory.BOW -> {
            val bx = cx + size * 0.26f
            val by = cy - size * 0.34f
            val r = size * 0.11f
            val path = Path().apply {
                moveTo(bx, by)
                lineTo(bx - r * 1.25f, by - r * 0.72f)
                lineTo(bx - r * 1.25f, by + r * 0.72f)
                close()
                moveTo(bx, by)
                lineTo(bx + r * 1.25f, by - r * 0.72f)
                lineTo(bx + r * 1.25f, by + r * 0.72f)
                close()
            }
            drawPath(path, Color(0xFFFF5C8A))
            drawCircle(Color(0xFFFFD1DC), r * 0.32f, Offset(bx, by))
        }

        CatAccessory.STRIPES -> {
            val stripeColor = Color(0xFFE07A1F).copy(alpha = 0.9f)
            val topY = cy - size * 0.3f
            drawLine(
                stripeColor,
                Offset(cx - size * 0.11f, topY),
                Offset(cx - size * 0.14f, topY + size * 0.12f),
                size * 0.035f,
                StrokeCap.Round,
            )
            drawLine(
                stripeColor,
                Offset(cx, topY - size * 0.02f),
                Offset(cx, topY + size * 0.13f),
                size * 0.04f,
                StrokeCap.Round,
            )
            drawLine(
                stripeColor,
                Offset(cx + size * 0.11f, topY),
                Offset(cx + size * 0.14f, topY + size * 0.12f),
                size * 0.035f,
                StrokeCap.Round,
            )
        }

        CatAccessory.VR_HEADSET -> {
            val left = cx - size * 0.36f
            val top = cy - size * 0.16f
            val visorW = size * 0.72f
            val visorH = size * 0.22f
            drawLine(
                color = Color(0xFF2A3550),
                start = Offset(cx - size * 0.46f, top + visorH * 0.45f),
                end = Offset(left, top + visorH * 0.45f),
                strokeWidth = size * 0.055f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color(0xFF2A3550),
                start = Offset(cx + size * 0.46f, top + visorH * 0.45f),
                end = Offset(left + visorW, top + visorH * 0.45f),
                strokeWidth = size * 0.055f,
                cap = StrokeCap.Round,
            )
            drawRoundRect(
                color = Color(0xFF0B1220),
                topLeft = Offset(left, top),
                size = Size(visorW, visorH),
                cornerRadius = CornerRadius(size * 0.08f, size * 0.08f),
            )
            drawRoundRect(
                color = Color(0xFF4DE8FF),
                topLeft = Offset(left, top),
                size = Size(visorW, visorH),
                cornerRadius = CornerRadius(size * 0.08f, size * 0.08f),
                style = Stroke(width = size * 0.025f),
            )
            drawLine(
                color = Color(0xFF7DF3FF).copy(alpha = 0.8f),
                start = Offset(left + visorW * 0.14f, top + visorH * 0.35f),
                end = Offset(left + visorW * 0.30f, top + visorH * 0.22f),
                strokeWidth = size * 0.028f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color(0xFF7DF3FF).copy(alpha = 0.55f),
                start = Offset(left + visorW * 0.58f, top + visorH * 0.35f),
                end = Offset(left + visorW * 0.72f, top + visorH * 0.24f),
                strokeWidth = size * 0.022f,
                cap = StrokeCap.Round,
            )
        }

        CatAccessory.ANTENNA -> {
            val baseY = cy - size * 0.3f
            drawLine(
                color = Color(0xFF2E7D7A),
                start = Offset(cx, baseY),
                end = Offset(cx, baseY - size * 0.16f),
                strokeWidth = size * 0.035f,
                cap = StrokeCap.Round,
            )
            drawCircle(Color(0xFF4DE8FF), size * 0.06f, Offset(cx, baseY - size * 0.18f))
            drawCircle(
                Color(0xFFB7FFF8),
                size * 0.025f,
                Offset(cx - size * 0.015f, baseY - size * 0.195f),
            )
        }

        CatAccessory.CROWN -> {
            val baseY = cy - size * 0.4f
            val half = size * 0.24f
            val path = Path().apply {
                moveTo(cx - half, baseY)
                lineTo(cx - half, baseY - size * 0.16f)
                lineTo(cx - half * 0.5f, baseY - size * 0.08f)
                lineTo(cx, baseY - size * 0.22f)
                lineTo(cx + half * 0.5f, baseY - size * 0.08f)
                lineTo(cx + half, baseY - size * 0.16f)
                lineTo(cx + half, baseY)
                close()
            }
            drawPath(path, Color(0xFFFFC107))
            drawCircle(Color(0xFFE53935), size * 0.035f, Offset(cx, baseY - size * 0.045f))
            drawCircle(Color(0xFFE53935), size * 0.025f, Offset(cx - half * 0.55f, baseY - size * 0.035f))
            drawCircle(Color(0xFFE53935), size * 0.025f, Offset(cx + half * 0.55f, baseY - size * 0.035f))
        }
    }
}

private fun DrawScope.drawCatRacket(engine: GameEngine, assets: GameAssets) {
    val cx = engine.catX
    val cy = engine.catRacketY
    val image = assets.racket(engine.config.cat.racketSkin)
    val flash = (engine.catRacketHitFlash / 0.25f).coerceIn(0f, 1f)
    val scaleX = 1f + flash * 0.04f
    val scaleY = 1f - flash * 0.04f

    withTransform({
        translate(cx, cy)
        rotate(engine.catTilt, pivot = Offset.Zero)
        scale(scaleX, -scaleY, pivot = Offset.Zero)
        translate(-cx, -cy)
    }) {
        drawImage(
            image = image,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(image.width, image.height),
            dstOffset = IntOffset(
                (cx - RACKET_W / 2f).roundToInt(),
                (cy - RACKET_H / 2f).roundToInt(),
            ),
            dstSize = IntSize(RACKET_W.roundToInt(), RACKET_H.roundToInt()),
            filterQuality = FilterQuality.Medium,
        )
    }

    if (flash > 0f) {
        drawCircle(
            color = Color(0xFFFFF59D).copy(alpha = flash * 0.55f),
            radius = CAT_RACKET_HIT_RADIUS * engine.config.cat.stats.size,
            center = Offset(cx, cy + RACKET_HEAD_OFFSET),
            style = Stroke(width = 6f),
        )
    }
}

private fun DrawScope.drawBottomCat(engine: GameEngine, assets: GameAssets) {
    val cat = engine.config.cat2 ?: return
    val size = CAT_BASE_SIZE * cat.stats.size
    val cx = engine.racketX
    val cy = CAT2_Y
    val flash = (engine.bottomCatHitFlash / 0.25f).coerceIn(0f, 1f)
    val squash = 1f + flash * 0.07f

    withTransform({
        translate(cx, cy)
        rotate(engine.racketTilt * 0.5f, pivot = Offset.Zero)
        scale(squash, squash, pivot = Offset.Zero)
        translate(-cx, -cy)
    }) {
        val dstW = size.roundToInt()
        val dstH = (size * assets.cat.height / assets.cat.width).roundToInt()
        drawImage(
            image = assets.cat,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(assets.cat.width, assets.cat.height),
            dstOffset = IntOffset((cx - dstW / 2f).roundToInt(), (cy - dstH / 2f).roundToInt()),
            dstSize = IntSize(dstW, dstH),
            filterQuality = FilterQuality.Medium,
            colorFilter = cat.tint?.let { ColorFilter.tint(it, BlendMode.Modulate) },
        )
        drawCatAccessory(cat.accessory, cx, cy, size)
    }

    if (flash > 0f) {
        drawCircle(
            color = Color(0xFFFFF59D).copy(alpha = flash * 0.6f),
            radius = CAT_HIT_RADIUS * cat.stats.size + 20f,
            center = Offset(cx, cy),
            style = Stroke(width = 6f),
        )
    }
}

private fun DrawScope.drawBottomCatRacket(engine: GameEngine, assets: GameAssets) {
    val cat = engine.config.cat2 ?: return
    val cx = engine.racketX
    val cy = engine.racketY
    val image = assets.racket(cat.racketSkin)
    val flash = (engine.racketHitFlash / 0.25f).coerceIn(0f, 1f)
    val scaleX = 1f + flash * 0.04f
    val scaleY = 1f - flash * 0.04f

    withTransform({
        translate(cx, cy)
        rotate(engine.racketTilt, pivot = Offset.Zero)
        scale(scaleX, scaleY, pivot = Offset.Zero)
        translate(-cx, -cy)
    }) {
        drawImage(
            image = image,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(image.width, image.height),
            dstOffset = IntOffset(
                (cx - RACKET_W / 2f).roundToInt(),
                (cy - RACKET_H / 2f).roundToInt(),
            ),
            dstSize = IntSize(RACKET_W.roundToInt(), RACKET_H.roundToInt()),
            filterQuality = FilterQuality.Medium,
        )
    }

    if (flash > 0f) {
        drawCircle(
            color = (cat.tint ?: Color(0xFFFFD45C)).copy(alpha = flash * 0.55f),
            radius = CAT_RACKET_HIT_RADIUS * cat.stats.size,
            center = Offset(cx, cy - RACKET_HEAD_OFFSET),
            style = Stroke(width = 6f),
        )
    }
}

private fun DrawScope.drawRacket(engine: GameEngine, assets: GameAssets) {
    val cx = engine.racketX
    val cy = engine.racketY
    val image = assets.racket(engine.config.playerRacketSkin)
    val flash = (engine.racketHitFlash / 0.25f).coerceIn(0f, 1f)
    val scaleX = 1f + flash * 0.04f
    val scaleY = 1f - flash * 0.04f

    withTransform({
        translate(cx, cy)
        rotate(engine.racketTilt, pivot = Offset.Zero)
        scale(scaleX, scaleY, pivot = Offset.Zero)
        translate(-cx, -cy)
    }) {
        drawImage(
            image = image,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(image.width, image.height),
            dstOffset = IntOffset(
                (cx - RACKET_W / 2f).roundToInt(),
                (cy - RACKET_H / 2f).roundToInt(),
            ),
            dstSize = IntSize(RACKET_W.roundToInt(), RACKET_H.roundToInt()),
            filterQuality = FilterQuality.Medium,
        )
    }

    if (flash > 0f) {
        drawCircle(
            color = Color(0xFFC6F06A).copy(alpha = flash * 0.55f),
            radius = RACKET_HIT_RADIUS,
            center = Offset(cx, cy - RACKET_HEAD_OFFSET),
            style = Stroke(width = 6f),
        )
    }
}

private fun DrawScope.drawBall(engine: GameEngine, assets: GameAssets, scenario: ScenarioId) {
    if (!engine.ballVisible) return
    val x = engine.ballX
    val y = engine.ballY

    if (scenario == ScenarioId.NIGHT) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x66D4FF5A), Color.Transparent),
                center = Offset(x, y),
                radius = BALL_RADIUS * 2.6f,
            ),
            radius = BALL_RADIUS * 2.6f,
            center = Offset(x, y),
        )
    }

    withTransform({
        translate(x, y)
        rotate(engine.ballRotation % 360f, pivot = Offset.Zero)
    }) {
        val r = BALL_RADIUS.roundToInt()
        drawImage(
            image = assets.ball,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(assets.ball.width, assets.ball.height),
            dstOffset = IntOffset(-r, -r),
            dstSize = IntSize(r * 2, r * 2),
            filterQuality = FilterQuality.Medium,
        )
    }
}

private fun DrawScope.drawParticles(engine: GameEngine) {
    for (particle in engine.particles) {
        val alpha = (particle.life / particle.maxLife).coerceIn(0f, 1f)
        drawCircle(
            color = particle.color.copy(alpha = alpha),
            radius = particle.size * (0.6f + 0.4f * alpha),
            center = Offset(particle.x, particle.y),
        )
    }
}

private data class Speckle(
    val x: Float,
    val y: Float,
    val radius: Float,
    val alpha: Float,
)

private data class Star(
    val x: Float,
    val y: Float,
    val radius: Float,
    val alpha: Float,
    val speed: Float,
    val phase: Float,
)

private val ClaySpeckles: List<Speckle> = run {
    val random = Random(42)
    List(150) {
        Speckle(
            x = COURT_LEFT + random.nextFloat() * COURT_W,
            y = COURT_TOP + random.nextFloat() * COURT_H,
            radius = 2f + random.nextFloat() * 5f,
            alpha = 0.05f + random.nextFloat() * 0.1f,
        )
    }
}

private val GrassFlowers: List<Speckle> = run {
    val random = Random(19)
    List(28) {
        Speckle(
            x = COURT_LEFT + random.nextFloat() * COURT_W,
            y = COURT_TOP + random.nextFloat() * COURT_H,
            radius = 2f + random.nextFloat() * 2.5f,
            alpha = 0.12f + random.nextFloat() * 0.18f,
        )
    }
}

private val NightStars: List<Star> = run {
    val random = Random(7)
    List(70) {
        Star(
            x = random.nextFloat() * WORLD_W,
            y = random.nextFloat() * WORLD_H,
            radius = 1.5f + random.nextFloat() * 3.5f,
            alpha = 0.25f + random.nextFloat() * 0.55f,
            speed = 0.8f + random.nextFloat() * 1.8f,
            phase = random.nextFloat() * 6.28f,
        )
    }
}
