package com.example.compustores.service

import com.example.compustores.model.Order
import com.example.compustores.model.OrderResponse
import com.example.compustores.model.Produk

import com.example.compustores.model.UserDetail

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface CompuStoreService {

    // --- 1. PRODUK ---
    @Headers("Accept: application/json")
    @GET("products")
    suspend fun getAllProduk(
        @Query("q") query: String? = null // Search
    ): List<Produk>



    @GET("products/{id}")
    suspend fun getProdukById(@Path("id") id: Int): Produk

    @POST("products")
    suspend fun insertProduk(@Body produk: Produk)

    @PUT("products/{id}")
    suspend fun updateProduk(@Path("id") id: Int, @Body produk: Produk)

    @DELETE("products/{id}")
    suspend fun deleteProduk(@Path("id") id: Int): Response<Void>


    // --- 2. ORDER (PESANAN) ---
    @POST("orders")
    suspend fun createOrder(@Body order: Order): OrderResponse
    @GET("orders")
    suspend fun getOrders(@Query("email") email: String?): List<Order>


    // --- 3. USER PROFILE ---
    @GET("users/{email}")
    suspend fun getUserDetail(@Path("email") email: String): UserDetail

    @PUT("users/{email}")
    suspend fun updateUser(@Path("email") email: String, @Body user: UserDetail)

    @Headers("Content-Type: application/json")
    @PUT("orders/{id}/status")
    suspend fun updateOrderStatus(
        @Path("id") id: Int,
        @Body statusMap: Map<String, String>
    )



    // --- 4. UPLOAD FOTO (MULTIPART) ---
    // Ini bagian yang bikin repository merah kalau belum ada
    @Multipart
    @PUT("users/{email}")
    suspend fun updateUserPhoto(
        @Path("email") email: String,
        @Part("nama") nama: RequestBody,
        @Part("no_hp") noHp: RequestBody,
        @Part("alamat") alamat: RequestBody,
        @Part file: MultipartBody.Part? // Bisa null jika tidak ganti foto
    )
}
