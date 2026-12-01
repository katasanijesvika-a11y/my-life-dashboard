package com.example.ui.viewmodel

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MusicPlayerController
import com.example.audio.MusicPlayerUiState
import com.example.audio.YouTubePlayerCommand
import com.example.data.DisciplinePenaltyCalculator
import com.example.data.FitnessCalorieCalculator
import com.example.data.LifeRepository
import com.example.data.StudyPlannerCalculator
import com.example.data.SubjectStudySummary
import com.example.data.WorkoutIntensity
import com.example.data.XpLevelCalculator
import com.example.data.XpLevelState
import com.example.music.YouTubePlaylist
import com.example.music.YouTubeSessionManager
import com.example.music.YouTubeSessionUiState
import com.example.music.YouTubeTrack
import com.example.data.local.BackdropMode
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
import com.example.notifications.PlanReminderReceiver
import com.example.notifications.PlanReminderScheduler
import com.example.ui.theme.AnimeThemeMode
import com.example.ui.theme.NeonAccentStyle
import com.example.widget.WaterTrackerWidgetProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DailyChartPoint(
    val dateKey: String,
    val dayLabel: String,
    val habitCompletionPercent: Float,
    val studyMinutes: Int,
    val workoutMinutes: Int,
    val waterMl: Int,
    val steps: Int
)

data class PomodoroState(
    val isRunning: Boolean = false,
    val isBreakMode: Boolean = false,
    val remainingSeconds: Int = 25 * 60,
    val totalSeconds: Int = 25 * 60,
    val activeSubject: String = "DBMS",
    val linkedTaskId: Long? = null
)

data class WorkoutTimerState(
    val isRunning: Boolean = false,
    val elapsedSeconds: Int = 0,
    val activeTitle: String = "Neon Strength Session",
    val activeType: WorkoutType = WorkoutType.STRENGTH,
    val activeIntensity: WorkoutIntensity = WorkoutIntensity.MODERATE
)

data class IncomingShareDraft(
    val text: String = "",
    val subject: String = "College Notes",
    val uri: Uri? = null
)

data class DashboardUiState(
    val isLoading: Boolean = true,
    val todayKey: String = DateUtils.todayKey(),
    val preferences: UserPreferences = UserPreferences(),
    val habits: List<HabitEntity> = emptyList(),
    val allCompletedHabitLogs: List<HabitLogEntity> = emptyList(),
    val workouts: List<WorkoutEntity> = emptyList(),
    val workoutSplits: List<WorkoutSplitEntity> = emptyList(),
    val workoutChatMessages: List<WorkoutChatMessageEntity> = emptyList(),
    val studyTasks: List<StudyTaskEntity> = emptyList(),
    val studySessions: List<StudySessionEntity> = emptyList(),
    val studyVaultItems: List<StudyVaultEntity> = emptyList(),
    val meals: List<MealEntity> = emptyList(),
    val todayWaterMl: Int = 0,
    val todaySteps: Int = 0,
    val pointEvents: List<PointEventEntity> = emptyList(),
    val playlistTracks: List<PlaylistTrackEntity> = emptyList(),
    val planReminders: List<PlanReminderEntity> = emptyList(),
    val weeklyChartPoints: List<DailyChartPoint> = emptyList()
) {
    val todayMeals: List<MealEntity>
        get() = meals.filter { it.date == todayKey }

    val todayCalories: Int
        get() = todayMeals.sumOf { it.calories }

    val todayProtein: Int
        get() = todayMeals.sumOf { it.proteinGrams }

    val todayCarbs: Int
        get() = todayMeals.sumOf { it.carbsGrams }

    val todayFat: Int
        get() = todayMeals.sumOf { it.fatGrams }

    val todayWorkoutMinutes: Int
        get() = workouts.filter { it.date == todayKey }.sumOf { it.durationMinutes }

    val todayWorkoutCalories: Int
        get() = workouts.filter { it.date == todayKey }.sumOf { it.caloriesBurned }

    val todayStudyMinutes: Int
        get() = studySessions.filter { it.date == todayKey }.sumOf { it.durationMinutes }

    val totalAllTimeStudyMinutes: Int
        get() = StudyPlannerCalculator.totalStudyMinutes(studySessions)

    val subjectStudySummaries: List<SubjectStudySummary>
        get() = StudyPlannerCalculator.summarizeBySubject(studySessions, todayKey)

    val availableStudySubjects: List<String>
        get() = StudyPlannerCalculator.collectAvailableSubjects(studySessions, studyTasks)

    val habitsDoneToday: Int
        get() = habits.count { it.isCompletedOn(todayKey) }

    val totalPoints: Int
        get() = pointEvents.sumOf { it.pointsDelta }

    val todayPoints: Int
        get() = pointEvents.filter { it.date == todayKey }.sumOf { it.pointsDelta }

    val todayPlans: List<PlanReminderEntity>
        get() = planReminders.filter { it.date == todayKey }

    val todaySplitDayIndex: Int
        get() = DateUtils.dayOfWeekIndex(todayKey)

    val todayScheduledSplit: WorkoutSplitEntity?
        get() = workoutSplits.firstOrNull { it.dayIndex == todaySplitDayIndex }

    val isTodayWorkoutDone: Boolean
        get() = workouts.any { it.date == todayKey } ||
            pointEvents.any { it.date == todayKey && it.category == "Fitness" && it.pointsDelta > 0 }

    val isTodayWorkoutSkipped: Boolean
        get() = DisciplinePenaltyCalculator.isWorkoutSkippedOn(
            dateKey = todayKey,
            dayName = todayScheduledSplit?.dayName,
            pointEvents = pointEvents
        )

    val missedHabitIdsToday: Set<Long>
        get() = habits
            .filter { !it.isCompletedOn(todayKey) && DisciplinePenaltyCalculator.isHabitPenalizedOn(it, todayKey, pointEvents) }
            .map { it.id }
            .toSet()

    val missedStudyTaskIdsToday: Set<Long>
        get() = studyTasks
            .filter { !it.isCompleted && DisciplinePenaltyCalculator.isStudyTaskPenalizedOn(it, todayKey, pointEvents) }
            .map { it.id }
            .toSet()

    val missedPlanIds: Set<Long>
        get() = planReminders
            .filter { !it.isDone && DisciplinePenaltyCalculator.isPlanPenalizedOn(it, pointEvents) }
            .map { it.id }
            .toSet()

    val habitRatio: Float
        get() = if (habits.isEmpty()) 0f else (habitsDoneToday.toFloat() / habits.size).coerceIn(0f, 1f)

    val waterRatio: Float
        get() = (todayWaterMl.toFloat() / preferences.dailyWaterGoalMl.coerceAtLeast(1)).coerceIn(0f, 1f)

    val studyRatio: Float
        get() = (todayStudyMinutes.toFloat() / preferences.dailyStudyGoalMins.coerceAtLeast(1)).coerceIn(0f, 1f)

    val workoutRatio: Float
        get() = (todayWorkoutMinutes.toFloat() / preferences.dailyWorkoutGoalMins.coerceAtLeast(1)).coerceIn(0f, 1f)

    val stepRatio: Float
        get() = (todaySteps.toFloat() / preferences.dailyStepGoal.coerceAtLeast(1)).coerceIn(0f, 1f)

    val calorieRatio: Float
        get() = (todayCalories.toFloat() / preferences.dailyCalorieGoal.coerceAtLeast(1)).coerceIn(0f, 1f)

    val dailyAuraScore: Int
        get() {
            val weighted = (habitRatio * 0.25f) +
                (waterRatio * 0.15f) +
                (studyRatio * 0.20f) +
                (workoutRatio * 0.15f) +
                (stepRatio * 0.15f) +
                (calorieRatio.coerceAtMost(1f) * 0.10f)
            return (weighted * 100).toInt().coerceIn(0, 100)
        }

    val xpLevelState: XpLevelState
        get() = XpLevelCalculator.calculate(
            tasks = studyTasks,
            completedHabitLogs = allCompletedHabitLogs,
            habits = habits,
            todayKey = todayKey
        )
}

private data class CoreBundle(
    val habits: List<HabitEntity>,
    val habitLogs: List<HabitLogEntity>,
    val allCompletedHabitLogs: List<HabitLogEntity>,
    val workouts: List<WorkoutEntity>,
    val splits: List<WorkoutSplitEntity>,
    val chat: List<WorkoutChatMessageEntity>
)

private data class StudyNutritionBundle(
    val tasks: List<StudyTaskEntity>,
    val sessions: List<StudySessionEntity>,
    val vault: List<StudyVaultEntity>,
    val meals: List<MealEntity>,
    val waterLogs: List<WaterLogEntity>
)

private data class WellnessExtrasBundle(
    val steps: List<StepLogEntity>,
    val points: List<PointEventEntity>,
    val tracks: List<PlaylistTrackEntity>,
    val plans: List<PlanReminderEntity>
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val prefsRepo by lazy { UserPreferencesRepository(application) }

    private val repository: LifeRepository by lazy {
        val db = LifeDatabase.getInstance(application)
        LifeRepository(db, prefsRepo)
    }

    private val musicController = MusicPlayerController(application, viewModelScope)
    val musicState: StateFlow<MusicPlayerUiState> = musicController.state
    val youtubeCommands: kotlinx.coroutines.flow.SharedFlow<YouTubePlayerCommand> =
        musicController.youtubeCommands

    private val youtubeSessionManager = YouTubeSessionManager(
        appContext = application,
        scope = viewModelScope,
        prefsRepo = prefsRepo,
        musicController = musicController,
        onStatusMessage = { msg -> _statusMessage.value = msg }
    )
    val youtubeState: StateFlow<YouTubeSessionUiState> = youtubeSessionManager.state

    private val _pomodoroState = MutableStateFlow(PomodoroState())
    val pomodoroState: StateFlow<PomodoroState> = _pomodoroState.asStateFlow()

    private val _workoutTimerState = MutableStateFlow(WorkoutTimerState())
    val workoutTimerState: StateFlow<WorkoutTimerState> = _workoutTimerState.asStateFlow()

    private val _incomingShareDraft = MutableStateFlow<IncomingShareDraft?>(null)
    val incomingShareDraft: StateFlow<IncomingShareDraft?> = _incomingShareDraft.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var pomodoroJob: Job? = null
    private var workoutTimerJob: Job? = null

    private val habitLogsBundleFlow = combine(
        repository.habitsFlow,
        repository.habitLogs7DaysFlow,
        repository.allCompletedHabitLogsFlow
    ) { habits, logs7Days, allCompleted ->
        Triple(habits, logs7Days, allCompleted)
    }

    private val coreBundleFlow = combine(
        habitLogsBundleFlow,
        repository.workoutsFlow,
        repository.workoutSplitsFlow,
        repository.workoutChatFlow
    ) { habitBundle, workouts, splits, chat ->
        CoreBundle(habitBundle.first, habitBundle.second, habitBundle.third, workouts, splits, chat)
    }

    private val studyNutritionBundleFlow = combine(
        repository.studyTasksFlow,
        repository.studySessionsFlow,
        repository.studyVaultFlow,
        repository.mealsFlow,
        repository.waterLogsFlow
    ) { tasks, sessions, vault, meals, water ->
        StudyNutritionBundle(tasks, sessions, vault, meals, water)
    }

    private val extrasBundleFlow = combine(
        repository.stepLogsFlow,
        repository.pointEventsFlow,
        repository.playlistTracksFlow,
        repository.planRemindersFlow
    ) { steps, points, tracks, plans ->
        WellnessExtrasBundle(steps, points, tracks, plans)
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        coreBundleFlow,
        studyNutritionBundleFlow,
        extrasBundleFlow,
        repository.preferencesFlow
    ) { core, studyNut, extras, prefs ->
        val today = DateUtils.todayKey()
        val todayWater = studyNut.waterLogs.firstOrNull { it.date == today }?.amountMl ?: 0
        val todaySteps = extras.steps.firstOrNull { it.date == today }?.steps ?: 0
        val days = DateUtils.last7DaysKeys()
        val totalHabits = core.habits.size.coerceAtLeast(1)

        val points = days.map { dayKey ->
            val completedCount = core.habitLogs.count { it.date == dayKey && it.completed }
            val habitPct = if (core.habits.isEmpty()) 0f
            else (completedCount.toFloat() / totalHabits * 100f).coerceIn(0f, 100f)

            val studyMins = studyNut.sessions.filter { it.date == dayKey }.sumOf { it.durationMinutes }
            val workoutMins = core.workouts.filter { it.date == dayKey }.sumOf { it.durationMinutes }
            val water = studyNut.waterLogs.firstOrNull { it.date == dayKey }?.amountMl ?: 0
            val steps = extras.steps.firstOrNull { it.date == dayKey }?.steps ?: 0

            DailyChartPoint(
                dateKey = dayKey,
                dayLabel = DateUtils.shortDayLabel(dayKey),
                habitCompletionPercent = habitPct,
                studyMinutes = studyMins,
                workoutMinutes = workoutMins,
                waterMl = water,
                steps = steps
            )
        }

        DashboardUiState(
            isLoading = false,
            todayKey = today,
            preferences = prefs,
            habits = core.habits,
            allCompletedHabitLogs = core.allCompletedHabitLogs,
            workouts = core.workouts,
            workoutSplits = core.splits,
            workoutChatMessages = core.chat,
            studyTasks = studyNut.tasks,
            studySessions = studyNut.sessions,
            studyVaultItems = studyNut.vault,
            meals = studyNut.meals,
            todayWaterMl = todayWater,
            todaySteps = todaySteps,
            pointEvents = extras.points,
            playlistTracks = extras.tracks,
            planReminders = extras.plans,
            weeklyChartPoints = points
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()
            val (missedCount, missedDelta) = repository.auditMissedDaysIfNeeded()
            if (missedCount > 0 && missedDelta < 0) {
                _statusMessage.value = "Previous day check: $missedCount missed item(s) ($missedDelta pts)"
            }
            WaterTrackerWidgetProvider.requestUpdate(getApplication())
        }
        viewModelScope.launch {
            repository.playlistTracksFlow.collect { tracks ->
                musicController.updateQueue(tracks)
            }
        }
        viewModelScope.launch {
            repository.preferencesFlow.collect { prefs ->
                _pomodoroState.update { current ->
                    if (!current.isRunning && !current.isBreakMode && current.remainingSeconds == current.totalSeconds) {
                        val targetSec = prefs.pomodoroMinutes * 60
                        current.copy(remainingSeconds = targetSec, totalSeconds = targetSec)
                    } else {
                        current
                    }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        musicController.stopAndRelease()
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showMessage(message: String) {
        _statusMessage.value = message
    }

    // --- Incoming Share from College Site / Browser ---
    fun handleIncomingShareIntent(intent: Intent?) {
        if (intent == null || intent.action != Intent.ACTION_SEND) return
        val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        val sharedSubject = intent.getStringExtra(Intent.EXTRA_SUBJECT).orEmpty()
        val streamUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_STREAM)
        }

        if (sharedText.isNotBlank() || streamUri != null) {
            _incomingShareDraft.value = IncomingShareDraft(
                text = sharedText,
                subject = sharedSubject.ifBlank { "College Notes" },
                uri = streamUri
            )
        }
    }

    fun clearIncomingShareDraft() {
        _incomingShareDraft.value = null
    }

    // --- Habits (+ / -) ---
    fun toggleHabit(habit: HabitEntity) {
        viewModelScope.launch { repository.toggleHabitToday(habit) }
    }

    fun markHabitMissed(habit: HabitEntity) {
        viewModelScope.launch {
            val applied = repository.markHabitMissed(habit)
            _statusMessage.value = if (applied) {
                "-15 pts logged for missed habit"
            } else {
                "Already marked missed (-15 pts) today"
            }
        }
    }

    fun addHabit(title: String, block: RoutineBlock) {
        viewModelScope.launch {
            repository.addHabit(title, block)
            _statusMessage.value = "Routine habit added"
        }
    }

    fun deleteHabit(habitId: Long) {
        viewModelScope.launch { repository.deleteHabit(habitId) }
    }

    // --- Fitness, Splits, Chat & Steps ---
    fun addWorkout(
        title: String,
        type: WorkoutType,
        durationMinutes: Int,
        caloriesBurned: Int,
        setsSummary: String,
        notes: String
    ) {
        viewModelScope.launch {
            repository.addWorkout(title, type, durationMinutes, caloriesBurned, setsSummary, notes)
            _statusMessage.value = "Workout logged! +50 pts"
        }
    }

    fun deleteWorkout(id: Long) {
        viewModelScope.launch { repository.deleteWorkout(id) }
    }

    fun updateWorkoutSplit(split: WorkoutSplitEntity) {
        viewModelScope.launch {
            repository.updateWorkoutSplit(split)
            _statusMessage.value = "${split.dayName} split updated"
        }
    }

    fun skipTodayWorkout(split: WorkoutSplitEntity, reason: String = "") {
        viewModelScope.launch {
            val applied = repository.skipTodayWorkout(split, reason)
            _statusMessage.value = if (applied) {
                "Skipped ${split.dayName} workout (-25 pts)"
            } else {
                "Skipped workout (-25 pts) already logged today"
            }
        }
    }

    fun sendWorkoutChatMessage(dayName: String, message: String, tag: String) {
        viewModelScope.launch {
            val applied = repository.sendWorkoutChatMessage(dayName, message, tag)
            if (tag == "COMPLETED") {
                _statusMessage.value = if (applied) "+50 pts awarded!" else "Check-in saved"
            }
            if (tag == "MISSED") {
                _statusMessage.value = if (applied) {
                    "Missed session logged (-25 pts)"
                } else {
                    "Missed detail added (-25 pts already logged today)"
                }
            }
        }
    }

    fun onSensorStepsReceived(value: Int, isCumulative: Boolean) {
        viewModelScope.launch {
            repository.updateTodayStepsFromSensor(value, isCumulative)
        }
    }

    fun addManualSteps(delta: Int) {
        viewModelScope.launch {
            repository.addManualSteps(delta)
            _statusMessage.value = if (delta >= 0) "+$delta steps logged" else "Steps adjusted"
        }
    }

    fun startOrPauseWorkoutTimer() {
        val current = _workoutTimerState.value
        if (current.isRunning) {
            workoutTimerJob?.cancel()
            _workoutTimerState.update { it.copy(isRunning = false) }
        } else {
            _workoutTimerState.update { it.copy(isRunning = true) }
            workoutTimerJob?.cancel()
            workoutTimerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    _workoutTimerState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                }
            }
        }
    }

    fun updateActiveWorkoutConfig(title: String, type: WorkoutType) {
        _workoutTimerState.update { it.copy(activeTitle = title, activeType = type) }
    }

    fun updateActiveWorkoutIntensity(intensity: WorkoutIntensity) {
        _workoutTimerState.update { it.copy(activeIntensity = intensity) }
    }

    fun finishAndSaveWorkoutTimer() {
        workoutTimerJob?.cancel()
        val state = _workoutTimerState.value
        val mins = (state.elapsedSeconds / 60).coerceAtLeast(1)
        val calories = FitnessCalorieCalculator.calculateCaloriesBurned(
            type = state.activeType,
            durationMinutes = mins,
            intensity = state.activeIntensity
        )
        viewModelScope.launch {
            repository.addWorkout(
                title = state.activeTitle.ifBlank { "${state.activeType.label} Session" },
                type = state.activeType,
                durationMinutes = mins,
                caloriesBurned = calories,
                setsSummary = "Live timer • ${state.activeIntensity.label} Intensity",
                notes = FitnessCalorieCalculator.intensityNote(state.activeIntensity)
            )
            _workoutTimerState.value = WorkoutTimerState(
                activeTitle = state.activeTitle,
                activeType = state.activeType,
                activeIntensity = state.activeIntensity
            )
            _statusMessage.value = "Saved $mins min ${state.activeType.label} • $calories kcal (+50 pts)"
        }
    }

    fun resetWorkoutTimer() {
        workoutTimerJob?.cancel()
        _workoutTimerState.update { it.copy(isRunning = false, elapsedSeconds = 0) }
    }

    // --- Study, Pomodoro & Study Vault ---
    fun addStudyTask(title: String, subject: String, priority: TaskPriority, estimatedMins: Int) {
        viewModelScope.launch {
            repository.addStudyTask(title, subject, priority, estimatedMins)
            _statusMessage.value = "Study task added"
        }
    }

    fun toggleStudyTask(task: StudyTaskEntity) {
        viewModelScope.launch { repository.toggleStudyTask(task) }
    }

    fun markStudyTaskMissed(task: StudyTaskEntity) {
        viewModelScope.launch {
            val applied = repository.markStudyTaskMissed(task)
            _statusMessage.value = if (applied) {
                "-20 pts logged for missed study task"
            } else {
                "Already marked missed (-20 pts) today"
            }
        }
    }

    fun deleteStudyTask(id: Long) {
        viewModelScope.launch { repository.deleteStudyTask(id) }
    }

    fun addStudyLearningNote(title: String, subject: String, content: String, sourceLabel: String) {
        viewModelScope.launch {
            repository.addStudyNoteToVault(title, subject, content, sourceLabel)
            _statusMessage.value = "Saved to Study Vault (+15 pts)"
        }
    }

    fun importFileToStudyVault(
        uri: Uri,
        title: String?,
        subject: String,
        notes: String,
        sourceLabel: String
    ) {
        viewModelScope.launch {
            val saved = repository.importDocumentIntoVault(
                context = getApplication(),
                uri = uri,
                customTitle = title,
                subject = subject,
                notes = notes,
                sourceLabel = sourceLabel
            )
            _statusMessage.value = if (saved != null) {
                "Imported '${saved.title}' to Study File (+15 pts)"
            } else {
                "Could not import that file"
            }
        }
    }

    fun deleteStudyVaultItem(item: StudyVaultEntity) {
        viewModelScope.launch { repository.deleteVaultItem(item) }
    }

    fun createShareVaultIntent(item: StudyVaultEntity): Intent =
        repository.createShareVaultIntent(getApplication(), item)

    fun createOpenVaultIntent(item: StudyVaultEntity): Intent? =
        repository.createOpenVaultFileIntent(getApplication(), item)

    fun selectPomodoroSubject(subject: String, taskId: Long? = null) {
        _pomodoroState.update { it.copy(activeSubject = subject, linkedTaskId = taskId) }
    }

    fun logManualStudySession(subject: String, durationMinutes: Int, linkedTaskId: Long? = null) {
        val cleanSubject = StudyPlannerCalculator.normalizeSubject(subject)
        val mins = durationMinutes.coerceIn(1, 600)
        viewModelScope.launch {
            repository.logStudySession(cleanSubject, mins, linkedTaskId)
            _statusMessage.value = "Logged ${StudyPlannerCalculator.formatDuration(mins)} on $cleanSubject (+25 pts)"
        }
    }

    fun deleteStudySession(id: Long) {
        viewModelScope.launch {
            repository.deleteStudySession(id)
            _statusMessage.value = "Study session removed"
        }
    }

    fun togglePomodoroMode(isBreak: Boolean) {
        pomodoroJob?.cancel()
        val prefs = uiState.value.preferences
        val secs = (if (isBreak) prefs.breakMinutes else prefs.pomodoroMinutes) * 60
        _pomodoroState.update {
            it.copy(
                isRunning = false,
                isBreakMode = isBreak,
                remainingSeconds = secs,
                totalSeconds = secs
            )
        }
    }

    fun startOrPausePomodoro() {
        val current = _pomodoroState.value
        if (current.isRunning) {
            pomodoroJob?.cancel()
            _pomodoroState.update { it.copy(isRunning = false) }
        } else {
            _pomodoroState.update { it.copy(isRunning = true) }
            pomodoroJob?.cancel()
            pomodoroJob = viewModelScope.launch {
                while (_pomodoroState.value.remainingSeconds > 0) {
                    delay(1000L)
                    _pomodoroState.update {
                        it.copy(remainingSeconds = (it.remainingSeconds - 1).coerceAtLeast(0))
                    }
                }
                val finished = _pomodoroState.value
                _pomodoroState.update { it.copy(isRunning = false) }
                if (!finished.isBreakMode) {
                    val loggedMins = (finished.totalSeconds / 60).coerceAtLeast(1)
                    repository.logStudySession(finished.activeSubject, loggedMins, finished.linkedTaskId)
                    _statusMessage.value = "Focus complete! +$loggedMins min & +25 pts"
                } else {
                    _statusMessage.value = "Break finished — ready to focus"
                }
                resetPomodoro()
            }
        }
    }

    fun completePomodoroEarly() {
        pomodoroJob?.cancel()
        val current = _pomodoroState.value
        val elapsedMins = ((current.totalSeconds - current.remainingSeconds) / 60).coerceAtLeast(1)
        viewModelScope.launch {
            if (!current.isBreakMode) {
                repository.logStudySession(current.activeSubject, elapsedMins, current.linkedTaskId)
                _statusMessage.value = "Logged $elapsedMins min focus (+25 pts)"
            }
            resetPomodoro()
        }
    }

    fun resetPomodoro() {
        pomodoroJob?.cancel()
        val prefs = uiState.value.preferences
        val current = _pomodoroState.value
        val secs = (if (current.isBreakMode) prefs.breakMinutes else prefs.pomodoroMinutes) * 60
        _pomodoroState.update {
            it.copy(isRunning = false, remainingSeconds = secs, totalSeconds = secs)
        }
    }

    // --- Nutrition & Water ---
    fun addMeal(
        name: String,
        mealType: MealCategory,
        calories: Int,
        protein: Int,
        carbs: Int,
        fat: Int
    ) {
        viewModelScope.launch {
            repository.addMeal(name, mealType, calories, protein, carbs, fat)
            _statusMessage.value = "Meal logged"
        }
    }

    fun deleteMeal(id: Long) {
        viewModelScope.launch { repository.deleteMeal(id) }
    }

    fun adjustWater(deltaMl: Int) {
        viewModelScope.launch {
            repository.adjustWater(deltaMl)
            WaterTrackerWidgetProvider.requestUpdate(getApplication())
        }
    }

    fun updateWaterGlassSize(glassSizeMl: Int) {
        viewModelScope.launch {
            repository.preferencesRepo.updateWaterGlassSize(glassSizeMl)
            WaterTrackerWidgetProvider.requestUpdate(getApplication())
            _statusMessage.value = "Glass size set to ${glassSizeMl}ml"
        }
    }

    // --- Music Playlist Player (Local + YouTube Music) ---
    fun playTrack(track: PlaylistTrackEntity) = musicController.playTrack(track)
    fun playYouTubeTrack(track: YouTubeTrack, queueOverride: List<YouTubeTrack>? = null) =
        musicController.playYouTubeTrack(track, queueOverride)
    fun toggleMusicPlayPause() = musicController.togglePlayPause()
    fun playNextTrack() = musicController.playNext()
    fun playPreviousTrack() = musicController.playPrevious()
    fun toggleMusicLoop() = musicController.toggleLoop()
    fun seekMusicTo(ms: Int) = musicController.seekTo(ms)
    fun stopMusicPlayback() = musicController.stopPlayback()

    fun onYouTubePlaybackStateChanged(isPlaying: Boolean, ended: Boolean) =
        musicController.onYouTubePlaybackStateChanged(isPlaying, ended)
    fun onYouTubeProgressUpdated(positionMs: Int, durationMs: Int) =
        musicController.onYouTubeProgressUpdated(positionMs, durationMs)
    fun onYouTubePlayerError(errorCode: Int) =
        musicController.onYouTubePlayerError(errorCode)

    // --- Google Account & YouTube Music Integration ---
    fun connectGoogleAndYouTube(activity: Activity) =
        youtubeSessionManager.connectGoogleAndYouTube(activity)
    fun consumePendingYouTubeConsent() =
        youtubeSessionManager.consumePendingConsentIntent()
    fun onYouTubeConsentResult(data: Intent?) =
        youtubeSessionManager.onConsentIntentResult(data)
    fun refreshYouTubePlaylists() =
        youtubeSessionManager.refreshMyPlaylists(autoSelectFirst = true)
    fun selectYouTubePlaylist(playlist: YouTubePlaylist) =
        youtubeSessionManager.selectPlaylist(playlist)
    fun searchYouTubeMusic(query: String) =
        youtubeSessionManager.searchYouTubeMusic(query)
    fun createYouTubePlaylist(title: String, description: String, privacyStatus: String) =
        youtubeSessionManager.createPlaylist(title, description, privacyStatus)
    fun addTrackToYouTubePlaylist(track: YouTubeTrack, playlist: YouTubePlaylist) =
        youtubeSessionManager.addTrackToPlaylist(track, playlist)
    fun removeTrackFromSelectedYouTubePlaylist(track: YouTubeTrack) =
        youtubeSessionManager.removeTrackFromSelectedPlaylist(track)
    fun importYouTubePlaylistUrl(urlOrId: String) =
        youtubeSessionManager.importPlaylistUrl(urlOrId)
    fun disconnectGoogleAccount() =
        youtubeSessionManager.disconnectGoogle()
    fun cloudProjectId(): String = youtubeSessionManager.cloudProjectId()

    fun importAudioTracks(uris: List<Uri>, playlistName: String) {
        viewModelScope.launch {
            repository.addAudioTracksFromUris(getApplication(), uris, playlistName)
            _statusMessage.value = "Added ${uris.size} track(s) to $playlistName"
        }
    }

    fun copyTrackToLocalPlaylist(track: PlaylistTrackEntity, playlistName: String) {
        val cleanName = playlistName.trim().ifEmpty { "My Playlist" }
        viewModelScope.launch {
            repository.copyTrackToPlaylist(track, cleanName)
            _statusMessage.value = "Added '${track.title}' to $cleanName"
        }
    }

    fun toggleTrackFavorite(track: PlaylistTrackEntity) {
        viewModelScope.launch { repository.toggleTrackFavorite(track) }
    }

    fun deleteTrack(id: Long) {
        viewModelScope.launch { repository.deleteTrack(id) }
    }

    // --- Plans & Remembrance Notifications ---
    fun addPlanReminder(
        title: String,
        notes: String,
        date: String,
        hour: Int,
        minute: Int,
        notifyEnabled: Boolean
    ) {
        viewModelScope.launch {
            val saved = repository.addPlanReminder(title, notes, date, hour, minute, notifyEnabled)
            if (saved != null) {
                PlanReminderScheduler.schedule(getApplication(), saved)
                _statusMessage.value = if (notifyEnabled) {
                    "Plan saved with reminder notification"
                } else {
                    "Plan saved for $date"
                }
            }
        }
    }

    fun togglePlanDone(plan: PlanReminderEntity) {
        viewModelScope.launch {
            repository.togglePlanDone(plan)
            if (!plan.isDone) {
                PlanReminderScheduler.cancel(getApplication(), plan.id)
            }
        }
    }

    fun markPlanMissed(plan: PlanReminderEntity) {
        viewModelScope.launch {
            val applied = repository.markPlanMissed(plan)
            _statusMessage.value = if (applied) {
                "-15 pts logged for missed plan"
            } else {
                "Already marked missed (-15 pts) for ${plan.date}"
            }
        }
    }

    fun sendInstantPlanTestNotification(plan: PlanReminderEntity) {
        PlanReminderReceiver.showPlanNotification(
            getApplication(),
            plan.id.toInt(),
            "Reminder: ${plan.title}",
            plan.notes
        )
    }

    fun deletePlanReminder(id: Long) {
        viewModelScope.launch {
            PlanReminderScheduler.cancel(getApplication(), id)
            repository.deletePlan(id)
        }
    }

    // --- Profile, Settings & Data ---
    fun updateProfile(name: String, bio: String, avatarKey: String) {
        viewModelScope.launch {
            repository.preferencesRepo.updateProfile(name, bio, avatarKey)
            _statusMessage.value = "Profile saved"
        }
    }

    fun updateAppearance(
        backdropMode: BackdropMode,
        pinnedBackdropKey: String,
        dimLevel: Float,
        accentStyle: NeonAccentStyle,
        themeMode: AnimeThemeMode = uiState.value.preferences.themeMode
    ) {
        viewModelScope.launch {
            repository.preferencesRepo.updateAppearance(
                backdropMode,
                pinnedBackdropKey,
                dimLevel,
                accentStyle,
                themeMode
            )
        }
    }

    fun updateGoals(
        calorieGoal: Int,
        proteinGoal: Int,
        carbsGoal: Int,
        fatGoal: Int,
        waterGoalMl: Int,
        studyGoalMins: Int,
        workoutGoalMins: Int,
        stepGoal: Int,
        pomodoroMins: Int,
        breakMins: Int
    ) {
        viewModelScope.launch {
            repository.preferencesRepo.updateGoals(
                calorieGoal,
                proteinGoal,
                carbsGoal,
                fatGoal,
                waterGoalMl,
                studyGoalMins,
                workoutGoalMins,
                stepGoal,
                pomodoroMins,
                breakMins
            )
            WaterTrackerWidgetProvider.requestUpdate(getApplication())
            _statusMessage.value = "Daily goals updated"
        }
    }

    fun restoreSampleData() {
        viewModelScope.launch {
            repository.restoreSampleData()
            WaterTrackerWidgetProvider.requestUpdate(getApplication())
            _statusMessage.value = "Sample dashboard data restored"
        }
    }

    fun clearAllLocalData() {
        viewModelScope.launch {
            repository.clearAllLocalData()
            WaterTrackerWidgetProvider.requestUpdate(getApplication())
            _statusMessage.value = "All local data cleared"
        }
    }

    suspend fun generateExportJson(): String = repository.buildExportJson()
}
