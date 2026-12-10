package com.example.appsdokter

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class KontakAkunActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kontak_akun)

        StatusBars.apply(this, findViewById(android.R.id.content))

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etNomorHP = findViewById<EditText>(R.id.etNomorHP)

        val btnBack = findViewById<ImageView>(R.id.btnBackKontak)
        val btnUbahEmail = findViewById<TextView>(R.id.btnUbahEmail)
        val btnUbahNomor = findViewById<TextView>(R.id.btnUbahNomor)
        val btnVerifikasiNomor = findViewById<Button>(R.id.btnVerifikasiNomor)
        val btnSimpanKontak = findViewById<Button>(R.id.btnSimpanKontak)

        // Muat data kontak dari Firestore (fallback cache lokal).
        lifecycleScope.launch {
            val data = UserProfileRepository.loadProfile()

            val email = data["email"].takeUnless { it.isNullOrEmpty() }
                ?: FirebaseAuth.getInstance().currentUser?.email
                ?: ""
            val nomorHP = data["no_hp"].takeUnless { it.isNullOrEmpty() } ?: ""
            etEmail.setText(email)
            etNomorHP.setText(nomorHP)

            findViewById<TextView>(R.id.tvStatusNomor).apply {
                text = if (nomorHP.isNotEmpty()) "Tersimpan" else "Belum disimpan"
                setTextColor(
                    if (nomorHP.isNotEmpty()) android.graphics.Color.rgb(36, 122, 98)
                    else android.graphics.Color.rgb(145, 98, 27)
                )
            }
        }

        btnBack.setOnClickListener { finish() }

        btnUbahEmail.setOnClickListener {
            etEmail.requestFocus()
            etEmail.setSelection(etEmail.text.length)
        }

        btnUbahNomor.setOnClickListener {
            etNomorHP.requestFocus()
            etNomorHP.setSelection(etNomorHP.text.length)
        }

        // Tanpa SMS/OTP: tombol ini menyimpan nomor sebagai data kontak.
        btnVerifikasiNomor.setOnClickListener {
            val nomorHP = etNomorHP.text.toString().trim()
            val nomorNormal = nomorHP.replace("[-\\s()]".toRegex(), "").removePrefix("+")

            if (nomorNormal.isEmpty()) {
                etNomorHP.error = "Nomor HP tidak boleh kosong"
                etNomorHP.requestFocus()
                return@setOnClickListener
            }

            val nomorSimpan = if (nomorNormal.startsWith("62")) "0" + nomorNormal.substring(2) else nomorNormal
            if (!nomorSimpan.matches(Regex("^(08|62)[0-9]{8,14}$"))) {
                etNomorHP.error = "Nomor HP tidak valid (contoh: 081234567890)"
                etNomorHP.requestFocus()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val berhasil = UserProfileRepository.saveProfile(mapOf("no_hp" to nomorSimpan))
                findViewById<TextView>(R.id.tvStatusNomor).apply {
                    text = if (berhasil) "Tersimpan" else "Tersimpan lokal"
                    setTextColor(if (berhasil) android.graphics.Color.rgb(36, 122, 98) else android.graphics.Color.rgb(145, 98, 27))
                }
                Toast.makeText(
                    this@KontakAkunActivity,
                    if (berhasil) "Nomor HP berhasil disimpan" else "Nomor tersimpan lokal",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        btnSimpanKontak.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val nomorHP = etNomorHP.text.toString().trim()
                .replace("[-\\s()]".toRegex(), "")
                .removePrefix("+")

            if (email.isEmpty()) {
                etEmail.error = "Email tidak boleh kosong"
                etEmail.requestFocus()
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Format email tidak valid"
                etEmail.requestFocus()
                return@setOnClickListener
            }

            if (nomorHP.isEmpty()) {
                etNomorHP.error = "Nomor HP tidak boleh kosong"
                etNomorHP.requestFocus()
                return@setOnClickListener
            }

            val nomorSimpan = if (nomorHP.startsWith("62")) "0" + nomorHP.substring(2) else nomorHP
            if (!nomorSimpan.matches(Regex("^(08|62)[0-9]{8,14}$"))) {
                etNomorHP.error = "Nomor HP tidak valid (contoh: 081234567890)"
                etNomorHP.requestFocus()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val berhasil = UserProfileRepository.saveProfile(
                    mapOf(
                        "email" to email,
                        "no_hp" to nomorSimpan
                    )
                )

                var pesan = if (berhasil) {
                    "Kontak akun berhasil disimpan"
                } else {
                    "Tersimpan lokal. Data online akan disinkronkan saat login."
                }

                // Update email Firebase Auth jika berubah
                val currentUser = FirebaseAuth.getInstance().currentUser
                val currentEmail = currentUser?.email ?: ""
                if (email != currentEmail && email.isNotEmpty()) {
                    try {
                        currentUser?.updateEmail(email)?.await()
                        pesan = "$pesan\nEmail login juga diperbarui. Silakan login ulang."
                    } catch (e: Exception) {
                        pesan = "$pesan\nGagal update email login: ${e.message}"
                    }
                }

                Toast.makeText(
                    this@KontakAkunActivity,
                    pesan,
                    Toast.LENGTH_LONG
                ).show()

                if (berhasil) {
                    findViewById<TextView>(R.id.tvStatusNomor).apply {
                        text = "Tersimpan"
                        setTextColor(android.graphics.Color.rgb(36, 122, 98))
                    }
                } else {
                    findViewById<TextView>(R.id.tvStatusNomor).apply {
                        text = "Tersimpan lokal"
                        setTextColor(android.graphics.Color.rgb(145, 98, 27))
                    }
                }
            }
        }
    }
}
