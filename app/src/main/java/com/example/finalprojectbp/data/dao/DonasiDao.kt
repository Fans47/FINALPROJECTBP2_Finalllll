package com.example.finalprojectbp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.finalprojectbp.data.entity.Donasi

@Dao
interface DonasiDao {
    @Insert
    suspend fun insert(donasi: Donasi)

    @Query("SELECT * FROM donasi WHERE userId = :userId ORDER BY tanggal DESC")
    suspend fun getDonasiByUserId(userId: Int): List<Donasi>
}