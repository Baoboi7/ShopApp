package com.example.projectphonebuy.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
// Dòng import HomeFragment còn thiếu
import com.example.projectphonebuy.fragment.HomeFragment
import com.example.projectphonebuy.fragment.NotifFragment
import com.example.projectphonebuy.fragment.OrderFragment
import com.example.projectphonebuy.fragment.ProfileFragment
import com.example.projectphonebuy.fragment.SearchFragment
import com.example.projectphonebuy.R
import com.example.projectphonebuy.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            // SỬA LẠI: Bỏ phần đuôi .kt khi gọi Fragment
            replaceFragment(HomeFragment())
        }

        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                // SỬA LẠI: Bỏ phần đuôi .kt khi gọi Fragment
                R.id.nav_home -> replaceFragment(HomeFragment())
                R.id.nav_category -> replaceFragment(SearchFragment())
                R.id.nav_order -> replaceFragment(OrderFragment())
                R.id.nav_notify -> replaceFragment(NotifFragment())
                R.id.nav_profile -> replaceFragment(ProfileFragment())
            }
            true
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
