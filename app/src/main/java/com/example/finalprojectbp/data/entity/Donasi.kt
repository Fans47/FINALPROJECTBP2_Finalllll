package com.example.finalprojectbp.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "donasi",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"])]
)
data class Donasi(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int, // ID dari user yang berdonasi
    val namaDonatur: String,
    val jumlahDonasi: Double,
    val pesan: String,
    val tanggal: Long = System.currentTimeMillis()
)