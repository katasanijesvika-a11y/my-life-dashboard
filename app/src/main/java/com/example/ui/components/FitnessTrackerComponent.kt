package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FitnessCalorieCalculator
import com.example.data.WorkoutIntensity
import com.example.data.local.WorkoutType
import com.example.ui.theme.LocalNeonPalette
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FitnessTrackerComponent(
    todayWorkoutMinutes: Int,
    todayWorkoutCalories: Int,
    dailyWorkoutGoalMins: Int,
    onLogWorkout: (
        title: String,
        type: WorkoutType,
        durationMinutes: Int,
        caloriesBurned: Int,
        setsSummary: String,
        notes: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNeonPalette.current

    var selectedType by remember { mutableStateOf(WorkoutType.STRENGTH) }
    var durationMinutes by remember { mutableIntStateOf(45) }
    var selectedIntensity by remember { mutableStateOf(WorkoutIntensity.MODERATE) }
    var customTitle by remember { mutableStateOf("") }

    val intensityColor = when (selectedIntensity) {
        WorkoutIntensity.LIGHT -> palette.waterGlow
        WorkoutIntensity.MODERATE -> palette.neonPrimary
        WorkoutIntensity.VIGOROUS -> palette.neonPink
        WorkoutIntensity.PEAK -> palette.warningGlow
    }

    val estimatedCalories = remember(selectedType, durationMinutes, selectedIntensity) {
        FitnessCalorieCalculator.calculateCaloriesBurned(
            type = selectedType,
            durationMinutes = durationMinutes,
            intensity = selectedIntensity
        )
    }
    val kcalPerMinRate = remember(selectedType, selectedIntensity) {
        FitnessCalorieCalculator.kcalPerMinute(selectedType, selectedIntensity)
    }
    val goalRatio = (todayWorkoutMinutes.toFloat() / dailyWorkoutGoalMins.coerceAtLeast(1)).coerceIn(0f, 1f)

    NeonGlassCard(
        modifier = modifier.testTag("fitness_tracker_component"),
        glowAccent = intensityColor
    ) {
        // Header + Today's Burn Summary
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
                    imageVector = Icons.Rounded.FitnessCenter,
                    contentDescription = null,
                    tint = intensityColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "FITNESS TRACKER",
                    style = MaterialTheme.typography.labelMedium,
                    color = intensityColor
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = palette.neonPink.copy(alpha = 0.16f)
            ) {
                Text(
                    text = "${todayWorkoutMinutes}/${dailyWorkoutGoalMins}m • $todayWorkoutCalories kcal",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.neonPink,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        LinearNeonBar(
            progress = goalRatio,
            color = intensityColor,
            height = 6.dp
        )

        Spacer(Modifier.height(14.dp))

        // Dynamic Calorie Burn Calculation Banner
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = intensityColor.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, intensityColor.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("fitness_calories_preview")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = intensityColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "ESTIMATED CALORIES BURNED",
                            style = MaterialTheme.typography.labelSmall,
                            color = intensityColor
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${selectedType.label} • ${durationMinutes} min • ${selectedIntensity.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            "%.1f kcal/min (x%.2f intensity)",
                            kcalPerMinRate,
                            selectedIntensity.multiplier
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$estimatedCalories",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = intensityColor
                    )
                    Text(
                        text = "kcal",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // 1. Workout Type Selector
        Text(
            text = "Workout Type",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            items(WorkoutType.entries) { type ->
                NeonFilterChip(
                    label = "${type.label} (${type.kcalPerMin}/m)",
                    selected = selectedType == type,
                    accentColor = intensityColor,
                    onClick = { selectedType = type },
                    modifier = Modifier.testTag("workout_type_chip_${type.name.lowercase()}")
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // 2. Duration Selector (Slider + Presets)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = palette.neonPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Duration",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "$durationMinutes min",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = palette.neonPink
            )
        }
        Slider(
            value = durationMinutes.toFloat(),
            onValueChange = { durationMinutes = (it / 5f).roundToInt() * 5 },
            valueRange = 5f..120f,
            colors = SliderDefaults.colors(
                thumbColor = intensityColor,
                activeTrackColor = intensityColor,
                inactiveTrackColor = palette.subtleFill
            ),
            modifier = Modifier.testTag("fitness_duration_slider")
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FitnessCalorieCalculator.DURATION_PRESETS_MINS.forEach { presetMins ->
                NeonFilterChip(
                    label = "${presetMins}m",
                    selected = durationMinutes == presetMins,
                    accentColor = palette.neonPrimary,
                    onClick = { durationMinutes = presetMins },
                    modifier = Modifier.testTag("duration_preset_$presetMins")
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // 3. Intensity Level Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = intensityColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Intensity Level",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "x${selectedIntensity.multiplier}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = intensityColor
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WorkoutIntensity.entries.forEach { level ->
                val isSelected = selectedIntensity == level
                val chipColor = when (level) {
                    WorkoutIntensity.LIGHT -> palette.waterGlow
                    WorkoutIntensity.MODERATE -> palette.neonPrimary
                    WorkoutIntensity.VIGOROUS -> palette.neonPink
                    WorkoutIntensity.PEAK -> palette.warningGlow
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) chipColor.copy(alpha = 0.22f) else palette.subtleFill,
                    border = BorderStroke(1.dp, if (isSelected) chipColor else palette.subtleBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { selectedIntensity = level }
                        .testTag("intensity_chip_${level.name.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = level.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) chipColor else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = "x${level.multiplier}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) chipColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = selectedIntensity.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(12.dp))

        // 4. Optional Session Title + Primary Log Button
        OutlinedTextField(
            value = customTitle,
            onValueChange = { customTitle = it },
            label = { Text("Workout title (optional)") },
            placeholder = { Text(FitnessCalorieCalculator.defaultWorkoutTitle(selectedType, selectedIntensity)) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = intensityColor,
                unfocusedBorderColor = palette.subtleBorder,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("fitness_tracker_title_input")
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                val resolvedTitle = customTitle.trim().ifEmpty {
                    FitnessCalorieCalculator.defaultWorkoutTitle(selectedType, selectedIntensity)
                }
                onLogWorkout(
                    resolvedTitle,
                    selectedType,
                    durationMinutes,
                    estimatedCalories,
                    "${durationMinutes}m • ${selectedIntensity.label} Intensity",
                    FitnessCalorieCalculator.intensityNote(selectedIntensity)
                )
                customTitle = ""
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = intensityColor,
                contentColor = if (palette.isDark && selectedIntensity == WorkoutIntensity.LIGHT) Color.Black else Color.White
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("log_fitness_tracker_button")
        ) {
            Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = "Log Workout • $estimatedCalories kcal (+50 pts)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
