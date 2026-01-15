package com.example.compustores.model

import com.google.gson.annotations.SerializedName

data class Produk(
    val id: Int,

    @SerializedName("nama_barang")
    val namaBarang: String?, // Tambahkan tanda tanya (?)

    val kategori: String?,   // Tambahkan tanda tanya (?)

    val harga: Double,       // Double biasanya aman (0.0), tapi String rawan

    val stok: Int,

    val deskripsi: String?,  // Tambahkan tanda tanya (?)

    @SerializedName("foto_url")
    val foto: String?        // Tambahkan tanda tanya (?)
)

// Tambahan: Model untuk response saat tambah data (biasanya server kirim pesan sukses)
data class ProdukResponse(
    val message: String
)
