package com.example.compustores.model

import com.google.gson.annotations.SerializedName

data class OrderResponse(
    @SerializedName("message") val message: String,
    @SerializedName("id") val id: Int
)