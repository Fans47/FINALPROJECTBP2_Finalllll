package com.example.finalprojectbp.data.entity

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [User::class, Berita::class, Donasi::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    // Di sini nanti tempat deklarasi abstract fun untuk setiap DAO

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "final_project_bp_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}