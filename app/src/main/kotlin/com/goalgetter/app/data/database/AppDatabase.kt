package com.goalgetter.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.goalgetter.app.data.dao.CommunityPostDao
import com.goalgetter.app.data.dao.GoalDao
import com.goalgetter.app.data.dao.GoalProgressDao
import com.goalgetter.app.data.dao.UserDao
import com.goalgetter.app.data.model.CommunityPost
import com.goalgetter.app.data.model.Goal
import com.goalgetter.app.data.model.GoalProgress
import com.goalgetter.app.data.model.User

@Database(
    entities = [
        Goal::class,
        GoalProgress::class,
        User::class,
        CommunityPost::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun goalDao(): GoalDao
    abstract fun goalProgressDao(): GoalProgressDao
    abstract fun userDao(): UserDao
    abstract fun communityPostDao(): CommunityPostDao

    companion object {
        @Volatile
        private var Instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
