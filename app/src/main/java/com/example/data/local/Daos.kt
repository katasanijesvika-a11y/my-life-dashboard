package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY sortOrder ASC, createdAt ASC")
    fun observeAllHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habit_logs WHERE date >= :fromDate")
    fun observeLogsSince(fromDate: String): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE completed = 1")
    fun observeAllCompletedHabitLogs(): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE date = :date")
    suspend fun getLogsForDate(date: String): List<HabitLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabits(habits: List<HabitEntity>)

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun deleteHabit(habitId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabitLog(log: HabitLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabitLogs(logs: List<HabitLogEntity>)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId AND date = :date")
    suspend fun deleteHabitLog(habitId: Long, date: String)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId")
    suspend fun deleteLogsForHabit(habitId: Long)

    @Query("DELETE FROM habits")
    suspend fun clearHabits()

    @Query("DELETE FROM habit_logs")
    suspend fun clearHabitLogs()
}

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workouts ORDER BY date DESC, timestamp DESC")
    fun observeAllWorkouts(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts WHERE date = :date")
    suspend fun getWorkoutsForDate(date: String): List<WorkoutEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkouts(workouts: List<WorkoutEntity>)

    @Query("DELETE FROM workouts WHERE id = :id")
    suspend fun deleteWorkout(id: Long)

    @Query("DELETE FROM workouts")
    suspend fun clearWorkouts()

    @Query("SELECT * FROM workout_splits ORDER BY dayIndex ASC")
    fun observeWorkoutSplits(): Flow<List<WorkoutSplitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkoutSplits(splits: List<WorkoutSplitEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkoutSplit(split: WorkoutSplitEntity)

    @Query("SELECT * FROM workout_chat_messages ORDER BY timestamp ASC")
    fun observeWorkoutChat(): Flow<List<WorkoutChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(msg: WorkoutChatMessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessages(msgs: List<WorkoutChatMessageEntity>)

    @Query("DELETE FROM workout_chat_messages")
    suspend fun clearWorkoutChat()
}

@Dao
interface StudyDao {
    @Query("SELECT * FROM study_tasks ORDER BY isCompleted ASC, createdAt DESC")
    fun observeAllTasks(): Flow<List<StudyTaskEntity>>

    @Query("SELECT * FROM study_sessions ORDER BY date DESC, timestamp DESC")
    fun observeAllSessions(): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_vault_items ORDER BY createdAt DESC")
    fun observeStudyVault(): Flow<List<StudyVaultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: StudyTaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<StudyTaskEntity>)

    @Update
    suspend fun updateTask(task: StudyTaskEntity)

    @Query("DELETE FROM study_tasks WHERE id = :id")
    suspend fun deleteTask(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudySessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<StudySessionEntity>)

    @Query("DELETE FROM study_sessions WHERE id = :id")
    suspend fun deleteSession(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaultItem(item: StudyVaultEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaultItems(items: List<StudyVaultEntity>)

    @Update
    suspend fun updateVaultItem(item: StudyVaultEntity)

    @Query("DELETE FROM study_vault_items WHERE id = :id")
    suspend fun deleteVaultItem(id: Long)

    @Query("DELETE FROM study_tasks")
    suspend fun clearTasks()

    @Query("DELETE FROM study_sessions")
    suspend fun clearSessions()

    @Query("DELETE FROM study_vault_items")
    suspend fun clearVaultItems()
}

@Dao
interface NutritionDao {
    @Query("SELECT * FROM meals ORDER BY date DESC, timestamp DESC")
    fun observeAllMeals(): Flow<List<MealEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeals(meals: List<MealEntity>)

    @Query("DELETE FROM meals WHERE id = :id")
    suspend fun deleteMeal(id: Long)

    @Query("DELETE FROM meals")
    suspend fun clearMeals()
}

@Dao
interface WaterDao {
    @Query("SELECT * FROM water_logs ORDER BY date DESC")
    fun observeAllWaterLogs(): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs WHERE date = :date LIMIT 1")
    suspend fun getWaterForDate(date: String): WaterLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWaterLog(log: WaterLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWaterLogs(logs: List<WaterLogEntity>)

    @Query("DELETE FROM water_logs")
    suspend fun clearWaterLogs()
}

@Dao
interface StepDao {
    @Query("SELECT * FROM step_logs ORDER BY date DESC")
    fun observeAllStepLogs(): Flow<List<StepLogEntity>>

    @Query("SELECT * FROM step_logs WHERE date = :date LIMIT 1")
    suspend fun getStepsForDate(date: String): StepLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStepLog(log: StepLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStepLogs(logs: List<StepLogEntity>)

    @Query("DELETE FROM step_logs")
    suspend fun clearStepLogs()
}

@Dao
interface PointsDao {
    @Query("SELECT * FROM point_events ORDER BY timestamp DESC")
    fun observeAllPointEvents(): Flow<List<PointEventEntity>>

    @Query("SELECT * FROM point_events WHERE date = :date")
    suspend fun getPointEventsForDate(date: String): List<PointEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPointEvent(event: PointEventEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPointEvents(events: List<PointEventEntity>)

    @Query("DELETE FROM point_events")
    suspend fun clearPointEvents()
}

@Dao
interface MusicDao {
    @Query("SELECT * FROM playlist_tracks ORDER BY isFavorite DESC, addedAt DESC")
    fun observeAllTracks(): Flow<List<PlaylistTrackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrack(track: PlaylistTrackEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTracks(tracks: List<PlaylistTrackEntity>)

    @Update
    suspend fun updateTrack(track: PlaylistTrackEntity)

    @Query("DELETE FROM playlist_tracks WHERE id = :id")
    suspend fun deleteTrack(id: Long)

    @Query("DELETE FROM playlist_tracks")
    suspend fun clearTracks()
}

@Dao
interface PlanReminderDao {
    @Query("SELECT * FROM plan_reminders ORDER BY isDone ASC, date ASC, hour ASC, minute ASC")
    fun observeAllPlans(): Flow<List<PlanReminderEntity>>

    @Query("SELECT * FROM plan_reminders WHERE date = :date")
    suspend fun getPlansForDate(date: String): List<PlanReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: PlanReminderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlans(plans: List<PlanReminderEntity>)

    @Update
    suspend fun updatePlan(plan: PlanReminderEntity)

    @Query("DELETE FROM plan_reminders WHERE id = :id")
    suspend fun deletePlan(id: Long)

    @Query("DELETE FROM plan_reminders")
    suspend fun clearPlans()
}
