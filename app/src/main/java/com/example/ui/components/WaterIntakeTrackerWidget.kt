package com.example.ui.components

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.WaterTrackerCalculator
import com.example.ui.theme.LocalNeonPalette
import com.example.widget.WaterTrackerWidgetProvider

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WaterIntakeTrackerWidget(
    todayWaterMl: Int,
    dailyGoalMl: Int,
    glassSizeMl: Int,
    onAdjustWater: (Int) -> Unit,
    onSelectGlassSize: (Int) -> Unit,
    onPinWidgetFeedback: ((String) -> Unit)? = null,
    onOpenNutrition: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalNeonPalette.current
    val context = LocalContext.current

    val safeGoalMl = dailyGoalMl.coerceAtLeast(250)
    val safeGlassMl = glassSizeMl.coerceIn(100, 1000)
    val glassesDone = WaterTrackerCalculator.glassesConsumed(todayWaterMl, safeGlassMl)
    val goalGlasses = WaterTrackerCalculator.goalGlasses(safeGoalMl, safeGlassMl)
    val displayGlassCount = goalGlasses.coerceAtMost(16)
    val progress = WaterTrackerCalculator.progressRatio(todayWaterMl, safeGoalMl)
    val percent = WaterTrackerCalculator.progressPercent(todayWaterMl, safeGoalMl)
    val remainingMl = WaterTrackerCalculator.remainingMl(todayWaterMl, safeGoalMl)
    val remainingGlasses = WaterTrackerCalculator.remainingGlasses(todayWaterMl, safeGoalMl, safeGlassMl)
    val goalReached = todayWaterMl >= safeGoalMl

    val canPinHomeWidget = remember(context) {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            runCatching { AppWidgetManager.getInstance(context).isRequestPinAppWidgetSupported }
                .getOrDefault(false)
    }

    NeonGlassCard(
        modifier = modifier.testTag("water_tracker_card"),
        glowAccent = if (goalReached) palette.successGlow else palette.waterGlow,
        onClick = onOpenNutrition
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WaterDrop,
                    contentDescription = null,
                    tint = palette.waterGlow,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "WATER TRACKER",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.waterGlow
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = (if (goalReached) palette.successGlow else palette.waterGlow).copy(alpha = 0.18f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (goalReached) Icons.Rounded.CheckCircle else Icons.Rounded.LocalDrink,
                            contentDescription = null,
                            tint = if (goalReached) palette.successGlow else palette.waterGlow,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$glassesDone / $goalGlasses glasses",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (goalReached) palette.successGlow else palette.waterGlow
                        )
                    }
                }

                if (canPinHomeWidget) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.neonPrimary.copy(alpha = 0.16f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    val manager = AppWidgetManager.getInstance(context)
                                    val provider = ComponentName(context, WaterTrackerWidgetProvider::class.java)
                                    val requested = manager.requestPinAppWidget(provider, null, null)
                                    onPinWidgetFeedback?.invoke(
                                        if (requested) "Confirm on your home screen to add the Water Tracker widget"
                                        else "Add 'Water Intake Tracker' from your home screen widgets menu"
                                    )
                                }
                            }
                            .testTag("pin_water_widget_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = "Pin water widget to home screen",
                                tint = palette.neonPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Widget",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.neonPrimary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Main Liquid Tank + Daily Goal Readout
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(76.dp)
                    .height(108.dp)
            ) {
                HydrationWaveTank(
                    progress = progress,
                    modifier = Modifier
                        .width(76.dp)
                        .height(108.dp)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
                ) {
                    Text(
                        text = "$percent%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$todayWaterMl / $safeGoalMl ml",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (goalReached) {
                        "Daily hydration goal complete! (+20 pts)"
                    } else {
                        "$remainingMl ml ($remainingGlasses glasses) left today"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (goalReached) palette.successGlow else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearNeonBar(
                    progress = progress,
                    color = if (goalReached) palette.successGlow else palette.waterGlow,
                    height = 8.dp
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Glass Size Selector Chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WaterTrackerCalculator.GLASS_SIZES_ML.forEach { sizeMl ->
                        val selected = safeGlassMl == sizeMl
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) palette.waterGlow.copy(alpha = 0.24f) else palette.subtleFill,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (selected) palette.waterGlow else palette.subtleBorder
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onSelectGlassSize(sizeMl) }
                                .testTag("glass_size_chip_$sizeMl")
                        ) {
                            Text(
                                text = "${sizeMl}ml",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) palette.waterGlow else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Interactive Visual Water Glasses Grid (tap any glass to log/toggle)
        Text(
            text = "Tap a glass to log (${safeGlassMl}ml each)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("water_glasses_grid"),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (index in 0 until displayGlassCount) {
                val glassStartMl = index * safeGlassMl
                val glassFillRatio = ((todayWaterMl - glassStartMl).toFloat() / safeGlassMl).coerceIn(0f, 1f)
                WaterGlassCupTile(
                    index = index,
                    fillRatio = glassFillRatio,
                    waterColor = palette.waterGlow,
                    accentColor = palette.neonPrimary,
                    emptyBorderColor = palette.subtleBorder,
                    onClick = {
                        val delta = WaterTrackerCalculator.deltaForGlassTap(
                            tappedIndexZeroBased = index,
                            currentWaterMl = todayWaterMl,
                            glassSizeMl = safeGlassMl
                        )
                        if (delta != 0) onAdjustWater(delta)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quick Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onAdjustWater(-safeGlassMl) },
                enabled = todayWaterMl > 0,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("water_sub_glass_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = "Subtract one glass",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text("-1", style = MaterialTheme.typography.labelLarge)
            }

            Button(
                onClick = { onAdjustWater(safeGlassMl) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.waterGlow,
                    contentColor = if (palette.isDark) Color.Black else Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("water_add_250_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "+1 Glass (${safeGlassMl}ml)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }

            OutlinedButton(
                onClick = { onAdjustWater(500) },
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("water_add_500_button")
            ) {
                Text(
                    text = "+500ml",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.neonPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun WaterGlassCupTile(
    index: Int,
    fillRatio: Float,
    waterColor: Color,
    accentColor: Color,
    emptyBorderColor: Color,
    onClick: () -> Unit
) {
    val animatedFill by animateFloatAsState(
        targetValue = fillRatio.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 320),
        label = "glass_fill_$index"
    )
    val isFilled = animatedFill >= 0.99f

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = "Water glass ${index + 1}, ${(fillRatio * 100).toInt()} percent full"
            }
            .testTag("water_glass_cup_$index")
    ) {
        Canvas(modifier = Modifier.size(28.dp, 32.dp)) {
            val w = size.width
            val h = size.height
            val topInset = w * 0.08f
            val bottomInset = w * 0.20f

            val cupPath = Path().apply {
                moveTo(topInset, 2.dp.toPx())
                lineTo(w - topInset, 2.dp.toPx())
                lineTo(w - bottomInset, h - 2.dp.toPx())
                lineTo(bottomInset, h - 2.dp.toPx())
                close()
            }

            if (animatedFill > 0.02f) {
                clipPath(cupPath) {
                    val waterTop = h - (h - 3.dp.toPx()) * animatedFill
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                waterColor.copy(alpha = 0.92f),
                                accentColor.copy(alpha = 0.72f)
                            ),
                            startY = waterTop,
                            endY = h
                        ),
                        topLeft = Offset(0f, waterTop),
                        size = androidx.compose.ui.geometry.Size(w, h - waterTop)
                    )
                }
            }

            drawPath(
                path = cupPath,
                color = if (isFilled) waterColor else emptyBorderColor,
                style = Stroke(
                    width = if (isFilled) 2.dp.toPx() else 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}
