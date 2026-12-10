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
            etEmail.setText(email)
            etNomorHP.setText(data["no_hp"] ?: "")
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

        // Tanpa SMS berbayar: nomor HP disimpan sebagai data profil.
        btnVerifikasiNomor.setOnClickListener {
            Toast.makeText(
                this,
                "Nomor HP tersimpan sebagai data kontak.",
                Toast.LENGTH_SHORT
            ).show()
        }

        btnSimpanKontak.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val nomorHP = etNomorHP.text.toString().trim()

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

            if (!nomorHP.matches(Regex("^(08|\\+628|628)[0-9]{8,12}$"))) {
                etNomorHP.error = "Nomor HP tidak valid (contoh: 08xxxxxxxxxx)"
                etNomorHP.requestFocus()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val berhasil = UserProfileRepository.saveProfile(
                    mapOf(
                        "email" to email,
                        "no_hp" to nomorHP
                    )
                )

                Toast.makeText(
                    this@KontakAkunActivity,
                    if (berhasil) {
                        "Kontak akun berhasil disimpan"
                    } else {
                        "Tersimpan lokal. Data online akan disinkronkan saat login."
                    },
                    Toast.LENGTH_SHORT
                ).show()

                if (berhasil) finish()
            }
        }
    }
}
