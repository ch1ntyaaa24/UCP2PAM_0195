package com.example.ucp2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.lokal.TokenManager
import com.example.ucp2.model.Katalog
import com.example.ucp2.remote.RetrofitClient
import com.example.ucp2.repository.ApiException
import com.example.ucp2.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class KatalogViewModel(app: Application) : AndroidViewModel(app) {
    private val tokenManager = TokenManager(app)
    private val repo = AppRepository(RetrofitClient.create(tokenManager))

    private val _list = MutableStateFlow<UiState<List<Katalog>>>(UiState.Loading)
    val list: StateFlow<UiState<List<Katalog>>> = _list.asStateFlow()

    private val _detail = MutableStateFlow<UiState<Katalog>>(UiState.Loading)
    val detail: StateFlow<UiState<Katalog>> = _detail.asStateFlow()

    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    // true bila token ditolak (401/403) -> UI kembali ke Login
    private val _unauthorized = MutableStateFlow(false)
    val unauthorized: StateFlow<Boolean> = _unauthorized.asStateFlow()

    fun loadList(search: String? = null) {
        viewModelScope.launch {
            _list.value = UiState.Loading
            repo.getKatalog(search).fold(
                onSuccess = { _list.value = UiState.Success(it) },
                onFailure = { _list.value = UiState.Error(handle(it)) }
            )
        }
    }

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _detail.value = UiState.Loading
            repo.getKatalogById(id).fold(
                onSuccess = { _detail.value = UiState.Success(it) },
                onFailure = { _detail.value = UiState.Error(handle(it)) }
            )
        }
    }

    fun save(id: Int?, katalog: Katalog, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _saving.value = true
            val result = if (id == null) repo.createKatalog(katalog) else repo.updateKatalog(id, katalog)
            _saving.value = false
            result.fold(
                onSuccess = { onSuccess() },
                onFailure = { _message.value = handle(it) }
            )
        }
    }

    fun delete(id: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repo.deleteKatalog(id).fold(
                onSuccess = { onSuccess(); loadList() },
                onFailure = { _message.value = handle(it) }
            )
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch { tokenManager.clear(); onDone() }
    }

    fun clearMessage() { _message.value = null }

    private fun handle(e: Throwable): String {
        if (e is ApiException && (e.code == 401 || e.code == 403)) {
            viewModelScope.launch { tokenManager.clear() }
            _unauthorized.value = true
            return "Sesi berakhir, silakan login kembali"
        }
        return e.message ?: "Terjadi kesalahan"
    }
}