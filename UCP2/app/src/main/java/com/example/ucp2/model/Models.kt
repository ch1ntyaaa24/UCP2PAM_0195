package com.example.ucp2.model

// SESUAIKAN field dengan model Sequelize & Postman
data class LoginRequest(val email: String, val password: String)

data class LoginResponse(val message: String? = null, val token: String? = null)

data class Katalog(
    val id: Int? = null,
    val nama: String = "",
    val jenis: String = "",
    val harga: Double = 0.0,
    val stok: Int = 0,
    val deskripsi: String? = null
)

data class KatalogListResponse(val data: List<Katalog> = emptyList())
data class KatalogResponse(val data: Katalog? = null, val message: String? = null)