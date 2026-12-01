package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.BackdropMode
import com.example.music.YouTubeSessionUiState
import com.example.ui.components.NeonFilterChip
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.SectionTitleRow
import com.example.ui.theme.AnimeArtworks
import com.example.ui.theme.AnimeThemeMode
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.theme.NeonAccentStyle
import com.example.ui.viewmodel.DashboardUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsProfileScreen(
    uiState: DashboardUiState,
    youtubeState: YouTubeSessionUiState,
    onConnectGoogle: (Activity) -> Unit,
    onDisconnectGoogle: () -> Unit,
    onOpenMusic: () -> Unit,
    onUpdateProfile: (String, String, String) -> Unit,
    onUpdateAppearance: (BackdropMode, String, Float, NeonAccentStyle, AnimeThemeMode) -> Unit,
    onUpdateGoals: (Int, Int, Int, Int, Int, Int, Int, Int, Int, Int) -> Unit,
    onRestoreSampleData: () -> Unit,
    onClearAllData: () -> Unit,
    onExportJson: suspend () -> String,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalNeonPalette.current
    val prefs = uiState.preferences
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()

    var showProfileEditor by remember { mutableStateOf(false) }
    var showGoalsEditor by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = 36.dp),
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
                                .testTag("settings_back_button")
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
                            text = "PROFILE & SETTINGS",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.neonPink
                        )
                        Text(
                            text = "Sanctuary Studio",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            // Profile Hero Card
            item {
                val avatarRes = AnimeArtworks.byKey(prefs.avatarKey).drawableRes
                NeonGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("profile_hero_card"),
                    glowAccent = palette.neonPink,
                    onClick = { showProfileEditor = true }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .border(
                                    2.dp,
                                    Brush.linearGradient(listOf(palette.neonPrimary, palette.neonPink)),
                                    CircleShape
                                )
                        ) {
                            Image(
                                painter = painterResource(id = avatarRes),
                                contentDescription = "User anime avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = prefs.userName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = prefs.userBio,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { showProfileEditor = true },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit profile", tint = palette.neonPink)
                        }
                    }
                }
            }

            // Google Account & YouTube Music Auto-Connect Card
            item {
                NeonGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("google_youtube_settings_card"),
                    glowAccent = if (youtubeState.hasYouTubeAccess) palette.successGlow else palette.neonPink
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (youtubeState.googlePhotoUrl.isNotBlank()) {
                            AsyncImage(
                                model = youtubeState.googlePhotoUrl,
                                contentDescription = "Google account photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = null,
                                tint = if (youtubeState.hasYouTubeAccess) palette.successGlow else palette.neonPink,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Google & YouTube Music",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = when {
                                    youtubeState.hasYouTubeAccess ->
                                        "${youtubeState.googleEmail.ifBlank { "Google Account" }} • ${youtubeState.playlists.size} playlist(s) synced"
                                    youtubeState.isGoogleConnected ->
                                        "Signed in as ${youtubeState.googleEmail}. Tap Connect to sync YouTube Music."
                                    else -> "Sign in with Google to auto-connect your YouTube Music playlists."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (youtubeState.hasYouTubeAccess) palette.successGlow else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!youtubeState.errorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = youtubeState.errorMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!youtubeState.hasYouTubeAccess && activity != null) {
                            Button(
                                onClick = { onConnectGoogle(activity) },
                                enabled = !youtubeState.isConnecting,
                                colors = ButtonDefaults.buttonColors(containerColor = palette.neonPink),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_connect_google_button")
                            ) {
                                if (youtubeState.isConnecting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(
                                        if (youtubeState.isGoogleConnected) "Authorize YouTube Music"
                                        else "Sign in with Google"
                                    )
                                }
                            }
                        } else {
                            Button(
                                onClick = onOpenMusic,
                                colors = ButtonDefaults.buttonColors(containerColor = palette.neonPrimary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.LibraryMusic, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Open Music Studio")
                            }
                            OutlinedButton(
                                onClick = onDisconnectGoogle,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Sign Out")
                            }
                        }
                    }
                }
            }

            // Anime Backdrop & Neon Lighting Studio
            item {
                NeonGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    glowAccent = palette.neonPrimary
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = palette.neonPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Anime Backdrop & Lighting",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Theme Mode",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AnimeThemeMode.entries) { mode ->
                            NeonFilterChip(
                                label = mode.label,
                                selected = prefs.themeMode == mode,
                                accentColor = palette.neonPink,
                                onClick = {
                                    onUpdateAppearance(
                                        prefs.backdropMode,
                                        prefs.pinnedBackdropKey,
                                        prefs.backdropDimLevel,
                                        prefs.accentStyle,
                                        mode
                                    )
                                },
                                modifier = Modifier.testTag("theme_mode_${mode.id.lowercase()}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Neon Accent Style",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(NeonAccentStyle.entries) { style ->
                            NeonFilterChip(
                                label = style.label,
                                selected = prefs.accentStyle == style,
                                onClick = {
                                    onUpdateAppearance(
                                        prefs.backdropMode,
                                        prefs.pinnedBackdropKey,
                                        prefs.backdropDimLevel,
                                        style,
                                        prefs.themeMode
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Wallpaper Mode",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BackdropMode.entries.forEach { mode ->
                            NeonFilterChip(
                                label = mode.label,
                                selected = prefs.backdropMode == mode,
                                accentColor = palette.neonPink,
                                onClick = {
                                    onUpdateAppearance(
                                        mode,
                                        prefs.pinnedBackdropKey,
                                        prefs.backdropDimLevel,
                                        prefs.accentStyle,
                                        prefs.themeMode
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (prefs.backdropMode == BackdropMode.PINNED)
                            "Pinned Anime Wallpaper" else "Choose Favorite / Home Wallpaper",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(AnimeArtworks.all) { art ->
                            val selected = prefs.pinnedBackdropKey == art.key
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(86.dp)
                                    .clickable {
                                        onUpdateAppearance(
                                            BackdropMode.PINNED,
                                            art.key,
                                            prefs.backdropDimLevel,
                                            prefs.accentStyle,
                                            prefs.themeMode
                                        )
                                    }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 86.dp, height = 112.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) palette.neonPink else palette.subtleBorder,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                ) {
                                    Image(
                                        painter = painterResource(id = art.drawableRes),
                                        contentDescription = art.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = palette.neonPink,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = art.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) palette.neonPink else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Backdrop Overlay Dimming",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(prefs.backdropDimLevel * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.neonPink
                        )
                    }
                    Slider(
                        value = prefs.backdropDimLevel,
                        onValueChange = { dim ->
                            onUpdateAppearance(
                                prefs.backdropMode,
                                prefs.pinnedBackdropKey,
                                dim,
                                prefs.accentStyle,
                                prefs.themeMode
                            )
                        },
                        valueRange = 0.35f..0.90f,
                        colors = SliderDefaults.colors(
                            thumbColor = palette.neonPink,
                            activeTrackColor = palette.neonPrimary
                        )
                    )
                }
            }

            // Daily Goals Summary Card
            item {
                NeonGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    onClick = { showGoalsEditor = true }
                ) {
                    SectionTitleRow(
                        title = "Daily Targets & Timers",
                        actionLabel = "Edit",
                        onActionClick = { showGoalsEditor = true }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    GoalPreviewRow("Water Goal", "${prefs.dailyWaterGoalMl} ml")
                    GoalPreviewRow("Daily Step Goal", "${prefs.dailyStepGoal} steps")
                    GoalPreviewRow("Calorie / Protein", "${prefs.dailyCalorieGoal} kcal • ${prefs.dailyProteinGoal}g P")
                    GoalPreviewRow("Study Focus Goal", "${prefs.dailyStudyGoalMins} min/day")
                    GoalPreviewRow("Workout Goal", "${prefs.dailyWorkoutGoalMins} min/day")
                    GoalPreviewRow("Pomodoro Cycle", "${prefs.pomodoroMinutes}m Focus / ${prefs.breakMinutes}m Break")
                }
            }

            // Local Storage & Data Backup
            item {
                NeonGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = palette.successGlow)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Local Data & Privacy", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "All routines, workouts, study logs, and meals stay 100% private on your device via Room SQLite & DataStore.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                val json = onExportJson()
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "My Life Dashboard Backup")
                                    putExtra(Intent.EXTRA_TEXT, json)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share Life Dashboard Summary"))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.neonPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.IosShare, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Export Local Summary (JSON)")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onRestoreSampleData,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Reset Sample")
                        }
                        OutlinedButton(
                            onClick = { showClearConfirm = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(
                                Icons.Rounded.DeleteForever,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Clear All", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    // Edit Profile Modal Sheet
    if (showProfileEditor) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var name by remember { mutableStateOf(prefs.userName) }
        var bio by remember { mutableStateOf(prefs.userBio) }
        var avatarKey by remember { mutableStateOf(prefs.avatarKey) }

        ModalBottomSheet(
            onDismissRequest = { showProfileEditor = false },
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
                Text("Edit Profile", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name") },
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
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Daily Motto / Bio") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.neonPrimary,
                        unfocusedBorderColor = palette.subtleBorder,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Select Anime Avatar", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(AnimeArtworks.all) { art ->
                        val selected = avatarKey == art.key
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) palette.neonPink else palette.subtleBorder,
                                    shape = CircleShape
                                )
                                .clickable { avatarKey = art.key }
                        ) {
                            Image(
                                painter = painterResource(id = art.drawableRes),
                                contentDescription = art.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
                Button(
                    onClick = {
                        onUpdateProfile(name, bio, avatarKey)
                        showProfileEditor = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.neonPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Save Profile")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Edit Daily Goals Modal Sheet
    if (showGoalsEditor) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var calText by remember { mutableStateOf(prefs.dailyCalorieGoal.toString()) }
        var protText by remember { mutableStateOf(prefs.dailyProteinGoal.toString()) }
        var carbsText by remember { mutableStateOf(prefs.dailyCarbsGoal.toString()) }
        var fatText by remember { mutableStateOf(prefs.dailyFatGoal.toString()) }
        var waterText by remember { mutableStateOf(prefs.dailyWaterGoalMl.toString()) }
        var studyText by remember { mutableStateOf(prefs.dailyStudyGoalMins.toString()) }
        var workoutText by remember { mutableStateOf(prefs.dailyWorkoutGoalMins.toString()) }
        var stepText by remember { mutableStateOf(prefs.dailyStepGoal.toString()) }
        var pomoText by remember { mutableStateOf(prefs.pomodoroMinutes.toString()) }
        var breakText by remember { mutableStateOf(prefs.breakMinutes.toString()) }

        ModalBottomSheet(
            onDismissRequest = { showGoalsEditor = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Daily Goals", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GoalNumberField("Water (ml)", waterText, { waterText = it }, Modifier.weight(1f))
                    GoalNumberField("Calories", calText, { calText = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GoalNumberField("Protein (g)", protText, { protText = it }, Modifier.weight(1f))
                    GoalNumberField("Carbs (g)", carbsText, { carbsText = it }, Modifier.weight(1f))
                    GoalNumberField("Fat (g)", fatText, { fatText = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GoalNumberField("Study (m)", studyText, { studyText = it }, Modifier.weight(1f))
                    GoalNumberField("Workout (m)", workoutText, { workoutText = it }, Modifier.weight(1f))
                    GoalNumberField("Steps", stepText, { stepText = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GoalNumberField("Pomodoro (m)", pomoText, { pomoText = it }, Modifier.weight(1f))
                    GoalNumberField("Break (m)", breakText, { breakText = it }, Modifier.weight(1f))
                }
                Button(
                    onClick = {
                        onUpdateGoals(
                            calText.toIntOrNull() ?: prefs.dailyCalorieGoal,
                            protText.toIntOrNull() ?: prefs.dailyProteinGoal,
                            carbsText.toIntOrNull() ?: prefs.dailyCarbsGoal,
                            fatText.toIntOrNull() ?: prefs.dailyFatGoal,
                            waterText.toIntOrNull() ?: prefs.dailyWaterGoalMl,
                            studyText.toIntOrNull() ?: prefs.dailyStudyGoalMins,
                            workoutText.toIntOrNull() ?: prefs.dailyWorkoutGoalMins,
                            stepText.toIntOrNull() ?: prefs.dailyStepGoal,
                            pomoText.toIntOrNull() ?: prefs.pomodoroMinutes,
                            breakText.toIntOrNull() ?: prefs.breakMinutes
                        )
                        showGoalsEditor = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.neonPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Save Daily Goals")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            title = { Text("Clear all local data?") },
            text = { Text("This deletes all saved habits, workouts, study tasks, meals, and water logs from this device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAllData()
                        showClearConfirm = false
                    }
                ) {
                    Text("Clear Everything", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }
}

@Composable
private fun GoalPreviewRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun GoalNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNeonPalette.current
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.filter(Char::isDigit)) },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.neonPrimary,
            unfocusedBorderColor = palette.subtleBorder,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = modifier
    )
}
