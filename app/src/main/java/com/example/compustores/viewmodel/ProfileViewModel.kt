package com.example.compustores.viewmodel

import android.content.Context
import android.net.Uri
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
import com.example.compustores.model.UserDetail
import com.example.compustores.repository.ProdukRepository
import com.example.compustores.utils.uriToFile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File

class ProfileViewModel(
    private val repository: ProdukRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    // Status Login & Data User
    val userState = userPreferences.userFlow

    // Variable Form (State UI)
    var nama by mutableStateOf("")
    var email by mutableStateOf("")
    var noHp by mutableStateOf("")
    var alamat by mutableStateOf("")
    var fotoUrl by mutableStateOf("")
    var role by mutableStateOf("")

    // Logic UI
    var isLoading by mutableStateOf(false)
    var isEditing by mutableStateOf(false) // Penentu Mode Edit/Lihat
    var selectedImageUri by mutableStateOf<Uri?>(null)

    // Password simpanan (biar tidak hilang saat update)
    private var currentPassword = ""

    // --- FUNGSI LOAD DATA (KUNCI UTAMA) ---
    fun loadUserProfile() {
        viewModelScope.launch {
            isLoading = true
            try {
                // 1. Cek siapa yang login di HP ini
                val sessionUser = userPreferences.userFlow.first()

                if (sessionUser.isLoggedIn) {
                    if (sessionUser.role == "admin") {
                        // --- SKENARIO ADMIN (DATA DUMMY) ---
                        // Kita isi manual, tidak usah panggil repository/server
                        email = sessionUser.email
                        role = "admin"
                        nama = "Admin Toko Pusat"       // Dummy
                        noHp = "081222553823"           // Dummy
                        alamat = " Kasihan, Bantul, Yogyakarta" // Dummy
                        fotoUrl = "" // Kosongkan atau isi URL logo toko

                        isEditing = false // Admin tidak boleh edit
                    } else {
                        // --- SKENARIO USER (AMBIL DARI SERVER) ---
                        val userDetail = repository.getUserDetail(sessionUser.email)

                        // Masukkan data server ke variable form
                        email = userDetail.email
                        currentPassword = userDetail.password
                        role = userDetail.role
                        nama = userDetail.nama ?: ""
                        noHp = userDetail.noHp ?: ""
                        alamat = userDetail.alamat ?: ""
                        fotoUrl = userDetail.fotoUrl ?: ""
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    // Fungsi Simpan (Hanya bisa dipanggil User)
    fun saveProfile(context: Context, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                // Ubah URI Galeri jadi File
                val file: File? = selectedImageUri?.let { uriToFile(it, context) }

                // Kirim ke Server
                repository.updateUserPhoto(email, nama, noHp, alamat, file)

                // Refresh data agar tampilan update
                loadUserProfile()
                isEditing = false // Matikan mode edit
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    // Reset saat Logout
    fun resetState() {
        nama = ""; email = ""; noHp = ""; alamat = ""; fotoUrl = ""; role = ""
        selectedImageUri = null
        isEditing = false
    }

    // Login & Logout
    var emailInput by mutableStateOf("")
    var passwordInput by mutableStateOf("")

    fun login() {
        viewModelScope.launch {
            // Simulasi Role Login
            val detectedRole = if (emailInput.contains("admin")) "admin" else "user"
            userPreferences.saveSession(emailInput, detectedRole)
        }
    }

    fun logout() {
        viewModelScope.launch {
            userPreferences.logout()
            resetState()
            emailInput = ""
            passwordInput = ""
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CompuStoreApplication)
                ProfileViewModel(app.container.produkRepository, app.container.userPreferences)
            }
        }
    }
}