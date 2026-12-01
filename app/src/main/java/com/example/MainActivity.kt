package com.example

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.audio.PlaybackSource
import com.example.data.local.BackdropMode
import com.example.sensors.StepCounterManager
import com.example.ui.components.AnimeBackdrop
import com.example.ui.components.MiniMusicPlayerBar
import com.example.ui.components.MusicPlaylistSheet
import com.example.ui.components.YouTubeIFrameStage
import com.example.ui.navigation.AppRoute
import com.example.ui.screens.FitnessScreen
import com.example.ui.screens.HabitsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsProfileScreen
import com.example.ui.screens.StudyScreen
import com.example.ui.theme.AnimeThemeMode
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.theme.ThemeProvider
import com.example.ui.viewmodel.DashboardViewModel

class MainActivity : ComponentActivity() {
    private val dashboardViewModel: DashboardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        dashboardViewModel.handleIncomingShareIntent(intent)
        setContent {
            MyLifeDashboardApp(viewModel = dashboardViewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        dashboardViewModel.handleIncomingShareIntent(intent)
    }
}

private data class NavDestinationItem(
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val PrimaryBottomDestinations = listOf(
    NavDestinationItem(AppRoute.Home, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavDestinationItem(AppRoute.Habits, "Routine", Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle, "nav_habits"),
    NavDestinationItem(AppRoute.Fitness, "Fitness", Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter, "nav_fitness"),
    NavDestinationItem(AppRoute.Study, "Study", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_study"),
    NavDestinationItem(AppRoute.Nutrition, "Fuel", Icons.Rounded.Restaurant, Icons.Outlined.Restaurant, "nav_nutrition")
)

private val ExtendedRailDestinations = PrimaryBottomDestinations + listOf(
    NavDestinationItem(AppRoute.Progress, "Progress", Icons.Rounded.AutoGraph, Icons.Outlined.AutoGraph, "nav_progress"),
    NavDestinationItem(AppRoute.Settings, "Profile", Icons.Rounded.Person, Icons.Outlined.Person, "nav_settings")
)

@Composable
fun MyLifeDashboardApp(
    viewModel: DashboardViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pomodoroState by viewModel.pomodoroState.collectAsStateWithLifecycle()
    val workoutTimerState by viewModel.workoutTimerState.collectAsStateWithLifecycle()
    val musicState by viewModel.musicState.collectAsStateWithLifecycle()
    val youtubeState by viewModel.youtubeState.collectAsStateWithLifecycle()
    val incomingShareDraft by viewModel.incomingShareDraft.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }
    var showMusicSheet by remember { mutableStateOf(false) }

    val youtubeConsentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.onYouTubeConsentResult(result.data)
        } else {
            viewModel.onYouTubeConsentResult(null)
        }
    }

    LaunchedEffect(youtubeState.pendingConsentIntent) {
        val pending = youtubeState.pendingConsentIntent
        if (pending != null) {
            viewModel.consumePendingYouTubeConsent()
            youtubeConsentLauncher.launch(IntentSenderRequest.Builder(pending.intentSender).build())
        }
    }

    val youTubeStageSlot = remember {
        movableContentOf { mod: Modifier ->
            YouTubeIFrameStage(
                commands = viewModel.youtubeCommands,
                onStateChanged = viewModel::onYouTubePlaybackStateChanged,
                onProgress = viewModel::onYouTubeProgressUpdated,
                onError = viewModel::onYouTubePlayerError,
                modifier = mod
            )
        }
    }

    val stepCounterManager = remember {
        StepCounterManager(context) { value, isCumulative ->
            viewModel.onSensorStepsReceived(value, isCumulative)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> stepCounterManager.startListening()
                Lifecycle.Event.ON_PAUSE -> stepCounterManager.stopListening()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        stepCounterManager.startListening()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            stepCounterManager.stopListening()
        }
    }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    fun navigateTopLevel(route: AppRoute) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    // Automatically switch to Study tab when college notes/PDFs are shared into the app
    LaunchedEffect(incomingShareDraft) {
        if (incomingShareDraft != null) {
            navigateTopLevel(AppRoute.Study)
        }
    }

    val routeArtworkKey = when {
        currentDestination?.hasRoute<AppRoute.Habits>() == true -> "vibe"
        currentDestination?.hasRoute<AppRoute.Fitness>() == true -> "fitness_boy"
        currentDestination?.hasRoute<AppRoute.Study>() == true -> "study_plan"
        currentDestination?.hasRoute<AppRoute.Nutrition>() == true -> "nutrition"
        currentDestination?.hasRoute<AppRoute.Progress>() == true -> "progress"
        currentDestination?.hasRoute<AppRoute.Settings>() == true -> "profile"
        else -> "home"
    }

    val activeBackdropKey = if (uiState.preferences.backdropMode == BackdropMode.PINNED) {
        uiState.preferences.pinnedBackdropKey
    } else {
        routeArtworkKey
    }

    ThemeProvider(
        themeMode = uiState.preferences.themeMode,
        accentStyle = uiState.preferences.accentStyle
    ) {
        val palette = LocalNeonPalette.current

        Box(modifier = Modifier.fillMaxSize()) {
            // Keep YouTube IFrame WebView alive behind UI when minimized so music keeps playing
            if (!showMusicSheet && musicState.playbackSource == PlaybackSource.YOUTUBE && musicState.currentYouTubeTrack != null) {
                youTubeStageSlot(
                    Modifier
                        .size(220.dp, 124.dp)
                        .alpha(0.01f)
                        .zIndex(-2f)
                )
            }

            AnimeBackdrop(
                artworkKey = activeBackdropKey,
                dimLevel = uiState.preferences.backdropDimLevel
            )

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 600.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.90f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.statusBars)
                        ) {
                            Spacer(modifier = Modifier.height(16.dp))
                            ExtendedRailDestinations.forEach { item ->
                                val selected = currentDestination?.hasRoute(item.route::class) == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label, style = MaterialTheme.typography.labelMedium) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = palette.neonPrimary,
                                        selectedTextColor = palette.neonPink,
                                        indicatorColor = palette.neonPrimary.copy(alpha = 0.22f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.statusBars,
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    actionColor = palette.neonPink,
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }
                        },
                        bottomBar = {
                            Column(
                                modifier = if (useNavigationRail) {
                                    Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                                } else {
                                    Modifier
                                }
                            ) {
                                MiniMusicPlayerBar(
                                    musicState = musicState,
                                    onTogglePlayPause = viewModel::toggleMusicPlayPause,
                                    onNext = viewModel::playNextTrack,
                                    onStop = viewModel::stopMusicPlayback,
                                    onOpenSheet = { showMusicSheet = true }
                                )
                                if (!useNavigationRail) {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.94f),
                                        tonalElevation = 0.dp,
                                        windowInsets = WindowInsets.navigationBars,
                                        modifier = Modifier.drawBehind {
                                            drawLine(
                                                color = palette.neonPrimary.copy(alpha = 0.35f),
                                                start = Offset(0f, 0f),
                                                end = Offset(size.width, 0f),
                                                strokeWidth = 1.dp.toPx()
                                            )
                                        }
                                    ) {
                                        PrimaryBottomDestinations.forEach { item ->
                                            val selected = currentDestination?.hasRoute(item.route::class) == true
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { navigateTopLevel(item.route) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                        contentDescription = item.label
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = item.label,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        maxLines = 1
                                                    )
                                                },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = palette.neonPrimary,
                                                    selectedTextColor = palette.neonPink,
                                                    indicatorColor = palette.neonPrimary.copy(alpha = 0.22f),
                                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                ),
                                                modifier = Modifier.testTag(item.testTag)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = AppRoute.Home,
                            enterTransition = { fadeIn() },
                            exitTransition = { fadeOut() },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            composable<AppRoute.Home> {
                                HomeScreen(
                                    uiState = uiState,
                                    onToggleHabit = viewModel::toggleHabit,
                                    onToggleStudyTask = viewModel::toggleStudyTask,
                                    onQuickAddWater = viewModel::adjustWater,
                                    onSelectWaterGlassSize = viewModel::updateWaterGlassSize,
                                    onShowStatusMessage = viewModel::showMessage,
                                    onAddPlanReminder = viewModel::addPlanReminder,
                                    onTogglePlanDone = viewModel::togglePlanDone,
                                    onMarkPlanMissed = viewModel::markPlanMissed,
                                    onTestPlanNotification = viewModel::sendInstantPlanTestNotification,
                                    onDeletePlan = viewModel::deletePlanReminder,
                                    onOpenMusic = { showMusicSheet = true },
                                    onNavigateHabits = { navigateTopLevel(AppRoute.Habits) },
                                    onNavigateFitness = { navigateTopLevel(AppRoute.Fitness) },
                                    onNavigateStudy = { navigateTopLevel(AppRoute.Study) },
                                    onNavigateNutrition = { navigateTopLevel(AppRoute.Nutrition) },
                                    onNavigateProgress = { navController.navigate(AppRoute.Progress) { launchSingleTop = true } },
                                    onNavigateSettings = { navController.navigate(AppRoute.Settings) { launchSingleTop = true } }
                                )
                            }
                            composable<AppRoute.Habits> {
                                HabitsScreen(
                                    uiState = uiState,
                                    onToggleHabit = viewModel::toggleHabit,
                                    onMarkHabitMissed = viewModel::markHabitMissed,
                                    onAddHabit = viewModel::addHabit,
                                    onDeleteHabit = viewModel::deleteHabit,
                                    onOpenMusic = { showMusicSheet = true },
                                    onOpenProgress = { navController.navigate(AppRoute.Progress) { launchSingleTop = true } },
                                    onOpenSettings = { navController.navigate(AppRoute.Settings) { launchSingleTop = true } }
                                )
                            }
                            composable<AppRoute.Fitness> {
                                FitnessScreen(
                                    uiState = uiState,
                                    timerState = workoutTimerState,
                                    hasHardwareStepSensor = stepCounterManager.hasHardwareStepSensor(),
                                    onRequestStepSensorStart = { stepCounterManager.startListening() },
                                    onAddManualSteps = viewModel::addManualSteps,
                                    onUpdateWorkoutSplit = viewModel::updateWorkoutSplit,
                                    onSkipTodayWorkout = viewModel::skipTodayWorkout,
                                    onSendWorkoutChat = viewModel::sendWorkoutChatMessage,
                                    onStartPauseTimer = viewModel::startOrPauseWorkoutTimer,
                                    onResetTimer = viewModel::resetWorkoutTimer,
                                    onFinishTimerWorkout = viewModel::finishAndSaveWorkoutTimer,
                                    onUpdateTimerConfig = viewModel::updateActiveWorkoutConfig,
                                    onUpdateTimerIntensity = viewModel::updateActiveWorkoutIntensity,
                                    onAddWorkout = viewModel::addWorkout,
                                    onDeleteWorkout = viewModel::deleteWorkout,
                                    onOpenMusic = { showMusicSheet = true },
                                    onOpenProgress = { navController.navigate(AppRoute.Progress) { launchSingleTop = true } },
                                    onOpenSettings = { navController.navigate(AppRoute.Settings) { launchSingleTop = true } }
                                )
                            }
                            composable<AppRoute.Study> {
                                StudyScreen(
                                    uiState = uiState,
                                    pomodoroState = pomodoroState,
                                    incomingShareDraft = incomingShareDraft,
                                    onClearIncomingShareDraft = viewModel::clearIncomingShareDraft,
                                    onTogglePomodoroMode = viewModel::togglePomodoroMode,
                                    onStartPausePomodoro = viewModel::startOrPausePomodoro,
                                    onResetPomodoro = viewModel::resetPomodoro,
                                    onCompletePomodoroEarly = viewModel::completePomodoroEarly,
                                    onSelectPomodoroSubject = viewModel::selectPomodoroSubject,
                                    onLogStudySession = viewModel::logManualStudySession,
                                    onDeleteStudySession = viewModel::deleteStudySession,
                                    onToggleTask = viewModel::toggleStudyTask,
                                    onMarkTaskMissed = viewModel::markStudyTaskMissed,
                                    onAddTask = viewModel::addStudyTask,
                                    onDeleteTask = viewModel::deleteStudyTask,
                                    onAddVaultNote = viewModel::addStudyLearningNote,
                                    onImportVaultFile = viewModel::importFileToStudyVault,
                                    onDeleteVaultItem = viewModel::deleteStudyVaultItem,
                                    onCreateShareVaultIntent = viewModel::createShareVaultIntent,
                                    onCreateOpenVaultIntent = viewModel::createOpenVaultIntent,
                                    onOpenMusic = { showMusicSheet = true },
                                    onOpenProgress = { navController.navigate(AppRoute.Progress) { launchSingleTop = true } },
                                    onOpenSettings = { navController.navigate(AppRoute.Settings) { launchSingleTop = true } }
                                )
                            }
                            composable<AppRoute.Nutrition> {
                                NutritionScreen(
                                    uiState = uiState,
                                    onAdjustWater = viewModel::adjustWater,
                                    onSelectWaterGlassSize = viewModel::updateWaterGlassSize,
                                    onShowStatusMessage = viewModel::showMessage,
                                    onAddMeal = viewModel::addMeal,
                                    onDeleteMeal = viewModel::deleteMeal,
                                    onOpenMusic = { showMusicSheet = true },
                                    onOpenProgress = { navController.navigate(AppRoute.Progress) { launchSingleTop = true } },
                                    onOpenSettings = { navController.navigate(AppRoute.Settings) { launchSingleTop = true } }
                                )
                            }
                            composable<AppRoute.Progress> {
                                ProgressScreen(
                                    uiState = uiState,
                                    onBack = if (!useNavigationRail) {
                                        { navController.popBackStack() }
                                    } else null
                                )
                            }
                            composable<AppRoute.Settings> {
                                SettingsProfileScreen(
                                    uiState = uiState,
                                    youtubeState = youtubeState,
                                    onConnectGoogle = viewModel::connectGoogleAndYouTube,
                                    onDisconnectGoogle = viewModel::disconnectGoogleAccount,
                                    onOpenMusic = { showMusicSheet = true },
                                    onUpdateProfile = viewModel::updateProfile,
                                    onUpdateAppearance = viewModel::updateAppearance,
                                    onUpdateGoals = viewModel::updateGoals,
                                    onRestoreSampleData = viewModel::restoreSampleData,
                                    onClearAllData = viewModel::clearAllLocalData,
                                    onExportJson = viewModel::generateExportJson,
                                    onBack = if (!useNavigationRail) {
                                        { navController.popBackStack() }
                                    } else null
                                )
                            }
                        }
                    }
                }
            }

            MusicPlaylistSheet(
                visible = showMusicSheet,
                tracks = uiState.playlistTracks,
                musicState = musicState,
                youtubeState = youtubeState,
                youTubeStageContent = youTubeStageSlot,
                onDismiss = { showMusicSheet = false },
                onPlayTrack = viewModel::playTrack,
                onPlayYouTubeTrack = viewModel::playYouTubeTrack,
                onTogglePlayPause = viewModel::toggleMusicPlayPause,
                onNext = viewModel::playNextTrack,
                onPrevious = viewModel::playPreviousTrack,
                onToggleLoop = viewModel::toggleMusicLoop,
                onSeekTo = viewModel::seekMusicTo,
                onImportAudioUris = viewModel::importAudioTracks,
                onCopyTrackToPlaylist = viewModel::copyTrackToLocalPlaylist,
                onToggleFavorite = viewModel::toggleTrackFavorite,
                onDeleteTrack = viewModel::deleteTrack,
                onConnectGoogle = viewModel::connectGoogleAndYouTube,
                onRefreshYouTubePlaylists = viewModel::refreshYouTubePlaylists,
                onSelectYouTubePlaylist = viewModel::selectYouTubePlaylist,
                onSearchYouTubeMusic = viewModel::searchYouTubeMusic,
                onCreateYouTubePlaylist = viewModel::createYouTubePlaylist,
                onAddTrackToYouTubePlaylist = viewModel::addTrackToYouTubePlaylist,
                onRemoveTrackFromYouTubePlaylist = viewModel::removeTrackFromSelectedYouTubePlaylist,
                onImportYouTubePlaylistUrl = viewModel::importYouTubePlaylistUrl
            )
        }
    }
}
