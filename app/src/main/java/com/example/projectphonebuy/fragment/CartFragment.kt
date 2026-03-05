package com.example.projectphonebuy.fragment

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels

import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projectphonebuy.R
import com.example.projectphonebuy.adapter.CartProductAdapter
import com.example.projectphonebuy.databinding.FragmentCartBinding
import com.example.projectphonebuy.util.Resource
import com.example.projectphonebuy.viewmodel.CartViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.DecimalFormat

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private val viewModel by activityViewModels<CartViewModel>()
    private val cartAdapter by lazy { CartProductAdapter() }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupCartRecyclerView()
        observeCartProducts()
        observeTotalPrice()
        setupClickListeners()
    }

    private fun setupClickListeners() {
        cartAdapter.onPlusClick = { cartProduct ->
            viewModel.changeQuantity(cartProduct, CartViewModel.QuantityChange.INCREASE)
        }

        cartAdapter.onMinusClick = { cartProduct ->
            viewModel.changeQuantity(cartProduct, CartViewModel.QuantityChange.DECREASE)
        }

        cartAdapter.onDeleteClick = { cartProduct ->
            val builder = AlertDialog.Builder(requireContext())
            builder.setTitle("Xóa sản phẩm")
            builder.setMessage("Bạn có chắc muốn xóa '${cartProduct.product.name}' khỏi giỏ hàng?")
            builder.setPositiveButton("Xóa") { dialog, _ ->
                viewModel.deleteCartProduct(cartProduct)
                dialog.dismiss()
            }
            builder.setNegativeButton("Hủy") { dialog, _ ->
                dialog.dismiss()
            }
            builder.create().show()
        }

        binding.btnCheckout.setOnClickListener {
            val hasProducts = viewModel.cartProducts.value is Resource.Success &&
                    !viewModel.cartProducts.value.data.isNullOrEmpty()

            if (hasProducts) {
                findNavController().navigate(R.id.action_cartFragment_to_billingFragment)
            } else {
                Toast.makeText(requireContext(), "Giỏ hàng của bạn đang trống", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupCartRecyclerView() {
        binding.rvCart.apply {
            layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
            adapter = cartAdapter
        }
    }

    private fun observeCartProducts() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.cartProducts.collectLatest { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        binding.progressbarCart.visibility = View.VISIBLE
                    }
                    is Resource.Success -> {
                        binding.progressbarCart.visibility = View.GONE
                        if (resource.data.isNullOrEmpty()) {
                            showEmptyCart(true)
                        } else {
                            showEmptyCart(false)
                            cartAdapter.differ.submitList(resource.data)
                        }
                    }
                    is Resource.Error -> {
                        binding.progressbarCart.visibility = View.GONE
                        Toast.makeText(
                            requireContext(),
                            "Lỗi tải giỏ hàng: ${resource.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun observeTotalPrice() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.totalPrice.collectLatest { price ->
                val formatter = DecimalFormat("#,###")
                val formattedPrice = formatter.format(price)
                binding.tvTotalPrice.text = getString(R.string.total_price_format, formattedPrice)
            }
        }
    }

    private fun showEmptyCart(isEmpty: Boolean) {
        if (isEmpty) {
            binding.rvCart.visibility = View.GONE
            binding.layoutCart.visibility = View.GONE
            binding.layoutCartEmpty.visibility = View.VISIBLE
        } else {
            binding.rvCart.visibility = View.VISIBLE
            binding.layoutCart.visibility = View.VISIBLE
            binding.layoutCartEmpty.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
