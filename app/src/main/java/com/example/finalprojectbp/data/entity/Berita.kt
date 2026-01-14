package com.example.finalprojectbp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "berita")
data class Berita(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val judul: String,
    val deskripsi: String,
    val imageUrl: String,
    val creatorUsername: String, // Username of the user who created the news
    val tanggal: Long = System.currentTimeMillis()
)