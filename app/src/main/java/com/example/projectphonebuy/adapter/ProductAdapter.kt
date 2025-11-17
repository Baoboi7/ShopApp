package com.example.projectphonebuy.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projectphonebuy.databinding.ItemProductBinding
import com.example.projectphonebuy.model.Product
import java.text.DecimalFormat

class ProductAdapter(private var products: List<Product>, private val onClick: (Product) -> Unit) :
    RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    inner class ProductViewHolder(val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root)

    // Hàm này để cập nhật danh sách sản phẩm từ Fragment
    fun updateProducts(newProducts: List<Product>) {
        this.products = newProducts
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        // Sử dụng "products" thay vì "productList" không tồn tại
        val product = products[position]

        // Gán tên sản phẩm
        holder.binding.tvProductName.text = product.name

        // Load ảnh đầu tiên trong danh sách ảnh
        if (product.images.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(product.images[0])
                .into(holder.binding.imgProduct)
        }

        // --- ĐỊNH DẠNG LẠI GIÁ TIỀN ---
        // 1. Tạo một đối tượng định dạng số
        val formatter = DecimalFormat("#,###")
        // 2. Định dạng giá trị price (kiểu Double)
        val formattedPrice = formatter.format(product.price)
        // 3. Gán chuỗi đã định dạng vào TextView
        holder.binding.tvProductPrice.text = "$formattedPrice đ"
        // ---------------------------------

        // Xử lý sự kiện click, sử dụng "onClick" đã khai báo
        holder.itemView.setOnClickListener {
            onClick(product)
        }
    }

    override fun getItemCount(): Int = products.size
}
