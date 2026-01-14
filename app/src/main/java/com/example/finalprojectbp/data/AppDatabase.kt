package com.example.finalprojectbp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.finalprojectbp.data.dao.BeritaDao
import com.example.finalprojectbp.data.dao.DonasiDao
import com.example.finalprojectbp.data.dao.UserDao
import com.example.finalprojectbp.data.entity.Berita
import com.example.finalprojectbp.data.entity.Donasi
import com.example.finalprojectbp.data.entity.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [User::class, Berita::class, Donasi::class], version = 4, exportSchema = false) // Version updated to 4
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun beritaDao(): BeritaDao
    abstract fun donasiDao(): DonasiDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "final_project_bp_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            val database = getDatabase(context)
                            // Add admin user with empty image URL
                            database.userDao().insert(
                                User(username = "admin", email = "admin@example.com", passwordHash = "admin", imageUrl = "")
                            )
                            // ... (seeder for news remains the same)
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}