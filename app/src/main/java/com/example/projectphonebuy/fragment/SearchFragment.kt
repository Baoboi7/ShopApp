package com.example.projectphonebuy.fragment

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.projectphonebuy.R
import com.example.projectphonebuy.activity.ProductDetailActivity
import com.example.projectphonebuy.adapter.CategoryAdapter
import com.example.projectphonebuy.adapter.HistoryAdapter
import com.example.projectphonebuy.adapter.ProductAdapter
import com.example.projectphonebuy.model.Category
import com.example.projectphonebuy.model.Product
import com.example.projectphonebuy.util.SearchHistoryManager
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class SearchFragment : Fragment() {

    private val firestore by lazy { FirebaseFirestore.getInstance() }
    private var allProductsList = listOf<Product>()

    // --- Views ---
    private lateinit var scrollView: View
    private lateinit var rvSearchResult: RecyclerView
    private lateinit var searchView: SearchView
    private lateinit var searchAdapter: ProductAdapter

    // --- History Components ---
    private lateinit var historyManager: SearchHistoryManager
    private lateinit var historyAdapter: HistoryAdapter
    private lateinit var rvHistory: RecyclerView
    private lateinit var layoutHistory: View

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_search, container, false)

        // Ánh xạ các View từ layout mới của bạn
        scrollView = view.findViewById(R.id.scroll_view)
        rvSearchResult = view.findViewById(R.id.rv_search_result)
        searchView = view.findViewById(R.id.search_view)
        layoutHistory = view.findViewById(R.id.layout_history)
        rvHistory = view.findViewById(R.id.rv_search_history)

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Khởi tạo historyManager
        historyManager = SearchHistoryManager(requireContext())

        // Thiết lập các thành phần giao diện
        setupSearchView()
        setupCategoryRecyclerView(view)
        setupHistory() // Hàm mới thay cho setupHistoryRecyclerView
        setupSearchResultRecyclerView()


        fetchAllProducts()
    }

    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                searchView.clearFocus()
                if (!query.isNullOrBlank()) {
                    historyManager.addSearchQuery(query)
                    updateHistoryList()
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                val query = newText?.trim() ?: ""
                if (query.isNotEmpty()) {
                    // Nếu có từ khóa, ẩn ScrollView và hiện RecyclerView kết quả
                    scrollView.visibility = View.GONE
                    rvSearchResult.visibility = View.VISIBLE
                    searchProducts(query)
                } else {
                    scrollView.visibility = View.VISIBLE
                    rvSearchResult.visibility = View.GONE
                }
                return true
            }
        })
    }

    private fun setupHistory() {
        // Khởi tạo HistoryAdapter
        historyAdapter = HistoryAdapter(emptyList()) { selectedQuery ->
            searchView.setQuery(selectedQuery, true)
        }
        rvHistory.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = historyAdapter
        }


        updateHistoryList()

        val btnClearHistory = view?.findViewById<ImageView>(R.id.btn_clear_history)
        btnClearHistory?.setOnClickListener {
            historyManager.clearSearchHistory()
            updateHistoryList()
            showToast("Đã xóa lịch sử tìm kiếm")
        }
    }


    private fun updateHistoryList() {
        val history = historyManager.getSearchHistory()
        historyAdapter.updateHistory(history)

        layoutHistory.visibility = if (history.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun setupSearchResultRecyclerView() {
        searchAdapter = ProductAdapter(emptyList()) { product ->
            val intent = Intent(requireContext(), ProductDetailActivity::class.java)
            intent.putExtra("PRODUCT_DATA", product)
            startActivity(intent)
        }
        rvSearchResult.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = searchAdapter
        }
    }

    private fun fetchAllProducts() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val querySnapshot = firestore.collection("products").get().await()
                allProductsList = querySnapshot.documents.mapNotNull { document ->
                    try {
                        document.toObject(Product::class.java)?.apply { id = document.id }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            Log.e("SearchFragment", "Lỗi chuyển đổi sản phẩm ID: ${document.id}. Chi tiết: ${e.message}")
                        }
                        null
                    }
                }
                withContext(Dispatchers.Main) {
                    Log.d("SearchFragment", "Tải thành công ${allProductsList.size} sản phẩm hợp lệ.")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    showToast("Lỗi tải danh sách sản phẩm: ${e.message}")
                    Log.e("SearchFragment", "Lỗi nghiêm trọng khi tải sản phẩm: ", e)
                }
            }
        }
    }

    private fun searchProducts(query: String) {

        val normalizedQuery = query.replace("\\s".toRegex(), "").lowercase()
        val filteredList = allProductsList.filter { product ->
            val normalizedProductName = product.name.replace("\\s".toRegex(), "").lowercase()
            normalizedProductName.contains(normalizedQuery)
        }
        Log.d("SearchFragment", "Đã lọc với từ khóa '$query'. Tìm thấy: ${filteredList.size} sản phẩm.")
        searchAdapter.updateProducts(filteredList)
    }

    private fun setupCategoryRecyclerView(view: View) {
        val rvCategories = view.findViewById<RecyclerView>(R.id.rv_search_categories)
        rvCategories.layoutManager = GridLayoutManager(context, 4)

        val categoryList = listOf(
            Category("iPhone", R.drawable.ic_ip),
            Category("Samsung", R.drawable.icon_ss),
            Category("Xiaomi", R.drawable.ic_xiaomi),
            Category("Oppo", R.drawable.ic_oppo),
            // Thêm các category khác nếu cần
            Category("Vivo", R.drawable.ic_vivo),
            Category("Realme", R.drawable.ic_realme)
        )

        val categoryAdapter = CategoryAdapter(categoryList) { selectedCategory ->
            searchView.setQuery(selectedCategory.name, true)
        }
        rvCategories.adapter = categoryAdapter
    }

    private fun showToast(message: String) {
        if (isAdded && context != null) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }
}
