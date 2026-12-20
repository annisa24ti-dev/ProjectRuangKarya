package com.example.ruangkarya.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val tanggal: Long = System.currentTimeMillis(),
    val totalHarga: Double,
    val status: String = "Menunggu konfirmasi"
)
