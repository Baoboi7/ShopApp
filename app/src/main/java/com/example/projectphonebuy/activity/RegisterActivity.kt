package com.example.projectphonebuy.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projectphonebuy.R
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore // Thêm biến firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // Khởi tạo auth và firestore
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // Lấy ID từ layout XML
        val etName = findViewById<TextInputEditText>(R.id.etName)
        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val tvSwitchToLogin = findViewById<TextView>(R.id.tvSwitchToLogin)

        btnRegister.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            // Kiểm tra thông tin đầu vào
            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "Mật khẩu phải có ít nhất 6 ký tự", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Bắt đầu tạo tài khoản trên Firebase Authentication
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        // Nếu tạo tài khoản thành công, gọi hàm để lưu dữ liệu vào Firestore
                        storeUserData(name, email)
                    } else {
                        // Nếu thất bại, hiển thị lỗi
                        val errorMessage = task.exception?.message ?: "Đã xảy ra lỗi không xác định."
                        Toast.makeText(baseContext, "Đăng ký thất bại: $errorMessage", Toast.LENGTH_LONG).show()
                    }
                }
        }

        tvSwitchToLogin.setOnClickListener {
            // Quay lại màn hình đăng nhập
            finish()
        }
    }

    /**
     * Hàm này được gọi sau khi tạo tài khoản thành công trên Authentication.
     * Nhiệm vụ: Lưu thông tin bổ sung (tên, email, vai trò) vào Cloud Firestore.
     */
    private fun storeUserData(name: String, email: String) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            // Tạo một đối tượng người dùng với vai trò là "customer"
            val user = hashMapOf(
                "name" to name,
                "email" to email,
                "role" to "customer" // <-- DÒNG QUAN TRỌNG NHẤT, GÁN VAI TRÒ MẶC ĐỊNH
            )

            // Lưu vào collection "users" với ID là UID của người dùng
            firestore.collection("users").document(currentUser.uid).set(user)
                .addOnSuccessListener {
                    // Sau khi lưu thành công, thông báo và chuyển về trang Login
                    Toast.makeText(this, "Đăng ký thành công! Vui lòng đăng nhập.", Toast.LENGTH_LONG).show()
                    finish() // Đóng RegisterActivity và quay lại LoginActivity
                }
                .addOnFailureListener { e ->
                    // Xử lý lỗi nếu không lưu được vào Firestore
                    Toast.makeText(this, "Lỗi khi lưu dữ liệu: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}
