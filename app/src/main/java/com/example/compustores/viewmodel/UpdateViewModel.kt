package com.example.compustores.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.compustores.CompuStoreApplication
import com.example.compustores.repository.ProdukRepository
import kotlinx.coroutines.launch

class UpdateViewModel(
    savedStateHandle: SavedStateHandle,
    private val produkRepository: ProdukRepository
) : ViewModel() {

    val produkId: Int = checkNotNull(savedStateHandle["id_produk"])

    var uiState by mutableStateOf(InsertUiState())
        private set

    init {
        ambilProduk()
    }

    // Ambil data lama agar form terisi otomatis
    private fun ambilProduk() {
        viewModelScope.launch {
            try {
                val produk = produkRepository.getProdukById(produkId)
                // Konversi Produk ke UI State (Format Formulir)
                uiState = InsertUiState(
                    insertUiEvent = InsertUiEvent(
                        nama = produk.namaBarang ?: "",
                        kategori = produk.kategori ?: "",
                        harga = produk.harga.toString(), // Convert Double ke String buat TextField
                        stok = produk.stok.toString(),
                        deskripsi = produk.deskripsi ?: "",
                        foto = produk.foto ?: ""
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Update state saat ketik
    fun updateInsertState(insertUiEvent: InsertUiEvent) {
        uiState = InsertUiState(insertUiEvent = insertUiEvent)
    }

    // Kirim data update ke server
    suspend fun updateProduk() {
        // Panggil repository update
        produkRepository.updateProduk(produkId, uiState.insertUiEvent.toProduk())
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CompuStoreApplication)
                UpdateViewModel(
                    this.createSavedStateHandle(),
                    application.container.produkRepository
                )
            }
        }
    }
}