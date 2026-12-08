package com.example.ucp2.repository

import com.example.ucp2.model.*
import com.example.ucp2.remote.ApiService
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

class ApiException(val code: Int, override val message: String) : Exception(message)

class AppRepository(private val api: ApiService) {

    suspend fun login(email: String, password: String): Result<LoginResponse> =
        safe { api.login(LoginRequest(email, password)) }

    suspend fun getKatalog(search: String?): Result<List<Katalog>> =
        safe { api.getKatalog(search?.takeIf { it.isNotBlank() }) }.map { it.data }

    suspend fun getKatalogById(id: Int): Result<Katalog> =
        safe { api.getKatalogById(id) }.mapCatching { it.data ?: throw ApiException(404, "Data tidak ditemukan") }

    suspend fun createKatalog(k: Katalog): Result<KatalogResponse> = safe { api.createKatalog(k) }

    suspend fun updateKatalog(id: Int, k: Katalog): Result<KatalogResponse> = safe { api.updateKatalog(id, k) }

    suspend fun deleteKatalog(id: Int): Result<Unit> = safe { api.deleteKatalog(id) }

    @Suppress("UNCHECKED_CAST")
    private suspend fun <T> safe(call: suspend () -> Response<T>): Result<T> = try {
        val r = call()
        if (r.isSuccessful) Result.success(r.body() as T)
        else Result.failure(ApiException(r.code(), parseError(r.errorBody(), r.code())))
    } catch (e: IOException) {
        Result.failure(ApiException(-1, "Tidak dapat terhubung ke server"))
    } catch (e: Exception) {
        Result.failure(ApiException(-2, e.message ?: "Terjadi kesalahan"))
    }

    private fun parseError(body: ResponseBody?, code: Int): String = try {
        JSONObject(body?.string().orEmpty()).optString("message").ifBlank { "Terjadi kesalahan (kode $code)" }
    } catch (e: Exception) {
        "Terjadi kesalahan (kode $code)"
    }
}