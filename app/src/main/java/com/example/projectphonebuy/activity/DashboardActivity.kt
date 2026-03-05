package com.example.projectphonebuy.activity

import com.example.projectphonebuy.databinding.ActivityDashboardBinding
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projectphonebuy.adapter.AdminProductAdapter
import com.example.projectphonebuy.model.Product
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private val adminProductAdapter = AdminProductAdapter()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupClickListeners()
    }

    // onResume sẽ tự động tải lại danh sách khi bạn quay lại từ màn hình Thêm/Sửa
    override fun onResume() {
        super.onResume()
        fetchProducts()
    }

    private fun setupRecyclerView() {
        binding.rvProducts.apply {
            layoutManager = LinearLayoutManager(this@DashboardActivity)
            adapter = adminProductAdapter
        }
    }

    private fun setupClickListeners() {
        // --- SỬA LOGIC NÚT THÊM ---
        binding.floatingAddProduct.setOnClickListener {
            // Mở màn hình AddProductActivity
            startActivity(Intent(this, AddProductActivity::class.java))
        }

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // --- SỬA LOGIC NÚT SỬA ---
        adminProductAdapter.onEditClick = { product ->
            // Mở màn hình EditProductActivity và gửi ID của sản phẩm cần sửa đi
            val intent = Intent(this, EditProductActivity::class.java).apply {
                putExtra("PRODUCT_ID", product.id)
            }
            startActivity(intent)
        }

        adminProductAdapter.onDeleteClick = { product ->
            deleteProduct(product)
        }
    }

    private fun fetchProducts() {
        binding.progressBar.visibility = View.VISIBLE
        db.collection("products")
            .orderBy("name", Query.Direction.ASCENDING)
            .get()
            .addOnSuccessListener { result ->
                binding.progressBar.visibility = View.GONE
                val productList = result.documents.mapNotNull { document ->
                    val product = document.toObject(Product::class.java)
                    product?.id = document.id
                    product
                }
                adminProductAdapter.updateProducts(productList)
            }
            .addOnFailureListener { exception ->
                binding.progressBar.visibility = View.GONE
                Log.e("DashboardActivity", "Lỗi tải dữ liệu sản phẩm: ", exception)
                Toast.makeText(this, "Lỗi tải danh sách sản phẩm.", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteProduct(product: Product) {
        if (product.id.isEmpty()) {
            Toast.makeText(this, "Không thể xóa sản phẩm do không có ID.", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa sản phẩm '${product.name}' không?")
            .setPositiveButton("Xóa") { _, _ ->
                db.collection("products").document(product.id).delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Đã xóa sản phẩm", Toast.LENGTH_SHORT).show()
                        // fetchProducts() được gọi trong onResume() nên không cần gọi lại ở đây
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Lỗi khi xóa: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
