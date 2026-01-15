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
import com.example.compustores.model.Produk
import com.example.compustores.repository.ProdukRepository
import kotlinx.coroutines.launch
import androidx.lifecycle.createSavedStateHandle

// State UI
sealed interface DetailUiState {
    data class Success(val produk: Produk) : DetailUiState
    object Error : DetailUiState
    object Loading : DetailUiState
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ProdukRepository
) : ViewModel() {

    // Mengambil ID Produk yang dikirim dari Home Screen
    // Pastikan di Navigasi namanya "id_produk"
    private val produkId: Int = checkNotNull(savedStateHandle["id_produk"])

    var uiState: DetailUiState by mutableStateOf(DetailUiState.Loading)
        private set

    init {
        getProdukDetail()
    }

    fun getProdukDetail() {
        viewModelScope.launch {
            uiState = DetailUiState.Loading
            try {
                // Panggil Repository
                val result = repository.getProdukById(produkId)
                uiState = DetailUiState.Success(result)
            } catch (e: Exception) {
                e.printStackTrace()
                uiState = DetailUiState.Error
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CompuStoreApplication)
                DetailViewModel(
                    this.createSavedStateHandle(),
                    application.container.produkRepository
                )
            }
        }
    }
}