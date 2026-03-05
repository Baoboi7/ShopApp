package com.example.projectphonebuy.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.projectphonebuy.R

class HistoryAdapter(
    private var historyList: List<String>,
    private val onItemClick: (String) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    inner class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // Sửa lại ID cho đúng
        val historyText: TextView = itemView.findViewById(R.id.tv_history_keyword)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        // Sửa lại tên file layout cho đúng
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val query = historyList[position]
        holder.historyText.text = query
        holder.itemView.setOnClickListener {
            onItemClick(query)
        }
    }

    override fun getItemCount(): Int = historyList.size

    fun updateHistory(newHistory: List<String>) {
        this.historyList = newHistory
        notifyDataSetChanged()
    }
}
