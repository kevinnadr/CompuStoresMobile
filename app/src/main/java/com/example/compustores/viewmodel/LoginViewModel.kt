package com.example.compustores.viewmodel

package com.example.compustores.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.compustores.CompuStoreApplication
import com.example.compustores.UserPreferences
import com.example.compustores.repository.ProdukRepository
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: ProdukRepository,
    private val userPreferences: UserPreferences // Pastikan ada ini
) : ViewModel() {

    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var uiState by mutableStateOf<LoginUiState>(LoginUiState.Idle)
        private set

    fun login() {
        viewModelScope.launch {
            uiState = LoginUiState.Loading
            try {
                // 1. Panggil API Login
                val user = repository.loginUser(email, password)

                // 2. JIKA SUKSES: SIMPAN SESI (PENTING!)
                // Kita simpan nama, email, dan token/role agar bisa dipakai di Profil
                userPreferences.saveUserSession(
                    email = user.email,
                    token = "dummy_token",
                    role = user.role ?: "user"
                )

                uiState = LoginUiState.Success
            } catch (e: Exception) {
                e.printStackTrace()
                uiState = LoginUiState.Error(e.message ?: "Login Gagal")
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CompuStoreApplication)
                LoginViewModel(
                    repository = app.container.produkRepository,
                    userPreferences = app.container.userPreferences // Pastikan ini terhubung
                )
            }
        }
    }
}

// State Helper
sealed interface LoginUiState {
    object Idle : LoginUiState
    object Loading : LoginUiState
    object Success : LoginUiState
    data class Error(val message: String) : LoginUiState
}