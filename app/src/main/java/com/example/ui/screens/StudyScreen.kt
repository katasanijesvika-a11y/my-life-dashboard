package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.StudyPlannerCalculator
import com.example.data.local.StudyTaskEntity
import com.example.data.local.StudyVaultEntity
import com.example.data.local.TaskPriority
import com.example.ui.components.NeonFilterChip
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.NeonProgressRing
import com.example.ui.components.SectionTitleRow
import com.example.ui.components.StudyPlannerComponent
import com.example.ui.components.TopDashboardHeader
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.viewmodel.DashboardUiState
import com.example.ui.viewmodel.IncomingShareDraft
import com.example.ui.viewmodel.PomodoroState
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(
    uiState: DashboardUiState,
    pomodoroState: PomodoroState,
    incomingShareDraft: IncomingShareDraft?,
    onClearIncomingShareDraft: () -> Unit,
    onTogglePomodoroMode: (Boolean) -> Unit,
    onStartPausePomodoro: () -> Unit,
    onResetPomodoro: () -> Unit,
    onCompletePomodoroEarly: () -> Unit,
    onSelectPomodoroSubject: (String, Long?) -> Unit,
    onLogStudySession: (String, Int, Long?) -> Unit,
    onDeleteStudySession: (Long) -> Unit,
    onToggleTask: (StudyTaskEntity) -> Unit,
    onMarkTaskMissed: (StudyTaskEntity) -> Unit,
    onAddTask: (String, String, TaskPriority, Int) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onAddVaultNote: (String, String, String, String) -> Unit,
    onImportVaultFile: (Uri, String?, String, String, String) -> Unit,
    onDeleteVaultItem: (StudyVaultEntity) -> Unit,
    onCreateShareVaultIntent: (StudyVaultEntity) -> Intent,
    onCreateOpenVaultIntent: (StudyVaultEntity) -> Intent?,
    onOpenMusic: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNeonPalette.current
    val context = LocalContext.current
    var activeSection by remember { mutableIntStateOf(0) } // 0=Focus & Tasks, 1=Study File Vault
    var taskFilter by remember { mutableIntStateOf(0) }
    var showAddTaskSheet by remember { mutableStateOf(false) }
    var showAddVaultSheet by remember { mutableStateOf(false) }
    var pendingVaultUri by remember { mutableStateOf<Uri?>(null) }
    var draftTitle by remember { mutableStateOf("") }
    var draftSubject by remember { mutableStateOf("College Notes") }
    var draftContent by remember { mutableStateOf("") }

    // Automatically open Study Vault sheet when user shares notes/PDFs from a college site!
    LaunchedEffect(incomingShareDraft) {
        if (incomingShareDraft != null) {
            activeSection = 1
            pendingVaultUri = incomingShareDraft.uri
            draftSubject = incomingShareDraft.subject
            draftContent = incomingShareDraft.text
            draftTitle = incomingShareDraft.subject
            showAddVaultSheet = true
            onClearIncomingShareDraft()
        }
    }

    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingVaultUri = uri
            showAddVaultSheet = true
        }
    }

    val subjects = remember(uiState.availableStudySubjects, pomodoroState.activeSubject) {
        (uiState.availableStudySubjects + StudyPlannerCalculator.normalizeSubject(pomodoroState.activeSubject))
            .distinctBy { it.lowercase() }
    }

    val filteredTasks = remember(uiState.studyTasks, taskFilter) {
        when (taskFilter) {
            1 -> uiState.studyTasks.filter { !it.isCompleted }
            2 -> uiState.studyTasks.filter { it.isCompleted }
            else -> uiState.studyTasks
        }
    }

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
                    title = "Study Planner & File Vault",
                    subtitle = "${uiState.todayStudyMinutes}m focused • ${uiState.studyVaultItems.size} study files",
                    avatarKey = uiState.preferences.avatarKey,
                    onOpenProgress = onOpenProgress,
                    onOpenSettings = onOpenSettings,
                    onOpenMusic = onOpenMusic
                )
            }

            // Segmented Switch: Focus & Tasks | Study File Vault
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NeonFilterChip(
                        label = "Focus & Tasks",
                        selected = activeSection == 0,
                        accentColor = palette.neonPrimary,
                        onClick = { activeSection = 0 },
                        modifier = Modifier.testTag("study_tab_tasks")
                    )
                    NeonFilterChip(
                        label = "Study File Vault (${uiState.studyVaultItems.size})",
                        selected = activeSection == 1,
                        accentColor = palette.neonPink,
                        onClick = { activeSection = 1 },
                        modifier = Modifier.testTag("study_tab_vault")
                    )
                }
            }

            if (activeSection == 0) {
                // Study Session Planner & Visual Summary Per Subject
                item {
                    StudyPlannerComponent(
                        todayStudyMinutes = uiState.todayStudyMinutes,
                        dailyStudyGoalMins = uiState.preferences.dailyStudyGoalMins,
                        availableSubjects = subjects,
                        subjectSummaries = uiState.subjectStudySummaries,
                        sessions = uiState.studySessions,
                        pendingTasks = uiState.studyTasks.filter { !it.isCompleted },
                        selectedSubject = pomodoroState.activeSubject,
                        todayKey = uiState.todayKey,
                        onSelectSubject = { subject -> onSelectPomodoroSubject(subject, null) },
                        onLogStudySession = onLogStudySession,
                        onDeleteStudySession = onDeleteStudySession,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    )
                }

                // Pomodoro Focus Timer Card
                item {
                    val progress = if (pomodoroState.totalSeconds > 0) {
                        1f - (pomodoroState.remainingSeconds.toFloat() / pomodoroState.totalSeconds)
                    } else 0f
                    val mins = pomodoroState.remainingSeconds / 60
                    val secs = pomodoroState.remainingSeconds % 60
                    val timeString = String.format(Locale.US, "%02d:%02d", mins, secs)

                    NeonGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .testTag("pomodoro_card"),
                        glowAccent = if (pomodoroState.isBreakMode) palette.waterGlow else palette.neonPrimary
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                NeonFilterChip(
                                    label = "Focus ${uiState.preferences.pomodoroMinutes}m",
                                    selected = !pomodoroState.isBreakMode,
                                    onClick = { onTogglePomodoroMode(false) }
                                )
                                NeonFilterChip(
                                    label = "Break ${uiState.preferences.breakMinutes}m",
                                    selected = pomodoroState.isBreakMode,
                                    accentColor = palette.waterGlow,
                                    onClick = { onTogglePomodoroMode(true) }
                                )
                            }
                            Text(
                                text = pomodoroState.activeSubject,
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.neonPink
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            NeonProgressRing(
                                progress = progress,
                                size = 128.dp,
                                strokeWidth = 10.dp,
                                primaryColor = if (pomodoroState.isBreakMode) palette.waterGlow else palette.neonPrimary,
                                secondaryColor = palette.neonPink
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = timeString,
                                        style = MaterialTheme.typography.displaySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (pomodoroState.isBreakMode) "RECHARGE" else "DEEP WORK",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.neonPink
                                    )
                                }
                            }

                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Button(
                                    onClick = onStartPausePomodoro,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (pomodoroState.isRunning) palette.neonPink else palette.neonPrimary
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .width(142.dp)
                                        .height(48.dp)
                                        .testTag("pomodoro_play_pause_button")
                                ) {
                                    Icon(
                                        imageVector = if (pomodoroState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = null
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (pomodoroState.isRunning) "Pause" else "Start")
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = onResetPomodoro,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.height(44.dp)
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset", modifier = Modifier.size(18.dp))
                                    }
                                    if (!pomodoroState.isBreakMode && pomodoroState.remainingSeconds < pomodoroState.totalSeconds) {
                                        OutlinedButton(
                                            onClick = onCompletePomodoroEarly,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.height(44.dp)
                                        ) {
                                            Text("Log", style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(subjects) { subject ->
                                NeonFilterChip(
                                    label = subject,
                                    selected = pomodoroState.activeSubject == subject,
                                    accentColor = palette.neonPink,
                                    onClick = { onSelectPomodoroSubject(subject, null) }
                                )
                            }
                        }
                    }
                }

                // Task Filters
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionTitleRow(
                            title = "Study Tasks (+25 / -20 pts)",
                            actionLabel = "+ Add Task",
                            onActionClick = { showAddTaskSheet = true },
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Pending", "Completed").forEachIndexed { idx, label ->
                                NeonFilterChip(
                                    label = label,
                                    selected = taskFilter == idx,
                                    onClick = { taskFilter = idx }
                                )
                            }
                        }
                    }
                }

                if (filteredTasks.isEmpty()) {
                    item {
                        NeonGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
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
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Your study queue is clear", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                } else {
                    items(filteredTasks, key = { it.id }) { task ->
                        val isMissedToday = !task.isCompleted && task.id in uiState.missedStudyTaskIdsToday
                        val priorityColor = when {
                            isMissedToday -> MaterialTheme.colorScheme.error
                            TaskPriority.fromLabel(task.priority) == TaskPriority.HIGH -> palette.neonPink
                            TaskPriority.fromLabel(task.priority) == TaskPriority.MEDIUM -> palette.neonPrimary
                            else -> palette.waterGlow
                        }
                        NeonGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .testTag("study_task_${task.id}"),
                            glowAccent = priorityColor,
                            onClick = { onToggleTask(task) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (task.isCompleted) palette.successGlow else priorityColor,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = priorityColor.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = task.subject,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = priorityColor,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = "${task.loggedMinutes}/${task.estimatedMinutes}m",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (isMissedToday) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.18f)
                                            ) {
                                                Text(
                                                    text = "MISSED -20",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                if (!task.isCompleted) {
                                    IconButton(
                                        onClick = { onSelectPomodoroSubject(task.subject, task.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Rounded.Timer, contentDescription = "Focus on task", tint = palette.neonPrimary)
                                    }
                                    if (!isMissedToday) {
                                        IconButton(
                                            onClick = { onMarkTaskMissed(task) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Mark missed (-20 pts)", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteTask(task.id) },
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
                // SECTION 1: STUDY FILE VAULT (College PDFs, Shared Notes & Learnings)
                item {
                    NeonGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .testTag("study_vault_banner"),
                        glowAccent = palette.neonPink
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.FolderShared, contentDescription = null, tint = palette.neonPink)
                            Spacer(Modifier.width(8.dp))
                            Text("College Notes, PDFs & Learnings", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Share PDFs or links directly from your college site into My Life Dashboard, import PDFs here, write what you learned, and share any file with friends.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    documentPicker.launch(arrayOf("application/pdf", "text/*", "image/*", "*/*"))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = palette.neonPink),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("import_pdf_vault_button")
                            ) {
                                Icon(Icons.Rounded.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Import PDF/File")
                            }
                            OutlinedButton(
                                onClick = {
                                    pendingVaultUri = null
                                    draftTitle = ""
                                    draftContent = ""
                                    showAddVaultSheet = true
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("add_learning_note_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add Learning")
                            }
                        }
                    }
                }

                if (uiState.studyVaultItems.isEmpty()) {
                    item {
                        NeonGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            Text(
                                text = "Your Study File Vault is empty. Import a college PDF or write a quick summary of what you learned today.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(uiState.studyVaultItems, key = { it.id }) { item ->
                        NeonGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .testTag("vault_item_${item.id}"),
                            glowAccent = if (item.localFilePath.isNotBlank()) palette.neonPink else palette.neonPrimary
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = palette.neonPrimary.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = item.subject,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.neonPrimary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = item.sourceLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.neonPink
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (item.contentText.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = item.contentText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 4,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (item.attachmentName.isNotBlank()) {
                                        Spacer(Modifier.height(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = palette.neonPink.copy(alpha = 0.16f),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    onCreateOpenVaultIntent(item)?.let { openIntent ->
                                                        runCatching {
                                                            context.startActivity(Intent.createChooser(openIntent, "Open Study File"))
                                                        }
                                                    }
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PictureAsPdf,
                                                    contentDescription = "Open attached PDF",
                                                    tint = palette.neonPink,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = item.attachmentName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                                Column {
                                    IconButton(
                                        onClick = {
                                            val shareIntent = onCreateShareVaultIntent(item)
                                            context.startActivity(Intent.createChooser(shareIntent, "Share Study File"))
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("share_vault_item_${item.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.IosShare,
                                            contentDescription = "Share study note or PDF",
                                            tint = palette.neonPink
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteVaultItem(item) },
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
                }
            }
        }

        FloatingActionButton(
            onClick = {
                if (activeSection == 0) {
                    showAddTaskSheet = true
                } else {
                    pendingVaultUri = null
                    draftTitle = ""
                    draftContent = ""
                    showAddVaultSheet = true
                }
            },
            containerColor = if (activeSection == 1) palette.neonPink else palette.neonPrimary,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp)
                .testTag("add_study_task_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_add_item))
        }
    }

    if (showAddTaskSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var title by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf(pomodoroState.activeSubject) }
        var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
        var estMins by remember { mutableStateOf("45") }

        ModalBottomSheet(
            onDismissRequest = { showAddTaskSheet = false },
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
                Text("New Study Task", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task title") },
                    placeholder = { Text("e.g., Practice SQL Joins & B-Trees") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.neonPrimary,
                        unfocusedBorderColor = palette.subtleBorder,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.neonPrimary,
                            unfocusedBorderColor = palette.subtleBorder,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.weight(1.4f)
                    )
                    OutlinedTextField(
                        value = estMins,
                        onValueChange = { estMins = it.filter(Char::isDigit) },
                        label = { Text("Est. mins") },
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TaskPriority.entries.forEach { p ->
                        NeonFilterChip(
                            label = p.label,
                            selected = priority == p,
                            accentColor = palette.neonPink,
                            onClick = { priority = p }
                        )
                    }
                }
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddTask(title, subject, priority, estMins.toIntOrNull() ?: 45)
                            showAddTaskSheet = false
                        }
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.neonPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Save Study Task", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showAddVaultSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var title by remember(draftTitle) { mutableStateOf(draftTitle) }
        var subject by remember(draftSubject) { mutableStateOf(draftSubject) }
        var content by remember(draftContent) { mutableStateOf(draftContent) }
        var sourceLabel by remember(pendingVaultUri) {
            mutableStateOf(if (pendingVaultUri != null) "College PDF / File" else "My Learnings")
        }

        ModalBottomSheet(
            onDismissRequest = {
                showAddVaultSheet = false
                pendingVaultUri = null
            },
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
                Text(
                    text = if (pendingVaultUri != null) "Save File to Study Vault" else "Add Study Note / Learning",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (pendingVaultUri != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.neonPink.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.AttachFile, contentDescription = null, tint = palette.neonPink)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Attached: ${pendingVaultUri?.lastPathSegment ?: "Document"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (e.g. DBMS Unit 4 Notes)") },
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
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject") },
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
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("What I learned / Pasted college link or notes") },
                    minLines = 3,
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
                        val uri = pendingVaultUri
                        if (uri != null) {
                            onImportVaultFile(uri, title, subject, content, sourceLabel)
                        } else {
                            onAddVaultNote(title, subject, content, sourceLabel)
                        }
                        pendingVaultUri = null
                        showAddVaultSheet = false
                    },
                    enabled = pendingVaultUri != null || title.isNotBlank() || content.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.neonPink),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Save to Study File (+15 pts)", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
