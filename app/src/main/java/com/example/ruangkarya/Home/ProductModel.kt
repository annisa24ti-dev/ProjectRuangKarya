package com.example.ruangkarya.home

data class ProductModel(
    val id: Long,
    val name: String,
    val category: String,
    val price: String,
    val emoji: String,
    val description: String? = null,
    val gambarUrl: String? = null,
    val priceValue: Double = 0.0
)
