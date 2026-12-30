package com.example.pw_05_18.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.pw_05_18.data.dao.EventDao
import com.example.pw_05_18.data.entity.BiogasEvent

@Database(
    entities = [BiogasEvent::class],
    version = 1,
    exportSchema = false
)
abstract class BiogasDatabase : RoomDatabase() {

    abstract fun eventDao(): EventDao

    companion object {
        @Volatile
        private var INSTANCE: BiogasDatabase? = null

        fun getDatabase(context: Context): BiogasDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BiogasDatabase::class.java,
                    "biogas_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
