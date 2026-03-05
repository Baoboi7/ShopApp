package com.example.projectphonebuy.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Address(
    val addressTitle: String, // Ví dụ: "Nhà riêng", "Văn phòng"
    val fullName: String,
    val street: String,
    val phone: String,
    val city: String,
    val state: String
) : Parcelable {
    // Constructor không tham số bắt buộc cho Firebase
    constructor() : this("", "", "", "", "", "")
}
