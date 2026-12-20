package com.example.ruangkarya.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "reviews",
    primaryKeys = ["productId", "reviewId"]
)
data class ReviewEntity(
    val productId: Long,
    val reviewId: Long = System.currentTimeMillis(),
    val namaPengguna: String,
    val rating: Int,
    val komentar: String,
    val tanggal: Long = System.currentTimeMillis()
)
