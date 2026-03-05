// File: BillingActivity.kt
package com.example.projectphonebuy.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.projectphonebuy.R
import com.example.projectphonebuy.databinding.ActivityBillingBinding
import com.example.projectphonebuy.fragment.BillingFragment

class BillingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBillingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBillingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Lấy dữ liệu từ ProductDetailActivity gửi sang
        val bundle = intent.extras

        // Tạo một thể hiện của BillingFragment và đưa bundle vào cho nó
        val billingFragment = BillingFragment()
        billingFragment.arguments = bundle

        // Dùng FragmentManager để hiển thị BillingFragment
        supportFragmentManager.beginTransaction()
            .replace(R.id.billing_fragment_container, billingFragment)
            .commit()
    }
}
    