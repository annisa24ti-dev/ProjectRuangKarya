package com.example.ruangkarya.data.api

import com.example.ruangkarya.data.model.Karya
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface KaryaApiService {

    // READ
    @Headers("Accept-Profile: mobile")
    @GET("karya")
    suspend fun getKarya(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<Karya>

    // CREATE
    @Headers("Content-Profile: mobile")
    @POST("karya")
    suspend fun addKarya(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    // UPDATE
    @Headers("Content-Profile: mobile")
    @PATCH("karya")
    suspend fun editKarya(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    // DELETE
    @Headers("Content-Profile: mobile")
    @DELETE("karya")
    suspend fun deleteKarya(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("id") idFilter: String
    ): Response<Unit>
}
