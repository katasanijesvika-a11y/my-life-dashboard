package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.ChartEntry
import com.example.ui.components.NeonFilterChip
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.NeonGroupedBarChart
import com.example.ui.components.NeonLineAreaChart
import com.example.ui.components.SectionTitleRow
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.viewmodel.DashboardUiState

private enum class TrendMetric(val label: String, val unit: String) {
    HABITS("Habits", "%"),
    STEPS("Steps", "steps"),
    STUDY("Study", "min"),
    FITNESS("Fitness", "min"),
    WATER("Water", "ml")
}

private data class MilestoneBadge(
    val title: String,
    val subtitle: String,
    val unlocked: Boolean,
    val icon: ImageVector
)

@Composable
fun ProgressScreen(
    uiState: DashboardUiState,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalNeonPalette.current
    var selectedMetric by remember { mutableStateOf(TrendMetric.HABITS) }
    val points = uiState.weeklyChartPoints
    var selectedDayIndex by remember(points.size) {
        mutableIntStateOf((points.lastIndex).coerceAtLeast(0))
    }

    val chartEntries = remember(points, selectedMetric) {
        points.map { pt ->
            val value = when (selectedMetric) {
                TrendMetric.HABITS -> pt.habitCompletionPercent
                TrendMetric.STEPS -> pt.steps.toFloat()
                TrendMetric.STUDY -> pt.studyMinutes.toFloat()
                TrendMetric.FITNESS -> pt.workoutMinutes.toFloat()
                TrendMetric.WATER -> pt.waterMl.toFloat()
            }
            ChartEntry(pt.dayLabel, value)
        }
    }

    val maxChartValue = remember(chartEntries, selectedMetric, uiState.preferences) {
        when (selectedMetric) {
            TrendMetric.HABITS -> 100f
            TrendMetric.STEPS -> (chartEntries.maxOfOrNull { it.value } ?: 0f)
                .coerceAtLeast(uiState.preferences.dailyStepGoal.toFloat())
            TrendMetric.STUDY -> (chartEntries.maxOfOrNull { it.value } ?: 0f)
                .coerceAtLeast(uiState.preferences.dailyStudyGoalMins.toFloat())
            TrendMetric.FITNESS -> (chartEntries.maxOfOrNull { it.value } ?: 0f)
                .coerceAtLeast(uiState.preferences.dailyWorkoutGoalMins.toFloat())
            TrendMetric.WATER -> (chartEntries.maxOfOrNull { it.value } ?: 0f)
                .coerceAtLeast(uiState.preferences.dailyWaterGoalMl.toFloat())
        }
    }

    val avgHabitPct = if (points.isEmpty()) 0 else points.map { it.habitCompletionPercent }.average().toInt()
    val weeklyStudyTotal = points.sumOf { it.studyMinutes }
    val weeklyStepsTotal = points.sumOf { it.steps }
    val maxStreak = uiState.habits.maxOfOrNull { it.streak } ?: 0

    val positivePoints = uiState.pointEvents.filter { it.pointsDelta > 0 }.sumOf { it.pointsDelta }
    val penaltyPoints = uiState.pointEvents.filter { it.pointsDelta < 0 }.sumOf { it.pointsDelta }

    val milestones = remember(uiState) {
        listOf(
            MilestoneBadge(
                title = "5-Day Flame",
                subtitle = "Reach a 5-day habit streak",
                unlocked = maxStreak >= 5,
                icon = Icons.Rounded.LocalFireDepartment
            ),
            MilestoneBadge(
                title = "Step Striker",
                subtitle = "Hit ${uiState.preferences.dailyStepGoal} steps in a day",
                unlocked = uiState.todaySteps >= uiState.preferences.dailyStepGoal ||
                    points.any { it.steps >= uiState.preferences.dailyStepGoal },
                icon = Icons.Rounded.DirectionsWalk
            ),
            MilestoneBadge(
                title = "Hydration Hero",
                subtitle = "Hit ${uiState.preferences.dailyWaterGoalMl}ml water goal",
                unlocked = uiState.todayWaterMl >= uiState.preferences.dailyWaterGoalMl ||
                    points.any { it.waterMl >= uiState.preferences.dailyWaterGoalMl },
                icon = Icons.Rounded.WaterDrop
            ),
            MilestoneBadge(
                title = "Deep Scholar",
                subtitle = "120+ study mins this week",
                unlocked = weeklyStudyTotal >= 120,
                icon = Icons.Rounded.MenuBook
            ),
            MilestoneBadge(
                title = "Iron Discipline",
                subtitle = "3+ workouts logged",
                unlocked = uiState.workouts.size >= 3,
                icon = Icons.Rounded.FitnessCenter
            )
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(palette.glassSurface)
                                .testTag("progress_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Column {
                        Text(
                            text = "PROGRESS, STEPS & POINTS",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.neonPink
                        )
                        Text(
                            text = "Weekly Momentum",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            // Points Scoreboard Card (+ and - Points)
            item {
                NeonGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("points_scoreboard_card"),
                    glowAccent = palette.neonPink
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = palette.neonPink, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("DISCIPLINE POINTS", style = MaterialTheme.typography.labelMedium, color = palette.neonPink)
                            }
                            Text(
                                text = "${uiState.totalPoints} pts",
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val todaySign = if (uiState.todayPoints >= 0) "+" else ""
                            Text(
                                text = "Today: $todaySign${uiState.todayPoints} pts",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (uiState.todayPoints >= 0) palette.successGlow else MaterialTheme.colorScheme.error
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "+$positivePoints Earned",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.successGlow
                            )
                            Text(
                                text = "$penaltyPoints Missed",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            // Summary KPI Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProgressKpiCard("Habit Avg", "$avgHabitPct%", palette.neonPrimary, Modifier.weight(1f))
                    ProgressKpiCard("7d Steps", "$weeklyStepsTotal", palette.successGlow, Modifier.weight(1f))
                    ProgressKpiCard("7d Study", "${weeklyStudyTotal}m", palette.neonPink, Modifier.weight(1f))
                }
            }

            // Interactive 7-Day Line Area Chart
            item {
                val activePoint = points.getOrNull(selectedDayIndex)
                val activeValueText = if (activePoint != null) {
                    val v = chartEntries.getOrNull(selectedDayIndex)?.value?.toInt() ?: 0
                    "${activePoint.dayLabel}: $v ${selectedMetric.unit}"
                } else ""

                NeonGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("progress_trend_chart_card"),
                    glowAccent = palette.neonPrimary
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "7-Day Trend",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (activeValueText.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.neonPink.copy(alpha = 0.20f)
                            ) {
                                Text(
                                    text = activeValueText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.neonPink,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TrendMetric.entries) { metric ->
                            NeonFilterChip(
                                label = metric.label,
                                selected = selectedMetric == metric,
                                onClick = { selectedMetric = metric }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    NeonLineAreaChart(
                        entries = chartEntries,
                        maxValue = maxChartValue,
                        selectedIndex = selectedDayIndex,
                        onSelectIndex = { selectedDayIndex = it },
                        lineColor = when (selectedMetric) {
                            TrendMetric.WATER -> palette.waterGlow
                            TrendMetric.STEPS -> palette.successGlow
                            TrendMetric.FITNESS -> palette.neonPink
                            else -> palette.neonPrimary
                        },
                        secondaryColor = palette.neonPink
                    )
                }
            }

            // Grouped Bar Chart: Study vs Fitness
            item {
                NeonGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    glowAccent = palette.neonPink
                ) {
                    SectionTitleRow(title = "Study vs. Workout (Minutes)")
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        LegendDot("Study Focus", palette.neonPrimary)
                        LegendDot("Workout", palette.neonPink)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    NeonGroupedBarChart(
                        labels = points.map { it.dayLabel },
                        primaryValues = points.map { it.studyMinutes.toFloat() },
                        secondaryValues = points.map { it.workoutMinutes.toFloat() },
                        primaryColor = palette.neonPrimary,
                        secondaryColor = palette.neonPink
                    )
                }
            }

            // Recent Points History (+ and -)
            item {
                NeonGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    SectionTitleRow(title = "Recent Points Ledger")
                    Spacer(Modifier.height(8.dp))
                    if (uiState.pointEvents.isEmpty()) {
                        Text(
                            text = "Complete habits, workouts, study sessions, or hit your step goal to earn points!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.pointEvents.take(10).forEach { event ->
                                val isPositive = event.pointsDelta >= 0
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = event.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${event.category} • ${event.date}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isPositive) palette.successGlow.copy(alpha = 0.16f)
                                        else MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = if (isPositive) "+${event.pointsDelta}" else "${event.pointsDelta}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isPositive) palette.successGlow else MaterialTheme.colorScheme.error,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Milestones Section
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionTitleRow(title = "Unlocked Milestones")
                    milestones.forEach { badge ->
                        NeonGlassCard(
                            glowAccent = if (badge.unlocked) palette.successGlow else palette.subtleBorder
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (badge.unlocked) palette.neonPink.copy(alpha = 0.22f)
                                            else palette.subtleFill
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (badge.unlocked) badge.icon else Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = if (badge.unlocked) palette.neonPink else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = badge.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = badge.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (badge.unlocked) palette.successGlow.copy(alpha = 0.18f)
                                    else palette.subtleFill
                                ) {
                                    Text(
                                        text = if (badge.unlocked) "UNLOCKED" else "LOCKED",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (badge.unlocked) palette.successGlow
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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

@Composable
private fun ProgressKpiCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    NeonGlassCard(modifier = modifier, glowAccent = accent) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = accent)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
