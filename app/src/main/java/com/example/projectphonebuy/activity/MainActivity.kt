// Dán toàn bộ vào MainActivity.kt
package com.example.projectphonebuy.activity

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.projectphonebuy.R
import com.example.projectphonebuy.databinding.ActivityMainBinding
import com.example.projectphonebuy.model.CartProduct // << QUAN TRỌNG: Đảm bảo đã import
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController
        binding.bottomNavigation.setupWithNavController(navController)

        // Xử lý intent ngay khi Activity được tạo
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Cập nhật intent mới và xử lý nó
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {
        // Kiểm tra xem có đúng tín hiệu không
        if (intent.getStringExtra("ACTION") == "GO_TO_BILLING") {
            val cartProduct = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("CART_PRODUCT", CartProduct::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("CART_PRODUCT")
            }

            if (cartProduct != null) {
                // Tạo bundle để gửi cho BillingFragment
                val bundle = Bundle().apply {
                    // Bạn cần một cờ để BillingFragment biết đây là luồng "Mua Ngay"
                    putString("SOURCE", "BUY_NOW")
                    // Gửi đi cả đối tượng CartProduct
                    putParcelable("PRODUCT_TO_BUY", cartProduct)
                }

                // Dùng coroutine để đảm bảo NavController đã sẵn sàng 100%
                lifecycleScope.launch {
                    delay(50) // Thêm một độ trễ nhỏ để đảm bảo an toàn tuyệt đối
                    navController.navigate(R.id.billingFragment, bundle)
                }

                // Xóa action đi để không bị gọi lại vô tình
                intent.removeExtra("ACTION")
            }
        }
    }
}
