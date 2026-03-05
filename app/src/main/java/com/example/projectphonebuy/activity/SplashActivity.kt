package com.example.projectphonebuy.activity

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private var listener: FirebaseAuth.AuthStateListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()


        listener = FirebaseAuth.AuthStateListener { firebaseAuth ->

            val user = firebaseAuth.currentUser
            auth.removeAuthStateListener(listener!!)

            if (user != null) {
                // SỬA Ở ĐÂY: Chuyển đến ShoppingActivity thay vì MainActivity
                navigateTo(MainActivity::class.java)
            } else {
                // Nếu chưa đăng nhập, chuyển đến LoginActivity (giữ nguyên)
                navigateTo(LoginActivity::class.java)
            }
        }
    }

    override fun onStart() {
        super.onStart()

        Handler(Looper.getMainLooper()).postDelayed({
            listener?.let { auth.addAuthStateListener(it) }
        }, 1500)
    }

    override fun onStop() {
        super.onStop()

        listener?.let { auth.removeAuthStateListener(it) }
    }

    private fun navigateTo(activityClass: Class<*>) {
        val intent = Intent(this, activityClass)

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)

        finish()
    }
}
