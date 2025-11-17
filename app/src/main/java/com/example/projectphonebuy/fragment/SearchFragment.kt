package com.example.projectphonebuy.fragment

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.projectphonebuy.R
import com.example.projectphonebuy.activity.ProductDetailActivity
import com.example.projectphonebuy.adapter.CategoryAdapter
import com.example.projectphonebuy.adapter.ProductAdapter
import com.example.projectphonebuy.model.Category
import com.example.projectphonebuy.model.Product
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class SearchFragment : Fragment() {

    private val firestore by lazy { FirebaseFirestore.getInstance() }
    private lateinit var searchAdapter: ProductAdapter
    private var allProductsList = listOf<Product>()

    // Khai báo các view để sử dụng trong toàn bộ class
    private lateinit var scrollView: View
    private lateinit var rvSearchResult: RecyclerView
    private lateinit var searchView: SearchView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_search, container, false)

        // Ánh xạ View
        scrollView = view.findViewById(R.id.scroll_view)
        rvSearchResult = view.findViewById(R.id.rv_search_result)
        searchView = view.findViewById(R.id.search_view)

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Thiết lập các thành phần
        setupSearchView()
        setupCategoryRecyclerView(view)
        setupHistoryRecyclerView(view)
        setupSearchResultRecyclerView()

        // Tải dữ liệu
        fetchAllProducts()
    }

    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            // Khi người dùng nhấn nút tìm kiếm trên bàn phím
            override fun onQueryTextSubmit(query: String?): Boolean {
                searchView.clearFocus() // Ẩn bàn phím
                return true
            }

            // Khi người dùng gõ từng ký tự
            override fun onQueryTextChange(newText: String?): Boolean {
                val query = newText?.trim() ?: ""
                if (query.isNotEmpty()) {
                    // Nếu có từ khóa, ẩn scrollview và hiện kết quả
                    scrollView.visibility = View.GONE
                    rvSearchResult.visibility = View.VISIBLE
                    searchProducts(query)
                } else {
                    // Nếu ô tìm kiếm trống, hiện scrollview và ẩn kết quả
                    scrollView.visibility = View.VISIBLE
                    rvSearchResult.visibility = View.GONE
                    // Xóa kết quả cũ
                    if (::searchAdapter.isInitialized) {
                        searchAdapter.updateProducts(emptyList())
                    }
                }
                return true
            }
        })
    }

    private fun setupSearchResultRecyclerView() {
        // Khởi tạo adapter, xử lý sự kiện click vào sản phẩm
        searchAdapter = ProductAdapter(emptyList()) { product ->
            val intent = Intent(requireContext(), ProductDetailActivity::class.java)
            intent.putExtra("PRODUCT_DETAIL", product)
            startActivity(intent)
        }
        // trong hàm setupSearchResultRecyclerView()
        rvSearchResult.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = searchAdapter // Tách dòng này ra}

        }
    }
    // === HÀM TẢI DỮ LIỆU ĐÃ SỬA LỖI ===
    private fun fetchAllProducts() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val querySnapshot = firestore.collection("products").get().await()
                // Duyệt an toàn và bỏ qua sản phẩm lỗi
                allProductsList = querySnapshot.documents.mapNotNull { document ->
                    try {
                        // Cố gắng chuyển đổi từng document sang Product object
                        document.toObject(Product::class.java)?.apply { id = document.id }
                    } catch (e: Exception) {
                        // Nếu có lỗi (ví dụ: price là String thay vì Number)
                        // In lỗi ra Logcat để biết sản phẩm nào bị sai dữ liệu
                        withContext(Dispatchers.Main) {
                            Log.e("SearchFragment", "Lỗi chuyển đổi sản phẩm ID: ${document.id}. Chi tiết: ${e.message}")
                        }
                        null // Bỏ qua sản phẩm lỗi này
                    }
                }

                withContext(Dispatchers.Main) {
                    Log.d("SearchFragment", "Tải thành công ${allProductsList.size} sản phẩm hợp lệ.")
                }
            } catch (e: Exception) {
                // Xử lý các lỗi nghiêm trọng hơn (mất mạng, sai tên collection,...)
                withContext(Dispatchers.Main) {
                    showToast("Lỗi tải danh sách sản phẩm: ${e.message}")
                    Log.e("SearchFragment", "Lỗi nghiêm trọng khi tải sản phẩm: ", e)
                }
            }
        }
    }

    // === HÀM TÌM KIẾM ĐÃ CÓ LOG ===
    private fun searchProducts(query: String) {
        val filteredList = allProductsList.filter { product ->
            product.name.contains(query, ignoreCase = true)
        }
        // In ra Logcat để kiểm tra kết quả lọc
        Log.d("SearchFragment", "Đã lọc với từ khóa '$query'. Tìm thấy: ${filteredList.size} sản phẩm.")
        searchAdapter.updateProducts(filteredList)
    }

    private fun setupCategoryRecyclerView(view: View) {
        val rvCategories = view.findViewById<RecyclerView>(R.id.rv_search_categories)
        rvCategories.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        val categoryList = listOf(
            Category("iPhone", R.drawable.ic_ip),
            Category("Samsung", R.drawable.icon_ss),
            Category("Xiaomi", R.drawable.ic_xiaomi),
            Category("Oppo", R.drawable.ic_oppo),
            Category("Vivo", R.drawable.ic_vivo),
            Category("Realme", R.drawable.ic_realme)
        )

        val categoryAdapter = CategoryAdapter(categoryList) { selectedCategory ->
            // Khi người dùng nhấn vào category, điền tên category vào ô tìm kiếm
            searchView.setQuery(selectedCategory.name, true)
        }
        rvCategories.adapter = categoryAdapter
    }

    private fun setupHistoryRecyclerView(view: View) {
        // Phần này bạn có thể tự phát triển thêm sau
        val btnClearHistory = view.findViewById<View>(R.id.btn_clear_history)
        btnClearHistory.setOnClickListener {
            showToast("Xóa lịch sử tìm kiếm")
        }
    }

    private fun showToast(message: String) {
        // Kiểm tra context trước khi hiển thị Toast để tránh crash
        if (isAdded && context != null) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }
}
