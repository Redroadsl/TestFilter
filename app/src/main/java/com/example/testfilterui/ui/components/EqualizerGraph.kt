package com.example.testfilterui.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.ln
import kotlin.math.pow

@Composable
fun EqualizerGraph(
    bands: List<Float>,
    frequencies: List<Float>,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val fillColor = lineColor.copy(alpha = 0.15f)
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Canvas(modifier = modifier.fillMaxWidth()) {
        val w = size.width
        val h = size.height
        val padding = 24f
        val graphLeft = padding
        val graphRight = w - padding
        val graphTop = padding
        val graphBottom = h - padding
        val graphW = graphRight - graphLeft
        val graphH = graphBottom - graphTop
        val centerY = (graphTop + graphBottom) / 2f

        val minFreq = 20f
        val maxFreq = 20000f
        val minGain = -12f
        val maxGain = 12f

        fun freqToX(freq: Float): Float {
            val norm = (ln(freq / minFreq) / ln(maxFreq / minFreq)).coerceIn(0f, 1f)
            return graphLeft + norm * graphW
        }

        fun gainToY(gain: Float): Float {
            val norm = (gain - minGain) / (maxGain - minGain)
            return graphBottom - norm * graphH
        }

        drawLine(gridColor, Offset(graphLeft, centerY), Offset(graphRight, centerY), strokeWidth = 1f)

        val gridLines = listOf(-6f, 6f)
        for (g in gridLines) {
            val y = gainToY(g)
            drawLine(gridColor.copy(alpha = 0.3f), Offset(graphLeft, y), Offset(graphRight, y), strokeWidth = 1f)
        }

        val freqLabels = listOf(63f, 250f, 1000f, 4000f, 16000f)
        for (f in freqLabels) {
            val x = freqToX(f)
            drawLine(gridColor.copy(alpha = 0.2f), Offset(x, graphTop), Offset(x, graphBottom), strokeWidth = 1f)
        }

        val path = Path()
        val fillPath = Path()
        val points = bands.indices.map { i ->
            Offset(freqToX(frequencies[i]), gainToY(bands[i]))
        }

        if (points.isNotEmpty()) {
            path.moveTo(points[0].x, points[0].y)
            fillPath.moveTo(points[0].x, centerY)

            for (i in 1 until points.size) {
                val cx1 = (points[i - 1].x + points[i].x) / 2f
                path.cubicTo(cx1, points[i - 1].y, cx1, points[i].y, points[i].x, points[i].y)
                fillPath.cubicTo(cx1, points[i - 1].y, cx1, points[i].y, points[i].x, points[i].y)
            }
            fillPath.lineTo(points.last().x, centerY)
            fillPath.close()

            drawPath(fillPath, fillColor)
            drawPath(path, lineColor, style = Stroke(width = 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))

            for (p in points) {
                drawCircle(lineColor, 4f, p)
                drawCircle(Color.White, 2f, p)
            }
        }
    }
}
