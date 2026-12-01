package com.example.data

import com.example.data.local.DateUtils
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.StudyTaskEntity
import com.example.data.local.TaskPriority

enum class CharacterRankTier(
    val tierNumber: Int,
    val title: String,
    val crestTag: String,
    val evolvedAvatarKey: String
) {
    NOVICE(1, "Novice Wanderer", "RANK I", "home"),
    APPRENTICE(2, "Focus Apprentice", "RANK II", "study_plan"),
    SCHOLAR(3, "Shadow Scholar", "RANK III", "vibe"),
    VANGUARD(4, "Neon Vanguard", "RANK IV", "fitness_boy"),
    RONIN(5, "Grandmaster Ronin", "RANK V", "progress");

    companion object {
        fun forLevel(level: Int): CharacterRankTier = when {
            level >= 10 -> RONIN
            level >= 7 -> VANGUARD
            level >= 5 -> SCHOLAR
            level >= 3 -> APPRENTICE
            else -> NOVICE
        }
    }
}

data class XpLevelState(
    val level: Int,
    val totalXp: Int,
    val taskXp: Int,
    val habitXp: Int,
    val completedTasksCount: Int,
    val completedHabitCheckinsCount: Int,
    val xpIntoCurrentLevel: Int,
    val xpRequiredForNextLevel: Int,
    val tier: CharacterRankTier
) {
    val progressRatio: Float
        get() = if (xpRequiredForNextLevel <= 0) 0f
        else (xpIntoCurrentLevel.toFloat() / xpRequiredForNextLevel.toFloat()).coerceIn(0f, 1f)

    val xpToNextLevel: Int
        get() = (xpRequiredForNextLevel - xpIntoCurrentLevel).coerceAtLeast(0)
}

object XpLevelCalculator {
    const val HABIT_COMPLETION_XP = 25

    fun taskXpValue(task: StudyTaskEntity): Int {
        if (!task.isCompleted) return 0
        return when (TaskPriority.fromLabel(task.priority)) {
            TaskPriority.HIGH -> 50
            TaskPriority.MEDIUM -> 35
            TaskPriority.LOW -> 25
        }
    }

    fun xpRequiredForLevel(level: Int): Int {
        val safeLevel = level.coerceAtLeast(1)
        return 100 + (safeLevel - 1) * 50
    }

    fun calculate(
        tasks: List<StudyTaskEntity>,
        completedHabitLogs: List<HabitLogEntity>,
        habits: List<HabitEntity> = emptyList(),
        todayKey: String = DateUtils.todayKey()
    ): XpLevelState {
        val completedTasks = tasks.filter { it.isCompleted }
        val taskXp = completedTasks.sumOf { taskXpValue(it) }

        // Deduplicate habit completions by (habitId, date) and include today's completed habits
        val uniqueHabitCompletions = mutableSetOf<Pair<Long, String>>()
        completedHabitLogs.forEach { log ->
            if (log.completed) {
                uniqueHabitCompletions.add(log.habitId to log.date)
            }
        }
        habits.forEach { habit ->
            if (habit.isCompletedOn(todayKey)) {
                uniqueHabitCompletions.add(habit.id to todayKey)
            }
        }

        val habitCount = uniqueHabitCompletions.size
        val habitXp = habitCount * HABIT_COMPLETION_XP
        val totalXp = (taskXp + habitXp).coerceAtLeast(0)

        var currentLevel = 1
        var remainingXp = totalXp
        var neededForNext = xpRequiredForLevel(currentLevel)

        while (remainingXp >= neededForNext) {
            remainingXp -= neededForNext
            currentLevel += 1
            neededForNext = xpRequiredForLevel(currentLevel)
        }

        return XpLevelState(
            level = currentLevel,
            totalXp = totalXp,
            taskXp = taskXp,
            habitXp = habitXp,
            completedTasksCount = completedTasks.size,
            completedHabitCheckinsCount = habitCount,
            xpIntoCurrentLevel = remainingXp,
            xpRequiredForNextLevel = neededForNext,
            tier = CharacterRankTier.forLevel(currentLevel)
        )
    }
}
