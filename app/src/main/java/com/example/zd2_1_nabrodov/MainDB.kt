package com.example.zd2_1_nabrodov

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Movie::class], version = 2, exportSchema = false)
abstract class MainDB : RoomDatabase() {
    abstract fun getDao(): Dao

    companion object {
        @Volatile
        private var instance: MainDB? = null

        fun getDb(context: Context): MainDB {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MainDB::class.java,
                    "test.db"
                ).build().also { instance = it }
            }
        }
    }
}
