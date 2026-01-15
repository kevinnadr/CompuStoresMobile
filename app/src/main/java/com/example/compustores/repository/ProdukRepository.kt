package com.example.compustores.repository

import com.example.compustores.model.Order
import com.example.compustores.model.Produk
import com.example.compustores.model.UserDetail
import com.example.compustores.service.CompuStoreService
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.IOException
import com.example.compustores.model.OrderResponse

// 1. INTERFACE (Daftar Menu Fungsi)
interface ProdukRepository {
    // --- PRODUK ---
    suspend fun getProduk(query: String? = null): List<Produk>
    suspend fun getProdukById(id: Int): Produk
    suspend fun insertProduk(produk: Produk)
    suspend fun updateProduk(id: Int, produk: Produk)
    suspend fun deleteProduk(id: Int)

    // UBAH BAGIAN INI:
    suspend fun createOrder(order: Order): OrderResponse
    // --- ORDER / TRANSAKSI ---

    suspend fun getOrders(email: String?): List<Order>

    // --- USER PROFILE ---
    suspend fun getUserDetail(email: String): UserDetail
    suspend fun updateUser(email: String, user: UserDetail) // Update teks biasa
    suspend fun updateOrderStatus(id: Int, status: String)



    // Update profil dengan upload foto (Multipart)
    suspend fun updateUserPhoto(
        email: String,
        nama: String,
        noHp: String,
        alamat: String,
        file: File?
    )
}

// 2. IMPLEMENTASI (Koneksi ke Service Retrofit)
class NetworkProdukRepository(
    private val compuStoreService: CompuStoreService
) : ProdukRepository {

    // --- IMPLEMENTASI PRODUK ---
    override suspend fun getProduk(query: String?): List<Produk> {
        return compuStoreService.getAllProduk(query)
    }

    override suspend fun getProdukById(id: Int): Produk {
        return compuStoreService.getProdukById(id)
    }

    override suspend fun insertProduk(produk: Produk) {
        compuStoreService.insertProduk(produk)
    }

    override suspend fun updateProduk(id: Int, produk: Produk) {
        compuStoreService.updateProduk(id, produk)
    }

    override suspend fun deleteProduk(id: Int) {
        try {
            val response = compuStoreService.deleteProduk(id)
            if (!response.isSuccessful) {
                throw IOException("Gagal menghapus data. Kode: ${response.code()}")
            }
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun updateOrderStatus(id: Int, status: String) {
        // Bungkus string status ke dalam Map/JSON sederhana
        val body = mapOf("status" to status)
        compuStoreService.updateOrderStatus(id, body)
    }

    // --- IMPLEMENTASI ORDER ---
    override suspend fun createOrder(order: Order): com.example.compustores.model.OrderResponse {
        return compuStoreService.createOrder(order) // <-- Return hasil dari service
    }


    override suspend fun getOrders(email: String?): List<Order> {
        return compuStoreService.getOrders(email)
    }

    // --- IMPLEMENTASI USER ---
    override suspend fun getUserDetail(email: String): UserDetail {
        return compuStoreService.getUserDetail(email)
    }

    override suspend fun updateUser(email: String, user: UserDetail) {
        compuStoreService.updateUser(email, user)
    }

    // Fitur Upload Foto (Multipart)
    override suspend fun updateUserPhoto(
        email: String,
        nama: String,
        noHp: String,
        alamat: String,
        file: File?
    ) {
        // 1. Konversi Teks biasa menjadi RequestBody
        // Penting: Gunakan "text/plain" atau "multipart/form-data"
        val namaPart = nama.toRequestBody(MultipartBody.FORM)
        val noHpPart = noHp.toRequestBody(MultipartBody.FORM)
        val alamatPart = alamat.toRequestBody(MultipartBody.FORM)

        // 2. Konversi File Gambar menjadi MultipartBody.Part
        val filePart = if (file != null) {
            // Tentukan tipe file (image/jpeg atau image/png)
            val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
            // "foto" harus sama dengan key di server.js (upload.single('foto'))
            MultipartBody.Part.createFormData("foto", file.name, requestFile)
        } else {
            null
        }

        // 3. Kirim ke Service
        compuStoreService.updateUserPhoto(email, namaPart, noHpPart, alamatPart, filePart)
    }
}