package com.example.projectphonebuy.activity

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.projectphonebuy.adapter.ImageSliderAdapter
import com.example.projectphonebuy.databinding.ActivityProductDetailBinding
import com.example.projectphonebuy.model.CartProduct
import com.example.projectphonebuy.model.Product
import com.google.android.material.chip.Chip
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailBinding
    private var product: Product? = null

    // --- BIẾN MỚI ---
    private var selectedColor: String? = null // Lưu màu đang được chọn
    private val firestore by lazy { FirebaseFirestore.getInstance() }
    private val auth by lazy { FirebaseAuth.getInstance() }
    // -----------------

    private val sliderHandler = Handler(Looper.getMainLooper())
    private lateinit var sliderRunnable: Runnable
    private val SLIDER_DELAY_MS: Long = 3000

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

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun displayProductDetails() {    product?.let { p ->
        binding.tvNameDetail.text = p.name

        // Định dạng lại giá tiền từ Double sang String có dấu chấm
        val formatter = java.text.DecimalFormat("#,###")
        val formattedPrice = formatter.format(p.price)
        binding.tvPriceDetail.text = "$formattedPrice đ" // Ví dụ: "50.990.000 đ"

        binding.tvSpecDetail.text = p.spec.replace("\\n", "\n")
    }
    }


    private fun setupImageSlider() {
        product?.images?.let { images ->
            if (images.isNotEmpty()) {
                val imageAdapter = ImageSliderAdapter(images)
                binding.viewPagerImages.adapter = imageAdapter

                if (images.size > 1) {
                    setupAutoSlider(images.size)
                }
            }
        }
    }

    private fun setupColorChips() {
        val chipGroup = binding.chipGroupColors
        val colors = product?.colors ?: return

        chipGroup.removeAllViews()

        colors.forEachIndexed { index, colorName ->
            val chip = Chip(this).apply {
                text = colorName
                isClickable = true
                isCheckable = true
            }

            chip.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    selectedColor = colorName // <-- LƯU MÀU KHI NGƯỜI DÙNG CHỌN
                    sliderHandler.removeCallbacks(sliderRunnable)
                    binding.viewPagerImages.currentItem = index
                }
            }
            chipGroup.addView(chip)
        }

        if (chipGroup.childCount > 0) {
            (chipGroup.getChildAt(0) as? Chip)?.isChecked = true
        }

        binding.viewPagerImages.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                (chipGroup.getChildAt(position) as? Chip)?.isChecked = true
                sliderHandler.removeCallbacks(sliderRunnable)
                if ((product?.images?.size ?: 0) > 1) {
                    sliderHandler.postDelayed(sliderRunnable, SLIDER_DELAY_MS)
                }
            }
        })
    }

    private fun setupButtonClickListeners() {
        binding.btnBuyNow.setOnClickListener {
            addToCart() // <-- GỌI HÀM THÊM VÀO GIỎ
        }
    }

    // --- HÀM MỚI QUAN TRỌNG ---
    private fun addToCart() {
        // 1. Kiểm tra đăng nhập
        val currentUser = auth.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để thêm sản phẩm", Toast.LENGTH_SHORT).show()
            // Có thể chuyển hướng đến màn hình đăng nhập ở đây
            return
        }

        // 2. Kiểm tra nếu sản phẩm có màu sắc nhưng người dùng chưa chọn
        if (product?.colors?.isNotEmpty() == true && selectedColor == null) {
            Toast.makeText(this, "Vui lòng chọn màu sắc", Toast.LENGTH_SHORT).show()
            return
        }

        // 3. Lấy collection giỏ hàng của người dùng hiện tại
        val cartCollection = firestore.collection("user").document(currentUser.uid).collection("cart")

        // 4. Kiểm tra xem sản phẩm với màu này đã có trong giỏ chưa
        cartCollection
            .whereEqualTo("product.id", product!!.id)
            .whereEqualTo("selectedColor", selectedColor)
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (querySnapshot.isEmpty) {
                    // --- THÊM MỚI ---
                    val newCartProduct = CartProduct(product!!, 1, selectedColor)
                    cartCollection.document().set(newCartProduct)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    // --- CẬP NHẬT SỐ LƯỢNG ---
                    val document = querySnapshot.documents.first()
                    val currentQuantity = document.getLong("quantity")?.toInt() ?: 0
                    val newQuantity = currentQuantity + 1

                    document.reference.update("quantity", newQuantity)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Đã cập nhật giỏ hàng", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
    // ----------------------------

    private fun setupAutoSlider(imageCount: Int) {
        sliderRunnable = Runnable {
            val currentPosition = binding.viewPagerImages.currentItem
            val nextPosition = if (currentPosition == imageCount - 1) 0 else currentPosition + 1
            binding.viewPagerImages.setCurrentItem(nextPosition, true)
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
            sliderHandler.postDelayed(sliderRunnable, SLIDER_DELAY_MS)
        }
    }
}
