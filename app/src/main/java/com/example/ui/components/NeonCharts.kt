package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalNeonPalette
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

data class ChartEntry(
    val label: String,
    val value: Float
)

@Composable
fun NeonLineAreaChart(
    entries: List<ChartEntry>,
    maxValue: Float,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    lineColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    if (entries.isEmpty()) return

    val palette = LocalNeonPalette.current
    val safeMax = maxValue.coerceAtLeast(1f)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .pointerInput(entries) {
                    detectTapGestures { tapOffset ->
                        val stepX = if (entries.size > 1) size.width.toFloat() / (entries.size - 1) else size.width.toFloat()
                        val idx = (tapOffset.x / stepX).roundToInt().coerceIn(0, entries.lastIndex)
                        onSelectIndex(idx)
                    }
                }
        ) {
            val topPad = 14.dp.toPx()
            val bottomPad = 12.dp.toPx()
            val sidePad = 12.dp.toPx()
            val chartWidth = (size.width - sidePad * 2).coerceAtLeast(1f)
            val chartHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            // Subtle horizontal reference lines
            repeat(3) { step ->
                val y = topPad + (chartHeight / 2f) * step
                drawLine(
                    color = palette.subtleFill,
                    start = Offset(sidePad, y),
                    end = Offset(size.width - sidePad, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val points = entries.mapIndexed { idx, entry ->
                val x = if (entries.size == 1) size.width / 2f
                else sidePad + (chartWidth * idx / (entries.size - 1))
                val ratio = (entry.value / safeMax).coerceIn(0f, 1f)
                val y = topPad + chartHeight * (1f - ratio)
                Offset(x, y)
            }

            val linePath = Path().apply {
                points.forEachIndexed { idx, pt ->
                    if (idx == 0) {
                        moveTo(pt.x, pt.y)
                    } else {
                        val prev = points[idx - 1]
                        val ctrlX = (prev.x + pt.x) / 2f
                        cubicTo(ctrlX, prev.y, ctrlX, pt.y, pt.x, pt.y)
                    }
                }
            }

            val areaPath = Path().apply {
                addPath(linePath)
                lineTo(points.last().x, topPad + chartHeight)
                lineTo(points.first().x, topPad + chartHeight)
                close()
            }

            drawPath(
                path = areaPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        lineColor.copy(alpha = 0.34f),
                        secondaryColor.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    startY = topPad,
                    endY = topPad + chartHeight
                )
            )

            // Outer neon glow stroke
            drawPath(
                path = linePath,
                brush = Brush.horizontalGradient(listOf(lineColor, secondaryColor)),
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                alpha = 0.22f
            )

            // Main sharp neon curve
            drawPath(
                path = linePath,
                brush = Brush.horizontalGradient(listOf(lineColor, secondaryColor)),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Data point nodes
            points.forEachIndexed { idx, pt ->
                val isSelected = idx == selectedIndex
                if (isSelected) {
                    drawLine(
                        color = secondaryColor.copy(alpha = 0.45f),
                        start = Offset(pt.x, topPad),
                        end = Offset(pt.x, topPad + chartHeight),
                        strokeWidth = 1.5.dp.toPx()
                    )
                    drawCircle(
                        color = secondaryColor.copy(alpha = 0.28f),
                        radius = 12.dp.toPx(),
                        center = pt
                    )
                }
                drawCircle(
                    color = if (isSelected) secondaryColor else lineColor,
                    radius = if (isSelected) 5.5.dp.toPx() else 3.5.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = Color.White,
                    radius = if (isSelected) 2.2.dp.toPx() else 1.5.dp.toPx(),
                    center = pt
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            entries.forEachIndexed { idx, entry ->
                Text(
                    text = entry.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (idx == selectedIndex) FontWeight.Bold else FontWeight.Normal,
                    color = if (idx == selectedIndex) secondaryColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun NeonGroupedBarChart(
    labels: List<String>,
    primaryValues: List<Float>,
    secondaryValues: List<Float>,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    if (labels.isEmpty()) return
    val palette = LocalNeonPalette.current
    val maxVal = (primaryValues + secondaryValues).maxOrNull()?.coerceAtLeast(30f) ?: 60f

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
        ) {
            val topPad = 10.dp.toPx()
            val bottomPad = 6.dp.toPx()
            val usableHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)
            val groupWidth = size.width / labels.size
            val barWidth = (groupWidth * 0.24f).coerceIn(6.dp.toPx(), 16.dp.toPx())
            val gap = 4.dp.toPx()

            repeat(3) { step ->
                val y = topPad + (usableHeight / 2f) * step
                drawLine(
                    color = palette.subtleFill,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            labels.indices.forEach { idx ->
                val centerX = groupWidth * idx + groupWidth / 2f
                val v1 = primaryValues.getOrElse(idx) { 0f }
                val v2 = secondaryValues.getOrElse(idx) { 0f }

                val h1 = (v1 / maxVal).coerceIn(0f, 1f) * usableHeight
                val h2 = (v2 / maxVal).coerceIn(0f, 1f) * usableHeight

                if (h1 > 2f) {
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(primaryColor, primaryColor.copy(alpha = 0.45f))),
                        topLeft = Offset(centerX - barWidth - gap / 2f, topPad + usableHeight - h1),
                        size = Size(barWidth, h1),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                } else {
                    drawRoundRect(
                        color = palette.subtleFill,
                        topLeft = Offset(centerX - barWidth - gap / 2f, topPad + usableHeight - 4.dp.toPx()),
                        size = Size(barWidth, 4.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }

                if (h2 > 2f) {
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(secondaryColor, secondaryColor.copy(alpha = 0.45f))),
                        topLeft = Offset(centerX + gap / 2f, topPad + usableHeight - h2),
                        size = Size(barWidth, h2),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                } else {
                    drawRoundRect(
                        color = palette.subtleFill,
                        topLeft = Offset(centerX + gap / 2f, topPad + usableHeight - 4.dp.toPx()),
                        size = Size(barWidth, 4.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            labels.forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun HydrationWaveTank(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val palette = LocalNeonPalette.current
    val animatedFill by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700),
        label = "water_fill"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "water_wave")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Canvas(modifier = modifier) {
        val corner = 20.dp.toPx()
        val tankClip = Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = 0f,
                    top = 0f,
                    right = size.width,
                    bottom = size.height,
                    cornerRadius = CornerRadius(corner, corner)
                )
            )
        }

        // Tank background
        drawPath(
            path = tankClip,
            color = palette.subtleFill
        )

        if (animatedFill > 0.01f) {
            clipPath(tankClip) {
                val baseWaterY = size.height * (1f - animatedFill)
                val waveAmp = 5.dp.toPx() * (1f - animatedFill * 0.4f)
                val wavePath = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(0f, baseWaterY)
                    val steps = 24
                    for (i in 0..steps) {
                        val x = size.width * i / steps
                        val theta = (i.toFloat() / steps) * 2f * PI.toFloat() + phase
                        val y = baseWaterY + sin(theta) * waveAmp
                        lineTo(x, y)
                    }
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(
                    path = wavePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            palette.waterGlow.copy(alpha = 0.85f),
                            palette.neonPrimary.copy(alpha = 0.65f)
                        ),
                        startY = baseWaterY,
                        endY = size.height
                    )
                )
            }
        }

        drawRoundRect(
            color = palette.waterGlow.copy(alpha = 0.45f),
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}
