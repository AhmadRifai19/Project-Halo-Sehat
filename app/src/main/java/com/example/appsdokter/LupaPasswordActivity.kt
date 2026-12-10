package com.example.appsdokter

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class LupaPasswordActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lupa_password)

        auth = FirebaseAuth.getInstance()

        val etEmail = findViewById<EditText>(R.id.etEmailPemulihan)
        val btnKirimLink = findViewById<Button>(R.id.btnKirimOTP)
        val btnKembali = findViewById<ImageView>(R.id.btnKembali)
        val tvKembaliLogin = findViewById<TextView>(R.id.tvKembaliLogin)

        btnKirimLink.text = "Kirim Link Reset ke Email"

        btnKirimLink.setOnClickListener {
            val email = etEmail.text.toString().trim()
            resetPasswordTanpaOTP(email)
        }

        btnKembali?.setOnClickListener {
            finish()
            applyExitTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        tvKembaliLogin?.setOnClickListener {
            finish()
            applyExitTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
                applyExitTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
        })
    }

    private fun applyExitTransition(enterAnim: Int, exitAnim: Int) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(android.app.Activity.OVERRIDE_TRANSITION_OPEN, enterAnim, exitAnim)
            overrideActivityTransition(android.app.Activity.OVERRIDE_TRANSITION_CLOSE, enterAnim, exitAnim)
        } else {
            overridePendingTransition(enterAnim, exitAnim)
        }
    }

    private fun resetPasswordTanpaOTP(emailInput: String) {
        if (emailInput.isEmpty()) {
            Toast.makeText(this, "Masukkan alamat email Anda", Toast.LENGTH_SHORT).show()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(emailInput).matches()) {
            Toast.makeText(this, "Format email tidak valid", Toast.LENGTH_SHORT).show()
            return
        }

        auth.sendPasswordResetEmail(emailInput)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Link pemulihan password telah dikirim ke email Anda.", Toast.LENGTH_LONG).show()
                    finish()
                    applyExitTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                } else {
                    val errorMessage = task.exception?.message ?: "Gagal mengirim email reset password"
                    Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
                }
            }
    }
}
