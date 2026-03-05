package com.example.projectphonebuy.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.RawValue

@Parcelize
data class Product(
    var id: String,
    var name: String,
    var category: String,
    var price: @RawValue Any,
    var offerPercentage: Float? = null,
    var spec: String? = null,
    var colors: List<String>? = null,
    var sizes: List<String>? = null,
    var images: List<String>
) : Parcelable {
    constructor() : this(
        id = "0",
        name = "",
        category = "",
        price = 0.0,
        offerPercentage = null,
        spec = null,
        colors = null,
        sizes = null,
        images = emptyList()
    )
}


fun Product.getCalculatedPrice(): Double {

    val localPrice = this.price

    val priceAsDouble = when (localPrice) {
        is Number -> localPrice.toDouble()
        is String -> localPrice.replace(",", "").replace(".", "").toDoubleOrNull() ?: 0.0
        else -> 0.0
    }


    val offer = this.offerPercentage ?: 0f
    return priceAsDouble * (1 - offer)
}
