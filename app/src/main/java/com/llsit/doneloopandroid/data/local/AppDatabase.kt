package com.llsit.doneloopandroid.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.llsit.doneloopandroid.data.local.dao.FocusSessionDao
import com.llsit.doneloopandroid.data.local.dao.LimitsDao
import com.llsit.doneloopandroid.data.local.entity.AppLimitEntity
import com.llsit.doneloopandroid.data.local.entity.FocusSession

@Database(
    entities = [AppLimitEntity::class, FocusSession::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun limitsDao(): LimitsDao

    abstract fun focusSessionDao(): FocusSessionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "DoneLoop_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}