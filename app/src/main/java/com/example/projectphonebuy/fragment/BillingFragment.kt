package com.example.projectphonebuy.fragment

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
// import com.bumptech.glide.Glide // <-- KHÔNG CẦN NỮA
import com.example.projectphonebuy.R
import com.example.projectphonebuy.adapter.BillingProductsAdapter
import com.example.projectphonebuy.databinding.FragmentBillingBinding
import com.example.projectphonebuy.model.Address
import com.example.projectphonebuy.util.Resource
import com.example.projectphonebuy.viewmodel.BillingViewModel
import com.example.projectphonebuy.viewmodel.factory.BillingViewModelFactory
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.DecimalFormat

class BillingFragment : Fragment() {

    private var _binding: FragmentBillingBinding? = null
    private val binding get() = _binding!!

    private val billingViewModel: BillingViewModel by viewModels {
        BillingViewModelFactory(FirebaseFirestore.getInstance(), FirebaseAuth.getInstance())
    }

    private val billingAdapter by lazy { BillingProductsAdapter() }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBillingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupBillingProductsRv()
        observeCartProducts()
        observeTotalPrice()
        observeOrderState()

        setupPaymentMethodListener()

        binding.toolbarBilling.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.btnPlaceOrder.setOnClickListener { handlePlaceOrderClick() }
    }

    private fun setupPaymentMethodListener() {

        binding.ivQrCode.setImageResource(R.drawable.my_qr_code)

        binding.rgPaymentMethods.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rb_bank) {
                binding.qrCodeContainer.visibility = View.VISIBLE
            } else {
                binding.qrCodeContainer.visibility = View.GONE
            }
        }
    }


    private fun handlePlaceOrderClick(){
        val fullName = binding.edFullName.text.toString().trim()
        val address = binding.edAddress.text.toString().trim()
        val phone = binding.edPhone.text.toString().trim()

        // Lấy phương thức thanh toán
        val selectedPaymentMethodId = binding.rgPaymentMethods.checkedRadioButtonId
        if (selectedPaymentMethodId == -1) {
            Toast.makeText(requireContext(), "Vui lòng chọn phương thức thanh toán", Toast.LENGTH_SHORT).show()
            return
        }
        val paymentMethod = view?.findViewById<RadioButton>(selectedPaymentMethodId)?.text.toString()

        if (fullName.isEmpty() || address.isEmpty() || phone.isEmpty()) {
            Toast.makeText(requireContext(), "Vui lòng nhập đầy đủ thông tin giao hàng", Toast.LENGTH_SHORT).show()
            return
        }

        val userAddress = Address(
            addressTitle = "Nhà riêng",
            fullName = fullName,
            street = address,
            phone = phone,
            city = "TP.HCM",
            state = "Việt Nam"
        )
        // Truyền thêm phương thức thanh toán vào dialog
        showConfirmationDialog(userAddress, paymentMethod)
    }

    private fun showConfirmationDialog(address: Address, paymentMethod: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Xác nhận đặt hàng")
            .setMessage("Bạn có chắc chắn muốn đặt đơn hàng này không?")
            .setPositiveButton("Xác nhận") { dialog, _ ->
                // Gọi hàm placeOrder với đầy đủ thông tin
                billingViewModel.placeOrder(address, paymentMethod)
                dialog.dismiss()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun observeOrderState() {
        lifecycleScope.launch {
            billingViewModel.order.collectLatest {
                when (it) {
                    is Resource.Loading -> {
                        binding.btnPlaceOrder.isEnabled = false // Vô hiệu hóa nút
                    }
                    is Resource.Success -> {
                        binding.btnPlaceOrder.isEnabled = true
                        Snackbar.make(requireView(), "Bạn đã đặt hàng thành công!", Snackbar.LENGTH_LONG).show()
                        findNavController().navigate(R.id.action_billingFragment_to_homeFragment)
                    }
                    is Resource.Error -> {
                        binding.btnPlaceOrder.isEnabled = true
                        Toast.makeText(requireContext(), "Lỗi: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun setupBillingProductsRv() {
        binding.rvProducts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = billingAdapter
        }
    }

    private fun observeCartProducts() {
        lifecycleScope.launch {
            billingViewModel.cartProducts.collectLatest {
                when (it) {
                    is Resource.Loading -> { }
                    is Resource.Success -> {
                        billingAdapter.differ.submitList(it.data)
                    }
                    is Resource.Error -> {
                        Toast.makeText(requireContext(), "Lỗi: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun observeTotalPrice() {
        lifecycleScope.launch {
            billingViewModel.totalPrice.collectLatest { price ->
                price?.let {
                    val formatter = DecimalFormat("#,###")
                    binding.tvTotalPrice.text = "Tổng cộng: ${formatter.format(it)} đ"
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
