package com.example.projectphonebuy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectphonebuy.model.Address
import com.example.projectphonebuy.model.CartProduct
import com.example.projectphonebuy.model.Order
import com.example.projectphonebuy.util.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.projectphonebuy.model.getCalculatedPrice

// ViewModel sẽ nhận firestore và auth từ bên ngoài
class BillingViewModel(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _cartProducts =
        MutableStateFlow<Resource<List<CartProduct>>>(Resource.Unspecified())
    val cartProducts = _cartProducts.asStateFlow()

    // SỬA Ở ĐÂY: Đổi kiểu dữ liệu sang Float để khớp với model Order
    private val _totalPrice = MutableStateFlow(0f)
    val totalPrice = _totalPrice.asStateFlow()

    private val _order = MutableStateFlow<Resource<Order>>(Resource.Unspecified())
    val order = _order.asStateFlow()

    init {
        getProductsInCart()
    }

    private fun getProductsInCart() {
        viewModelScope.launch { _cartProducts.emit(Resource.Loading()) }
        firestore.collection("user").document(auth.uid!!).collection("cart")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    viewModelScope.launch { _cartProducts.emit(Resource.Error(error?.message.toString())) }
                } else {
                    val products = snapshot.toObjects(CartProduct::class.java)
                    _cartProducts.value = Resource.Success(products)
                    calculateTotalPrice(products)
                }
            }
    }

    private fun calculateTotalPrice(cartProducts: List<CartProduct>) {
        val total = cartProducts.sumOf { cartProduct ->
            (cartProduct.product.getCalculatedPrice() * cartProduct.quantity).toDouble() // Giữ phép tính là Double
        }
        // SỬA Ở ĐÂY: Chuyển kết quả về Float trước khi gán
        _totalPrice.value = total.toFloat()
    }

    /**
     * Hàm này được cập nhật để phù hợp với model Order.kt của bạn.
     * Nó sẽ lưu phương thức thanh toán vào trường orderStatus.
     */
    fun placeOrder(address: Address, paymentMethod: String) {
        viewModelScope.launch {
            _order.emit(Resource.Loading())
            val productsToOrder = _cartProducts.value.data ?: emptyList()

            if (productsToOrder.isEmpty()) {
                _order.emit(Resource.Error("Giỏ hàng trống"))
                return@launch
            }

            firestore.collection("user").document(auth.uid!!).collection("cart")
                .get()
                .addOnSuccessListener { cartSnapshot ->
                    // Bây giờ 'price' đã là Float, không còn lỗi
                    val price = _totalPrice.value

                    // Tạo đối tượng Order theo đúng cấu trúc model của bạn
                    val order = Order(
                        totalPrice = price,
                        products = productsToOrder,
                        address = address,
                        orderStatus = "Đang xử lý - $paymentMethod" // Lưu payment method vào đây
                    )

                    firestore.runBatch { batch ->
                        // 1. Tạo một DocumentReference mới trong collection "orders" để lấy ID
                        val orderRef = firestore.collection("orders").document()

                        // 2. Dùng hàm copy() để tạo một bản sao của 'order' với orderId mới
                        val newOrderWithId = order.copy(orderId = orderRef.id)

                        // 3. Lưu newOrderWithId vào collection "orders" chung
                        batch.set(orderRef, newOrderWithId)

                        // 4. Lưu newOrderWithId vào sub-collection "orders" của người dùng
                        val userOrderRef = firestore.collection("user").document(auth.uid!!).collection("orders").document(orderRef.id)
                        batch.set(userOrderRef, newOrderWithId)

                        // 5. Xóa các sản phẩm trong giỏ hàng
                        cartSnapshot.documents.forEach { document ->
                            batch.delete(document.reference)
                        }
                    }.addOnSuccessListener {
                        viewModelScope.launch { _order.emit(Resource.Success(order)) }
                    }.addOnFailureListener {
                        viewModelScope.launch { _order.emit(Resource.Error(it.message.toString())) }
                    }
                }
                .addOnFailureListener {
                    viewModelScope.launch { _order.emit(Resource.Error(it.message.toString())) }
                }
        }
    }
}
