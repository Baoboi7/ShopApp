package com.example.projectphonebuy.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController // THÊM DÒNG NÀY
import com.example.projectphonebuy.R
import com.example.projectphonebuy.activity.LoginActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class ProfileFragment : Fragment() {

    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = Firebase.auth
        loadUserProfile(view)
        setupClickListeners(view)
    }

    private fun loadUserProfile(view: View) {
        val tvUserName = view.findViewById<TextView>(R.id.tvUserName)
        val tvUserEmail = view.findViewById<TextView>(R.id.tvUserEmail)

        val currentUser = auth.currentUser
        if (currentUser != null) {
            val name = currentUser.displayName?.takeIf { it.isNotBlank() }
                ?: currentUser.email?.split('@')?.firstOrNull()
            tvUserName.text = name ?: "Người dùng"
            tvUserEmail.text = currentUser.email
        } else {
            goToLoginActivity()
        }
    }

    private fun setupClickListeners(view: View) {
        val profileHeader = view.findViewById<LinearLayout>(R.id.profile_header)
        profileHeader.setOnClickListener {
            showToast("Chuyển đến trang Chỉnh sửa hồ sơ")
        }

        // SỬA Ở ĐÂY: Thay đổi hành động của nút "Xem tất cả"
        val viewAllOrders = view.findViewById<TextView>(R.id.tv_view_all_orders)
        viewAllOrders.setOnClickListener {
            // Chuyển từ hiển thị Toast sang điều hướng đến màn hình OrderFragment
            findNavController().navigate(R.id.action_profileFragment_to_orderFragment)
        }

        val orderStatusShipping = view.findViewById<TextView>(R.id.order_status_shipping)
        orderStatusShipping.setOnClickListener {
            showToast("Xem đơn hàng đang giao")
        }

        val orderStatusDelivered = view.findViewById<TextView>(R.id.order_status_delivered)
        orderStatusDelivered.setOnClickListener {
            showToast("Xem đơn hàng đã giao")
        }

        val orderStatusCancelled = view.findViewById<TextView>(R.id.order_status_cancelled)
        orderStatusCancelled.setOnClickListener {
            showToast("Xem đơn hàng đã hủy")
        }

        val menuWallet = view.findViewById<LinearLayout>(R.id.menu_wallet)
        menuWallet.setOnClickListener {
            showToast("Mở ví của bạn")
        }

        val menuCards = view.findViewById<LinearLayout>(R.id.menu_cards)
        menuCards.setOnClickListener {
            showToast("Quản lý thẻ")
        }

        val menuVouchers = view.findViewById<LinearLayout>(R.id.menu_vouchers)
        menuVouchers.setOnClickListener {
            showToast("Xem mã giảm giá")
        }

        val menuAddress = view.findViewById<LinearLayout>(R.id.menu_address)
        menuAddress.setOnClickListener {
            showToast("Quản lý địa chỉ")
        }

        val menuHelpCenter = view.findViewById<LinearLayout>(R.id.menu_help_center)
        menuHelpCenter.setOnClickListener {
            showToast("Mở trung tâm trợ giúp")
        }

        val menuSettings = view.findViewById<LinearLayout>(R.id.menu_info)
        menuSettings.setOnClickListener {
            showToast("Mở giới thiệu ứng dụng")
        }

        val menuLogout = view.findViewById<LinearLayout>(R.id.menu_logout)
        menuLogout.setOnClickListener {
            auth.signOut()
            showToast("Đã đăng xuất")
            goToLoginActivity()
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    private fun goToLoginActivity() {
        activity?.let {
            val intent = Intent(it, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            it.finish()
        }
    }
}
