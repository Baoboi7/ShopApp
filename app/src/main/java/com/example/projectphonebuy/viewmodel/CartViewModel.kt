package com.example.projectphonebuy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectphonebuy.model.CartProduct
import com.example.projectphonebuy.model.getCalculatedPrice
import com.example.projectphonebuy.util.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CartViewModel : ViewModel() {
    private val _cartProducts = MutableStateFlow<Resource<List<CartProduct>>>(Resource.Unspecified())
    val cartProducts = _cartProducts.asStateFlow()
    private val _totalPrice = MutableStateFlow(0.0)
    val totalPrice = _totalPrice.asStateFlow()
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val cartCollection = auth.currentUser?.uid?.let {
        firestore.collection("user").document(it).collection("cart")
    }

    private var cartSnapshotListener: ListenerRegistration? = null

    init {
        viewModelScope.launch { _cartProducts.emit(Resource.Loading()) }
        getCartProducts()
    }

    private fun getCartProducts() {
        if (cartCollection == null) {
            viewModelScope.launch {
                _cartProducts.emit(Resource.Success(emptyList()))
            }
            return
        }

        cartSnapshotListener = cartCollection.addSnapshotListener { snapshot, error ->
            viewModelScope.launch {
                if (error != null || snapshot == null) {
                    _cartProducts.emit(Resource.Error(error?.message.toString()))
                } else {
                    val cartProductsList = snapshot.documents.mapNotNull { doc ->
                        val cartProduct = doc.toObject(CartProduct::class.java)
                        cartProduct?.documentId = doc.id
                        cartProduct
                    }
                    _cartProducts.emit(Resource.Success(cartProductsList))
                    calculateTotalPrice(cartProductsList)
                }
            }
        }
    }


    private fun calculateTotalPrice(cartProducts: List<CartProduct>) {
        val total = cartProducts.sumOf { cartProduct ->
            (cartProduct.product.getCalculatedPrice() * cartProduct.quantity).toDouble()
        }
        _totalPrice.value = total
    }

    fun changeQuantity(cartProduct: CartProduct, quantityChange: QuantityChange) {
        val docId = cartProduct.documentId ?: return
        val documentRef = cartCollection?.document(docId) ?: return

        val newQuantity = when (quantityChange) {
            QuantityChange.INCREASE -> cartProduct.quantity + 1
            QuantityChange.DECREASE -> if (cartProduct.quantity > 1) cartProduct.quantity - 1 else 1
        }

        if (newQuantity != cartProduct.quantity) {
            documentRef.update("quantity", newQuantity)
        }
    }

    fun deleteCartProduct(cartProduct: CartProduct) {
        val docId = cartProduct.documentId ?: return
        cartCollection?.document(docId)?.delete()
    }

    override fun onCleared() {
        super.onCleared()
        cartSnapshotListener?.remove()
    }

    enum class QuantityChange {
        INCREASE,
        DECREASE
    }
}

