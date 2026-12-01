package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.StudyPlannerCalculator
import com.example.data.SubjectStudySummary
import com.example.data.local.StudySessionEntity
import com.example.data.local.StudyTaskEntity
import com.example.ui.theme.LocalNeonPalette
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyPlannerComponent(
    todayStudyMinutes: Int,
    dailyStudyGoalMins: Int,
    availableSubjects: List<String>,
    subjectSummaries: List<SubjectStudySummary>,
    sessions: List<StudySessionEntity>,
    pendingTasks: List<StudyTaskEntity>,
    selectedSubject: String,
    todayKey: String,
    onSelectSubject: (String) -> Unit,
    onLogStudySession: (subject: String, durationMinutes: Int, linkedTaskId: Long?) -> Unit,
    onDeleteStudySession: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNeonPalette.current

    var customSubjectInput by remember { mutableStateOf("") }
    var durationMinutes by remember { mutableIntStateOf(45) }
    var linkedTaskId by remember { mutableStateOf<Long?>(null) }
    var highlightedSubject by remember { mutableStateOf<String?>(null) }
    var showAllSessions by remember { mutableStateOf(false) }

    val resolvedSubject = if (customSubjectInput.isNotBlank()) {
        StudyPlannerCalculator.normalizeSubject(customSubjectInput)
    } else {
        StudyPlannerCalculator.normalizeSubject(selectedSubject)
    }

    val goalRatio = (todayStudyMinutes.toFloat() / dailyStudyGoalMins.coerceAtLeast(1)).coerceIn(0f, 1f)
    val totalMinutes = remember(sessions) { StudyPlannerCalculator.totalStudyMinutes(sessions) }

    val subjectColors = listOf(
        palette.neonPrimary,
        palette.neonPink,
        palette.waterGlow,
        palette.successGlow,
        palette.warningGlow,
        MaterialTheme.colorScheme.tertiary
    )

    val matchingPendingTasks = remember(pendingTasks, resolvedSubject) {
        val exact = pendingTasks.filter { it.subject.equals(resolvedSubject, ignoreCase = true) }
        exact.ifEmpty { pendingTasks.take(4) }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. STUDY SESSION LOGGER CARD
        NeonGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("study_planner_logger_card"),
            glowAccent = palette.neonPrimary
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = palette.neonPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "STUDY PLANNER",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.neonPrimary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.neonPrimary.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "${StudyPlannerCalculator.formatDuration(todayStudyMinutes)} / ${StudyPlannerCalculator.formatDuration(dailyStudyGoalMins)} today",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.neonPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            LinearNeonBar(
                progress = goalRatio,
                color = palette.neonPrimary,
                height = 6.dp
            )

            Spacer(Modifier.height(14.dp))

            // Subject Selection
            Text(
                text = "Subject",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(availableSubjects) { subject ->
                    val isSelected = customSubjectInput.isBlank() &&
                        selectedSubject.equals(subject, ignoreCase = true)
                    NeonFilterChip(
                        label = subject,
                        selected = isSelected,
                        accentColor = palette.neonPink,
                        onClick = {
                            customSubjectInput = ""
                            linkedTaskId = null
                            onSelectSubject(subject)
                        },
                        modifier = Modifier.testTag("study_subject_chip_${subject.lowercase().replace(" ", "_")}")
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = customSubjectInput,
                onValueChange = { customSubjectInput = it },
                label = { Text("Or enter a new subject") },
                placeholder = { Text("e.g., Operating Systems, Linear Algebra") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.neonPink,
                    unfocusedBorderColor = palette.subtleBorder,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("study_subject_input")
            )

            if (matchingPendingTasks.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Link to task (optional)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        NeonFilterChip(
                            label = "General Session",
                            selected = linkedTaskId == null,
                            accentColor = palette.waterGlow,
                            onClick = { linkedTaskId = null }
                        )
                    }
                    items(matchingPendingTasks, key = { it.id }) { task ->
                        NeonFilterChip(
                            label = task.title,
                            selected = linkedTaskId == task.id,
                            accentColor = palette.waterGlow,
                            onClick = {
                                linkedTaskId = if (linkedTaskId == task.id) null else task.id
                                if (customSubjectInput.isBlank()) {
                                    onSelectSubject(task.subject)
                                }
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Duration Selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = palette.neonPink,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Session Duration",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = StudyPlannerCalculator.formatDuration(durationMinutes),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.neonPink
                )
            }

            Slider(
                value = durationMinutes.toFloat(),
                onValueChange = { durationMinutes = ((it / 5f).roundToInt() * 5).coerceIn(5, 180) },
                valueRange = 5f..180f,
                colors = SliderDefaults.colors(
                    thumbColor = palette.neonPink,
                    activeTrackColor = palette.neonPink,
                    inactiveTrackColor = palette.subtleFill
                ),
                modifier = Modifier.testTag("study_duration_slider")
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StudyPlannerCalculator.DURATION_PRESETS_MINS.forEach { presetMins ->
                    NeonFilterChip(
                        label = StudyPlannerCalculator.formatDuration(presetMins),
                        selected = durationMinutes == presetMins,
                        accentColor = palette.neonPrimary,
                        onClick = { durationMinutes = presetMins },
                        modifier = Modifier.testTag("study_duration_preset_$presetMins")
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = {
                    val subjectToLog = resolvedSubject
                    onLogStudySession(subjectToLog, durationMinutes, linkedTaskId)
                    onSelectSubject(subjectToLog)
                    customSubjectInput = ""
                    linkedTaskId = null
                    highlightedSubject = subjectToLog
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.neonPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("log_study_session_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Log ${StudyPlannerCalculator.formatDuration(durationMinutes)} • $resolvedSubject (+25 pts)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 2. VISUAL SUMMARY OF TOTAL STUDY TIME PER SUBJECT
        NeonGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("study_subject_summary_card"),
            glowAccent = palette.neonPink
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoGraph,
                        contentDescription = null,
                        tint = palette.neonPink,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "TIME PER SUBJECT",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.neonPink
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.neonPink.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "${StudyPlannerCalculator.formatDuration(totalMinutes)} total • ${sessions.size} sessions",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.neonPink,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            if (subjectSummaries.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = palette.neonPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "No study sessions logged yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Pick a subject and duration above to visualize your study breakdown.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                val activeSummary = subjectSummaries.firstOrNull {
                    it.subject.equals(highlightedSubject, ignoreCase = true)
                }

                // Donut Chart + Interactive Subject Legend
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val compact = maxWidth < 340.dp
                    if (compact) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SubjectStudyDonutChart(
                                summaries = subjectSummaries,
                                colors = subjectColors,
                                totalMinutes = totalMinutes,
                                highlightedSubject = activeSummary?.subject,
                                modifier = Modifier.size(144.dp)
                            )
                            SubjectLegendColumn(
                                summaries = subjectSummaries,
                                colors = subjectColors,
                                highlightedSubject = activeSummary?.subject,
                                onToggleHighlight = { subject ->
                                    highlightedSubject = if (highlightedSubject.equals(subject, ignoreCase = true)) null else subject
                                    onSelectSubject(subject)
                                }
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            SubjectStudyDonutChart(
                                summaries = subjectSummaries,
                                colors = subjectColors,
                                totalMinutes = totalMinutes,
                                highlightedSubject = activeSummary?.subject,
                                modifier = Modifier.size(140.dp)
                            )
                            SubjectLegendColumn(
                                summaries = subjectSummaries,
                                colors = subjectColors,
                                highlightedSubject = activeSummary?.subject,
                                onToggleHighlight = { subject ->
                                    highlightedSubject = if (highlightedSubject.equals(subject, ignoreCase = true)) null else subject
                                    onSelectSubject(subject)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Detailed Horizontal Breakdown Bars per Subject
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    subjectSummaries.forEachIndexed { index, summary ->
                        val color = subjectColors[index % subjectColors.size]
                        val isHighlighted = activeSummary?.subject.equals(summary.subject, ignoreCase = true)

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isHighlighted) color.copy(alpha = 0.14f) else palette.subtleFill,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isHighlighted) color.copy(alpha = 0.7f) else palette.subtleBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    highlightedSubject = if (isHighlighted) null else summary.subject
                                    onSelectSubject(summary.subject)
                                }
                                .testTag("subject_summary_${summary.subject.lowercase().replace(" ", "_")}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = summary.subject,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "${summary.sessionCount}x",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (summary.todayMinutes > 0) {
                                            Spacer(Modifier.width(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = color.copy(alpha = 0.18f)
                                            ) {
                                                Text(
                                                    text = "+${StudyPlannerCalculator.formatDuration(summary.todayMinutes)} today",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = color,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = summary.formattedDuration,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = color
                                        )
                                        Text(
                                            text = "${summary.sharePercent}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                LinearNeonBar(
                                    progress = summary.shareRatio,
                                    color = color,
                                    height = 7.dp
                                )
                            }
                        }
                    }
                }

                // Recent Study Sessions Log
                if (sessions.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Sessions",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (sessions.size > 4) {
                            TextButton(
                                onClick = { showAllSessions = !showAllSessions },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (showAllSessions) "Show less" else "Show all (${sessions.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.neonPink
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    val displayedSessions = if (showAllSessions) sessions else sessions.take(4)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        displayedSessions.forEach { session ->
                            val colorIdx = subjectSummaries.indexOfFirst {
                                it.subject.equals(session.subject, ignoreCase = true)
                            }.coerceAtLeast(0)
                            val dotColor = subjectColors[colorIdx % subjectColors.size]

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.subtleFill)
                                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = session.subject,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (session.date == todayKey) "Today" else session.date,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = StudyPlannerCalculator.formatDuration(session.durationMinutes),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = dotColor
                                )
                                IconButton(
                                    onClick = { onDeleteStudySession(session.id) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("delete_study_session_${session.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.cd_delete_item),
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
    }
}

@Composable
private fun SubjectStudyDonutChart(
    summaries: List<SubjectStudySummary>,
    colors: List<Color>,
    totalMinutes: Int,
    highlightedSubject: String?,
    modifier: Modifier = Modifier
) {
    val palette = LocalNeonPalette.current
    val animatedSweepScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 650),
        label = "subject_donut_scale"
    )
    val highlightedSummary = summaries.firstOrNull {
        it.subject.equals(highlightedSubject, ignoreCase = true)
    }

    Box(
        modifier = modifier.testTag("subject_study_donut_chart"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val baseStroke = 16.dp.toPx()
            val inset = baseStroke * 0.7f
            val arcSize = Size(
                width = (size.width - inset * 2f).coerceAtLeast(1f),
                height = (size.height - inset * 2f).coerceAtLeast(1f)
            )
            val topLeft = Offset(inset, inset)

            // Track ring
            drawArc(
                color = palette.subtleFill,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = baseStroke)
            )

            val gapDeg = if (summaries.size > 1) 4f else 0f
            val availableDeg = (360f - gapDeg * summaries.size).coerceAtLeast(180f)
            var currentAngle = -90f

            summaries.forEachIndexed { index, summary ->
                val sliceColor = colors[index % colors.size]
                val isSelected = highlightedSubject == null ||
                    summary.subject.equals(highlightedSubject, ignoreCase = true)
                val sweep = (summary.shareRatio * availableDeg * animatedSweepScale).coerceAtLeast(4f)
                val strokeWidth = if (highlightedSummary != null && isSelected) baseStroke * 1.22f else baseStroke
                val sliceAlpha = if (isSelected) 1f else 0.32f

                if (highlightedSummary != null && isSelected) {
                    drawArc(
                        color = sliceColor.copy(alpha = 0.25f),
                        startAngle = currentAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth * 1.45f, cap = StrokeCap.Round)
                    )
                }

                drawArc(
                    color = sliceColor.copy(alpha = sliceAlpha),
                    startAngle = currentAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                currentAngle += sweep + gapDeg
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 18.dp)
        ) {
            Text(
                text = highlightedSummary?.formattedDuration
                    ?: StudyPlannerCalculator.formatDuration(totalMinutes),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = highlightedSummary?.let { "${it.sharePercent}% ${it.subject}" }
                    ?: "TOTAL STUDY",
                style = MaterialTheme.typography.labelSmall,
                color = palette.neonPink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SubjectLegendColumn(
    summaries: List<SubjectStudySummary>,
    colors: List<Color>,
    highlightedSubject: String?,
    onToggleHighlight: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        summaries.take(5).forEachIndexed { index, summary ->
            val color = colors[index % colors.size]
            val isHighlighted = highlightedSubject.equals(summary.subject, ignoreCase = true)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onToggleHighlight(summary.subject) }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = summary.subject,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                        color = if (isHighlighted) color else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${summary.formattedDuration} (${summary.sharePercent}%)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = color
                )
            }
        }
        if (summaries.size > 5) {
            Text(
                text = "+${summaries.size - 5} more subjects below",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}
