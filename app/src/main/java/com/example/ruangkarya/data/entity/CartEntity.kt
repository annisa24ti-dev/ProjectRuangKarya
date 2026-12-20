package com.example.ruangkarya.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart")
data class CartEntity(
    @PrimaryKey
    val productId: Long,
    val namaKarya: String,
    val kategori: String,
    val harga: Double,
    val jumlah: Int = 1
)
