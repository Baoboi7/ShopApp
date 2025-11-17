package com.example.projectphonebuy.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize // <-- THÊM
data class CartProduct(
    val product: Product,
    val quantity: Int = 1,
    val selectedColor: String? = null
) : Parcelable // <-- THÊM
