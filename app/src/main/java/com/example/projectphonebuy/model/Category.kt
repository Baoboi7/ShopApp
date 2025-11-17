package com.example.projectphonebuy.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Category(
    val name: String = "",
    // PHẢI CÓ TRƯỜNG iconResId VỚI KIỂU DỮ LIỆU LÀ Int
    val iconResId: Int = 0
) : Parcelable
