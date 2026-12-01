package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class RoutineBlock(val label: String) {
    MORNING("Morning"),
    AFTERNOON("Afternoon"),
    EVENING("Evening"),
    NIGHT("Night");

    companion object {
        fun fromLabel(value: String): RoutineBlock =
            entries.firstOrNull { it.label.equals(value, ignoreCase = true) } ?: MORNING
    }
}

enum class WorkoutType(val label: String, val kcalPerMin: Int) {
    STRENGTH("Strength", 7),
    CARDIO("Cardio", 10),
    HIIT("HIIT", 12),
    RUNNING("Running", 11),
    CYCLING("Cycling", 9),
    MOBILITY("Mobility", 4),
    YOGA("Yoga", 4);

    companion object {
        fun fromLabel(value: String): WorkoutType =
            entries.firstOrNull { it.label.equals(value, ignoreCase = true) } ?: STRENGTH
    }
}

enum class TaskPriority(val label: String, val rank: Int) {
    HIGH("High", 0),
    MEDIUM("Medium", 1),
    LOW("Low", 2);

    companion object {
        fun fromLabel(value: String): TaskPriority =
            entries.firstOrNull { it.label.equals(value, ignoreCase = true) } ?: MEDIUM
    }
}

enum class MealCategory(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACK("Snack");

    companion object {
        fun fromLabel(value: String): MealCategory =
            entries.firstOrNull { it.label.equals(value, ignoreCase = true) } ?: LUNCH
    }
}

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val routineBlock: String = RoutineBlock.MORNING.label,
    val streak: Int = 0,
    val lastCompletedDate: String = "",
    val targetDaysPerWeek: Int = 7,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun isCompletedOn(dateKey: String): Boolean = lastCompletedDate == dateKey
}

@Entity(tableName = "habit_logs", primaryKeys = ["habitId", "date"])
data class HabitLogEntity(
    val habitId: Long,
    val date: String,
    val completed: Boolean = true
)

@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String = WorkoutType.STRENGTH.label,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val setsSummary: String = "",
    val notes: String = "",
    val date: String = DateUtils.todayKey(),
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_tasks")
data class StudyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String,
    val priority: String = TaskPriority.MEDIUM.label,
    val dueDate: String = DateUtils.todayKey(),
    val estimatedMinutes: Int = 45,
    val loggedMinutes: Int = 0,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val durationMinutes: Int,
    val date: String = DateUtils.todayKey(),
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_vault_items")
data class StudyVaultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String,
    val contentText: String = "",
    val attachmentName: String = "",
    val localFilePath: String = "",
    val mimeType: String = "text/plain",
    val sourceLabel: String = "My Learnings",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "meals")
data class MealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val mealType: String = MealCategory.LUNCH.label,
    val calories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val date: String = DateUtils.todayKey(),
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey val date: String,
    val amountMl: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "step_logs")
data class StepLogEntity(
    @PrimaryKey val date: String,
    val steps: Int = 0,
    val goalAwarded: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "workout_splits")
data class WorkoutSplitEntity(
    @PrimaryKey val dayIndex: Int, // 1=Mon .. 7=Sun
    val dayName: String,
    val focusArea: String,
    val exercisesList: String,
    val isRestDay: Boolean = false
)

@Entity(tableName = "workout_chat_messages")
data class WorkoutChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayName: String,
    val senderType: String, // "USER" or "COACH"
    val message: String,
    val tag: String = "NOTE", // "COMPLETED", "MISSED", "NOTE"
    val date: String = DateUtils.todayKey(),
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "point_events")
data class PointEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val pointsDelta: Int,
    val category: String,
    val date: String = DateUtils.todayKey(),
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlist_tracks")
data class PlaylistTrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val artist: String,
    val playlistName: String = "Favorites",
    val uriString: String,
    val isFavorite: Boolean = true,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "plan_reminders")
data class PlanReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String = "",
    val date: String = DateUtils.todayKey(),
    val hour: Int = 9,
    val minute: Int = 0,
    val notifyEnabled: Boolean = true,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
