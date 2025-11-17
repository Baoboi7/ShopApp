package com.example.projectphonebuy.activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projectphonebuy.databinding.ActivityEditProductBinding
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase



class EditProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProductBinding
    private val db = Firebase.firestore
    private var productId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        productId = intent.getStringExtra("PRODUCT_ID")

        if (productId == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy ID sản phẩm", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadProductDetails()

        binding.btnSaveProduct.setOnClickListener {
            updateProduct()
        }
    }

    private fun loadProductDetails() {
        // Hàm document.exists() là hàm có sẵn, không cần import
        db.collection("products").document(productId!!)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val name = document.getString("name")
                    val price = document.getString("price")

                    // Hàm setText() là hàm có sẵn của EditText, không cần import
                    binding.etProductName.setText(name)
                    binding.etProductPrice.setText(price)
                } else {
                    Toast.makeText(this, "Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Lỗi tải dữ liệu: ${exception.message}", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    private fun updateProduct() {
        val newName = binding.etProductName.text.toString().trim()
        val newPrice = binding.etProductPrice.text.toString().trim()

        if (newName.isEmpty() || newPrice.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đủ tên và giá", Toast.LENGTH_SHORT).show()
            return
        }

        val productUpdate = mapOf(
            "name" to newName,
            "price" to newPrice
        )

        db.collection("products").document(productId!!)
            .update(productUpdate)
            .addOnSuccessListener {
                Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Cập nhật thất bại: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}
