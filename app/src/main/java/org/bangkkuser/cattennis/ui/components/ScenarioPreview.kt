package org.bangkkuser.cattennis.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import org.bangkkuser.cattennis.game.ScenarioId

@Composable
fun ScenarioPreview(
    scenario: ScenarioId?,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.clip(RoundedCornerShape(18.dp))) {
        if (scenario == null) {
            val halfW = size.width / 2f
            val halfH = size.height / 2f
            drawMiniCourt(ScenarioId.CLAY, Offset(0f, 0f), Size(halfW, halfH))
            drawMiniCourt(ScenarioId.GRASS, Offset(halfW, 0f), Size(halfW, halfH))
            drawMiniCourt(ScenarioId.HARD, Offset(0f, halfH), Size(halfW, halfH))
            drawMiniCourt(ScenarioId.NIGHT, Offset(halfW, halfH), Size(halfW, halfH))
            val divider = Color.White.copy(alpha = 0.28f)
            drawLine(divider, Offset(halfW, 0f), Offset(halfW, size.height), 3f)
            drawLine(divider, Offset(0f, halfH), Offset(size.width, halfH), 3f)
        } else {
            drawMiniCourt(scenario, Offset.Zero, size)
        }
    }
}

private fun DrawScope.drawMiniCourt(
    scenario: ScenarioId,
    offset: Offset,
    area: Size,
) {
    drawRect(scenario.outerColor, offset, area)

    val padX = area.width * 0.12f
    val padY = area.height * 0.10f
    val courtTopLeft = Offset(offset.x + padX, offset.y + padY)
    val courtSize = Size(area.width - padX * 2f, area.height - padY * 2f)
    drawRect(scenario.courtColor, courtTopLeft, courtSize)

    val lineColor = if (scenario == ScenarioId.NIGHT) {
        Color(0xFF63F2FF)
    } else {
        Color.White.copy(alpha = 0.85f)
    }
    val stroke = (area.width * 0.035f).coerceAtLeast(1.5f)
    drawRect(lineColor, courtTopLeft, courtSize, style = Stroke(stroke))

    val netY = courtTopLeft.y + courtSize.height / 2f
    drawLine(
        lineColor,
        Offset(courtTopLeft.x, netY),
        Offset(courtTopLeft.x + courtSize.width, netY),
        stroke * 1.4f,
    )
    drawLine(
        lineColor.copy(alpha = 0.55f),
        Offset(courtTopLeft.x + courtSize.width / 2f, courtTopLeft.y),
        Offset(courtTopLeft.x + courtSize.width / 2f, courtTopLeft.y + courtSize.height),
        stroke * 0.7f,
    )

    if (scenario == ScenarioId.CLAY) {
        drawCircle(
            color = Color(0xFFFFE4CC).copy(alpha = 0.18f),
            radius = area.width * 0.18f,
            center = Offset(courtTopLeft.x + courtSize.width * 0.3f, courtTopLeft.y + courtSize.height * 0.3f),
        )
    }
    if (scenario == ScenarioId.NIGHT) {
        drawCircle(
            color = Color.White.copy(alpha = 0.65f),
            radius = (area.width * 0.018f).coerceAtLeast(1.2f),
            center = Offset(courtTopLeft.x + courtSize.width * 0.22f, courtTopLeft.y + courtSize.height * 0.2f),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.45f),
            radius = (area.width * 0.014f).coerceAtLeast(1f),
            center = Offset(courtTopLeft.x + courtSize.width * 0.8f, courtTopLeft.y + courtSize.height * 0.7f),
        )
    }

    drawCircle(
        color = Color(0xFFD4FF5A),
        radius = (area.width * 0.045f).coerceAtLeast(2f),
        center = Offset(
            courtTopLeft.x + courtSize.width * 0.7f,
            courtTopLeft.y + courtSize.height * 0.68f,
        ),
    )
}
