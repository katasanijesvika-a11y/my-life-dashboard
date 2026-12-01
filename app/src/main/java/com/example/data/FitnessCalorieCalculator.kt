package com.example.data

import com.example.data.local.WorkoutType
import kotlin.math.roundToInt

enum class WorkoutIntensity(
    val label: String,
    val multiplier: Float,
    val description: String
) {
    LIGHT("Light", 0.75f, "Warmup pace • easy conversational effort"),
    MODERATE("Moderate", 1.0f, "Steady training • controlled breathing"),
    VIGOROUS("Vigorous", 1.35f, "High output • heavy sweat & focus"),
    PEAK("Peak", 1.65f, "All-out effort • max heart rate zone");

    companion object {
        fun fromLabel(value: String): WorkoutIntensity =
            entries.firstOrNull { it.label.equals(value, ignoreCase = true) } ?: MODERATE
    }
}

object FitnessCalorieCalculator {
    val DURATION_PRESETS_MINS = listOf(15, 30, 45, 60, 90)

    fun kcalPerMinute(type: WorkoutType, intensity: WorkoutIntensity): Float {
        return type.kcalPerMin * intensity.multiplier
    }

    fun calculateCaloriesBurned(
        type: WorkoutType,
        durationMinutes: Int,
        intensity: WorkoutIntensity
    ): Int {
        val safeMinutes = durationMinutes.coerceIn(0, 600)
        return (safeMinutes * kcalPerMinute(type, intensity)).roundToInt()
    }

    fun defaultWorkoutTitle(type: WorkoutType, intensity: WorkoutIntensity): String {
        return "${intensity.label} ${type.label}"
    }

    fun intensityNote(intensity: WorkoutIntensity): String {
        return "${intensity.label} Intensity (x${intensity.multiplier})"
    }
}
