package com.example.projectphonebuy.model

import android.os.Parcelable
import com.google.firebase.firestore.Exclude
import kotlinx.parcelize.Parcelize

@Parcelize
data class CartProduct(
    val product: Product,
    val quantity: Int,
    val selectedColor: String? = null,
     @get:Exclude
    var documentId: String? = null
) : Parcelable {
    // Constructor rỗng bắt buộc cho Firestore
    constructor() : this(Product(), 0, null)
}
