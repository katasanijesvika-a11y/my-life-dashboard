package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        HabitEntity::class,
        HabitLogEntity::class,
        WorkoutEntity::class,
        StudyTaskEntity::class,
        StudySessionEntity::class,
        StudyVaultEntity::class,
        MealEntity::class,
        WaterLogEntity::class,
        StepLogEntity::class,
        WorkoutSplitEntity::class,
        WorkoutChatMessageEntity::class,
        PointEventEntity::class,
        PlaylistTrackEntity::class,
        PlanReminderEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class LifeDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun studyDao(): StudyDao
    abstract fun nutritionDao(): NutritionDao
    abstract fun waterDao(): WaterDao
    abstract fun stepDao(): StepDao
    abstract fun pointsDao(): PointsDao
    abstract fun musicDao(): MusicDao
    abstract fun planReminderDao(): PlanReminderDao

    companion object {
        @Volatile
        private var INSTANCE: LifeDatabase? = null

        fun getInstance(context: Context): LifeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LifeDatabase::class.java,
                    "my_life_dashboard.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
