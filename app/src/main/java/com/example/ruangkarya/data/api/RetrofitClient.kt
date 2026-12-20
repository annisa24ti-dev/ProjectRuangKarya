package com.example.ruangkarya.data.api

import com.example.ruangkarya.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    const val BASE_URL = "${BuildConfig.SUPABASE_URL}rest/v1/"
    const val API_KEY = BuildConfig.SUPABASE_KEY

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val karyaService: KaryaApiService by lazy {
        retrofit.create(KaryaApiService::class.java)
    }

    val pengrajinService: PengrajinApiService by lazy {
        retrofit.create(PengrajinApiService::class.java)
    }
}
