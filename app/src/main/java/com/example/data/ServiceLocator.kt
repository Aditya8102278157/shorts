package com.example.data

import android.content.Context
import androidx.room.*

object ServiceLocator {
    private var database: AppDatabase? = null
    private var repository: VideoRepository? = null

    fun getDatabase(context: Context): AppDatabase {
        return database ?: synchronized(this) {
            val db = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "shorts_reels_database"
            ).fallbackToDestructiveMigration().build()
            database = db
            db
        }
    }

    fun getRepository(context: Context): VideoRepository {
        return repository ?: synchronized(this) {
            val repo = VideoRepository(getDatabase(context).videoDao())
            repository = repo
            repo
        }
    }
}
