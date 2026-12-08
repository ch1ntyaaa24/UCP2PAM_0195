package com.example.ucp2.remote

import com.example.ucp2.model.*
import com.example.ucp2.model.Katalog
import com.example.ucp2.model.KatalogListResponse
import com.example.ucp2.model.KatalogResponse
import com.example.ucp2.model.LoginRequest
import com.example.ucp2.model.LoginResponse
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // SESUAIKAN path dengan Postman
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @GET("katalog")
    suspend fun getKatalog(@Query("search") search: String? = null): Response<KatalogListResponse>

    @GET("katalog/{id}")
    suspend fun getKatalogById(@Path("id") id: Int): Response<KatalogResponse>

    @POST("katalog")
    suspend fun createKatalog(@Body body: Katalog): Response<KatalogResponse>

    @PUT("katalog/{id}")
    suspend fun updateKatalog(@Path("id") id: Int, @Body body: Katalog): Response<KatalogResponse>

    @DELETE("katalog/{id}")
    suspend fun deleteKatalog(@Path("id") id: Int): Response<Unit>
}