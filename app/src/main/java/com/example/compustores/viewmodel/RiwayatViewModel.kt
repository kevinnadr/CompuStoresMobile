package com.example.compustores.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.compustores.CompuStoreApplication
import com.example.compustores.UserPreferences
import com.example.compustores.model.Order
import com.example.compustores.repository.ProdukRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras

// State untuk UI (Loading, Success, Error)
sealed interface RiwayatUiState {
    data class Success(val orders: List<Order>) : RiwayatUiState
    object Error : RiwayatUiState
    object Loading : RiwayatUiState
}

class RiwayatViewModel(
    private val repository: ProdukRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    // State utama yang dipantau oleh UI
    var uiState: RiwayatUiState by mutableStateOf(RiwayatUiState.Loading)
        private set

    // Menandakan apakah user adalah Admin (untuk fitur Edit Status)
    var isAdmin by mutableStateOf(false)
        private set

    // Fungsi utama untuk memuat data
    fun checkRoleAndLoad() {
        viewModelScope.launch {
            uiState = RiwayatUiState.Loading
            try {
                // 1. Cek Sesi User (Login sebagai apa?)
                val session = userPreferences.userFlow.first()
                isAdmin = session.role == "admin"

                // 2. Tentukan data apa yang diambil
                // Jika Admin -> Kirim email kosong "" (Server akan kasih semua data)
                // Jika User  -> Kirim email user (Server filter data punya user saja)
                val emailRequest = if (isAdmin) "" else session.email

                println("[DEBUG] Request Riwayat untuk Email: '$emailRequest' (IsAdmin: $isAdmin)")

                // 3. Panggil Repository (Retrofit)
                val response = repository.getOrders(emailRequest)

                // 4. Update UI jika berhasil
                if (response.isEmpty()) {
                    println("[DEBUG] Data Kosong")
                } else {
                    println("[DEBUG] Berhasil memuat ${response.size} pesanan")
                }

                uiState = RiwayatUiState.Success(response)

            } catch (e: Exception) {
                // 5. Tangani Error
                e.printStackTrace() // Cetak error merah di Logcat
                println("[ERROR] Gagal memuat riwayat: ${e.message}")

                uiState = RiwayatUiState.Error
            }
        }
    }

    // Fungsi Update Status (Khusus Admin)
    fun updateStatus(orderId: Int, statusBaru: String) {
        viewModelScope.launch {
            try {
                // Panggil API Update Status
                repository.updateOrderStatus(orderId, statusBaru)

                // Refresh data otomatis setelah update sukses
                checkRoleAndLoad()

            } catch (e: Exception) {
                e.printStackTrace()
                println("[ERROR] Gagal update status: ${e.message}")
            }
        }
    }

    // Factory untuk inisialisasi ViewModel (Standar Android)
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CompuStoreApplication)
                RiwayatViewModel(
                    repository = application.container.produkRepository,
                    userPreferences = application.container.userPreferences
                )
            }
        }
    }
}