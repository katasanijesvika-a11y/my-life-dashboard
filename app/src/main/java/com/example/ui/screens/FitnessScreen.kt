package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.FitnessCalorieCalculator
import com.example.data.WorkoutIntensity
import com.example.data.local.WorkoutSplitEntity
import com.example.data.local.WorkoutType
import com.example.ui.components.FitnessTrackerComponent
import com.example.ui.components.LinearNeonBar
import com.example.ui.components.NeonFilterChip
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.SectionTitleRow
import com.example.ui.components.TopDashboardHeader
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.viewmodel.DashboardUiState
import com.example.ui.viewmodel.WorkoutTimerState
import java.util.Calendar
import java.util.Locale

private data class WorkoutTemplate(
    val title: String,
    val type: WorkoutType,
    val mins: Int,
    val sets: String
)

private val QuickWorkoutTemplates = listOf(
    WorkoutTemplate("Chest & Triceps", WorkoutType.STRENGTH, 45, "Bench • Incline DB • Pushdowns"),
    WorkoutTemplate("Back & Biceps", WorkoutType.STRENGTH, 45, "Pull-ups • Rows • Curls"),
    WorkoutTemplate("Shoulders & Core", WorkoutType.STRENGTH, 40, "OHP • Lateral Raises • Planks"),
    WorkoutTemplate("Neon HIIT Burn", WorkoutType.HIIT, 20, "4x Tabata rounds")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FitnessScreen(
    uiState: DashboardUiState,
    timerState: WorkoutTimerState,
    hasHardwareStepSensor: Boolean,
    onRequestStepSensorStart: () -> Unit,
    onAddManualSteps: (Int) -> Unit,
    onUpdateWorkoutSplit: (WorkoutSplitEntity) -> Unit,
    onSkipTodayWorkout: (WorkoutSplitEntity) -> Unit,
    onSendWorkoutChat: (String, String, String) -> Unit,
    onStartPauseTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onFinishTimerWorkout: () -> Unit,
    onUpdateTimerConfig: (String, WorkoutType) -> Unit,
    onUpdateTimerIntensity: (WorkoutIntensity) -> Unit,
    onAddWorkout: (String, WorkoutType, Int, Int, String, String) -> Unit,
    onDeleteWorkout: (Long) -> Unit,
    onOpenMusic: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNeonPalette.current
    val context = LocalContext.current
    var activeSection by remember { mutableIntStateOf(0) } // 0=Tracker & Steps, 1=Mon-Sat Split & Chat
    var showAddSheet by remember { mutableStateOf(false) }
    var editingSplit by remember { mutableStateOf<WorkoutSplitEntity?>(null) }

    var hasActivityPerm by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACTIVITY_RECOGNITION
                ) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    val activityPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasActivityPerm = granted
        if (granted) onRequestStepSensorStart()
    }

    val currentDayIdx = remember {
        when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            else -> 7
        }
    }
    var selectedSplitDay by remember(uiState.workoutSplits) {
        mutableIntStateOf(currentDayIdx)
    }
    val selectedSplit = uiState.workoutSplits.firstOrNull { it.dayIndex == selectedSplitDay }
        ?: uiState.workoutSplits.firstOrNull()

    var chatInput by remember { mutableStateOf("") }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                TopDashboardHeader(
                    title = "Fitness, Steps & Split",
                    subtitle = "${uiState.todaySteps} steps • ${uiState.todayWorkoutMinutes}m active",
                    avatarKey = uiState.preferences.avatarKey,
                    onOpenProgress = onOpenProgress,
                    onOpenSettings = onOpenSettings,
                    onOpenMusic = onOpenMusic
                )
            }

            // Section Toggle
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NeonFilterChip(
                        label = "Steps & Timer",
                        selected = activeSection == 0,
                        accentColor = palette.neonPink,
                        onClick = { activeSection = 0 },
                        modifier = Modifier.testTag("fitness_tab_overview")
                    )
                    NeonFilterChip(
                        label = "Mon–Sat Split & Chat",
                        selected = activeSection == 1,
                        accentColor = palette.neonPrimary,
                        onClick = { activeSection = 1 },
                        modifier = Modifier.testTag("fitness_tab_split_chat")
                    )
                }
            }

            if (activeSection == 0) {
                // Live Step Counter Card
                item {
                    val distanceKm = String.format(Locale.US, "%.2f", uiState.todaySteps * 0.00075f)
                    val stepKcal = (uiState.todaySteps * 0.04f).toInt()
                    NeonGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .testTag("step_counter_card"),
                        glowAccent = palette.successGlow
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.DirectionsWalk,
                                    contentDescription = null,
                                    tint = palette.successGlow,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "DAILY STEP COUNTER",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.successGlow
                                )
                            }
                            if (!hasActivityPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = palette.neonPrimary.copy(alpha = 0.22f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            activityPermLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Sensors, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Enable Sensor", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            } else {
                                Text(
                                    text = if (hasHardwareStepSensor) "Sensor Active" else "Manual + Log",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.neonPink
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = "${uiState.todaySteps}",
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Goal ${uiState.preferences.dailyStepGoal} • $distanceKm km • $stepKcal kcal",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onAddManualSteps(500) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier.height(40.dp)
                                ) {
                                    Text("+500", style = MaterialTheme.typography.labelLarge)
                                }
                                Button(
                                    onClick = { onAddManualSteps(1000) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.successGlow,
                                        contentColor = if (palette.isDark) Color.Black else Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier.height(40.dp)
                                ) {
                                    Text("+1,000", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearNeonBar(
                            progress = uiState.stepRatio,
                            color = palette.successGlow,
                            height = 8.dp
                        )
                    }
                }

                // Today's Scheduled Workout Status (+50 / -25 pts)
                uiState.todayScheduledSplit?.let { todaySplit ->
                    item {
                        val isDone = uiState.isTodayWorkoutDone
                        val isSkipped = uiState.isTodayWorkoutSkipped
                        val isRest = todaySplit.isRestDay
                        val statusColor = when {
                            isSkipped -> MaterialTheme.colorScheme.error
                            isDone -> palette.successGlow
                            isRest -> palette.waterGlow
                            else -> palette.neonPink
                        }
                        val statusLabel = when {
                            isSkipped -> "SKIPPED (-25 PTS)"
                            isDone -> "COMPLETED (+50 PTS)"
                            isRest -> "REST DAY"
                            else -> "PENDING TODAY"
                        }

                        NeonGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .testTag("today_workout_status_card"),
                            glowAccent = statusColor
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "TODAY'S WORKOUT SPLIT • ${todaySplit.dayName.uppercase()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = statusColor
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = todaySplit.focusArea,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = statusColor.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = statusLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = statusColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (!isRest && !isDone && !isSkipped) {
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = {
                                            onSendWorkoutChat(
                                                todaySplit.dayName,
                                                "Completed ${todaySplit.dayName} (${todaySplit.focusArea})!",
                                                "COMPLETED"
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.successGlow,
                                            contentColor = if (palette.isDark) Color.Black else Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Done (+50)", fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { onSkipTodayWorkout(todaySplit) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .testTag("skip_today_workout_button")
                                    ) {
                                        Icon(
                                            Icons.Rounded.WarningAmber,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("Skip (-25)", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            } else if (isSkipped) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "You skipped today's workout (-25 pts deducted). You can still log a makeup workout to recover!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }

                // Interactive Fitness & Calorie Intensity Tracker Component
                item {
                    FitnessTrackerComponent(
                        todayWorkoutMinutes = uiState.todayWorkoutMinutes,
                        todayWorkoutCalories = uiState.todayWorkoutCalories,
                        dailyWorkoutGoalMins = uiState.preferences.dailyWorkoutGoalMins,
                        onLogWorkout = onAddWorkout,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    )
                }

                // Live Workout Stopwatch Card
                item {
                    val mins = timerState.elapsedSeconds / 60
                    val secs = timerState.elapsedSeconds % 60
                    val formatted = String.format(Locale.US, "%02d:%02d", mins, secs)
                    val timerEstCalories = FitnessCalorieCalculator.calculateCaloriesBurned(
                        type = timerState.activeType,
                        durationMinutes = mins.coerceAtLeast(1),
                        intensity = timerState.activeIntensity
                    )

                    NeonGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .testTag("workout_live_timer_card"),
                        glowAccent = palette.neonPink
                    ) {
                        Text(
                            text = "LIVE WORKOUT TIMER",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.neonPink
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = formatted,
                                    style = MaterialTheme.typography.displayLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${timerState.activeType.label} • ${timerState.activeTitle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(
                                    onClick = onResetTimer,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .background(palette.subtleFill)
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset workout timer", tint = MaterialTheme.colorScheme.onSurface)
                                }
                                IconButton(
                                    onClick = onStartPauseTimer,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .background(palette.neonPink)
                                        .testTag("workout_timer_toggle_button")
                                ) {
                                    Icon(
                                        imageVector = if (timerState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Start or pause workout",
                                        tint = Color.White
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(WorkoutType.entries) { type ->
                                NeonFilterChip(
                                    label = type.label,
                                    selected = timerState.activeType == type,
                                    accentColor = palette.neonPink,
                                    onClick = { onUpdateTimerConfig("${type.label} Session", type) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(WorkoutIntensity.entries) { intensity ->
                                NeonFilterChip(
                                    label = "${intensity.label} (x${intensity.multiplier})",
                                    selected = timerState.activeIntensity == intensity,
                                    accentColor = palette.neonPrimary,
                                    onClick = { onUpdateTimerIntensity(intensity) }
                                )
                            }
                        }

                        if (timerState.elapsedSeconds > 0) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onFinishTimerWorkout,
                                colors = ButtonDefaults.buttonColors(containerColor = palette.neonPrimary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Finish & Log • $timerEstCalories kcal (+50 pts)")
                            }
                        }
                    }
                }

                // Quick Log Templates
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionTitleRow(
                            title = "Quick Log Templates",
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(QuickWorkoutTemplates) { tpl ->
                                NeonGlassCard(
                                    modifier = Modifier.width(172.dp),
                                    onClick = {
                                        onAddWorkout(
                                            tpl.title,
                                            tpl.type,
                                            tpl.mins,
                                            tpl.mins * tpl.type.kcalPerMin,
                                            tpl.sets,
                                            "Quick-logged"
                                        )
                                    }
                                ) {
                                    Text(
                                        text = tpl.type.label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.neonPink
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = tpl.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "${tpl.mins}m • +50 pts",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Workout History
                item {
                    SectionTitleRow(
                        title = "Workout History",
                        actionLabel = "+ Custom",
                        onActionClick = { showAddSheet = true },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                if (uiState.workouts.isEmpty()) {
                    item {
                        NeonGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            Text(
                                text = "No workouts logged yet. Tap a template or + to log.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(uiState.workouts, key = { it.id }) { workout ->
                        NeonGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(palette.neonPink.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FitnessCenter,
                                        contentDescription = null,
                                        tint = palette.neonPink,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = workout.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${workout.type} • ${workout.durationMinutes}m • ${workout.caloriesBurned} kcal • ${workout.date}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (workout.setsSummary.isNotBlank()) {
                                        Text(
                                            text = workout.setsSummary,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.neonPrimary
                                        )
                                    }
                                    if (workout.notes.isNotBlank()) {
                                        Text(
                                            text = workout.notes,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.neonPink
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteWorkout(workout.id) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.cd_delete_item),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // SECTION 1: Mon-Sat Split Schedule + Interactive Workout Chat
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionTitleRow(
                            title = "Monday – Saturday Split",
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(uiState.workoutSplits, key = { it.dayIndex }) { split ->
                                NeonFilterChip(
                                    label = split.dayName.take(3),
                                    selected = selectedSplitDay == split.dayIndex,
                                    accentColor = if (split.dayIndex == currentDayIdx) palette.neonPink else palette.neonPrimary,
                                    onClick = { selectedSplitDay = split.dayIndex }
                                )
                            }
                        }
                    }
                }

                if (selectedSplit != null) {
                    val isSelectedToday = selectedSplit.dayIndex == uiState.todaySplitDayIndex
                    val isSkippedToday = isSelectedToday && uiState.isTodayWorkoutSkipped
                    item {
                        NeonGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            glowAccent = if (isSkippedToday) MaterialTheme.colorScheme.error else palette.neonPrimary
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = selectedSplit.dayName.uppercase(),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.neonPink
                                        )
                                        if (isSkippedToday) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.18f)
                                            ) {
                                                Text(
                                                    text = "SKIPPED -25 PTS",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = selectedSplit.focusArea,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(
                                    onClick = { editingSplit = selectedSplit },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit split", tint = palette.neonPrimary)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = selectedSplit.exercisesList,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        onSendWorkoutChat(
                                            selectedSplit.dayName,
                                            "Completed ${selectedSplit.dayName} (${selectedSplit.focusArea})!",
                                            "COMPLETED"
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.successGlow,
                                        contentColor = if (palette.isDark) Color.Black else Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Done (+50)", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (isSelectedToday) {
                                            onSkipTodayWorkout(selectedSplit)
                                        } else {
                                            onSendWorkoutChat(
                                                selectedSplit.dayName,
                                                "Missed ${selectedSplit.dayName} (${selectedSplit.focusArea}) — will make up later.",
                                                "MISSED"
                                            )
                                        }
                                    },
                                    enabled = !isSkippedToday,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = if (isSkippedToday) MaterialTheme.colorScheme.error else palette.neonPink,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (isSkippedToday) "Skipped (-25)" else "Missed (-25)",
                                        color = if (isSkippedToday) MaterialTheme.colorScheme.error else palette.neonPink
                                    )
                                }
                            }
                        }
                    }
                }

                // Interactive Workout Check-in & Missed Log Chat
                item {
                    NeonGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .testTag("workout_chat_card"),
                        glowAccent = palette.neonPink
                    ) {
                        Text(
                            text = "Workout Check-In & Miss Log Chat",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Mention sets completed or anything you missed today",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.workoutChatMessages.takeLast(12).forEach { msg ->
                                val isUser = msg.senderType == "USER"
                                val bubbleColor = when {
                                    msg.tag == "MISSED" -> MaterialTheme.colorScheme.error.copy(alpha = 0.20f)
                                    msg.tag == "COMPLETED" -> palette.successGlow.copy(alpha = 0.18f)
                                    isUser -> palette.neonPrimary.copy(alpha = 0.20f)
                                    else -> palette.subtleFill
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = bubbleColor,
                                        modifier = Modifier.widthIn(max = 290.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                            Text(
                                                text = "${msg.dayName} • ${msg.tag}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (msg.tag == "MISSED") MaterialTheme.colorScheme.error else palette.neonPink
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = msg.message,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = chatInput,
                                onValueChange = { chatInput = it },
                                placeholder = { Text("e.g., Missed shoulder press today...") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = palette.neonPink,
                                    unfocusedBorderColor = palette.subtleBorder,
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("workout_chat_input")
                            )
                            IconButton(
                                onClick = {
                                    if (chatInput.isNotBlank()) {
                                        val inferredTag = if (chatInput.contains("miss", ignoreCase = true) ||
                                            chatInput.contains("skip", ignoreCase = true)
                                        ) "MISSED" else "NOTE"
                                        onSendWorkoutChat(
                                            selectedSplit?.dayName ?: "Today",
                                            chatInput,
                                            inferredTag
                                        )
                                        chatInput = ""
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .background(palette.neonPink)
                                    .testTag("workout_chat_send_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send workout chat", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddSheet = true },
            containerColor = palette.neonPink,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp)
                .testTag("add_workout_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_add_item))
        }
    }

    if (editingSplit != null) {
        val splitToEdit = editingSplit!!
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var focusText by remember { mutableStateOf(splitToEdit.focusArea) }
        var exercisesText by remember { mutableStateOf(splitToEdit.exercisesList) }

        ModalBottomSheet(
            onDismissRequest = { editingSplit = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Edit ${splitToEdit.dayName} Split", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                OutlinedTextField(
                    value = focusText,
                    onValueChange = { focusText = it },
                    label = { Text("Muscle Focus (e.g. Chest & Triceps)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.neonPrimary,
                        unfocusedBorderColor = palette.subtleBorder,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = exercisesText,
                    onValueChange = { exercisesText = it },
                    label = { Text("Exercises & Sets") },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.neonPrimary,
                        unfocusedBorderColor = palette.subtleBorder,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onUpdateWorkoutSplit(splitToEdit.copy(focusArea = focusText, exercisesList = exercisesText))
                        editingSplit = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.neonPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Save ${splitToEdit.dayName} Plan")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showAddSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var title by remember { mutableStateOf("") }
        var selectedType by remember { mutableStateOf(WorkoutType.STRENGTH) }
        var selectedIntensity by remember { mutableStateOf(WorkoutIntensity.MODERATE) }
        var durationText by remember { mutableStateOf("45") }
        var caloriesText by remember {
            mutableStateOf(
                FitnessCalorieCalculator.calculateCaloriesBurned(
                    WorkoutType.STRENGTH,
                    45,
                    WorkoutIntensity.MODERATE
                ).toString()
            )
        }
        var setsText by remember { mutableStateOf("") }

        fun recalcCalories(type: WorkoutType, minsStr: String, intensity: WorkoutIntensity) {
            val mins = minsStr.toIntOrNull() ?: 0
            caloriesText = FitnessCalorieCalculator.calculateCaloriesBurned(type, mins, intensity).toString()
        }

        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Log Workout", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Workout title") },
                    placeholder = { Text("e.g., Chest & Triceps") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.neonPink,
                        unfocusedBorderColor = palette.subtleBorder,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(WorkoutType.entries) { type ->
                        NeonFilterChip(
                            label = type.label,
                            selected = selectedType == type,
                            accentColor = palette.neonPink,
                            onClick = {
                                selectedType = type
                                recalcCalories(type, durationText, selectedIntensity)
                            }
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(WorkoutIntensity.entries) { intensity ->
                        NeonFilterChip(
                            label = "${intensity.label} (x${intensity.multiplier})",
                            selected = selectedIntensity == intensity,
                            accentColor = palette.neonPrimary,
                            onClick = {
                                selectedIntensity = intensity
                                recalcCalories(selectedType, durationText, intensity)
                            }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { raw ->
                            val clean = raw.filter(Char::isDigit)
                            durationText = clean
                            recalcCalories(selectedType, clean, selectedIntensity)
                        },
                        label = { Text("Minutes") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.neonPink,
                            unfocusedBorderColor = palette.subtleBorder,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = caloriesText,
                        onValueChange = { caloriesText = it.filter(Char::isDigit) },
                        label = { Text("Calories (kcal)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.neonPink,
                            unfocusedBorderColor = palette.subtleBorder,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = setsText,
                    onValueChange = { setsText = it },
                    label = { Text("Exercises / Sets (optional)") },
                    placeholder = { Text("e.g., 4x8 Bench, 3x12 Pushdowns") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.neonPink,
                        unfocusedBorderColor = palette.subtleBorder,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val mins = durationText.toIntOrNull() ?: 30
                        val kcal = caloriesText.toIntOrNull() ?: FitnessCalorieCalculator.calculateCaloriesBurned(
                            selectedType,
                            mins,
                            selectedIntensity
                        )
                        val resolvedTitle = title.trim().ifEmpty {
                            FitnessCalorieCalculator.defaultWorkoutTitle(selectedType, selectedIntensity)
                        }
                        onAddWorkout(
                            resolvedTitle,
                            selectedType,
                            mins,
                            kcal,
                            setsText,
                            FitnessCalorieCalculator.intensityNote(selectedIntensity)
                        )
                        showAddSheet = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.neonPink),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Save Workout (+50 pts)", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
