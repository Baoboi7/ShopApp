package com.example.projectphonebuy.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Product(
    var id: String = "",
    val name: String = "",
    val price: Double= 0.0 ,
    val spec: String = "", // Giữ lại thông số kỹ thuật
    val images: List<String> = emptyList(), // Giữ lại danh sách ảnh
    val category: String = "",
    val colors: List<String> = emptyList()

) : Parcelable
