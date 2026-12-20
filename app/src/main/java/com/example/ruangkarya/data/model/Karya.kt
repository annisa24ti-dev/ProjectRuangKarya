package com.example.ruangkarya.data.model

import com.google.gson.annotations.SerializedName

data class Karya(
    val id: Long,
    @SerializedName("nama_karya")
    val namaKarya: String,

    val kategori: String,
    val harga: Double,
    val deskripsi: String? = null,

    @SerializedName("gambar_url")
    val gambarUrl: String? = null,

    @SerializedName("pengrajin_id")
    val pengrajinId: Long,

    @SerializedName("created_at")
    val createdAt: String? = null
)
