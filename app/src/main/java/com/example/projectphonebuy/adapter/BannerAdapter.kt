package com.example.projectphonebuy.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.projectphonebuy.R

// Đổi tên biến `images` thành`imageIds` cho rõ nghĩa hơn
class BannerAdapter(private val imageIds: List<Int>) :
    RecyclerView.Adapter<BannerAdapter.BannerViewHolder>() {

    // 1. SỬA ĐỔI: ViewHolder giờ đây chỉ cần chứa trực tiếp ImageView là đủ, không cần itemView
    inner class BannerViewHolder(val imageView: ImageView) : RecyclerView.ViewHolder(imageView)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerViewHolder {
        // 2. SỬA ĐỔI: Inflate đúng layout 'item_banner_image.xml'
        val imageView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_banner, parent, false) as ImageView
        return BannerViewHolder(imageView)
    }

    override fun onBindViewHolder(holder: BannerViewHolder, position: Int) {
        // 3. SỬA ĐỔI: Gán ảnh trực tiếp vào imageView của holder
        holder.imageView.setImageResource(imageIds[position])
    }

    override fun getItemCount(): Int {
        return imageIds.size
    }
}
