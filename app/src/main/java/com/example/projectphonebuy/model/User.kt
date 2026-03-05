package com.example.projectphonebuy.model

data class User(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val imagePath: String = "",
    val role: String = "user" // Mặc định là user
)
    