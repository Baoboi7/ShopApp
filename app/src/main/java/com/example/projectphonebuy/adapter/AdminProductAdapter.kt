package com.example.projectphonebuy.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projectphonebuy.databinding.ItemAdminProductBinding
import com.example.projectphonebuy.model.Product
import com.example.projectphonebuy.model.getCalculatedPrice // Import hàm tính giá
import java.text.DecimalFormat

class AdminProductAdapter : RecyclerView.Adapter<AdminProductAdapter.AdminProductViewHolder>() {

    // 1. Định nghĩa ViewHolder
    inner class AdminProductViewHolder(val binding: ItemAdminProductBinding) :
        RecyclerView.ViewHolder(binding.root) {

        // Hàm bind dữ liệu vào view
        fun bind(product: Product) {
            binding.apply {
                // Tải ảnh đầu tiên từ danh sách images
                Glide.with(itemView).load(product.images.firstOrNull()).into(imgProduct)
                tvProductName.text = product.name

                // Định dạng giá tiền cho đẹp
                val formatter = DecimalFormat("#,###")
                val formattedPrice = formatter.format(product.getCalculatedPrice())
                tvProductPrice.text = "$formattedPrice VNĐ"
            }
        }
    }

    // 2. Thiết lập DiffUtil để RecyclerView cập nhật hiệu quả
    private val diffCallback = object : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem
        }
    }

    // 3. Khởi tạo AsyncListDiffer
    val differ = AsyncListDiffer(this, diffCallback)

    // === HÀM QUAN TRỌNG ĐỂ CẬP NHẬT DỮ LIỆU TỪ ACTIVITY ===
    fun updateProducts(newProducts: List<Product>) {
        differ.submitList(newProducts)
    }
    // ========================================================

    // 4. Các hàm override bắt buộc của Adapter
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminProductViewHolder {
        return AdminProductViewHolder(
            ItemAdminProductBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    override fun onBindViewHolder(holder: AdminProductViewHolder, position: Int) {
        val product = differ.currentList[position]
        holder.bind(product)

        // Thiết lập sự kiện click cho nút Sửa (Edit)
        holder.binding.iconEdit.setOnClickListener {
            onEditClick?.invoke(product)
        }

        // Thiết lập sự kiện click cho nút Xóa (Delete)
        holder.binding.iconDelete.setOnClickListener {
            onDeleteClick?.invoke(product)
        }
    }

    // 5. Khai báo các lambda để xử lý sự kiện click từ Activity
    var onEditClick: ((Product) -> Unit)? = null
    var onDeleteClick: ((Product) -> Unit)? = null
}
