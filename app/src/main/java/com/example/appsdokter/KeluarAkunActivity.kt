package com.example.appsdokter

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class KeluarAkunActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_keluar_akun)

        StatusBars.apply(this, findViewById(android.R.id.content))

        auth = FirebaseAuth.getInstance()

        // Tombol kembali
        findViewById<ImageView>(R.id.btnBackKeluar).setOnClickListener {
            finish()
        }

        // Tombol batal
        findViewById<Button>(R.id.btnBatalKeluar).setOnClickListener {
            finish()
        }

        // Tombol konfirmasi keluar akun
        findViewById<Button>(R.id.btnKonfirmasiKeluar).setOnClickListener {

            // Mengakhiri sesi Firebase
            auth.signOut()

            // Kembali ke halaman Login
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
            }

            startActivity(intent)
            finish()
        }
    }
}
