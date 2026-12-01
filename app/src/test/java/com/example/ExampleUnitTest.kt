package com.example

import com.example.data.DisciplinePenaltyCalculator
import com.example.data.FitnessCalorieCalculator
import com.example.data.StudyPlannerCalculator
import com.example.data.WaterTrackerCalculator
import com.example.data.WorkoutIntensity
import com.example.data.local.DateUtils
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.PlanReminderEntity
import com.example.data.local.PointEventEntity
import com.example.data.local.RoutineBlock
import com.example.data.local.StudySessionEntity
import com.example.data.local.StudyTaskEntity
import com.example.data.local.WorkoutEntity
import com.example.data.local.WorkoutSplitEntity
import com.example.data.local.WorkoutType
import com.example.music.YouTubeUrlParser
import com.example.ui.theme.AnimeArtworks
import com.example.ui.theme.AnimeThemeMode
import com.example.ui.theme.AppTypography
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.NeonAccentStyle
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SakuraMistWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.buildAnimeDarkColorScheme
import com.example.ui.theme.buildAnimeLightColorScheme
import com.example.ui.theme.buildAnimePalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun `last 7 days returns 7 chronological keys ending today`() {
        val keys = DateUtils.last7DaysKeys()
        assertEquals(7, keys.size)
        assertEquals(DateUtils.todayKey(), keys.last())
    }

    @Test
    fun `habit completion checks match today key`() {
        val today = DateUtils.todayKey()
        val habitDone = HabitEntity(title = "Hydrate", lastCompletedDate = today)
        val habitPending = HabitEntity(title = "Read", lastCompletedDate = DateUtils.daysAgoKey(1))

        assertTrue(habitDone.isCompletedOn(today))
        assertFalse(habitPending.isCompletedOn(today))
    }

    @Test
    fun `points ledger sums positive rewards and negative penalties`() {
        val events = listOf(
            PointEventEntity(title = "Completed Chest & Triceps", pointsDelta = 50, category = "Fitness"),
            PointEventEntity(title = "Hit 8000 steps", pointsDelta = 40, category = "Steps"),
            PointEventEntity(title = "Missed study task", pointsDelta = -20, category = "Missed")
        )
        assertEquals(70, events.sumOf { it.pointsDelta })
    }

    @Test
    fun `all 10 anime artworks and domain models resolve cleanly`() {
        val split = WorkoutSplitEntity(1, "Monday", "Chest & Triceps", "Bench Press, Pushdowns")
        assertEquals("Chest & Triceps", split.focusArea)
        assertEquals(10, AnimeArtworks.all.size)
        assertEquals(RoutineBlock.MORNING, RoutineBlock.fromLabel("Morning"))
        assertEquals(WorkoutType.HIIT, WorkoutType.fromLabel("HIIT"))
        assertEquals(NeonAccentStyle.CYBER_SAKURA, NeonAccentStyle.fromId("CYBER_SAKURA"))
        assertEquals(AnimeThemeMode.LIGHT, AnimeThemeMode.fromId("LIGHT"))
        assertEquals(AnimeThemeMode.SYSTEM, AnimeThemeMode.fromId("SYSTEM"))
        assertEquals(AnimeThemeMode.DARK, AnimeThemeMode.fromId("UNKNOWN"))
    }

    @Test
    fun `theme provider builds distinct light and dark anime color schemes and typography`() {
        NeonAccentStyle.entries.forEach { accent ->
            val darkPalette = buildAnimePalette(isDark = true, accentStyle = accent)
            val lightPalette = buildAnimePalette(isDark = false, accentStyle = accent)

            assertTrue(darkPalette.isDark)
            assertFalse(lightPalette.isDark)
            assertNotEquals(darkPalette.neonPrimary, lightPalette.neonPrimary)
            assertNotEquals(darkPalette.backdropScrimBase, lightPalette.backdropScrimBase)

            val darkScheme = buildAnimeDarkColorScheme(darkPalette)
            val lightScheme = buildAnimeLightColorScheme(lightPalette)

            assertEquals(ObsidianBlack, darkScheme.background)
            assertEquals(TextPrimary, darkScheme.onBackground)
            assertEquals(SakuraMistWhite, lightScheme.background)
            assertEquals(LightTextPrimary, lightScheme.onBackground)
        }

        assertEquals(36f, AppTypography.displayLarge.fontSize.value)
        assertEquals(24f, AppTypography.headlineMedium.fontSize.value)
        assertEquals(15f, AppTypography.bodyLarge.fontSize.value)
        assertEquals(11f, AppTypography.labelSmall.fontSize.value)
    }

    @Test
    fun `youtube music url parser extracts playlist and video ids`() {
        assertEquals(
            "PL1234567890ABCD",
            YouTubeUrlParser.extractPlaylistId("https://music.youtube.com/playlist?list=PL1234567890ABCD")
        )
        assertEquals(
            "PL9876543210XYZ",
            YouTubeUrlParser.extractPlaylistId("https://www.youtube.com/watch?v=dQw4w9WgXcQ&list=PL9876543210XYZ")
        )
        assertEquals("PLrawIdValue123", YouTubeUrlParser.extractPlaylistId("PLrawIdValue123"))
        assertNull(YouTubeUrlParser.extractPlaylistId("https://music.youtube.com/"))

        assertEquals(
            "dQw4w9WgXcQ",
            YouTubeUrlParser.extractVideoId("https://music.youtube.com/watch?v=dQw4w9WgXcQ&list=PL123")
        )
        assertEquals("jfKfPfyJRdk", YouTubeUrlParser.extractVideoId("https://youtu.be/jfKfPfyJRdk?si=abc"))
    }

    @Test
    fun `missed day audit deducts minus points for skipped workout and unfinished items without duplicates`() {
        val auditDate = "2026-11-28" // Saturday (dayIndex = 6)
        assertEquals(6, DateUtils.dayOfWeekIndex(auditDate))

        val splits = listOf(
            WorkoutSplitEntity(6, "Saturday", "Shoulders, Back & HIIT", "Arnold Press"),
            WorkoutSplitEntity(7, "Sunday", "Active Recovery & Steps", "8k walk", isRestDay = true)
        )
        val habitDone = HabitEntity(id = 1L, title = "Hydrate", createdAt = 1000L)
        val habitMissed = HabitEntity(id = 2L, title = "Read 20m", createdAt = 1000L)
        val habitCreatedLater = HabitEntity(id = 3L, title = "Future Habit", createdAt = Long.MAX_VALUE)

        val taskMissed = StudyTaskEntity(id = 10L, title = "DBMS Indexing", subject = "DBMS", dueDate = auditDate, isCompleted = false)
        val taskDone = StudyTaskEntity(id = 11L, title = "DP Set", subject = "Algorithms", dueDate = auditDate, isCompleted = true)
        val planMissed = PlanReminderEntity(id = 20L, title = "Evening Lab Prep", date = auditDate, isDone = false)

        val generated = DisciplinePenaltyCalculator.evaluateMissedEventsForDate(
            dateKey = auditDate,
            dayOfWeekIndex = 6,
            endOfDateMillis = DateUtils.endOfDayMillis(auditDate),
            habits = listOf(habitDone, habitMissed, habitCreatedLater),
            habitLogsForDate = listOf(HabitLogEntity(habitId = 1L, date = auditDate, completed = true)),
            workoutsForDate = emptyList(),
            workoutSplits = splits,
            studyTasks = listOf(taskMissed, taskDone),
            plansForDate = listOf(planMissed),
            existingPointEventsForDate = emptyList()
        )

        // -25 skipped workout, -15 missed habit, -20 missed study task, -15 missed plan = -75 total
        assertEquals(4, generated.size)
        assertEquals(-75, generated.sumOf { it.pointsDelta })
        assertTrue(generated.all { it.category == "Missed" && it.date == auditDate })
        assertTrue(DisciplinePenaltyCalculator.isWorkoutSkippedOn(auditDate, "Saturday", generated))
        assertTrue(DisciplinePenaltyCalculator.isHabitPenalizedOn(habitMissed, auditDate, generated))
        assertFalse(DisciplinePenaltyCalculator.isHabitPenalizedOn(habitDone, auditDate, generated))
        assertTrue(DisciplinePenaltyCalculator.isStudyTaskPenalizedOn(taskMissed, auditDate, generated))
        assertTrue(DisciplinePenaltyCalculator.isPlanPenalizedOn(planMissed, generated))

        // Re-evaluating with existing penalties must not double-deduct
        val duplicateRun = DisciplinePenaltyCalculator.evaluateMissedEventsForDate(
            dateKey = auditDate,
            dayOfWeekIndex = 6,
            endOfDateMillis = DateUtils.endOfDayMillis(auditDate),
            habits = listOf(habitDone, habitMissed, habitCreatedLater),
            habitLogsForDate = listOf(HabitLogEntity(habitId = 1L, date = auditDate, completed = true)),
            workoutsForDate = emptyList(),
            workoutSplits = splits,
            studyTasks = listOf(taskMissed, taskDone),
            plansForDate = listOf(planMissed),
            existingPointEventsForDate = generated
        )
        assertTrue(duplicateRun.isEmpty())
    }

    @Test
    fun `sunday rest day or completed workout never deducts workout skip penalty`() {
        val sunday = "2026-11-29" // Sunday (dayIndex = 7)
        assertEquals(7, DateUtils.dayOfWeekIndex(sunday))
        val splits = listOf(
            WorkoutSplitEntity(6, "Saturday", "Shoulders", "Arnold Press"),
            WorkoutSplitEntity(7, "Sunday", "Active Recovery", "Stretch", isRestDay = true)
        )

        val sundayPenalties = DisciplinePenaltyCalculator.evaluateMissedEventsForDate(
            dateKey = sunday,
            dayOfWeekIndex = 7,
            endOfDateMillis = DateUtils.endOfDayMillis(sunday),
            habits = emptyList(),
            habitLogsForDate = emptyList(),
            workoutsForDate = emptyList(),
            workoutSplits = splits,
            studyTasks = emptyList(),
            plansForDate = emptyList(),
            existingPointEventsForDate = emptyList()
        )
        assertTrue(sundayPenalties.isEmpty())

        val saturdayWithWorkout = DisciplinePenaltyCalculator.evaluateMissedEventsForDate(
            dateKey = "2026-11-28",
            dayOfWeekIndex = 6,
            endOfDateMillis = DateUtils.endOfDayMillis("2026-11-28"),
            habits = emptyList(),
            habitLogsForDate = emptyList(),
            workoutsForDate = listOf(WorkoutEntity(title = "Shoulders", durationMinutes = 40, caloriesBurned = 280, date = "2026-11-28")),
            workoutSplits = splits,
            studyTasks = emptyList(),
            plansForDate = emptyList(),
            existingPointEventsForDate = emptyList()
        )
        assertTrue(saturdayWithWorkout.isEmpty())

        assertEquals(
            listOf("2026-11-28", "2026-11-29"),
            DateUtils.datesBetweenExclusiveStart("2026-11-27", "2026-11-30")
        )
        assertTrue(DateUtils.datesBetweenExclusiveStart("2026-11-29", "2026-11-30").isEmpty())
    }

    @Test
    fun `water tracker calculator computes glasses, daily progress, and glass tap deltas`() {
        assertEquals(7, WaterTrackerCalculator.glassesConsumed(1750, 250))
        assertEquals(12, WaterTrackerCalculator.goalGlasses(3000, 250))
        assertEquals(58, WaterTrackerCalculator.progressPercent(1750, 3000))
        assertEquals(1250, WaterTrackerCalculator.remainingMl(1750, 3000))
        assertEquals(5, WaterTrackerCalculator.remainingGlasses(1750, 3000, 250))

        // Tapping glass #10 (index 9) when at 7 glasses (1750ml) fills up to 10 glasses (2500ml) -> +750ml
        assertEquals(750, WaterTrackerCalculator.deltaForGlassTap(9, 1750, 250))

        // Tapping the last filled glass (#7, index 6) toggles it off back to 6 glasses (1500ml) -> -250ml
        assertEquals(-250, WaterTrackerCalculator.deltaForGlassTap(6, 1750, 250))

        // Exceeding daily goal clamps percentage at 100% and remaining at 0
        assertEquals(100, WaterTrackerCalculator.progressPercent(3500, 3000))
        assertEquals(0, WaterTrackerCalculator.remainingMl(3500, 3000))
        assertEquals(0, WaterTrackerCalculator.remainingGlasses(3500, 3000, 250))
    }

    @Test
    fun `fitness calorie calculator scales burned calories by workout type, duration, and intensity`() {
        // Strength base = 7 kcal/min
        assertEquals(158, FitnessCalorieCalculator.calculateCaloriesBurned(WorkoutType.STRENGTH, 30, WorkoutIntensity.LIGHT)) // 30 * 7 * 0.75 = 157.5 -> 158
        assertEquals(210, FitnessCalorieCalculator.calculateCaloriesBurned(WorkoutType.STRENGTH, 30, WorkoutIntensity.MODERATE)) // 30 * 7 * 1.0 = 210
        assertEquals(284, FitnessCalorieCalculator.calculateCaloriesBurned(WorkoutType.STRENGTH, 30, WorkoutIntensity.VIGOROUS)) // 30 * 7 * 1.35 = 283.5 -> 284
        assertEquals(347, FitnessCalorieCalculator.calculateCaloriesBurned(WorkoutType.STRENGTH, 30, WorkoutIntensity.PEAK)) // 30 * 7 * 1.65 = 346.5 -> 347

        // HIIT base = 12 kcal/min, Running = 11 kcal/min, Yoga = 4 kcal/min
        assertEquals(540, FitnessCalorieCalculator.calculateCaloriesBurned(WorkoutType.HIIT, 45, WorkoutIntensity.MODERATE))
        assertEquals(817, FitnessCalorieCalculator.calculateCaloriesBurned(WorkoutType.RUNNING, 45, WorkoutIntensity.PEAK)) // 45 * 11 * 1.65 = 816.75 -> 817
        assertEquals(90, FitnessCalorieCalculator.calculateCaloriesBurned(WorkoutType.YOGA, 30, WorkoutIntensity.LIGHT)) // 30 * 4 * 0.75 = 90

        // Clamping negative duration to 0 and verifying kcal/min & helpers
        assertEquals(0, FitnessCalorieCalculator.calculateCaloriesBurned(WorkoutType.CYCLING, -10, WorkoutIntensity.VIGOROUS))
        assertEquals(12.15f, FitnessCalorieCalculator.kcalPerMinute(WorkoutType.CYCLING, WorkoutIntensity.VIGOROUS), 0.01f)
        assertEquals("Vigorous Running", FitnessCalorieCalculator.defaultWorkoutTitle(WorkoutType.RUNNING, WorkoutIntensity.VIGOROUS))
        assertEquals("Peak Intensity (x1.65)", FitnessCalorieCalculator.intensityNote(WorkoutIntensity.PEAK))
        assertEquals(WorkoutIntensity.VIGOROUS, WorkoutIntensity.fromLabel("vigorous"))
        assertEquals(WorkoutIntensity.MODERATE, WorkoutIntensity.fromLabel("unknown"))
    }

    @Test
    fun `study planner calculator summarizes total study time per subject and formats durations`() {
        val today = "2026-11-30"
        val yesterday = "2026-11-29"
        val sessions = listOf(
            StudySessionEntity(id = 1L, subject = "DBMS", durationMinutes = 50, date = today),
            StudySessionEntity(id = 2L, subject = "  dbms ", durationMinutes = 40, date = yesterday),
            StudySessionEntity(id = 3L, subject = "Algorithms", durationMinutes = 120, date = today),
            StudySessionEntity(id = 4L, subject = "Design", durationMinutes = 30, date = yesterday)
        )

        assertEquals(240, StudyPlannerCalculator.totalStudyMinutes(sessions))
        assertEquals(170, StudyPlannerCalculator.todayStudyMinutes(sessions, today))

        val summaries = StudyPlannerCalculator.summarizeBySubject(sessions, today)
        assertEquals(3, summaries.size)

        // Sorted descending by totalMinutes: Algorithms (120m), DBMS (90m), Design (30m)
        assertEquals("Algorithms", summaries[0].subject)
        assertEquals(120, summaries[0].totalMinutes)
        assertEquals(120, summaries[0].todayMinutes)
        assertEquals(1, summaries[0].sessionCount)
        assertEquals("2h", summaries[0].formattedDuration)
        assertEquals(50, summaries[0].sharePercent)

        assertEquals("DBMS", summaries[1].subject)
        assertEquals(90, summaries[1].totalMinutes)
        assertEquals(50, summaries[1].todayMinutes)
        assertEquals(2, summaries[1].sessionCount)
        assertEquals("1h 30m", summaries[1].formattedDuration)
        assertEquals(38, summaries[1].sharePercent)

        assertEquals("Design", summaries[2].subject)
        assertEquals(30, summaries[2].totalMinutes)
        assertEquals(0, summaries[2].todayMinutes)
        assertEquals("30m", summaries[2].formattedDuration)

        assertEquals("0m", StudyPlannerCalculator.formatDuration(0))
        assertEquals("45m", StudyPlannerCalculator.formatDuration(45))
        assertEquals("General", StudyPlannerCalculator.normalizeSubject("   "))
        assertTrue(StudyPlannerCalculator.summarizeBySubject(emptyList(), today).isEmpty())

        val available = StudyPlannerCalculator.collectAvailableSubjects(
            sessions = sessions,
            tasks = listOf(StudyTaskEntity(title = "OS Lab", subject = "Operating Systems")),
            extraSubjects = listOf("dbms", "Machine  Learning")
        )
        assertTrue(available.contains("Operating Systems"))
        assertTrue(available.contains("Machine Learning"))
        assertEquals(1, available.count { it.equals("DBMS", ignoreCase = true) })
    }
}
