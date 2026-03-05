package com.example.projectphonebuy.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Đây là một "nhà máy" Singleton giúp tạo ra và quản lý kết nối đến API
object RetrofitClient {
    private const val BASE_URL = "https://api.imgbb.com/"

    // Tạo ra một instance của ImgbbApiService để có thể gọi hàm uploadImage()
    val instance: ImgbbApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        retrofit.create(ImgbbApiService::class.java)
    }
}
