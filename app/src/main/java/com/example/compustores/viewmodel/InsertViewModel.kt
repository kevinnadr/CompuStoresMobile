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
import com.example.compustores.model.Produk
import com.example.compustores.repository.ProdukRepository
import kotlinx.coroutines.launch

class InsertViewModel(private val produkRepository: ProdukRepository) : ViewModel() {

    var uiState by mutableStateOf(InsertUiState())
        private set

    // Fungsi untuk memperbarui state saat user mengetik
    fun updateInsertState(insertUiEvent: InsertUiEvent) {
        uiState = InsertUiState(insertUiEvent = insertUiEvent)
    }

    // Fungsi kirim data ke server
// HAPUS viewModelScope.launch di dalam sini agar UI yang mengontrol kapan selesai
    suspend fun insertProduk() {
        try {
            // Kita panggil langsung (karena fungsi ini sudah suspend)
            produkRepository.insertProduk(uiState.insertUiEvent.toProduk())
        } catch (e: Exception) {
            e.printStackTrace()
            // Opsional: Anda bisa tambahkan Log error di sini
            // Log.e("INSERT", "Gagal: ${e.message}")
        }
    }


    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CompuStoreApplication)
                InsertViewModel(application.container.produkRepository)
            }
        }
    }
}

// State untuk menyimpan inputan user
data class InsertUiState(
    val insertUiEvent: InsertUiEvent = InsertUiEvent()
)

data class InsertUiEvent(
    val nama: String = "",
    val kategori: String = "",
    val harga: String = "",
    val stok: String = "",
    val deskripsi: String = "",
    val foto: String = "" // Sementara kita input link gambar manual dulu
)

// Fungsi konversi dari UI ke Model Data
fun InsertUiEvent.toProduk(): Produk = Produk(
    id = 0, // ID otomatis diurus MySQL
    namaBarang = nama,
    kategori = kategori,
    harga = harga.toDoubleOrNull() ?: 0.0,
    stok = stok.toIntOrNull() ?: 0,
    deskripsi = deskripsi,
    foto = foto
)