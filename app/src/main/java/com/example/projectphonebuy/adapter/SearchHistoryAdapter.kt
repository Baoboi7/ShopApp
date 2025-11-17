package com.example.projectphonebuy.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.projectphonebuy.R

class SearchHistoryAdapter(private val historyList: List<String>) :
    RecyclerView.Adapter<SearchHistoryAdapter.HistoryViewHolder>() {


    class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val keywordText: TextView = itemView.findViewById(R.id.tv_history_keyword)
        val removeButton: ImageView = itemView.findViewById(R.id.btn_remove_one_history)
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_history, parent, false)
        return HistoryViewHolder(view)
    }


    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val keyword = historyList[position]
        holder.keywordText.text = keyword


        holder.itemView.setOnClickListener {
            Toast.makeText(
                holder.itemView.context,
                "Tìm kiếm lại với từ khóa: $keyword",
                Toast.LENGTH_SHORT
            ).show()

        }


        holder.removeButton.setOnClickListener {
            Toast.makeText(
                holder.itemView.context,
                "Xóa từ khóa: $keyword",
                Toast.LENGTH_SHORT
            ).show()

        }
    }

    override fun getItemCount(): Int {
        return historyList.size
    }
}
