package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [JapSessionEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class NaamJapperDatabase : RoomDatabase() {

    abstract fun japSessionDao(): JapSessionDao

    companion object {
        private const val DB_NAME = "naamjapper_local.db"

        @Volatile
        private var instance: NaamJapperDatabase? = null

        fun getInstance(context: Context): NaamJapperDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NaamJapperDatabase::class.java,
                    DB_NAME,
                ).build().also { instance = it }
            }
        }
    }
}
