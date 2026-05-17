package com.matrusneh.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [KickEntity::class, NutritionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun kickDao(): KickDao
    abstract fun nutritionDao(): NutritionDao

    companion object {
        // Volatile ensures the INSTANCE is always up to date and same to all execution threads
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            // If INSTANCE is not null, return it; otherwise create the database
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "matrusneh_database"
                )
                    .fallbackToDestructiveMigration() // For dev only; in production use migrations
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
