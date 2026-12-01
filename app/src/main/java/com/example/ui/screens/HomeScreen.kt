package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.DateUtils
import com.example.data.local.HabitEntity
import com.example.data.local.PlanReminderEntity
import com.example.data.local.StudyTaskEntity
import com.example.ui.components.ChartEntry
import com.example.ui.components.LinearNeonBar
import com.example.ui.components.NeonFilterChip
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.NeonLineAreaChart
import com.example.ui.components.NeonProgressRing
import com.example.ui.components.SectionTitleRow
import com.example.ui.components.TopDashboardHeader
import com.example.ui.components.WaterIntakeTrackerWidget
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.viewmodel.DashboardUiState
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: DashboardUiState,
    onToggleHabit: (HabitEntity) -> Unit,
    onToggleStudyTask: (StudyTaskEntity) -> Unit,
    onQuickAddWater: (Int) -> Unit,
    onSelectWaterGlassSize: (Int) -> Unit,
    onShowStatusMessage: (String) -> Unit,
    onAddPlanReminder: (String, String, String, Int, Int, Boolean) -> Unit,
    onTogglePlanDone: (PlanReminderEntity) -> Unit,
    onMarkPlanMissed: (PlanReminderEntity) -> Unit,
    onTestPlanNotification: (PlanReminderEntity) -> Unit,
    onDeletePlan: (Long) -> Unit,
    onOpenMusic: () -> Unit,
    onNavigateHabits: () -> Unit,
    onNavigateFitness: () -> Unit,
    onNavigateStudy: () -> Unit,
    onNavigateNutrition: () -> Unit,
    onNavigateProgress: () -> Unit,
    onNavigateSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNeonPalette.current
    val context = LocalContext.current
    val pendingTasks = uiState.studyTasks.filter { !it.isCompleted }.take(3)
    val spotlightHabits = uiState.habits.take(4)
    var showAddPlanSheet by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                TopDashboardHeader(
                    title = uiState.preferences.userName,
                    subtitle = "${DateUtils.greetingForCurrentHour()} • ${DateUtils.friendlyTodayLabel()}",
                    avatarKey = uiState.preferences.avatarKey,
                    onOpenProgress = onNavigateProgress,
                    onOpenSettings = onNavigateSettings,
                    onOpenMusic = onOpenMusic
                )
            }

            // Hero Daily Aura + Points + Steps Card
            item {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + slideInVertically { it / 6 }
                ) {
                    NeonGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .testTag("home_aura_card"),
                        glowAccent = palette.neonPink,
                        onClick = onNavigateProgress
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = palette.neonPink,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    val sign = if (uiState.todayPoints >= 0) "+" else ""
                                    Text(
                                        text = "${uiState.totalPoints} PTS ($sign${uiState.todayPoints} TODAY)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.neonPink
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = uiState.preferences.userBio.ifBlank { "Own your routine today" },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    MiniHeroStat(
                                        label = "Steps",
                                        value = "${uiState.todaySteps}"
                                    )
                                    MiniHeroStat(
                                        label = "Water",
                                        value = "${uiState.todayWaterMl}ml"
                                    )
                                    MiniHeroStat(
                                        label = "Focus",
                                        value = "${uiState.todayStudyMinutes}m"
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            NeonProgressRing(
                                progress = uiState.dailyAuraScore / 100f,
                                size = 94.dp,
                                strokeWidth = 9.dp
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${uiState.dailyAuraScore}%",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "AURA",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.neonPink
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Actions Row
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        QuickActionPill(
                            icon = Icons.Rounded.EventNote,
                            label = "+ Plan Reminder",
                            accent = palette.neonPink,
                            testTag = "quick_add_plan_button",
                            onClick = { showAddPlanSheet = true }
                        )
                    }
                    item {
                        QuickActionPill(
                            icon = Icons.Rounded.MusicNote,
                            label = "Play Playlist",
                            accent = palette.neonPrimary,
                            testTag = "quick_music_button",
                            onClick = onOpenMusic
                        )
                    }
                    item {
                        QuickActionPill(
                            icon = Icons.Rounded.WaterDrop,
                            label = "+250ml Water",
                            accent = palette.waterGlow,
                            testTag = "quick_water_button",
                            onClick = { onQuickAddWater(250) }
                        )
                    }
                    item {
                        QuickActionPill(
                            icon = Icons.Rounded.DirectionsWalk,
                            label = "Steps & Split",
                            accent = palette.successGlow,
                            testTag = "quick_workout_button",
                            onClick = onNavigateFitness
                        )
                    }
                    item {
                        QuickActionPill(
                            icon = Icons.Rounded.AutoGraph,
                            label = "Points & Charts",
                            accent = palette.neonSecondary,
                            testTag = "quick_progress_button",
                            onClick = onNavigateProgress
                        )
                    }
                }
            }

            // Interactive Water Intake Tracker Widget
            item {
                WaterIntakeTrackerWidget(
                    todayWaterMl = uiState.todayWaterMl,
                    dailyGoalMl = uiState.preferences.dailyWaterGoalMl,
                    glassSizeMl = uiState.preferences.waterGlassSizeMl,
                    onAdjustWater = onQuickAddWater,
                    onSelectGlassSize = onSelectWaterGlassSize,
                    onPinWidgetFeedback = onShowStatusMessage,
                    onOpenNutrition = onNavigateNutrition,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                )
            }

            // Today's Plans & Remembrances Card
            item {
                NeonGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("home_plans_card"),
                    glowAccent = palette.neonPink
                ) {
                    SectionTitleRow(
                        title = "Plans & Remembrances",
                        actionLabel = "+ Add Plan",
                        onActionClick = { showAddPlanSheet = true }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (uiState.planReminders.isEmpty()) {
                        Text(
                            text = "No plans scheduled yet. Tap + Add Plan to set a reminder & notification.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.planReminders.take(5).forEach { plan ->
                                val timeText = String.format(Locale.US, "%02d:%02d", plan.hour, plan.minute)
                                val isPlanMissed = !plan.isDone && plan.id in uiState.missedPlanIds
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            when {
                                                plan.isDone -> palette.successGlow.copy(alpha = 0.12f)
                                                isPlanMissed -> MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                                                else -> palette.subtleFill
                                            }
                                        )
                                        .clickable { onTogglePlanDone(plan) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (plan.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = when {
                                            plan.isDone -> palette.successGlow
                                            isPlanMissed -> MaterialTheme.colorScheme.error
                                            else -> palette.neonPink
                                        },
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = plan.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (plan.isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                            textDecoration = if (plan.isDone) TextDecoration.LineThrough else TextDecoration.None,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${plan.date} • $timeText" + if (plan.notes.isNotBlank()) " • ${plan.notes}" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isPlanMissed) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.18f),
                                            modifier = Modifier.padding(end = 4.dp)
                                        ) {
                                            Text(
                                                text = "MISSED -15",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    if (!plan.isDone) {
                                        IconButton(
                                            onClick = {
                                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                                ) {
                                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                } else {
                                                    onTestPlanNotification(plan)
                                                }
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.NotificationsActive,
                                                contentDescription = "Send reminder notification",
                                                tint = palette.neonPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        if (!isPlanMissed) {
                                            IconButton(
                                                onClick = { onMarkPlanMissed(plan) },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Mark plan missed (-15 pts)",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                    IconButton(
                                        onClick = { onDeletePlan(plan.id) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete plan",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2x2 Bento Summary Grid
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionTitleRow(
                        title = "Life Modules",
                        actionLabel = "Profile & Art",
                        onActionClick = onNavigateSettings
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoModuleCard(
                            title = "Routine",
                            metric = "${uiState.habitsDoneToday}/${uiState.habits.size} done",
                            subtext = "Top streak: ${uiState.habits.maxOfOrNull { it.streak } ?: 0}d",
                            progress = uiState.habitRatio,
                            icon = Icons.Rounded.LocalFireDepartment,
                            accent = palette.neonPrimary,
                            testTag = "bento_habits_card",
                            onClick = onNavigateHabits,
                            modifier = Modifier.weight(1f)
                        )
                        BentoModuleCard(
                            title = "Fitness & Steps",
                            metric = "${uiState.todaySteps} steps",
                            subtext = if (uiState.isTodayWorkoutSkipped) {
                                "Workout skipped (-25 pts)"
                            } else {
                                "${uiState.todayWorkoutMinutes}m • ${uiState.todayWorkoutCalories} kcal burned"
                            },
                            progress = uiState.stepRatio,
                            icon = Icons.Rounded.FitnessCenter,
                            accent = if (uiState.isTodayWorkoutSkipped) MaterialTheme.colorScheme.error else palette.neonPink,
                            testTag = "bento_fitness_card",
                            onClick = onNavigateFitness,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val topStudySubject = uiState.subjectStudySummaries.firstOrNull()
                        BentoModuleCard(
                            title = "Study & Vault",
                            metric = "${uiState.todayStudyMinutes} min",
                            subtext = if (topStudySubject != null) {
                                "Top: ${topStudySubject.subject} (${topStudySubject.formattedDuration}) • ${uiState.studyVaultItems.size} files"
                            } else {
                                "${uiState.studyVaultItems.size} files • ${uiState.studyTasks.count { !it.isCompleted }} tasks"
                            },
                            progress = uiState.studyRatio,
                            icon = Icons.Rounded.MenuBook,
                            accent = palette.neonSecondary,
                            testTag = "bento_study_card",
                            onClick = onNavigateStudy,
                            modifier = Modifier.weight(1f)
                        )
                        BentoModuleCard(
                            title = "Fuel & H2O",
                            metric = "${uiState.todayCalories} kcal",
                            subtext = "${uiState.todayWaterMl}/${uiState.preferences.dailyWaterGoalMl}ml",
                            progress = uiState.waterRatio,
                            icon = Icons.Rounded.Restaurant,
                            accent = palette.waterGlow,
                            testTag = "bento_nutrition_card",
                            onClick = onNavigateNutrition,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Weekly Progress Sparkline Preview
            if (uiState.weeklyChartPoints.isNotEmpty()) {
                item {
                    NeonGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .testTag("home_weekly_chart_card"),
                        onClick = onNavigateProgress
                    ) {
                        SectionTitleRow(
                            title = "7-Day Habit Pulse",
                            actionLabel = "Full Analytics",
                            onActionClick = onNavigateProgress
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        NeonLineAreaChart(
                            entries = uiState.weeklyChartPoints.map {
                                ChartEntry(it.dayLabel, it.habitCompletionPercent)
                            },
                            maxValue = 100f,
                            selectedIndex = uiState.weeklyChartPoints.lastIndex,
                            onSelectIndex = { onNavigateProgress() },
                            lineColor = palette.neonPrimary,
                            secondaryColor = palette.neonPink
                        )
                    }
                }
            }

            // Interactive Today's Routine Checklist on Home
            item {
                NeonGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    SectionTitleRow(
                        title = "Today's Routine",
                        actionLabel = "See All",
                        onActionClick = onNavigateHabits
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (spotlightHabits.isEmpty()) {
                        Text(
                            text = "No habits yet. Tap See All to build your daily anime routine.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            spotlightHabits.forEach { habit ->
                                val done = habit.isCompletedOn(uiState.todayKey)
                                val missedToday = !done && habit.id in uiState.missedHabitIdsToday
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            when {
                                                done -> palette.neonPrimary.copy(alpha = 0.14f)
                                                missedToday -> MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                                                else -> palette.subtleFill
                                            }
                                        )
                                        .clickable { onToggleHabit(habit) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                        .testTag("home_habit_${habit.id}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = when {
                                            done -> palette.neonPink
                                            missedToday -> MaterialTheme.colorScheme.error
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = habit.title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                        textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (missedToday) {
                                        Text(
                                            text = "MISSED -15",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.padding(end = 6.dp)
                                        )
                                    }
                                    Text(
                                        text = "${habit.streak}d",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.neonPink
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Pending Study Tasks Preview
            if (pendingTasks.isNotEmpty()) {
                item {
                    NeonGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        SectionTitleRow(
                            title = "Next Up: Study Queue",
                            actionLabel = "Planner",
                            onActionClick = onNavigateStudy
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            pendingTasks.forEach { task ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(palette.subtleFill)
                                        .clickable { onToggleStudyTask(task) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = palette.neonPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${task.subject} • ${task.estimatedMinutes}m",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = palette.neonPink.copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = task.priority,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.neonPink,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddPlanSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var planTitle by remember { mutableStateOf("") }
        var planNotes by remember { mutableStateOf("") }
        var dateOffset by remember { mutableStateOf(0) } // 0=Today, 1=Tomorrow
        var hourText by remember { mutableStateOf("18") }
        var minuteText by remember { mutableStateOf("00") }
        var notifyEnabled by remember { mutableStateOf(true) }

        ModalBottomSheet(
            onDismissRequest = { showAddPlanSheet = false },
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
                Text("Add Plan & Remembrance", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                OutlinedTextField(
                    value = planTitle,
                    onValueChange = { planTitle = it },
                    label = { Text("What's your plan?") },
                    placeholder = { Text("e.g., College Lab Viva or Evening Gym") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.neonPink,
                        unfocusedBorderColor = palette.subtleBorder,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = planNotes,
                    onValueChange = { planNotes = it },
                    label = { Text("Details (optional)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.neonPink,
                        unfocusedBorderColor = palette.subtleBorder,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeonFilterChip(
                        label = "Today",
                        selected = dateOffset == 0,
                        accentColor = palette.neonPink,
                        onClick = { dateOffset = 0 }
                    )
                    NeonFilterChip(
                        label = "Tomorrow",
                        selected = dateOffset == -1,
                        accentColor = palette.neonPink,
                        onClick = { dateOffset = -1 }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = hourText,
                        onValueChange = { hourText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Hour (0-23)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.neonPrimary,
                            unfocusedBorderColor = palette.subtleBorder,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minuteText,
                        onValueChange = { minuteText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Minute (0-59)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.neonPrimary,
                            unfocusedBorderColor = palette.subtleBorder,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Send reminder notification", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                    Switch(
                        checked = notifyEnabled,
                        onCheckedChange = { enabled ->
                            notifyEnabled = enabled
                            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = palette.neonPink)
                    )
                }
                Button(
                    onClick = {
                        if (planTitle.isNotBlank()) {
                            if (notifyEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            onAddPlanReminder(
                                planTitle,
                                planNotes,
                                DateUtils.daysAgoKey(dateOffset),
                                hourText.toIntOrNull() ?: 18,
                                minuteText.toIntOrNull() ?: 0,
                                notifyEnabled
                            )
                            showAddPlanSheet = false
                        }
                    },
                    enabled = planTitle.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.neonPink),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Save Plan & Reminder", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun MiniHeroStat(label: String, value: String) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuickActionPill(
    icon: ImageVector,
    label: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val palette = LocalNeonPalette.current
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(50),
        color = palette.glassSurfaceElevated,
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun BentoModuleCard(
    title: String,
    metric: String,
    subtext: String,
    progress: Float,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NeonGlassCard(
        modifier = modifier.testTag(testTag),
        glowAccent = accent,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = metric,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtext,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(10.dp))
        LinearNeonBar(progress = progress, color = accent, height = 6.dp)
    }
}
