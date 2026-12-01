package com.example.data

import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.PlanReminderEntity
import com.example.data.local.PointEventEntity
import com.example.data.local.StudyTaskEntity
import com.example.data.local.WorkoutEntity
import com.example.data.local.WorkoutSplitEntity

object DisciplinePenaltyCalculator {
    const val HABIT_MISSED_POINTS = -15
    const val WORKOUT_SKIPPED_POINTS = -25
    const val STUDY_TASK_MISSED_POINTS = -20
    const val PLAN_MISSED_POINTS = -15

    fun habitMissedTitle(habitTitle: String): String = "Missed routine: $habitTitle"

    fun workoutSkippedTitle(dayName: String, focusArea: String): String =
        "Skipped workout ($dayName - $focusArea)"

    fun studyTaskMissedTitle(taskTitle: String): String = "Missed study task: $taskTitle"

    fun planMissedTitle(planTitle: String): String = "Missed plan: $planTitle"

    fun isHabitPenalizedOn(
        habit: HabitEntity,
        dateKey: String,
        pointEvents: List<PointEventEntity>
    ): Boolean {
        val expectedTitle = habitMissedTitle(habit.title)
        return pointEvents.any {
            it.date == dateKey && it.pointsDelta < 0 && it.title == expectedTitle
        }
    }

    fun isWorkoutSkippedOn(
        dateKey: String,
        dayName: String?,
        pointEvents: List<PointEventEntity>
    ): Boolean {
        return pointEvents.any { event ->
            event.date == dateKey &&
                event.pointsDelta < 0 &&
                event.category == "Missed" &&
                (
                    event.title.startsWith("Skipped workout") ||
                        event.title.startsWith("Missed workout") ||
                        (!dayName.isNullOrBlank() && event.title.contains(dayName, ignoreCase = true))
                    )
        }
    }

    fun isStudyTaskPenalizedOn(
        task: StudyTaskEntity,
        dateKey: String,
        pointEvents: List<PointEventEntity>
    ): Boolean {
        val expectedTitle = studyTaskMissedTitle(task.title)
        return pointEvents.any {
            it.date == dateKey && it.pointsDelta < 0 && it.title == expectedTitle
        }
    }

    fun isPlanPenalizedOn(
        plan: PlanReminderEntity,
        pointEvents: List<PointEventEntity>
    ): Boolean {
        val expectedTitle = planMissedTitle(plan.title)
        return pointEvents.any {
            it.date == plan.date && it.pointsDelta < 0 && it.title == expectedTitle
        }
    }

    /**
     * Evaluates a completed past [dateKey] and produces negative [PointEventEntity] rows
     * for any uncompleted routine habits, skipped Mon-Sat scheduled workouts, unfinished
     * study tasks due on [dateKey], or unfinished plans scheduled on [dateKey].
     *
     * Existing minus-point events on [dateKey] are checked so no item or workout is ever
     * penalized twice for the same date.
     */
    fun evaluateMissedEventsForDate(
        dateKey: String,
        dayOfWeekIndex: Int,
        endOfDateMillis: Long,
        habits: List<HabitEntity>,
        habitLogsForDate: List<HabitLogEntity>,
        workoutsForDate: List<WorkoutEntity>,
        workoutSplits: List<WorkoutSplitEntity>,
        studyTasks: List<StudyTaskEntity>,
        plansForDate: List<PlanReminderEntity>,
        existingPointEventsForDate: List<PointEventEntity>,
        completedWorkoutDayNamesForDate: Set<String> = emptySet()
    ): List<PointEventEntity> {
        val generated = mutableListOf<PointEventEntity>()
        val combinedEventsForDate = existingPointEventsForDate.toMutableList()

        fun addPenalty(title: String, delta: Int) {
            val event = PointEventEntity(
                title = title,
                pointsDelta = delta,
                category = "Missed",
                date = dateKey
            )
            generated.add(event)
            combinedEventsForDate.add(event)
        }

        // 1. Scheduled Mon-Sat Workout Check (skip Rest Days like Sunday)
        val scheduledSplit = workoutSplits.firstOrNull { it.dayIndex == dayOfWeekIndex }
        if (scheduledSplit != null && !scheduledSplit.isRestDay) {
            val hasLoggedWorkout = workoutsForDate.isNotEmpty() ||
                existingPointEventsForDate.any { it.category == "Fitness" && it.pointsDelta > 0 } ||
                completedWorkoutDayNamesForDate.any { it.equals(scheduledSplit.dayName, ignoreCase = true) }

            if (!hasLoggedWorkout && !isWorkoutSkippedOn(dateKey, scheduledSplit.dayName, combinedEventsForDate)) {
                addPenalty(
                    title = workoutSkippedTitle(scheduledSplit.dayName, scheduledSplit.focusArea),
                    delta = WORKOUT_SKIPPED_POINTS
                )
            }
        }

        // 2. Unfinished Routine Habits that existed on or before dateKey
        val completedHabitIds = habitLogsForDate
            .filter { it.completed }
            .map { it.habitId }
            .toSet()

        habits.forEach { habit ->
            val existedOnDate = habit.createdAt <= endOfDateMillis
            val doneOnDate = habit.id in completedHabitIds || habit.lastCompletedDate == dateKey
            if (existedOnDate && !doneOnDate && !isHabitPenalizedOn(habit, dateKey, combinedEventsForDate)) {
                addPenalty(
                    title = habitMissedTitle(habit.title),
                    delta = HABIT_MISSED_POINTS
                )
            }
        }

        // 3. Unfinished Study Tasks due on dateKey
        studyTasks.forEach { task ->
            if (task.dueDate == dateKey && !task.isCompleted &&
                !isStudyTaskPenalizedOn(task, dateKey, combinedEventsForDate)
            ) {
                addPenalty(
                    title = studyTaskMissedTitle(task.title),
                    delta = STUDY_TASK_MISSED_POINTS
                )
            }
        }

        // 4. Unfinished Plans / Remembrances scheduled for dateKey
        plansForDate.forEach { plan ->
            if (!plan.isDone && !isPlanPenalizedOn(plan, combinedEventsForDate)) {
                addPenalty(
                    title = planMissedTitle(plan.title),
                    delta = PLAN_MISSED_POINTS
                )
            }
        }

        return generated
    }
}
