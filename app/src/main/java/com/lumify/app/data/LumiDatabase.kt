package com.lumify.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.lumify.app.data.Alarms
import com.lumify.app.data.Notes

@Database(
    entities = [Notes::class, Alarms::class],
    version = 1,
    exportSchema = false,
)
abstract class LumiDatabase : RoomDatabase() {
    abstract fun notesDao(): NotesDao
    abstract fun alarmsDao(): AlarmsDao

    companion object {
        @Volatile
        private var INSTANCE: LumiDatabase? = null

        fun getInstance(context: Context): LumiDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LumiDatabase::class.java,
                    "lumify.db",
                ).build().also { INSTANCE = it }
            }
    }
}
