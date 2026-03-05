package com.example.projectphonebuy.util // Hoặc package gốc của bạn

import android.content.Context
import android.content.SharedPreferences

class SearchHistoryManager(context: Context) {

    private val prefs: SharedPreferences
    private val PREFS_NAME = "search_history_prefs"
    private val HISTORY_KEY = "history"

    init {
        // Khởi tạo SharedPreferences
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Lấy danh sách lịch sử tìm kiếm.
     * @return List<String> danh sách các từ khóa đã tìm.
     */
    fun getSearchHistory(): List<String> {
        val historyString = prefs.getString(HISTORY_KEY, null)
        // Nếu chưa có lịch sử, trả về danh sách rỗng
        if (historyString.isNullOrEmpty()) {
            return emptyList()
        }
        // Tách chuỗi đã lưu thành một danh sách
        return historyString.split(",").filter { it.isNotBlank() }
    }

    /**
     * Thêm một từ khóa mới vào lịch sử.
     * @param query Từ khóa cần thêm.
     */
    fun addSearchQuery(query: String) {
        val currentHistory = getSearchHistory().toMutableList()

        // Xóa từ khóa nếu nó đã tồn tại để đưa lên đầu
        currentHistory.remove(query)
        // Thêm từ khóa mới vào đầu danh sách
        currentHistory.add(0, query)

        // Giới hạn lịch sử chỉ lưu 10 mục gần nhất
        val limitedHistory = if (currentHistory.size > 10) {
            currentHistory.subList(0, 10)
        } else {
            currentHistory
        }

        // Ghép danh sách thành một chuỗi duy nhất, ngăn cách bởi dấu phẩy
        val historyString = limitedHistory.joinToString(",")
        // Lưu chuỗi vào SharedPreferences
        prefs.edit().putString(HISTORY_KEY, historyString).apply()
    }

    /**
     * Xóa toàn bộ lịch sử tìm kiếm.
     */
    fun clearSearchHistory() {
        prefs.edit().remove(HISTORY_KEY).apply()
    }
}
