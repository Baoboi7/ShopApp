package com.example.projectphonebuy.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.projectphonebuy.R
// Dòng import AdminActivity sẽ được thay thế
import com.example.projectphonebuy.activity.DashboardActivity // <-- DÒNG QUAN TRỌNG: Import Activity mới
import com.example.projectphonebuy.activity.MainActivity
import com.example.projectphonebuy.activity.RegisterActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnGoogleSignIn = findViewById<Button>(R.id.button_google_sign_in)
        val tvSwitchToRegister = findViewById<TextView>(R.id.tvSwitchToRegister)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pass = etPassword.text.toString().trim()

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, pass).addOnCompleteListener {
                if (it.isSuccessful) {
                    checkUserRoleAndNavigate(auth.currentUser!!.uid)
                } else {
                    Toast.makeText(this, "Đăng nhập thất bại: ${it.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        btnGoogleSignIn.setOnClickListener {
            signInWithGoogle()
        }

        tvSwitchToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun signInWithGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        googleSignInLauncher.launch(signInIntent)
    }

    private val googleSignInLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)!!
                firebaseAuthWithGoogle(account.idToken!!)
            } catch (e: ApiException) {
                Toast.makeText(this, "Google sign in failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val user = auth.currentUser!!
                firestore.collection("users").document(user.uid).get().addOnSuccessListener { document ->
                    if (!document.exists()) {
                        val newUser = hashMapOf(
                            "name" to user.displayName,
                            "email" to user.email,
                            "role" to "customer"
                        )
                        firestore.collection("users").document(user.uid).set(newUser)
                            .addOnSuccessListener {
                                checkUserRoleAndNavigate(user.uid)
                            }
                            .addOnFailureListener { e -> Toast.makeText(this, "Failed to save user data: ${e.message}", Toast.LENGTH_SHORT).show() }
                    } else {
                        checkUserRoleAndNavigate(user.uid)
                    }
                }
            } else {
                Toast.makeText(this, "Firebase authentication failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun checkUserRoleAndNavigate(uid: String) {
        firestore.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                finishAffinity()

                if (document != null && document.exists()) {
                    val role = document.getString("role")

                    if (role == "admin") {
                        // NẾU VAI TRÒ LÀ "admin"
                        Toast.makeText(this, "Chào mừng Admin!", Toast.LENGTH_SHORT).show()
                        // ĐÃ SỬA: Điều hướng đến màn hình DashboardActivity mới
                        val intent = Intent(this, DashboardActivity::class.java)
                        startActivity(intent)
                    } else {
                        // NẾU VAI TRÒ LÀ "customer" (hoặc không có vai trò)
                        Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this, MainActivity::class.java)
                        startActivity(intent)
                    }
                } else {
                    // Trường hợp hiếm: Đã có auth nhưng không có document trong firestore, cứ coi là customer
                    Toast.makeText(this, "Đăng nhập thành công! (Không tìm thấy dữ liệu)", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                }
            }
            .addOnFailureListener { exception ->
                // Nếu có lỗi khi đọc Firestore, vẫn cho vào màn hình chính để không làm kẹt người dùng
                Toast.makeText(this, "Lỗi khi đọc vai trò: ${exception.message}", Toast.LENGTH_LONG).show()
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finishAffinity()
            }
    }
}
