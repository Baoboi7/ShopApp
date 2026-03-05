package com.example.projectphonebuy.activity

import android.app.ProgressDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projectphonebuy.databinding.ActivityEditProductBinding
import com.example.projectphonebuy.model.Product
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class EditProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProductBinding
    private val db = FirebaseFirestore.getInstance()
    private var productId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()

        productId = intent.getStringExtra("PRODUCT_ID")
        if (productId == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy ID sản phẩm.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        loadProductData(productId!!)

        binding.btnUpdateProduct.setOnClickListener {
            CoroutineScope(Dispatchers.Main).launch {
                updateProduct(productId!!)
            }
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun loadProductData(id: String) {
        val progressDialog = ProgressDialog(this).apply {
            setMessage("Đang tải dữ liệu...")
            setCancelable(false)
            show()
        }

        db.collection("products").document(id).get()
            .addOnSuccessListener { document ->
                progressDialog.dismiss()
                if (document != null && document.exists()) {
                    val product = document.toObject(Product::class.java)
                    product?.let {
                        binding.etProductName.setText(it.name)
                        binding.etProductCategory.setText(it.category)
                        binding.etProductColors.setText(it.colors?.joinToString(", "))
                        binding.etProductPrice.setText(it.price.toString())
                        binding.etProductSpec.setText(it.spec) // Hiển thị spec
                    }
                } else {
                    Toast.makeText(this, "Không tìm thấy thông tin sản phẩm.", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .addOnFailureListener { exception ->
                progressDialog.dismiss()
                Toast.makeText(this, "Lỗi tải dữ liệu: ${exception.message}", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    private suspend fun updateProduct(id: String) {
        val name = binding.etProductName.text.toString().trim()
        val category = binding.etProductCategory.text.toString().trim()
        val colors = binding.etProductColors.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val price = binding.etProductPrice.text.toString().trim().toDoubleOrNull()
        val spec = binding.etProductSpec.text.toString().trim()

        if (name.isEmpty() || category.isEmpty() || colors.isEmpty() || price == null || spec.isEmpty()) {
            Toast.makeText(this, "Vui lòng không để trống thông tin.", Toast.LENGTH_LONG).show()
            return
        }

        val progressDialog = ProgressDialog(this).apply {
            setMessage("Đang cập nhật...")
            setCancelable(false)
            show()
        }

        // Tạo map dữ liệu để cập nhật
        val updatedData = mapOf(
            "name" to name,
            "category" to category,
            "colors" to colors,
            "price" to price,
            "spec" to spec // <<< ĐÃ SỬA LẠI CHO ĐÚNG
        )

        try {
            db.collection("products").document(id).update(updatedData).await()
            progressDialog.dismiss()
            Toast.makeText(this, "Cập nhật sản phẩm thành công!", Toast.LENGTH_SHORT).show()
            finish()
        } catch (e: Exception) {
            progressDialog.dismiss()
            Toast.makeText(this, "Lỗi khi cập nhật: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
