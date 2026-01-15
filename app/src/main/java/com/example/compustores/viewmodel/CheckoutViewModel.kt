package com.example.compustores.viewmodel

import android.content.Context
import android.widget.Toast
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
import com.example.compustores.UserPreferences
import com.example.compustores.model.Order
import com.example.compustores.model.Produk
import com.example.compustores.model.UserDetail
import com.example.compustores.repository.ProdukRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class CheckoutViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ProdukRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val produkId: Int = checkNotNull(savedStateHandle["id_produk"])

    var produk by mutableStateOf<Produk?>(null)
    var userDetail by mutableStateOf<UserDetail?>(null)
    var metodePembayaran by mutableStateOf("QRIS")
    var isLoading by mutableStateOf(false)
    var jumlahBeli by mutableStateOf(1)

    val totalBayar: Double
        get() = (produk?.harga ?: 0.0) * jumlahBeli

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            isLoading = true
            try {
                produk = repository.getProdukById(produkId)
                val session = userPreferences.userFlow.first()
                if (session.isLoggedIn) {
                    userDetail = repository.getUserDetail(session.email)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    fun tambahJumlah() {
        val stokTersedia = produk?.stok ?: 0
        if (jumlahBeli < 10 && jumlahBeli < stokTersedia) {
            jumlahBeli++
        }
    }

    fun kurangJumlah() {
        if (jumlahBeli > 1) {
            jumlahBeli--
        }
    }

    // PENTING: Tambahkan Context untuk menampilkan Toast Error
    fun submitOrder(context: Context, onSuccess: () -> Unit) {
        val currentProduk = produk
        val currentUser = userDetail

        if (currentProduk != null && currentUser != null) {
            viewModelScope.launch {
                isLoading = true
                try {
                    val order = Order(
                        email = currentUser.email,
                        namaBarang = currentProduk.namaBarang ?: "Produk",
                        harga = currentProduk.harga,
                        jumlah = jumlahBeli,
                        totalHarga = totalBayar,
                        // Pastikan ini terkirim
                        alamat = currentUser.alamat ?: "-",
                        metodePembayaran = metodePembayaran,
                        productId = currentProduk.id
                    )

                    val response = repository.createOrder(order)

                    // Jika sukses
                    println("SUCCESS: ${response.message}")
                    onSuccess()

                } catch (e: Exception) {
                    e.printStackTrace()
                    // TAMPILKAN ERROR AGAR USER TAHU
                    Toast.makeText(context, "Gagal Order: ${e.message}", Toast.LENGTH_LONG).show()
                } finally {
                    isLoading = false
                }
            }
        } else {
            Toast.makeText(context, "Data Produk/User belum siap", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CompuStoreApplication)
                CheckoutViewModel(
                    this.createSavedStateHandle(),
                    app.container.produkRepository,
                    app.container.userPreferences
                )
            }
        }
    }
}