package dev.cranoo.sleepclock.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import java.time.LocalDateTime
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnalogClock(
    time: LocalDateTime,
    alpha: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension / 2
        val color = Color.White.copy(alpha = alpha)
        val grayColor = Color.Gray.copy(alpha = alpha)

        // 外枠
        drawCircle(
            color = color,
            radius = radius,
            center = center,
            style = Stroke(width = 4.dp.toPx())
        )

        // 目盛り
        for (i in 0 until 60) {
            val angle = i * 6f
            val startRadius = if (i % 5 == 0) radius * 0.85f else radius * 0.92f
            val endRadius = radius * 0.98f
            val strokeWidth = if (i % 5 == 0) 3.dp.toPx() else 1.dp.toPx()

            val startX = center.x + startRadius * cos(Math.toRadians(angle.toDouble() - 90)).toFloat()
            val startY = center.y + startRadius * sin(Math.toRadians(angle.toDouble() - 90)).toFloat()
            val endX = center.x + endRadius * cos(Math.toRadians(angle.toDouble() - 90)).toFloat()
            val endY = center.y + endRadius * sin(Math.toRadians(angle.toDouble() - 90)).toFloat()

            drawLine(
                color = if (i % 5 == 0) color else grayColor,
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }

        // 短針（時）
        val hourAngle = (time.hour % 12 + time.minute / 60f) * 30f
        val hourHandLength = radius * 0.5f
        drawLine(
            color = color,
            start = center,
            end = Offset(
                center.x + hourHandLength * cos(Math.toRadians(hourAngle.toDouble() - 90)).toFloat(),
                center.y + hourHandLength * sin(Math.toRadians(hourAngle.toDouble() - 90)).toFloat()
            ),
            strokeWidth = 6.dp.toPx(),
            cap = StrokeCap.Round
        )

        // 長針（分）
        val minuteAngle = (time.minute + time.second / 60f) * 6f
        val minuteHandLength = radius * 0.75f
        drawLine(
            color = color,
            start = center,
            end = Offset(
                center.x + minuteHandLength * cos(Math.toRadians(minuteAngle.toDouble() - 90)).toFloat(),
                center.y + minuteHandLength * sin(Math.toRadians(minuteAngle.toDouble() - 90)).toFloat()
            ),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round
        )

        // 秒針
        val secondAngle = time.second * 6f
        val secondHandLength = radius * 0.9f
        drawLine(
            color = Color.Red.copy(alpha = alpha),
            start = center,
            end = Offset(
                center.x + secondHandLength * cos(Math.toRadians(secondAngle.toDouble() - 90)).toFloat(),
                center.y + secondHandLength * sin(Math.toRadians(secondAngle.toDouble() - 90)).toFloat()
            ),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )

        // 中心点
        drawCircle(
            color = color,
            radius = 4.dp.toPx(),
            center = center
        )
    }
}
