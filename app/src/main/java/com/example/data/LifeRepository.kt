package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.example.data.local.DateUtils
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.LifeDatabase
import com.example.data.local.MealCategory
import com.example.data.local.MealEntity
import com.example.data.local.PlanReminderEntity
import com.example.data.local.PlaylistTrackEntity
import com.example.data.local.PointEventEntity
import com.example.data.local.RoutineBlock
import com.example.data.local.StepLogEntity
import com.example.data.local.StudySessionEntity
import com.example.data.local.StudyTaskEntity
import com.example.data.local.StudyVaultEntity
import com.example.data.local.TaskPriority
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.WaterLogEntity
import com.example.data.local.WorkoutChatMessageEntity
import com.example.data.local.WorkoutEntity
import com.example.data.local.WorkoutSplitEntity
import com.example.data.local.WorkoutType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

class LifeRepository(
    private val db: LifeDatabase,
    val preferencesRepo: UserPreferencesRepository
) {
    private val habitDao = db.habitDao()
    private val workoutDao = db.workoutDao()
    private val studyDao = db.studyDao()
    private val nutritionDao = db.nutritionDao()
    private val waterDao = db.waterDao()
    private val stepDao = db.stepDao()
    private val pointsDao = db.pointsDao()
    private val musicDao = db.musicDao()
    private val planReminderDao = db.planReminderDao()

    val habitsFlow: Flow<List<HabitEntity>> = habitDao.observeAllHabits()
    val habitLogs7DaysFlow: Flow<List<HabitLogEntity>> =
        habitDao.observeLogsSince(DateUtils.daysAgoKey(6))
    val allCompletedHabitLogsFlow: Flow<List<HabitLogEntity>> =
        habitDao.observeAllCompletedHabitLogs()
    val workoutsFlow: Flow<List<WorkoutEntity>> = workoutDao.observeAllWorkouts()
    val workoutSplitsFlow: Flow<List<WorkoutSplitEntity>> = workoutDao.observeWorkoutSplits()
    val workoutChatFlow: Flow<List<WorkoutChatMessageEntity>> = workoutDao.observeWorkoutChat()
    val studyTasksFlow: Flow<List<StudyTaskEntity>> = studyDao.observeAllTasks()
    val studySessionsFlow: Flow<List<StudySessionEntity>> = studyDao.observeAllSessions()
    val studyVaultFlow: Flow<List<StudyVaultEntity>> = studyDao.observeStudyVault()
    val mealsFlow: Flow<List<MealEntity>> = nutritionDao.observeAllMeals()
    val waterLogsFlow: Flow<List<WaterLogEntity>> = waterDao.observeAllWaterLogs()
    val stepLogsFlow: Flow<List<StepLogEntity>> = stepDao.observeAllStepLogs()
    val pointEventsFlow: Flow<List<PointEventEntity>> = pointsDao.observeAllPointEvents()
    val playlistTracksFlow: Flow<List<PlaylistTrackEntity>> = musicDao.observeAllTracks()
    val planRemindersFlow: Flow<List<PlanReminderEntity>> = planReminderDao.observeAllPlans()
    val preferencesFlow: Flow<UserPreferences> = preferencesRepo.preferencesFlow

    suspend fun seedInitialDataIfNeeded() {
        val prefs = preferencesFlow.first()
        if (!prefs.hasSeededInitialData) {
            populateDefaultSampleData()
            preferencesRepo.markSeeded()
            preferencesRepo.updateLastAuditedDate(DateUtils.daysAgoKey(1))
        } else if (prefs.lastAuditedDate.isBlank()) {
            preferencesRepo.updateLastAuditedDate(DateUtils.daysAgoKey(1))
        }
    }

    suspend fun restoreSampleData() {
        clearAllLocalData()
        populateDefaultSampleData()
        preferencesRepo.updateLastAuditedDate(DateUtils.daysAgoKey(1))
    }

    suspend fun clearAllLocalData() {
        habitDao.clearHabitLogs()
        habitDao.clearHabits()
        workoutDao.clearWorkouts()
        workoutDao.clearWorkoutChat()
        studyDao.clearTasks()
        studyDao.clearSessions()
        studyDao.clearVaultItems()
        nutritionDao.clearMeals()
        waterDao.clearWaterLogs()
        stepDao.clearStepLogs()
        pointsDao.clearPointEvents()
        musicDao.clearTracks()
        planReminderDao.clearPlans()
        preferencesRepo.updateLastAuditedDate(DateUtils.daysAgoKey(1))
    }

    private suspend fun populateDefaultSampleData() {
        val today = DateUtils.todayKey()
        val yesterday = DateUtils.daysAgoKey(1)

        val initialHabits = listOf(
            HabitEntity(
                title = "Morning Hydration (500ml)",
                routineBlock = RoutineBlock.MORNING.label,
                streak = 6,
                lastCompletedDate = today,
                sortOrder = 0
            ),
            HabitEntity(
                title = "15m Mobility & Sunlight",
                routineBlock = RoutineBlock.MORNING.label,
                streak = 4,
                lastCompletedDate = yesterday,
                sortOrder = 1
            ),
            HabitEntity(
                title = "Deep Focus Block (No Phone)",
                routineBlock = RoutineBlock.AFTERNOON.label,
                streak = 5,
                lastCompletedDate = today,
                sortOrder = 2
            ),
            HabitEntity(
                title = "High-Protein Post-Workout Meal",
                routineBlock = RoutineBlock.EVENING.label,
                streak = 3,
                lastCompletedDate = yesterday,
                sortOrder = 3
            ),
            HabitEntity(
                title = "Plan Tomorrow & Digital Sunset",
                routineBlock = RoutineBlock.NIGHT.label,
                streak = 7,
                lastCompletedDate = yesterday,
                sortOrder = 4
            )
        )
        habitDao.insertHabits(initialHabits)

        val savedHabits = habitDao.observeAllHabits().first()
        val habitLogs = mutableListOf<HabitLogEntity>()
        savedHabits.forEachIndexed { idx, habit ->
            for (d in 1..6) {
                if ((idx + d) % 4 != 0) {
                    habitLogs.add(HabitLogEntity(habit.id, DateUtils.daysAgoKey(d), true))
                }
            }
            if (habit.lastCompletedDate == today) {
                habitLogs.add(HabitLogEntity(habit.id, today, true))
            }
        }
        habitDao.upsertHabitLogs(habitLogs)

        workoutDao.upsertWorkoutSplits(defaultWorkoutSplits())

        workoutDao.insertWorkouts(
            listOf(
                WorkoutEntity(
                    title = "Upper Body Neon Push",
                    type = WorkoutType.STRENGTH.label,
                    durationMinutes = 48,
                    caloriesBurned = 340,
                    setsSummary = "4x10 Incline Press • 3x12 Lateral Raises",
                    notes = "Felt strong on final set",
                    date = today
                ),
                WorkoutEntity(
                    title = "Midnight Skyline Run",
                    type = WorkoutType.CARDIO.label,
                    durationMinutes = 32,
                    caloriesBurned = 310,
                    setsSummary = "5.1 km steady pace",
                    date = DateUtils.daysAgoKey(1)
                ),
                WorkoutEntity(
                    title = "Full Body Hypertrophy",
                    type = WorkoutType.STRENGTH.label,
                    durationMinutes = 55,
                    caloriesBurned = 390,
                    setsSummary = "Squats • RDL • Pull-ups",
                    date = DateUtils.daysAgoKey(3)
                )
            )
        )

        workoutDao.insertChatMessages(
            listOf(
                WorkoutChatMessageEntity(
                    dayName = "Monday",
                    senderType = "COACH",
                    message = "Mon–Sat Split loaded! Check in here after Chest, Triceps, Biceps, Shoulders, Back, or Legs—or tell me if you missed an exercise so we track it.",
                    tag = "NOTE",
                    date = today
                ),
                WorkoutChatMessageEntity(
                    dayName = "Monday",
                    senderType = "USER",
                    message = "Completed Bench Press & Incline DB Flyes! Energy was high.",
                    tag = "COMPLETED",
                    date = today
                )
            )
        )

        studyDao.insertTasks(
            listOf(
                StudyTaskEntity(
                    title = "Review DBMS Normalization & Indexing",
                    subject = "DBMS",
                    priority = TaskPriority.HIGH.label,
                    dueDate = today,
                    estimatedMinutes = 50,
                    loggedMinutes = 25,
                    isCompleted = false
                ),
                StudyTaskEntity(
                    title = "Algorithms: Dynamic Programming Set",
                    subject = "Algorithms",
                    priority = TaskPriority.HIGH.label,
                    dueDate = today,
                    estimatedMinutes = 60,
                    loggedMinutes = 0,
                    isCompleted = false
                ),
                StudyTaskEntity(
                    title = "UI Design System Case Study Notes",
                    subject = "Design",
                    priority = TaskPriority.MEDIUM.label,
                    dueDate = today,
                    estimatedMinutes = 30,
                    loggedMinutes = 30,
                    isCompleted = true
                )
            )
        )

        studyDao.insertSessions(
            listOf(
                StudySessionEntity(subject = "DBMS", durationMinutes = 50, date = today),
                StudySessionEntity(subject = "Algorithms", durationMinutes = 75, date = DateUtils.daysAgoKey(1)),
                StudySessionEntity(subject = "DBMS", durationMinutes = 90, date = DateUtils.daysAgoKey(2)),
                StudySessionEntity(subject = "Design", durationMinutes = 45, date = DateUtils.daysAgoKey(3)),
                StudySessionEntity(subject = "Algorithms", durationMinutes = 60, date = DateUtils.daysAgoKey(4))
            )
        )

        studyDao.insertVaultItems(
            listOf(
                StudyVaultEntity(
                    title = "DBMS B+ Trees & ACID Key Takeaways",
                    subject = "DBMS",
                    contentText = "B+ Trees store all row pointers at leaf nodes linked sequentially for fast range queries. 3NF removes transitive dependencies.",
                    sourceLabel = "My Learnings"
                ),
                StudyVaultEntity(
                    title = "DP Patterns Cheat Sheet (College Portal)",
                    subject = "Algorithms",
                    contentText = "0/1 Knapsack, LIS, Coin Change, Edit Distance — always define state dp[i][w] and base case before coding.",
                    sourceLabel = "College Notes"
                )
            )
        )

        nutritionDao.insertMeals(
            listOf(
                MealEntity(
                    name = "Blueberry Greek Yogurt & Nuts",
                    mealType = MealCategory.BREAKFAST.label,
                    calories = 420,
                    proteinGrams = 32,
                    carbsGrams = 34,
                    fatGrams = 18,
                    date = today
                ),
                MealEntity(
                    name = "Herb Grilled Chicken, Rice & Egg",
                    mealType = MealCategory.LUNCH.label,
                    calories = 680,
                    proteinGrams = 54,
                    carbsGrams = 66,
                    fatGrams = 20,
                    date = today
                )
            )
        )

        waterDao.upsertWaterLogs(
            listOf(
                WaterLogEntity(date = today, amountMl = 1750),
                WaterLogEntity(date = DateUtils.daysAgoKey(1), amountMl = 2750),
                WaterLogEntity(date = DateUtils.daysAgoKey(2), amountMl = 3000),
                WaterLogEntity(date = DateUtils.daysAgoKey(3), amountMl = 2250),
                WaterLogEntity(date = DateUtils.daysAgoKey(4), amountMl = 2500),
                WaterLogEntity(date = DateUtils.daysAgoKey(5), amountMl = 2000),
                WaterLogEntity(date = DateUtils.daysAgoKey(6), amountMl = 3000)
            )
        )

        stepDao.upsertStepLogs(
            listOf(
                StepLogEntity(date = today, steps = 4250),
                StepLogEntity(date = DateUtils.daysAgoKey(1), steps = 8420, goalAwarded = true),
                StepLogEntity(date = DateUtils.daysAgoKey(2), steps = 6890),
                StepLogEntity(date = DateUtils.daysAgoKey(3), steps = 9150, goalAwarded = true),
                StepLogEntity(date = DateUtils.daysAgoKey(4), steps = 7340),
                StepLogEntity(date = DateUtils.daysAgoKey(5), steps = 5400),
                StepLogEntity(date = DateUtils.daysAgoKey(6), steps = 8100, goalAwarded = true)
            )
        )

        pointsDao.insertPointEvents(
            listOf(
                PointEventEntity(title = "Completed Morning Hydration", pointsDelta = 20, category = "Routine", date = today),
                PointEventEntity(title = "Logged Upper Body Neon Push", pointsDelta = 50, category = "Fitness", date = today),
                PointEventEntity(title = "50m DBMS Focus Session", pointsDelta = 25, category = "Study", date = today)
            )
        )

        musicDao.insertTracks(
            listOf(
                PlaylistTrackEntity(
                    title = "Midnight Butterfly Lo-Fi",
                    artist = "Anime Study Radio",
                    playlistName = "Focus & Study",
                    uriString = "raw://track_midnight_butterfly",
                    isFavorite = true
                ),
                PlaylistTrackEntity(
                    title = "Violet Night Drift",
                    artist = "Synth Sanctuary",
                    playlistName = "Focus & Study",
                    uriString = "raw://track_violet_focus",
                    isFavorite = true
                ),
                PlaylistTrackEntity(
                    title = "Neon Gym Pulse",
                    artist = "Cyber Sakura",
                    playlistName = "Workout Boost",
                    uriString = "raw://track_neon_gym_pulse",
                    isFavorite = true
                )
            )
        )

        planReminderDao.insertPlans(
            listOf(
                PlanReminderEntity(
                    title = "DBMS Lecture & Lab Notes Review",
                    notes = "Save slides from college portal into Study Vault",
                    date = today,
                    hour = 17,
                    minute = 30,
                    notifyEnabled = true
                ),
                PlanReminderEntity(
                    title = "Chest & Triceps Gym Session",
                    notes = "Log sets & check in on Fitness Chat",
                    date = today,
                    hour = 19,
                    minute = 0,
                    notifyEnabled = true
                )
            )
        )
    }

    private fun defaultWorkoutSplits(): List<WorkoutSplitEntity> = listOf(
        WorkoutSplitEntity(1, "Monday", "Chest & Triceps", "Flat Bench Press 4x8, Incline DB Press 3x10, Cable Flyes 3x12, Rope Tricep Pushdowns 3x15, Overhead Extensions 3x12"),
        WorkoutSplitEntity(2, "Tuesday", "Back & Biceps", "Pull-Ups 4x8, Barbell Rows 4x10, Lat Pulldowns 3x12, Incline DB Curls 3x12, Hammer Curls 3x12"),
        WorkoutSplitEntity(3, "Wednesday", "Shoulders & Core", "Overhead Press 4x8, Lateral Raises 4x15, Rear Delt Flyes 3x15, Hanging Leg Raises 3x12, Plank 3x60s"),
        WorkoutSplitEntity(4, "Thursday", "Legs & Glutes", "Back Squats 4x8, Romanian Deadlifts 3x10, Walking Lunges 3x12, Leg Curls 3x12, Calf Raises 4x15"),
        WorkoutSplitEntity(5, "Friday", "Chest, Arms & Pumps", "Incline Barbell Press 3x10, Dips 3x12, Preacher Curls 3x12, Skullcrushers 3x12, Face Pulls 3x15"),
        WorkoutSplitEntity(6, "Saturday", "Shoulders, Back & HIIT", "Arnold Press 3x12, Seated Cable Rows 3x12, Shrugs 3x15, 20m Neon HIIT Finisher"),
        WorkoutSplitEntity(7, "Sunday", "Active Recovery & Steps", "8,000+ Steps Walk, Full Body Mobility & Stretching", isRestDay = true)
    )

    // --- Points System (+ and -) & Daily Rollover Audit ---
    suspend fun recordPointEvent(title: String, delta: Int, category: String) {
        pointsDao.insertPointEvent(
            PointEventEntity(
                title = title,
                pointsDelta = delta,
                category = category,
                date = DateUtils.todayKey()
            )
        )
    }

    /**
     * Audits any completed past days since [UserPreferences.lastAuditedDate] (up to 7 days back)
     * and applies minus points for unfinished habits, unfinished due study tasks, missed plans,
     * and skipped Mon-Sat scheduled workouts. Returns (countOfMissedItems, totalPointsDeducted).
     */
    suspend fun auditMissedDaysIfNeeded(): Pair<Int, Int> {
        val prefs = preferencesFlow.first()
        val today = DateUtils.todayKey()
        val yesterday = DateUtils.daysAgoKey(1)
        if (prefs.lastAuditedDate.isBlank()) {
            preferencesRepo.updateLastAuditedDate(yesterday)
            return 0 to 0
        }

        val datesToAudit = DateUtils.datesBetweenExclusiveStart(
            fromDateKey = prefs.lastAuditedDate,
            toDateKey = today,
            maxDays = 7
        )
        if (datesToAudit.isEmpty()) return 0 to 0

        val habits = habitsFlow.first()
        val splits = workoutSplitsFlow.first()
        val studyTasks = studyTasksFlow.first()
        val chatMessages = workoutChatFlow.first()

        val allNewEvents = mutableListOf<PointEventEntity>()
        datesToAudit.forEach { dateKey ->
            val habitLogs = habitDao.getLogsForDate(dateKey)
            val workouts = workoutDao.getWorkoutsForDate(dateKey)
            val plans = planReminderDao.getPlansForDate(dateKey)
            val existingEvents = pointsDao.getPointEventsForDate(dateKey)
            val completedChatDays = chatMessages
                .filter { it.date == dateKey && it.tag == "COMPLETED" }
                .map { it.dayName }
                .toSet()

            val dayEvents = DisciplinePenaltyCalculator.evaluateMissedEventsForDate(
                dateKey = dateKey,
                dayOfWeekIndex = DateUtils.dayOfWeekIndex(dateKey),
                endOfDateMillis = DateUtils.endOfDayMillis(dateKey),
                habits = habits,
                habitLogsForDate = habitLogs,
                workoutsForDate = workouts,
                workoutSplits = splits,
                studyTasks = studyTasks,
                plansForDate = plans,
                existingPointEventsForDate = existingEvents,
                completedWorkoutDayNamesForDate = completedChatDays
            )
            allNewEvents.addAll(dayEvents)
        }

        if (allNewEvents.isNotEmpty()) {
            pointsDao.insertPointEvents(allNewEvents)
        }
        preferencesRepo.updateLastAuditedDate(yesterday)
        return allNewEvents.size to allNewEvents.sumOf { it.pointsDelta }
    }

    // --- Habits ---
    suspend fun toggleHabitToday(habit: HabitEntity) {
        val today = DateUtils.todayKey()
        val yesterday = DateUtils.daysAgoKey(1)
        val currentlyDone = habit.lastCompletedDate == today
        if (currentlyDone) {
            val revertedStreak = (habit.streak - 1).coerceAtLeast(0)
            habitDao.updateHabit(
                habit.copy(
                    streak = revertedStreak,
                    lastCompletedDate = if (revertedStreak > 0) yesterday else ""
                )
            )
            habitDao.deleteHabitLog(habit.id, today)
        } else {
            val newStreak = if (habit.lastCompletedDate == yesterday) habit.streak + 1 else 1
            habitDao.updateHabit(
                habit.copy(
                    streak = newStreak,
                    lastCompletedDate = today
                )
            )
            habitDao.upsertHabitLog(HabitLogEntity(habit.id, today, true))
            recordPointEvent("Completed habit: ${habit.title}", +20, "Routine")
        }
    }

    suspend fun markHabitMissed(habit: HabitEntity): Boolean {
        val today = DateUtils.todayKey()
        if (habit.isCompletedOn(today)) return false
        val existingToday = pointsDao.getPointEventsForDate(today)
        if (DisciplinePenaltyCalculator.isHabitPenalizedOn(habit, today, existingToday)) {
            return false
        }
        recordPointEvent(
            DisciplinePenaltyCalculator.habitMissedTitle(habit.title),
            DisciplinePenaltyCalculator.HABIT_MISSED_POINTS,
            "Missed"
        )
        return true
    }

    suspend fun addHabit(title: String, block: RoutineBlock) {
        if (title.isBlank()) return
        habitDao.insertHabit(HabitEntity(title = title.trim(), routineBlock = block.label))
    }

    suspend fun deleteHabit(habitId: Long) {
        habitDao.deleteLogsForHabit(habitId)
        habitDao.deleteHabit(habitId)
    }

    // --- Fitness, Splits & Workout Chat ---
    suspend fun addWorkout(
        title: String,
        type: WorkoutType,
        durationMinutes: Int,
        caloriesBurned: Int,
        setsSummary: String,
        notes: String
    ) {
        if (title.isBlank()) return
        workoutDao.insertWorkout(
            WorkoutEntity(
                title = title.trim(),
                type = type.label,
                durationMinutes = durationMinutes.coerceAtLeast(1),
                caloriesBurned = caloriesBurned.coerceAtLeast(0),
                setsSummary = setsSummary.trim(),
                notes = notes.trim(),
                date = DateUtils.todayKey()
            )
        )
        recordPointEvent("Workout completed: ${title.trim()}", +50, "Fitness")
    }

    suspend fun deleteWorkout(id: Long) = workoutDao.deleteWorkout(id)

    suspend fun updateWorkoutSplit(split: WorkoutSplitEntity) {
        workoutDao.upsertWorkoutSplit(split)
    }

    suspend fun skipTodayWorkout(split: WorkoutSplitEntity, reason: String = ""): Boolean {
        val today = DateUtils.todayKey()
        val existingEvents = pointsDao.getPointEventsForDate(today)
        if (DisciplinePenaltyCalculator.isWorkoutSkippedOn(today, split.dayName, existingEvents)) {
            return false
        }
        val cleanReason = reason.trim()
        val userMessage = if (cleanReason.isNotBlank()) {
            "Skipped ${split.dayName} (${split.focusArea}): $cleanReason"
        } else {
            "Skipped ${split.dayName} (${split.focusArea}) workout today."
        }
        recordPointEvent(
            DisciplinePenaltyCalculator.workoutSkippedTitle(split.dayName, split.focusArea),
            DisciplinePenaltyCalculator.WORKOUT_SKIPPED_POINTS,
            "Missed"
        )
        workoutDao.insertChatMessage(
            WorkoutChatMessageEntity(
                dayName = split.dayName,
                senderType = "USER",
                message = userMessage,
                tag = "MISSED",
                date = today
            )
        )
        workoutDao.insertChatMessage(
            WorkoutChatMessageEntity(
                dayName = split.dayName,
                senderType = "COACH",
                message = "Skipped workout logged (-25 pts). Rest up and hit a makeup set or crush tomorrow's split!",
                tag = "MISSED",
                date = today
            )
        )
        return true
    }

    suspend fun sendWorkoutChatMessage(dayName: String, message: String, tag: String): Boolean {
        val cleanMsg = message.trim()
        if (cleanMsg.isEmpty()) return false
        val today = DateUtils.todayKey()

        workoutDao.insertChatMessage(
            WorkoutChatMessageEntity(
                dayName = dayName,
                senderType = "USER",
                message = cleanMsg,
                tag = tag,
                date = today
            )
        )

        var pointsApplied = true
        when (tag) {
            "COMPLETED" -> {
                val existingToday = pointsDao.getPointEventsForDate(today)
                val alreadyCompletedSplit = existingToday.any {
                    it.category == "Fitness" && it.pointsDelta > 0 && it.title == "Completed $dayName split"
                }
                if (!alreadyCompletedSplit) {
                    recordPointEvent("Completed $dayName split", +50, "Fitness")
                } else {
                    pointsApplied = false
                }
                workoutDao.insertChatMessage(
                    WorkoutChatMessageEntity(
                        dayName = dayName,
                        senderType = "COACH",
                        message = if (!alreadyCompletedSplit) {
                            "Awesome discipline on $dayName! +50 pts added to your Aura score."
                        } else {
                            "Logged extra check-in for $dayName (+50 pts already awarded today)!"
                        },
                        tag = "NOTE",
                        date = today
                    )
                )
            }
            "MISSED" -> {
                val existingToday = pointsDao.getPointEventsForDate(today)
                val alreadyPenalized = DisciplinePenaltyCalculator.isWorkoutSkippedOn(today, dayName, existingToday)
                if (!alreadyPenalized) {
                    recordPointEvent(
                        "Missed workout ($dayName): $cleanMsg",
                        DisciplinePenaltyCalculator.WORKOUT_SKIPPED_POINTS,
                        "Missed"
                    )
                } else {
                    pointsApplied = false
                }
                workoutDao.insertChatMessage(
                    WorkoutChatMessageEntity(
                        dayName = dayName,
                        senderType = "COACH",
                        message = if (!alreadyPenalized) {
                            "Logged missed session (-25 pts). No worries—schedule a makeup set on Saturday or recover strong!"
                        } else {
                            "Added missed detail to today's log (-25 pts already applied today)."
                        },
                        tag = "MISSED",
                        date = today
                    )
                )
            }
        }
        return pointsApplied
    }

    // --- Steps ---
    suspend fun updateTodayStepsFromSensor(totalSensorSteps: Int, isCumulative: Boolean) {
        val today = DateUtils.todayKey()
        val prefs = preferencesFlow.first()
        val existingLog = stepDao.getStepsForDate(today)

        val newTodaySteps = if (isCumulative) {
            if (prefs.sensorBaselineDate != today || prefs.sensorBaselineSteps < 0 || totalSensorSteps < prefs.sensorBaselineSteps) {
                preferencesRepo.updateSensorBaseline(today, totalSensorSteps)
                existingLog?.steps ?: 0
            } else {
                val deltaSinceBoot = (totalSensorSteps - prefs.sensorBaselineSteps).coerceAtLeast(0)
                deltaSinceBoot.coerceAtLeast(existingLog?.steps ?: 0)
            }
        } else {
            (existingLog?.steps ?: 0) + totalSensorSteps.coerceAtLeast(1)
        }

        val alreadyAwarded = existingLog?.goalAwarded ?: false
        val reachedGoal = newTodaySteps >= prefs.dailyStepGoal
        val awardNow = reachedGoal && !alreadyAwarded

        stepDao.upsertStepLog(
            StepLogEntity(
                date = today,
                steps = newTodaySteps,
                goalAwarded = alreadyAwarded || awardNow
            )
        )

        if (awardNow) {
            recordPointEvent("Hit ${prefs.dailyStepGoal} daily steps goal!", +40, "Steps")
        }
    }

    suspend fun addManualSteps(deltaSteps: Int) {
        val today = DateUtils.todayKey()
        val prefs = preferencesFlow.first()
        val existing = stepDao.getStepsForDate(today)
        val next = ((existing?.steps ?: 0) + deltaSteps).coerceIn(0, 100000)
        val alreadyAwarded = existing?.goalAwarded ?: false
        val awardNow = next >= prefs.dailyStepGoal && !alreadyAwarded

        stepDao.upsertStepLog(
            StepLogEntity(
                date = today,
                steps = next,
                goalAwarded = alreadyAwarded || awardNow
            )
        )
        if (awardNow) {
            recordPointEvent("Hit ${prefs.dailyStepGoal} daily steps goal!", +40, "Steps")
        }
    }

    // --- Study Tasks, Focus & Vault ---
    suspend fun addStudyTask(
        title: String,
        subject: String,
        priority: TaskPriority,
        estimatedMinutes: Int
    ) {
        if (title.isBlank()) return
        studyDao.insertTask(
            StudyTaskEntity(
                title = title.trim(),
                subject = subject.trim().ifEmpty { "General" },
                priority = priority.label,
                dueDate = DateUtils.todayKey(),
                estimatedMinutes = estimatedMinutes.coerceIn(5, 480)
            )
        )
    }

    suspend fun toggleStudyTask(task: StudyTaskEntity) {
        val nextDone = !task.isCompleted
        studyDao.updateTask(task.copy(isCompleted = nextDone))
        if (nextDone) {
            recordPointEvent("Finished study task: ${task.title}", +25, "Study")
        }
    }

    suspend fun markStudyTaskMissed(task: StudyTaskEntity): Boolean {
        val today = DateUtils.todayKey()
        if (task.isCompleted) return false
        val existingToday = pointsDao.getPointEventsForDate(today)
        if (DisciplinePenaltyCalculator.isStudyTaskPenalizedOn(task, today, existingToday)) {
            return false
        }
        recordPointEvent(
            DisciplinePenaltyCalculator.studyTaskMissedTitle(task.title),
            DisciplinePenaltyCalculator.STUDY_TASK_MISSED_POINTS,
            "Missed"
        )
        return true
    }

    suspend fun deleteStudyTask(id: Long) = studyDao.deleteTask(id)

    suspend fun logStudySession(subject: String, durationMinutes: Int, linkedTaskId: Long? = null) {
        val mins = durationMinutes.coerceAtLeast(1)
        val normalizedSubject = StudyPlannerCalculator.normalizeSubject(subject.ifBlank { "Deep Focus" })
        studyDao.insertSession(
            StudySessionEntity(
                subject = normalizedSubject,
                durationMinutes = mins,
                date = DateUtils.todayKey()
            )
        )
        if (linkedTaskId != null) {
            val tasks = studyTasksFlow.first()
            val target = tasks.firstOrNull { it.id == linkedTaskId }
            if (target != null) {
                studyDao.updateTask(target.copy(loggedMinutes = target.loggedMinutes + mins))
            }
        }
        recordPointEvent("Focused $mins min on $normalizedSubject", +25, "Study")
    }

    suspend fun deleteStudySession(id: Long) = studyDao.deleteSession(id)

    suspend fun addStudyNoteToVault(
        title: String,
        subject: String,
        contentText: String,
        sourceLabel: String
    ) {
        if (title.isBlank() && contentText.isBlank()) return
        studyDao.insertVaultItem(
            StudyVaultEntity(
                title = title.trim().ifEmpty { "Study Learning Note" },
                subject = subject.trim().ifEmpty { "General" },
                contentText = contentText.trim(),
                sourceLabel = sourceLabel
            )
        )
        recordPointEvent("Added learning to Study Vault", +15, "Study")
    }

    suspend fun importDocumentIntoVault(
        context: Context,
        uri: Uri,
        customTitle: String?,
        subject: String,
        notes: String,
        sourceLabel: String
    ): StudyVaultEntity? = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val mime = resolver.getType(uri) ?: "application/pdf"
            var displayName = "study_resource"
            resolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && nameIdx >= 0) {
                    displayName = cursor.getString(nameIdx) ?: displayName
                }
            }

            val vaultDir = File(context.filesDir, "study_vault").apply { mkdirs() }
            val safeFileName = "${System.currentTimeMillis()}_${displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_")}"
            val destFile = File(vaultDir, safeFileName)
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }

            val item = StudyVaultEntity(
                title = customTitle?.takeIf { it.isNotBlank() } ?: displayName.substringBeforeLast('.'),
                subject = subject.trim().ifEmpty { "College Notes" },
                contentText = notes.trim(),
                attachmentName = displayName,
                localFilePath = destFile.absolutePath,
                mimeType = mime,
                sourceLabel = sourceLabel
            )
            val newId = studyDao.insertVaultItem(item)
            recordPointEvent("Saved college file: ${item.title}", +15, "Study")
            item.copy(id = newId)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun deleteVaultItem(item: StudyVaultEntity) {
        if (item.localFilePath.isNotBlank()) {
            runCatching { File(item.localFilePath).delete() }
        }
        studyDao.deleteVaultItem(item.id)
    }

    fun createShareVaultIntent(context: Context, item: StudyVaultEntity): Intent {
        val textBody = buildString {
            appendLine("📚 ${item.title} (${item.subject})")
            if (item.contentText.isNotBlank()) {
                appendLine()
                appendLine(item.contentText)
            }
        }
        val file = item.localFilePath.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }

        return if (file != null) {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            Intent(Intent.ACTION_SEND).apply {
                type = item.mimeType.ifBlank { "application/pdf" }
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_SUBJECT, item.title)
                putExtra(Intent.EXTRA_TEXT, textBody)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, item.title)
                putExtra(Intent.EXTRA_TEXT, textBody)
            }
        }
    }

    fun createOpenVaultFileIntent(context: Context, item: StudyVaultEntity): Intent? {
        val file = item.localFilePath.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
            ?: return null
        val contentUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(contentUri, item.mimeType.ifBlank { "application/pdf" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    // --- Nutrition & Water ---
    suspend fun addMeal(
        name: String,
        mealType: MealCategory,
        calories: Int,
        proteinGrams: Int,
        carbsGrams: Int,
        fatGrams: Int
    ) {
        if (name.isBlank()) return
        nutritionDao.insertMeal(
            MealEntity(
                name = name.trim(),
                mealType = mealType.label,
                calories = calories.coerceAtLeast(0),
                proteinGrams = proteinGrams.coerceAtLeast(0),
                carbsGrams = carbsGrams.coerceAtLeast(0),
                fatGrams = fatGrams.coerceAtLeast(0),
                date = DateUtils.todayKey()
            )
        )
    }

    suspend fun deleteMeal(id: Long) = nutritionDao.deleteMeal(id)

    suspend fun adjustWater(deltaMl: Int) {
        val today = DateUtils.todayKey()
        val prefs = preferencesFlow.first()
        val current = waterDao.getWaterForDate(today)?.amountMl ?: 0
        val next = (current + deltaMl).coerceIn(0, 10000)
        waterDao.upsertWaterLog(WaterLogEntity(date = today, amountMl = next))
        if (current < prefs.dailyWaterGoalMl && next >= prefs.dailyWaterGoalMl) {
            recordPointEvent("Reached daily water goal!", +20, "Nutrition")
        }
    }

    // --- Music Playlist ---
    suspend fun addAudioTracksFromUris(context: Context, uris: List<Uri>, playlistName: String) {
        val resolver = context.contentResolver
        val tracks = uris.mapNotNull { uri ->
            runCatching {
                resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            var title = "Favorite Track"
            resolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && idx >= 0) {
                    title = cursor.getString(idx)?.substringBeforeLast('.') ?: title
                }
            }
            PlaylistTrackEntity(
                title = title,
                artist = "My Audio Library",
                playlistName = playlistName.ifBlank { "Favorites" },
                uriString = uri.toString(),
                isFavorite = true
            )
        }
        if (tracks.isNotEmpty()) {
            musicDao.insertTracks(tracks)
        }
    }

    suspend fun toggleTrackFavorite(track: PlaylistTrackEntity) {
        musicDao.updateTrack(track.copy(isFavorite = !track.isFavorite))
    }

    suspend fun copyTrackToPlaylist(track: PlaylistTrackEntity, playlistName: String) {
        val targetPlaylist = playlistName.trim().ifEmpty { "My Playlist" }
        musicDao.insertTrack(
            PlaylistTrackEntity(
                title = track.title,
                artist = track.artist,
                playlistName = targetPlaylist,
                uriString = track.uriString,
                isFavorite = true
            )
        )
    }

    suspend fun deleteTrack(id: Long) = musicDao.deleteTrack(id)

    // --- Plans & Remembrances ---
    suspend fun addPlanReminder(
        title: String,
        notes: String,
        date: String,
        hour: Int,
        minute: Int,
        notifyEnabled: Boolean
    ): PlanReminderEntity? {
        if (title.isBlank()) return null
        val entity = PlanReminderEntity(
            title = title.trim(),
            notes = notes.trim(),
            date = date,
            hour = hour.coerceIn(0, 23),
            minute = minute.coerceIn(0, 59),
            notifyEnabled = notifyEnabled
        )
        val newId = planReminderDao.insertPlan(entity)
        return entity.copy(id = newId)
    }

    suspend fun togglePlanDone(plan: PlanReminderEntity) {
        val nextDone = !plan.isDone
        planReminderDao.updatePlan(plan.copy(isDone = nextDone))
        if (nextDone) {
            recordPointEvent("Completed plan: ${plan.title}", +20, "Plan")
        }
    }

    suspend fun markPlanMissed(plan: PlanReminderEntity): Boolean {
        if (plan.isDone) return false
        val existingForPlanDate = pointsDao.getPointEventsForDate(plan.date)
        if (DisciplinePenaltyCalculator.isPlanPenalizedOn(plan, existingForPlanDate)) {
            return false
        }
        pointsDao.insertPointEvent(
            PointEventEntity(
                title = DisciplinePenaltyCalculator.planMissedTitle(plan.title),
                pointsDelta = DisciplinePenaltyCalculator.PLAN_MISSED_POINTS,
                category = "Missed",
                date = plan.date
            )
        )
        return true
    }

    suspend fun deletePlan(id: Long) = planReminderDao.deletePlan(id)

    // --- Export ---
    suspend fun buildExportJson(): String {
        val prefs = preferencesFlow.first()
        val habits = habitsFlow.first()
        val workouts = workoutsFlow.first()
        val tasks = studyTasksFlow.first()
        val vault = studyVaultFlow.first()
        val meals = mealsFlow.first()
        val water = waterLogsFlow.first()
        val steps = stepLogsFlow.first()
        val points = pointEventsFlow.first()
        val plans = planRemindersFlow.first()

        val root = JSONObject().apply {
            put("app", "My Life Dashboard")
            put("exportedDate", DateUtils.todayKey())
            put("profile", JSONObject().apply {
                put("name", prefs.userName)
                put("bio", prefs.userBio)
                put("waterGoalMl", prefs.dailyWaterGoalMl)
                put("calorieGoal", prefs.dailyCalorieGoal)
                put("stepGoal", prefs.dailyStepGoal)
            })
            put("totalPoints", points.sumOf { it.pointsDelta })
            put("habitsCount", habits.size)
            put("workoutsCount", workouts.size)
            put("studyTasksCount", tasks.size)
            put("studyVaultCount", vault.size)
            put("mealsCount", meals.size)
            put("plansCount", plans.size)
            put("recentSteps", JSONArray().apply {
                steps.take(7).forEach { s ->
                    put(JSONObject().apply {
                        put("date", s.date)
                        put("steps", s.steps)
                    })
                }
            })
            put("waterLogs", JSONArray().apply {
                water.take(7).forEach { w ->
                    put(JSONObject().apply {
                        put("date", w.date)
                        put("amountMl", w.amountMl)
                    })
                }
            })
        }
        return root.toString(2)
    }
}
