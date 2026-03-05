package com.example.projectphonebuy.adapter
import com.example.projectphonebuy.model.getCalculatedPrice
import android.graphics.Color // Thêm import cho Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projectphonebuy.databinding.CartProductItemBinding
import com.example.projectphonebuy.model.CartProduct
import java.text.DecimalFormat
import com.example.projectphonebuy.model.getCalculatedPrice


class CartProductAdapter : RecyclerView.Adapter<CartProductAdapter.CartProductViewHolder>() {

    inner class CartProductViewHolder(val binding: CartProductItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(cartProduct: CartProduct) {
            binding.apply {
                Glide.with(itemView).load(cartProduct.product.images.firstOrNull())
                    .into(imageCartProduct)
                tvProductCartName.text = cartProduct.product.name
                tvCartProductQuantity.text = cartProduct.quantity.toString()

                if (cartProduct.selectedColor != null) {
                    imageCartColor.visibility = View.VISIBLE
                    try {
                        // Dùng Color.parseColor để chuyển String thành Int
                        val colorInt = Color.parseColor(cartProduct.selectedColor)
                        // TÁCH RA THÀNH 2 DÒNG
                        imageCartColor.setBackgroundColor(colorInt)
                    } catch (e: Exception) {
                        // Nếu chuỗi màu không hợp lệ, ẩn view đi để tránh crash
                        imageCartColor.visibility = View.GONE
                    }
                } else {
                    imageCartColor.visibility = View.GONE
                }

                // Lấy giá cuối cùng (đã giảm giá nếu có)
                val price = cartProduct.product.getCalculatedPrice()

                // Định dạng giá tiền để hiển thị
                val formatter = DecimalFormat("#,###")
                tvProductCartPrice.text = "đ ${formatter.format(price)}"
            }
        }
    }

    private val diffCallback = object : DiffUtil.ItemCallback<CartProduct>() {
        override fun areItemsTheSame(oldItem: CartProduct, newItem: CartProduct): Boolean {
            return oldItem.product.id == newItem.product.id && oldItem.selectedColor == newItem.selectedColor
        }

        override fun areContentsTheSame(oldItem: CartProduct, newItem: CartProduct): Boolean {
            return oldItem == newItem
        }
    }

    val differ = AsyncListDiffer(this, diffCallback)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartProductViewHolder {
        return CartProductViewHolder(
            CartProductItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: CartProductViewHolder, position: Int) {
        val cartProduct = differ.currentList[position]
        holder.bind(cartProduct)

        holder.itemView.setOnClickListener {
            onProductClick?.invoke(cartProduct)
        }

        holder.binding.imagePlus.setOnClickListener {
            onPlusClick?.invoke(cartProduct)
        }

        holder.binding.imageMinus.setOnClickListener {
            onMinusClick?.invoke(cartProduct)
        }

        holder.binding.imageDelete.setOnClickListener {
            onDeleteClick?.invoke(cartProduct)
        }
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    var onProductClick: ((CartProduct) -> Unit)? = null
    var onPlusClick: ((CartProduct) -> Unit)? = null
    var onMinusClick: ((CartProduct) -> Unit)? = null
    var onDeleteClick: ((CartProduct) -> Unit)? = null
}
