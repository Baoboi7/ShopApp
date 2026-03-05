package com.example.projectphonebuy.model

import android.os.Parcelable
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class Order(
    val orderId: String = "",
    val totalPrice: Float = 0f,
    val products: List<CartProduct> = emptyList(),
    val address: Address,
    var orderStatus: String = "Đang xử lý",

    // Thêm trường userId để biết đơn hàng này của ai
    val userId: String = "",

    @ServerTimestamp
    val date: Date? = null
) : Parcelable {
    // Cập nhật constructor để bao gồm cả userId
    constructor() : this("", 0f, emptyList(), Address(), "Đang xử lý", "", null)
}
