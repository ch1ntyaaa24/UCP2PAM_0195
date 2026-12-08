package com.example.ucp2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.lokal.TokenManager
import com.example.ucp2.remote.RetrofitClient
import com.example.ucp2.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(app: Application) : AndroidViewModel(app) {
    private val tokenManager = TokenManager(app)
    private val repo = AppRepository(RetrofitClient.create(tokenManager))

    private val _loginState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val loginState: StateFlow<UiState<Unit>> = _loginState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = UiState.Error("Email dan password wajib diisi")
            return
        }
        viewModelScope.launch {
            _loginState.value = UiState.Loading
            repo.login(email.trim(), password).fold(
                onSuccess = {
                    val token = it.token
                    if (token.isNullOrBlank()) {
                        _loginState.value = UiState.Error("Token tidak diterima dari server")
                    } else {
                        tokenManager.save(token)
                        _loginState.value = UiState.Success(Unit)
                    }
                },
                onFailure = { _loginState.value = UiState.Error(it.message ?: "Login gagal") }
            )
        }
    }

    fun resetState() { _loginState.value = UiState.Idle }
}