package com.example.projectphonebuy.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projectphonebuy.databinding.BillingProductItemBinding
import com.example.projectphonebuy.model.CartProduct
import java.text.DecimalFormat
import com.example.projectphonebuy.model.getCalculatedPrice

class  BillingProductsAdapter : RecyclerView.Adapter<BillingProductsAdapter.BillingProductsViewHolder>() {

    inner class BillingProductsViewHolder(val binding: BillingProductItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(cartProduct: CartProduct) {
            binding.apply {
                Glide.with(itemView).load(cartProduct.product.images.firstOrNull())
                    .into(imageCartProduct)
                tvProductCartName.text = cartProduct.product.name
                tvProductCartQuantity.text = cartProduct.quantity.toString()

                // ================== SỬA LỖI Ở ĐÂY ==================
                // 1. Chỉ cần dùng newPrice, vì nó đã xử lý tất cả các trường hợp
                val finalPrice = cartProduct.product.getCalculatedPrice()
                val totalPricePerProduct = finalPrice * cartProduct.quantity

                // 2. Định dạng giá tiền để hiển thị
                val formatter = DecimalFormat("#,###")
                tvProductCartPrice.text = "đ ${formatter.format(totalPricePerProduct)}"
                // ===================================================
            }
        }
    }

    private val diffUtil = object : DiffUtil.ItemCallback<CartProduct>() {
        override fun areItemsTheSame(oldItem: CartProduct, newItem: CartProduct): Boolean {
            return oldItem.product.id == newItem.product.id && oldItem.selectedColor == newItem.selectedColor
        }

        override fun areContentsTheSame(oldItem: CartProduct, newItem: CartProduct): Boolean {
            return oldItem == newItem
        }
    }

    val differ = AsyncListDiffer(this, diffUtil)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BillingProductsViewHolder {
        return BillingProductsViewHolder(
            BillingProductItemBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: BillingProductsViewHolder, position: Int) {
        holder.bind(differ.currentList[position])
    }

    override fun getItemCount() = differ.currentList.size
}
