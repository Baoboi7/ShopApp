// File: ProductDetailActivity.kt
package com.example.projectphonebuy.activity

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.projectphonebuy.R
import com.example.projectphonebuy.adapter.ImageSliderAdapter
import com.example.projectphonebuy.databinding.ActivityProductDetailBinding
import com.example.projectphonebuy.model.CartProduct
import com.example.projectphonebuy.model.Product
import com.example.projectphonebuy.model.getCalculatedPrice
import com.google.android.material.chip.Chip
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.DecimalFormat

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailBinding
    private var product: Product? = null
    private var selectedColor: String? = null
    private val firestore by lazy { FirebaseFirestore.getInstance() }
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val sliderHandler = Handler(Looper.getMainLooper())
    private lateinit var sliderRunnable: Runnable
    private val sliderDelayMs: Long = 3000

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        product = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("PRODUCT_DATA", Product::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("PRODUCT_DATA")
        }

        if (product == null) {
            Toast.makeText(this, "Không thể tải dữ liệu sản phẩm", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupToolbar()
        displayProductDetails()
        setupImageSlider()
        setupColorChips()
        setupButtonClickListeners()
    }

    private fun setupButtonClickListeners() {
        binding.btnAddToCart.setOnClickListener { addToCart() }

        binding.btnBuyNow.setOnClickListener {
            // 1. Kiểm tra đăng nhập và màu sắc
            if (auth.currentUser == null) {
                Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (product?.colors?.isNotEmpty() == true && selectedColor == null) {
                Toast.makeText(this, "Vui lòng chọn màu sắc", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 2. Tạo đối tượng CartProduct để gửi đi (dùng lại class gốc của bạn)
            val productToBuy = CartProduct(
                product = product!!,
                quantity = 1,
                selectedColor = selectedColor
            )

            // 3. Tạo Intent để gọi MainActivity
            val intent = Intent(this, MainActivity::class.java).apply {
                // Đặt cờ để không tạo ra Activity mới nếu đã có
                addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                // Gửi tín hiệu và dữ liệu
                putExtra("ACTION", "GO_TO_BILLING")
                putExtra("CART_PRODUCT", productToBuy)
            }

            // 4. Gọi MainActivity và đóng màn hình hiện tại
            startActivity(intent)
            finish() // << QUAN TRỌNG: Đóng màn hình chi tiết sản phẩm
        }
    }

    // DẤU "}" THỪA GÂY LỖI ĐÃ BỊ XÓA Ở ĐÂY

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun displayProductDetails() {
        product?.let { p ->
            binding.tvNameDetail.text = p.name
            val formatter = DecimalFormat("#,###")
            binding.tvPriceDetail.text = getString(R.string.product_price_format, formatter.format(p.getCalculatedPrice()))
            binding.tvSpecDetail.text = if (!p.spec.isNullOrBlank()) {
                p.spec!!.replace("\\n", "\n")
            } else {
                "Không có thông số kỹ thuật."
            }
        }
    }

    private fun setupImageSlider() {
        product?.images?.let { images ->
            if (images.isNotEmpty()) {
                binding.viewPagerImages.adapter = ImageSliderAdapter(images)
                val colors = product?.colors
                if (!colors.isNullOrEmpty() && images.size == colors.size) {
                    binding.viewPagerImages.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                        override fun onPageSelected(position: Int) {
                            super.onPageSelected(position)
                            val chip = binding.chipGroupColors.getChildAt(position) as? Chip
                            if (chip?.isChecked == false) {
                                chip.isChecked = true
                            }
                        }
                    })
                }
                if (images.size > 1) {
                    setupAutoSlider(images.size)
                }
            }
        }
    }

    private fun setupColorChips() {
        val chipGroup = binding.chipGroupColors
        val colors = product?.colors
        if (colors.isNullOrEmpty()) {
            chipGroup.visibility = View.GONE
            return
        }
        chipGroup.visibility = View.VISIBLE
        chipGroup.removeAllViews()
        colors.forEachIndexed { index, colorName ->
            val chip = Chip(this)
            chip.text = colorName
            chip.isClickable = true
            chip.isCheckable = true
            chip.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    selectedColor = colorName
                    if (binding.viewPagerImages.currentItem != index) {
                        binding.viewPagerImages.setCurrentItem(index, true)
                    }
                }
            }
            chipGroup.addView(chip)
        }
        if (chipGroup.childCount > 0) {
            (chipGroup.getChildAt(0) as? Chip)?.isChecked = true
        }
    }

    private fun addToCart() {
        if (auth.currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show()
            return
        }
        if (product?.colors?.isNotEmpty() == true && selectedColor == null) {
            Toast.makeText(this, "Vui lòng chọn màu sắc", Toast.LENGTH_SHORT).show()
            return
        }
        val cartCollection = firestore.collection("user").document(auth.uid!!).collection("cart")
        val productToAdd = product!!
        cartCollection.whereEqualTo("product.id", productToAdd.id)
            .whereEqualTo("selectedColor", selectedColor).get()
            .addOnSuccessListener { querySnapshot ->
                if (querySnapshot.isEmpty) {
                    val newCartProduct = CartProduct(productToAdd, 1, selectedColor)
                    cartCollection.document().set(newCartProduct)
                        .addOnSuccessListener { Toast.makeText(this, "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show() }
                        .addOnFailureListener { e -> Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show() }
                } else {
                    val doc = querySnapshot.documents.first()
                    val newQuantity = (doc.getLong("quantity")?.toInt() ?: 0) + 1
                    doc.reference.update("quantity", newQuantity)
                        .addOnSuccessListener { Toast.makeText(this, "Đã cập nhật số lượng", Toast.LENGTH_SHORT).show() }
                        .addOnFailureListener { e -> Toast.makeText(this, "Lỗi cập nhật: ${e.message}", Toast.LENGTH_SHORT).show() }
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi truy vấn: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setupAutoSlider(imageCount: Int) {
        sliderRunnable = Runnable {
            val currentPosition = binding.viewPagerImages.currentItem
            val nextPosition = if (currentPosition == imageCount - 1) 0 else currentPosition + 1
            binding.viewPagerImages.setCurrentItem(nextPosition, true)
            sliderHandler.postDelayed(sliderRunnable, sliderDelayMs)
        }
    }

    override fun onPause() {
        super.onPause()
        if (::sliderRunnable.isInitialized) {
            sliderHandler.removeCallbacks(sliderRunnable)
        }
    }

    override fun onResume() {
        super.onResume()
        if (::sliderRunnable.isInitialized && (product?.images?.size ?: 0) > 1) {
            sliderHandler.postDelayed(sliderRunnable, sliderDelayMs)
        }
    }
}
