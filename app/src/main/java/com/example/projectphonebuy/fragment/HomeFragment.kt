package com.example.projectphonebuy.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projectphonebuy.R
import com.example.projectphonebuy.activity.ProductDetailActivity
import com.example.projectphonebuy.adapter.BannerAdapter
import com.example.projectphonebuy.adapter.CategoryAdapter
import com.example.projectphonebuy.adapter.ProductAdapter
import com.example.projectphonebuy.databinding.FragmentHomeBinding
import com.example.projectphonebuy.model.Category
import com.example.projectphonebuy.model.Product
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
// KHÔNG CẦN DÒNG IMPORT "IndicatorAttachListener" NỮA

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var productAdapter: ProductAdapter
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var bannerAdapter: BannerAdapter
    private var allProducts = listOf<Product>()
    private val db = Firebase.firestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBannerSlider()
        setupCategoryRecyclerView()
        setupProductRecyclerView()
        fetchProductsFromFirebase()
    }

    private fun setupBannerSlider() {
        val bannerImages = listOf(
            R.drawable.banner1,
            R.drawable.banner2,
            R.drawable.banner3
        )
        bannerAdapter = BannerAdapter(bannerImages)
        binding.viewPagerBanner.adapter = bannerAdapter

        // SỬA LẠI THÀNH DÒNG NÀY: Dùng setViewPager là cách đúng và đơn giản nhất
        binding.circleIndicator.setViewPager(binding.viewPagerBanner)
    }

    private fun setupCategoryRecyclerView() {
        val categoryList = listOf(
            Category("Tất cả", R.drawable.ic_all_categories),
            Category("Apple", R.drawable.ic_ip),
            Category("Samsung", R.drawable.icon_ss),
            Category("Xiaomi", R.drawable.ic_xiaomi),
            Category("Oppo", R.drawable.ic_oppo),
            Category("Vivo", R.drawable.ic_vivo),
            Category("Realme", R.drawable.ic_realme)
        )

        categoryAdapter = CategoryAdapter(categoryList) { selectedCategory ->
            filterProductsByCategory(selectedCategory.name)
        }

        binding.rvCategory.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = categoryAdapter
        }
    }

    private fun setupProductRecyclerView() {
        productAdapter = ProductAdapter(emptyList()) { product ->
            val intent = Intent(activity, ProductDetailActivity::class.java).apply {
                putExtra("PRODUCT_DATA", product)
            }
            startActivity(intent)
        }
        binding.rvProducts.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = productAdapter
            isNestedScrollingEnabled = false
        }
    }

    private fun fetchProductsFromFirebase() {
        binding.progressBar.visibility = View.VISIBLE
        db.collection("products").get()
            .addOnSuccessListener { result ->
                allProducts = result.documents.mapNotNull { document ->
                    document.toObject(Product::class.java)?.apply { id = document.id }
                }
                filterProductsByCategory("Tất cả")
                binding.progressBar.visibility = View.GONE
            }
            .addOnFailureListener { exception ->
                binding.progressBar.visibility = View.GONE
                Toast.makeText(context, "Lỗi: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun filterProductsByCategory(categoryName: String) {
        val filteredList = if (categoryName == "Tất cả") {
            allProducts
        } else {
            allProducts.filter { it.category.equals(categoryName, ignoreCase = true) }
        }
        productAdapter.updateProducts(filteredList)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
