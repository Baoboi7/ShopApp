package com.example.projectphonebuy.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projectphonebuy.adapter.OrderAdapter
import com.example.projectphonebuy.databinding.FragmentOrderBinding
import com.example.projectphonebuy.util.Resource
import com.example.projectphonebuy.viewmodel.OrderViewModel
import com.example.projectphonebuy.viewmodel.factory.OrderViewModelFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class OrderFragment : Fragment() {

    private var _binding: FragmentOrderBinding? = null
    private val binding get() = _binding!!

    // Khởi tạo ViewModel bằng Factory
    private val viewModel: OrderViewModel by viewModels {
        OrderViewModelFactory(FirebaseFirestore.getInstance(), FirebaseAuth.getInstance())
    }

    // Khởi tạo Adapter
    private val ordersAdapter by lazy { OrderAdapter() }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupOrdersRv()
        observeOrders()
        setupClickListeners()

        // =======================================================
        // === THAY ĐỔI CHÍNH NẰM Ở ĐÂY ===
        // =======================================================
        ordersAdapter.onItemClick = { order ->
            // Thực hiện điều hướng
        }
    }

    // === HÀM CÀI ĐẶT CÁC SỰ KIỆN CLICK ===
    private fun setupClickListeners() {
        binding.imageCloseOrders.setOnClickListener {
            // Hàm này sẽ tự động quay lại màn hình trước đó
            findNavController().navigateUp()
        }
    }

    private fun setupOrdersRv() {
        binding.rvAllOrders.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
            adapter = ordersAdapter
        }
    }

    private fun observeOrders() {
        lifecycleScope.launch {
            viewModel.allOrders.collectLatest {
                when (it) {
                    is Resource.Loading -> {
                        binding.progressbarAllOrders.visibility = View.VISIBLE
                    }
                    is Resource.Success -> {
                        binding.progressbarAllOrders.visibility = View.GONE
                        if (it.data.isNullOrEmpty()) {
                            // Hiển thị giao diện "không có đơn hàng"
                            binding.layoutOrdersEmpty.visibility = View.VISIBLE
                            binding.rvAllOrders.visibility = View.GONE
                        } else {
                            // Hiển thị danh sách đơn hàng
                            binding.layoutOrdersEmpty.visibility = View.GONE
                            binding.rvAllOrders.visibility = View.VISIBLE
                            ordersAdapter.differ.submitList(it.data)
                        }
                    }
                    is Resource.Error -> {
                        binding.progressbarAllOrders.visibility = View.GONE
                        Toast.makeText(requireContext(), "Lỗi: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
                    else -> Unit
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
