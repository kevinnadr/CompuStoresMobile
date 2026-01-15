package com.example.compustores.model

import com.google.gson.annotations.SerializedName

data class UserDetail(
    val email: String,
    val password: String,
    val nama: String?,
    val role: String,
    @SerializedName("foto_url") val fotoUrl: String?,
    @SerializedName("no_hp") val noHp: String?,
    val alamat: String?
)

