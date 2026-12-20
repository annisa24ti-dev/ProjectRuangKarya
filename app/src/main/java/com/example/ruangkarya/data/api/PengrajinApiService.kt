package com.example.ruangkarya.data.api

import com.example.ruangkarya.data.model.Pengrajin
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface PengrajinApiService {

    @Headers("Accept-Profile: mobile")
    @GET("pengrajin")
    suspend fun getPengrajin(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String
    ): List<Pengrajin>

    @Headers("Content-Profile: mobile")
    @POST("pengrajin")
    suspend fun addPengrajin(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("pengrajin")
    suspend fun editPengrajin(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("pengrajin")
    suspend fun deletePengrajin(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>
}
