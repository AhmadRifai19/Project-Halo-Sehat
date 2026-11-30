package com.example.appsdokter

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private var isPasswordVisible = false
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Inisialisasi setelah Activity dibuat
        FirebaseApp.initializeApp(this)
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        val etEmailOrPhone = findViewById<EditText>(R.id.et_email)
        val etPassword = findViewById<EditText>(R.id.et_password)
        val btnEye = findViewById<ImageView>(R.id.btn_eye)
        val tvForgotPassword = findViewById<TextView>(R.id.tv_forgot_password)
        val btnLogin = findViewById<Button>(R.id.btn_login)
        val tvRegister = findViewById<TextView>(R.id.tv_register)
        val progressBar = findViewById<ProgressBar>(R.id.progress_bar)

        btnEye.setOnClickListener {
            isPasswordVisible = !isPasswordVisible

            if (isPasswordVisible) {
                etPassword.transformationMethod =
                    HideReturnsTransformationMethod.getInstance()
                btnEye.alpha = 0.5f
            } else {
                etPassword.transformationMethod =
                    PasswordTransformationMethod.getInstance()
                btnEye.alpha = 1.0f
            }

            etPassword.setSelection(etPassword.text.length)
        }

        tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, LupaPasswordActivity::class.java))
            applyTransition(R.anim.fade_in, R.anim.fade_out)
        }

        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            applyTransition(R.anim.fade_in, R.anim.fade_out)
        }

        btnLogin.setOnClickListener {
            val identifier = etEmailOrPhone.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (identifier.isEmpty()) {
                etEmailOrPhone.error = "Email atau Nomor HP wajib diisi"
                etEmailOrPhone.requestFocus()
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                etPassword.error = "Password wajib diisi"
                etPassword.requestFocus()
                return@setOnClickListener
            }

            setLoadingState(true, btnLogin, progressBar)

            if (Patterns.EMAIL_ADDRESS.matcher(identifier).matches()) {
                signInWithEmail(identifier, password, btnLogin, progressBar)
            } else {
                loginWithPhoneNumber(identifier, password, btnLogin, progressBar)
            }
        }
    }

    private fun signInWithEmail(
        email: String,
        password: String,
        btnLogin: Button,
        progressBar: ProgressBar
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->

                if (task.isSuccessful) {
                    val user = auth.currentUser

                    if (user != null) {
                        user.reload().addOnCompleteListener {
                            val isVerified = user.isEmailVerified

                            if (isVerified) {
                                firestore.collection("users")
                                    .document(user.uid)
                                    .update("status_aktif", true)
                                    .addOnSuccessListener {
                                        fetchUserDataFromFirestore(
                                            user.uid,
                                            true,
                                            btnLogin,
                                            progressBar
                                        )
                                    }
                                    .addOnFailureListener {
                                        fetchUserDataFromFirestore(
                                            user.uid,
                                            true,
                                            btnLogin,
                                            progressBar
                                        )
                                    }
                            } else {
                                fetchUserDataFromFirestore(
                                    user.uid,
                                    false,
                                    btnLogin,
                                    progressBar
                                )
                            }
                        }
                    }

                } else {
                    setLoadingState(false, btnLogin, progressBar)
                    Toast.makeText(
                        this,
                        "Login gagal: Email/Password salah.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun fetchUserDataFromFirestore(
        uid: String,
        isVerifiedInAuth: Boolean,
        btnLogin: Button,
        progressBar: ProgressBar
    ) {
        firestore.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->

                setLoadingState(false, btnLogin, progressBar)

                val isActiveInDb =
                    document.getBoolean("status_aktif") ?: false

                if (isVerifiedInAuth || isActiveInDb) {

                    if (isVerifiedInAuth && !isActiveInDb) {
                        firestore.collection("users")
                            .document(uid)
                            .update("status_aktif", true)
                    }

                    navigateToMain()

                } else {
                    Toast.makeText(
                        this@LoginActivity,
                        "Akun belum aktif. Cek email Anda.",
                        Toast.LENGTH_LONG
                    ).show()

                    auth.signOut()
                }
            }
            .addOnFailureListener {
                setLoadingState(false, btnLogin, progressBar)
                auth.signOut()
            }
    }

    private fun loginWithPhoneNumber(
        phoneInput: String,
        password: String,
        btnLogin: Button,
        progressBar: ProgressBar
    ) {
        firestore.collection("users")
            .whereEqualTo("no_hp", normalizePhone(phoneInput))
            .get()
            .addOnSuccessListener { snapshot ->

                if (!snapshot.isEmpty) {
                    val email = snapshot.documents
                        .firstOrNull()
                        ?.getString("email")

                    if (email != null) {
                        signInWithEmail(
                            email,
                            password,
                            btnLogin,
                            progressBar
                        )
                    } else {
                        setLoadingState(false, btnLogin, progressBar)
                        Toast.makeText(
                            this@LoginActivity,
                            "Email tidak ditemukan.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } else {
                    setLoadingState(false, btnLogin, progressBar)
                    Toast.makeText(
                        this@LoginActivity,
                        "Nomor tidak terdaftar.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .addOnFailureListener {
                setLoadingState(false, btnLogin, progressBar)
                Toast.makeText(
                    this@LoginActivity,
                    "Gagal mencari nomor: ${it.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun normalizePhone(phone: String): String {
        val cleaned = phone.replace("[^0-9+]".toRegex(), "")

        return when {
            cleaned.startsWith("+62") -> "0" + cleaned.substring(3)
            cleaned.startsWith("62") -> "0" + cleaned.substring(2)
            else -> cleaned
        }
    }

    private fun setLoadingState(
        isLoading: Boolean,
        btnLogin: Button,
        progressBar: ProgressBar
    ) {
        btnLogin.isEnabled = !isLoading
        btnLogin.text = if (isLoading) "Memproses..." else "Masuk"
        progressBar.visibility =
            if (isLoading) View.VISIBLE else View.GONE
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        applyTransition(
            android.R.anim.fade_in,
            android.R.anim.fade_out
        )
        finish()
    }
}
