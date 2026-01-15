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
import com.example.compustores.UserModel
import com.example.compustores.UserPreferences
import com.example.compustores.model.Produk
import com.example.compustores.repository.ProdukRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface HomeUiState {
    data class Success(val produk: List<Produk>) : HomeUiState
    object Error : HomeUiState
    object Loading : HomeUiState
}

// Tambahkan parameter userPreferences
class HomeViewModel(
    private val produkRepository: ProdukRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    var homeUiState: HomeUiState by mutableStateOf(HomeUiState.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    // Pantau Data User (Admin/User) secara Realtime
    val userState: StateFlow<UserModel> = userPreferences.userFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserModel(false, "", "user")
        )

    init {
        getProduk()
    }

    fun getProduk(query: String? = null) {
        viewModelScope.launch {
            homeUiState = HomeUiState.Loading
            homeUiState = try {
                val result = produkRepository.getProduk(query)
                HomeUiState.Success(result)
            } catch (e: IOException) {
                HomeUiState.Error
            } catch (e: Exception) {
                HomeUiState.Error
            }
        }
    }

    fun onSearchTextChange(text: String) {
        searchQuery = text
        getProduk(text)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CompuStoreApplication)
                HomeViewModel(
                    application.container.produkRepository,
                    application.container.userPreferences // Inject UserPrefs di sini
                )
            }
        }
    }
}