package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AnimeThemeMode
import com.example.ui.theme.NeonAccentStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "life_dashboard_prefs")

enum class BackdropMode(val id: String, val label: String) {
    DYNAMIC("DYNAMIC", "Dynamic per Screen"),
    PINNED("PINNED", "Pinned Favorite");

    companion object {
        fun fromId(id: String): BackdropMode =
            entries.firstOrNull { it.id == id } ?: DYNAMIC
    }
}

data class UserPreferences(
    val userName: String = "Kira Sato",
    val userBio: String = "Leveling up daily — mind, body & focus",
    val avatarKey: String = "home",
    val backdropMode: BackdropMode = BackdropMode.DYNAMIC,
    val pinnedBackdropKey: String = "home",
    val backdropDimLevel: Float = 0.68f,
    val accentStyle: NeonAccentStyle = NeonAccentStyle.VIOLET_PULSE,
    val themeMode: AnimeThemeMode = AnimeThemeMode.DARK,
    val dailyCalorieGoal: Int = 2200,
    val dailyProteinGoal: Int = 140,
    val dailyCarbsGoal: Int = 240,
    val dailyFatGoal: Int = 70,
    val dailyWaterGoalMl: Int = 3000,
    val dailyStudyGoalMins: Int = 120,
    val dailyWorkoutGoalMins: Int = 45,
    val dailyStepGoal: Int = 8000,
    val pomodoroMinutes: Int = 25,
    val breakMinutes: Int = 5,
    val sensorBaselineSteps: Int = -1,
    val sensorBaselineDate: String = "",
    val hasSeededInitialData: Boolean = false,
    val isGoogleConnected: Boolean = false,
    val googleEmail: String = "",
    val googleDisplayName: String = "",
    val googlePhotoUrl: String = "",
    val lastAuditedDate: String = "",
    val waterGlassSizeMl: Int = 250
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_BIO = stringPreferencesKey("user_bio")
        val AVATAR_KEY = stringPreferencesKey("avatar_key")
        val BACKDROP_MODE = stringPreferencesKey("backdrop_mode")
        val PINNED_BACKDROP_KEY = stringPreferencesKey("pinned_backdrop_key")
        val BACKDROP_DIM_LEVEL = floatPreferencesKey("backdrop_dim_level")
        val ACCENT_STYLE = stringPreferencesKey("accent_style")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CALORIE_GOAL = intPreferencesKey("calorie_goal")
        val PROTEIN_GOAL = intPreferencesKey("protein_goal")
        val CARBS_GOAL = intPreferencesKey("carbs_goal")
        val FAT_GOAL = intPreferencesKey("fat_goal")
        val WATER_GOAL_ML = intPreferencesKey("water_goal_ml")
        val STUDY_GOAL_MINS = intPreferencesKey("study_goal_mins")
        val WORKOUT_GOAL_MINS = intPreferencesKey("workout_goal_mins")
        val STEP_GOAL = intPreferencesKey("step_goal")
        val POMODORO_MINS = intPreferencesKey("pomodoro_mins")
        val BREAK_MINS = intPreferencesKey("break_mins")
        val SENSOR_BASELINE_STEPS = intPreferencesKey("sensor_baseline_steps")
        val SENSOR_BASELINE_DATE = stringPreferencesKey("sensor_baseline_date")
        val HAS_SEEDED = booleanPreferencesKey("has_seeded_initial_data_v2")
        val IS_GOOGLE_CONNECTED = booleanPreferencesKey("is_google_connected")
        val GOOGLE_EMAIL = stringPreferencesKey("google_email")
        val GOOGLE_DISPLAY_NAME = stringPreferencesKey("google_display_name")
        val GOOGLE_PHOTO_URL = stringPreferencesKey("google_photo_url")
        val LAST_AUDITED_DATE = stringPreferencesKey("last_audited_date")
        val WATER_GLASS_SIZE_ML = intPreferencesKey("water_glass_size_ml")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            userName = prefs[Keys.USER_NAME] ?: "Kira Sato",
            userBio = prefs[Keys.USER_BIO] ?: "Leveling up daily — mind, body & focus",
            avatarKey = prefs[Keys.AVATAR_KEY] ?: "home",
            backdropMode = BackdropMode.fromId(prefs[Keys.BACKDROP_MODE] ?: BackdropMode.DYNAMIC.id),
            pinnedBackdropKey = prefs[Keys.PINNED_BACKDROP_KEY] ?: "home",
            backdropDimLevel = prefs[Keys.BACKDROP_DIM_LEVEL] ?: 0.68f,
            accentStyle = NeonAccentStyle.fromId(prefs[Keys.ACCENT_STYLE] ?: NeonAccentStyle.VIOLET_PULSE.id),
            themeMode = AnimeThemeMode.fromId(prefs[Keys.THEME_MODE] ?: AnimeThemeMode.DARK.id),
            dailyCalorieGoal = prefs[Keys.CALORIE_GOAL] ?: 2200,
            dailyProteinGoal = prefs[Keys.PROTEIN_GOAL] ?: 140,
            dailyCarbsGoal = prefs[Keys.CARBS_GOAL] ?: 240,
            dailyFatGoal = prefs[Keys.FAT_GOAL] ?: 70,
            dailyWaterGoalMl = prefs[Keys.WATER_GOAL_ML] ?: 3000,
            dailyStudyGoalMins = prefs[Keys.STUDY_GOAL_MINS] ?: 120,
            dailyWorkoutGoalMins = prefs[Keys.WORKOUT_GOAL_MINS] ?: 45,
            dailyStepGoal = prefs[Keys.STEP_GOAL] ?: 8000,
            pomodoroMinutes = prefs[Keys.POMODORO_MINS] ?: 25,
            breakMinutes = prefs[Keys.BREAK_MINS] ?: 5,
            sensorBaselineSteps = prefs[Keys.SENSOR_BASELINE_STEPS] ?: -1,
            sensorBaselineDate = prefs[Keys.SENSOR_BASELINE_DATE] ?: "",
            hasSeededInitialData = prefs[Keys.HAS_SEEDED] ?: false,
            isGoogleConnected = prefs[Keys.IS_GOOGLE_CONNECTED] ?: false,
            googleEmail = prefs[Keys.GOOGLE_EMAIL] ?: "",
            googleDisplayName = prefs[Keys.GOOGLE_DISPLAY_NAME] ?: "",
            googlePhotoUrl = prefs[Keys.GOOGLE_PHOTO_URL] ?: "",
            lastAuditedDate = prefs[Keys.LAST_AUDITED_DATE] ?: "",
            waterGlassSizeMl = (prefs[Keys.WATER_GLASS_SIZE_ML] ?: 250).coerceIn(100, 1000)
        )
    }

    suspend fun updateProfile(name: String, bio: String, avatarKey: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = name.trim().ifEmpty { "Kira Sato" }
            prefs[Keys.USER_BIO] = bio.trim()
            prefs[Keys.AVATAR_KEY] = avatarKey
        }
    }

    suspend fun updateAppearance(
        backdropMode: BackdropMode,
        pinnedBackdropKey: String,
        dimLevel: Float,
        accentStyle: NeonAccentStyle,
        themeMode: AnimeThemeMode = AnimeThemeMode.DARK
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BACKDROP_MODE] = backdropMode.id
            prefs[Keys.PINNED_BACKDROP_KEY] = pinnedBackdropKey
            prefs[Keys.BACKDROP_DIM_LEVEL] = dimLevel.coerceIn(0.35f, 0.90f)
            prefs[Keys.ACCENT_STYLE] = accentStyle.id
            prefs[Keys.THEME_MODE] = themeMode.id
        }
    }

    suspend fun updateGoals(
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
        context.dataStore.edit { prefs ->
            prefs[Keys.CALORIE_GOAL] = calorieGoal.coerceIn(800, 6000)
            prefs[Keys.PROTEIN_GOAL] = proteinGoal.coerceIn(20, 400)
            prefs[Keys.CARBS_GOAL] = carbsGoal.coerceIn(20, 600)
            prefs[Keys.FAT_GOAL] = fatGoal.coerceIn(15, 250)
            prefs[Keys.WATER_GOAL_ML] = waterGoalMl.coerceIn(500, 8000)
            prefs[Keys.STUDY_GOAL_MINS] = studyGoalMins.coerceIn(15, 720)
            prefs[Keys.WORKOUT_GOAL_MINS] = workoutGoalMins.coerceIn(10, 300)
            prefs[Keys.STEP_GOAL] = stepGoal.coerceIn(1000, 50000)
            prefs[Keys.POMODORO_MINS] = pomodoroMins.coerceIn(5, 90)
            prefs[Keys.BREAK_MINS] = breakMins.coerceIn(1, 30)
        }
    }

    suspend fun updateSensorBaseline(date: String, baselineSteps: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SENSOR_BASELINE_DATE] = date
            prefs[Keys.SENSOR_BASELINE_STEPS] = baselineSteps
        }
    }

    suspend fun markSeeded() {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAS_SEEDED] = true
        }
    }

    suspend fun updateGoogleAccount(email: String, displayName: String, photoUrl: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_GOOGLE_CONNECTED] = true
            prefs[Keys.GOOGLE_EMAIL] = email
            prefs[Keys.GOOGLE_DISPLAY_NAME] = displayName
            prefs[Keys.GOOGLE_PHOTO_URL] = photoUrl
            val currentName = prefs[Keys.USER_NAME]
            if ((currentName.isNullOrBlank() || currentName == "Kira Sato") && displayName.isNotBlank()) {
                prefs[Keys.USER_NAME] = displayName
            }
        }
    }

    suspend fun clearGoogleAccount() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_GOOGLE_CONNECTED] = false
            prefs[Keys.GOOGLE_EMAIL] = ""
            prefs[Keys.GOOGLE_DISPLAY_NAME] = ""
            prefs[Keys.GOOGLE_PHOTO_URL] = ""
        }
    }

    suspend fun updateLastAuditedDate(date: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_AUDITED_DATE] = date
        }
    }

    suspend fun updateWaterGlassSize(glassSizeMl: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.WATER_GLASS_SIZE_ML] = glassSizeMl.coerceIn(100, 1000)
        }
    }
}
