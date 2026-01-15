package com.example.compustores.model

import com.google.gson.annotations.SerializedName

data class Order(
    val id: Int = 0,
    @SerializedName("user_email") val email: String,
    @SerializedName("nama_barang") val namaBarang: String,
    val harga: Double,
    val jumlah: Int,
    @SerializedName("total_harga") val totalHarga: Double,
    val status: String = "Diproses",
    val tanggal: String = "",

    @SerializedName("alamat_pengiriman") val alamat: String?,

    @SerializedName("metode_pembayaran") val metodePembayaran: String?,
    @SerializedName("product_id") val productId: Int? = 0
)