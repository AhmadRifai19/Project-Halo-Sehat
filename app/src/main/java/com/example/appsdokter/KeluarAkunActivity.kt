package com.example.appsdokter

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import coil.load
import coil.transform.CircleCropTransformation
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class KeluarAkunActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val firestore by lazy { FirebaseFirestore.getInstance() }

    private lateinit var imgFotoKeluar: ImageView
    private lateinit var tvNamaKeluar: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_keluar_akun)

        StatusBars.apply(this, findViewById(android.R.id.content))

        auth = FirebaseAuth.getInstance()

        imgFotoKeluar = findViewById(R.id.imgFotoKeluar)
        tvNamaKeluar = findViewById(R.id.tvNamaKeluar)

        loadProfilData()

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
            // Hapus cache profil & janji temu lokal agar tidak terbawa ke akun berikutnya
            getSharedPreferences("ProfilUser", MODE_PRIVATE).edit().clear().apply()
            getSharedPreferences("JanjiTemu", MODE_PRIVATE).edit().clear().apply()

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

    private fun loadProfilData() {
        val sharedPreferences = getSharedPreferences("ProfilUser", MODE_PRIVATE)
        val namaLokal = sharedPreferences.getString("nama_tampilan", "") ?: ""
        val fotoLokal = sharedPreferences.getString("photo_url", null)

        if (namaLokal.isNotEmpty()) {
            tvNamaKeluar.text = namaLokal
        }
        if (!fotoLokal.isNullOrEmpty()) {
            tampilkanFoto(fotoLokal)
        }

        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val namaDb = doc.getString("nama_tampilan")?.takeIf { it.isNotEmpty() }
                        ?: doc.getString("nama")
                    val fotoDb = doc.getString("photo_url")

                    if (!namaDb.isNullOrEmpty()) {
                        tvNamaKeluar.text = namaDb
                    }
                    if (!fotoDb.isNullOrEmpty()) {
                        tampilkanFoto(fotoDb)
                    }
                }
            }
    }

    private fun tampilkanFoto(url: String) {
        imgFotoKeluar.load(url) {
            crossfade(true)
            transformations(CircleCropTransformation())
            placeholder(R.drawable.ic_profile_placeholder)
            error(R.drawable.ic_profile_placeholder)
        }
    }
}