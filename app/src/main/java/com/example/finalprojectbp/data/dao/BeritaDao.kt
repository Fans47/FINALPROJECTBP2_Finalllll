package com.example.finalprojectbp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.finalprojectbp.data.entity.Berita

@Dao
interface BeritaDao {
    @Insert
    suspend fun insert(berita: Berita)

    @Update
    suspend fun update(berita: Berita)

    @Query("SELECT * FROM berita ORDER BY tanggal DESC")
    suspend fun getAllBerita(): List<Berita>

    @Query("SELECT * FROM berita WHERE id = :beritaId")
    suspend fun getBeritaById(beritaId: Int): Berita?

    @Delete
    suspend fun delete(berita: Berita)
}