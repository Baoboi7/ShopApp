package com.example.projectphonebuy.api

import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

// Định nghĩa cấu trúc dữ liệu mà ImgBB trả về
// Chúng ta chỉ cần lấy 'url' nằm trong 'data'
data class ImgbbResponse(val data: ImgbbData)
data class ImgbbData(val url: String)

// Định nghĩa các "yêu cầu" mà chúng ta sẽ gửi đến server ImgBB
interface ImgbbApiService {
    @Multipart
    @POST("1/upload")
    fun uploadImage(
        @Query("key") apiKey: String,
        @Part image: MultipartBody.Part
    ): Call<ImgbbResponse>
}
