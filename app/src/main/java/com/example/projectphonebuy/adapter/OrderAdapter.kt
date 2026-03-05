package com.example.projectphonebuy.adapter

import android.graphics.Color // <-- Sửa 1: Đảm bảo import ĐÚNG thư viện Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projectphonebuy.databinding.OrderItemBinding
import com.example.projectphonebuy.model.Order
import java.text.NumberFormat
import java.util.Locale

// Sửa 2: Đổi tên class cho khớp với tên file
class OrderAdapter : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    // Sửa 3: Sửa tham chiếu đến ViewHolder bên trong
    inner class OrderViewHolder(val binding: OrderItemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(order: Order) {
            binding.apply {
                tvOrderId.text = "Đơn hàng #${order.orderId.takeLast(6)}"
                tvOrderDate.text = "Ngày đặt: ${order.date}"
                tvOrderStatus.text = order.orderStatus
                when (order.orderStatus) {
                    // Sửa 4: Sử dụng đúng hàm parseColor
                    "Đang xử lý" -> tvOrderStatus.setTextColor(Color.parseColor("#FF9800"))
                    "Đang giao" -> tvOrderStatus.setTextColor(Color.parseColor("#2196F3"))
                    "Đã giao" -> tvOrderStatus.setTextColor(Color.parseColor("#4CAF50"))
                    "Đã hủy" -> tvOrderStatus.setTextColor(Color.parseColor("#F44336"))
                    else -> tvOrderStatus.setTextColor(Color.GRAY)
                }
                val firstProduct = order.products.firstOrNull()
                if (firstProduct != null) {
                    Glide.with(itemView).load(firstProduct.product.images.firstOrNull()).into(ivOrderProductImage)
                    tvOrderProductName.text = firstProduct.product.name
                    if (order.products.size > 1) {
                        tvOrderMoreProducts.visibility = View.VISIBLE
                        val remainingCount = order.products.size - 1
                        tvOrderMoreProducts.text = "và $remainingCount sản phẩm khác"
                    } else {
                        tvOrderMoreProducts.visibility = View.GONE
                    }
                }
                val locale = Locale("vi", "VN")
                val currencyFormat = NumberFormat.getCurrencyInstance(locale)
                tvOrderTotalPrice.text = currencyFormat.format(order.totalPrice)
            }
        }
    }

    private val diffCallback = object : DiffUtil.ItemCallback<Order>() {
        override fun areItemsTheSame(oldItem: Order, newItem: Order): Boolean {
            return oldItem.orderId == newItem.orderId
        }
        override fun areContentsTheSame(oldItem: Order, newItem: Order): Boolean {
            return oldItem == newItem
        }
    }

    val differ = AsyncListDiffer(this, diffCallback)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        return OrderViewHolder(
            OrderItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = differ.currentList[position]
        holder.bind(order)
        holder.itemView.setOnClickListener {
            onItemClick?.invoke(order)
        }
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    var onItemClick: ((Order) -> Unit)? = null
}
