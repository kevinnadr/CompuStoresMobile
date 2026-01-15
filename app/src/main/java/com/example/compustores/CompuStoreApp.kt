package com.example.compustores

import android.app.Application
import android.content.Context
import com.example.compustores.repository.NetworkProdukRepository
import com.example.compustores.repository.ProdukRepository
import com.example.compustores.service.CompuStoreService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory



interface AppContainer {
    val produkRepository: ProdukRepository
    val userPreferences: UserPreferences
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    // Pastikan IP Address Benar (10.0.2.2 untuk Emulator, IP Laptop untuk HP Fisik)
    private val baseUrl = "http://10.0.2.2:3000/api/"

    private val retrofit: Retrofit = Retrofit.Builder()
        .addConverterFactory(GsonConverterFactory.create())
        .baseUrl(baseUrl)
        .build()

    private val retrofitService: CompuStoreService by lazy {
        retrofit.create(CompuStoreService::class.java)
    }

    // Bagian ini yang tadi merah:
    override val produkRepository: ProdukRepository by lazy {
        NetworkProdukRepository(retrofitService)
    }

    override val userPreferences: UserPreferences by lazy {
        UserPreferences(context)
    }
}

class CompuStoreApplication : Application() {
    lateinit var container: AppContainer
    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}