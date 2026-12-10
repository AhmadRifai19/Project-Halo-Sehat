package com.example.appsdokter

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfilActivity : AppCompatActivity() {

    private lateinit var imgFotoProfil: ImageView
    private lateinit var tvNamaProfil: TextView

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val firestore by lazy { FirebaseFirestore.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profil)

        StatusBars.apply(this, findViewById(android.R.id.content))

        imgFotoProfil = findViewById(R.id.imgFotoProfil)
        tvNamaProfil = findViewById(R.id.tvNamaProfil)

        aturMenu(
            R.id.itemInformasiPribadi,
            "Informasi Pribadi",
            "Kelola informasi akun Anda",
            "Membuka Informasi Pribadi"
        )

        aturMenu(
            R.id.itemIdentitas,
            "Identitas dan Alamat",
            "Kelola identitas dan alamat",
            "Membuka Identitas dan Alamat"
        )

        aturMenu(
            R.id.itemKontak,
            "Kontak Akun",
            "Kelola email dan nomor HP",
            "Membuka Kontak Akun"
        )

        aturMenu(
            R.id.itemProfilKesehatan,
            "Profil Kesehatan",
            "Kelola informasi kesehatan",
            "Membuka Profil Kesehatan"
        )

        aturMenu(
            R.id.itemRiwayatKonsultasi,
            "Riwayat Konsultasi",
            "Lihat riwayat konsultasi Anda",
            "Membuka Riwayat Konsultasi"
        )

        aturMenu(
            R.id.itemKeamanan,
            "Keamanan Akun",
            "Kelola keamanan akun",
            "Membuka Keamanan Akun"
        )

        aturMenu(
            R.id.itemNotifikasi,
            "Pengaturan Notifikasi",
            "Atur pemberitahuan aplikasi",
            "Membuka Pengaturan Notifikasi"
        )

        // Buka Edit Profil saat klik tombol Edit Profil, foto, atau teks "Ubah foto profil"
        val bukaEditProfil = {
            startActivity(Intent(this, EditProfilActivity::class.java))
        }
        findViewById<Button>(R.id.btnEditProfil).setOnClickListener { bukaEditProfil() }
        findViewById<LinearLayout>(R.id.btnUbahFoto).setOnClickListener { bukaEditProfil() }
        imgFotoProfil.setOnClickListener { bukaEditProfil() }

        // Tombol Keluar
        findViewById<TextView>(R.id.btnKeluar)
            .setOnClickListener {
                tampilPesan("Anda memilih keluar dari akun")
            }

        setupBottomNav(R.id.navProfile)
    }

    override fun onResume() {
        super.onResume()
        loadProfilData()
    }

    private fun loadProfilData() {
        val sharedPreferences = getSharedPreferences("ProfilUser", MODE_PRIVATE)
        val namaLokal = sharedPreferences.getString("nama_tampilan", "") ?: ""
        val fotoLokal = sharedPreferences.getString("photo_url", null)

        if (namaLokal.isNotEmpty()) {
            tvNamaProfil.text = namaLokal
        }
        if (!fotoLokal.isNullOrEmpty()) {
            tampilkanFoto(fotoLokal)
        }

        // Sinkronisasi dari Firestore jika user sudah login
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val namaDb = doc.getString("nama_tampilan")
                    val fotoDb = doc.getString("photo_url")

                    if (!namaDb.isNullOrEmpty()) {
                        tvNamaProfil.text = namaDb
                        sharedPreferences.edit().putString("nama_tampilan", namaDb).apply()
                    }
                    if (!fotoDb.isNullOrEmpty()) {
                        tampilkanFoto(fotoDb)
                        sharedPreferences.edit().putString("photo_url", fotoDb).apply()
                    }
                }
            }
    }

    private fun tampilkanFoto(url: String) {
        imgFotoProfil.load(url) {
            crossfade(true)
            placeholder(R.drawable.ic_profile_placeholder)
            error(R.drawable.ic_profile_placeholder)
        }
    }

    private fun tampilPesan(pesan: String) {
        Toast.makeText(
            this,
            pesan,
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun aturMenu(
        viewId: Int,
        judul: String,
        deskripsi: String,
        pesan: String
    ) {
        val menu = findViewById<android.view.View>(viewId)

        menu.findViewById<TextView>(R.id.tvMenuTitle)
            .text = judul

        menu.findViewById<TextView>(R.id.tvMenuSubtitle)
            .text = deskripsi

        menu.setOnClickListener {
            when (viewId) {
                R.id.itemProfilKesehatan -> {
                    startActivity(Intent(this, ProfilKesehatanActivity::class.java))
                }
                R.id.itemRiwayatKonsultasi -> {
                    startActivity(Intent(this, RiwayatKonsultasiActivity::class.java))
                }
                else -> {
                    val intent = Intent(
                        this,
                        DetailProfilActivity::class.java
                    )
                    intent.putExtra("JUDUL", judul)
                    intent.putExtra("DESKRIPSI", deskripsi)
                    startActivity(intent)
                }
            }
        }
    }
}