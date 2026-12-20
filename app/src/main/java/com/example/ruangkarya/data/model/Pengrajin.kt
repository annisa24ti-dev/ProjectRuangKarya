package com.example.ruangkarya.data.model

import com.google.gson.annotations.SerializedName

data class Pengrajin(
    val id: Long,
    val nama: String,
    val email: String,

    @SerializedName("no_hp")
    val noHp: String? = null,

    val alamat: String? = null,
    val deskripsi: String? = null,

    @SerializedName("created_at")
    val createdAt: String? = null
)
