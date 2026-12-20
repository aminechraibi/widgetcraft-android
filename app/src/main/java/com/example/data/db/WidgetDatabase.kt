package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WidgetDesignEntity::class,
        WidgetBindingEntity::class,
        TaskEntity::class,
        EventEntity::class,
        ReminderEntity::class,
        NoteEntity::class,
        CountdownEntity::class,
        WeatherCacheEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class WidgetDatabase : RoomDatabase() {
    abstract fun widgetDesignDao(): WidgetDesignDao
    abstract fun widgetBindingDao(): WidgetBindingDao
    abstract fun contentDao(): ContentDao

    companion object {
        @Volatile
        private var instance: WidgetDatabase? = null

        fun getInstance(context: Context): WidgetDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    WidgetDatabase::class.java,
                    "widgetcraft.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
