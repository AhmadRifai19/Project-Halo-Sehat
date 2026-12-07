package com.example.appsdokter

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView

class ActivityPilihFasilitas : AppCompatActivity() {

    private lateinit var recyclerFasilitas: RecyclerView
    private lateinit var btnLanjut: Button
    private lateinit var adapter: FasilitasAdapter

    private var fasilitasTerpilih: Fasilitas? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pilih_fasilitas)

        // Menghubungkan komponen XML
        recyclerFasilitas = findViewById(R.id.recyclerFasilitas)
        btnLanjut = findViewById(R.id.btnLanjut)

        // Bottom Navigation
        val bottomNav = findViewById<BottomNavigationView>(
            R.id.bottomNavigationView
        )

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.menu_beranda -> bukaTabBeranda("BERANDA")
                R.id.menu_ai_konsul -> bukaTabBeranda("AI_KONSUL")
                R.id.menu_notifikasi -> bukaTabBeranda("NOTIFIKASI")
                R.id.menu_profil -> bukaTabBeranda("PROFILE")
            }
            true
        }

        // Daftar fasilitas kesehatan
        val daftarFasilitas = listOf(
            Fasilitas(
                "RS Soegaten",
                "Jl. Sogaten Manguharjo, Kota Madiun",
                "1.2 km"
            ),
            Fasilitas(
                "RS Soedono",
                "Jl. Dr. Soetomo Manguharjo, Kota Madiun",
                "1.7 km"
            ),
            Fasilitas(
                "Puskesmas Tawang",
                "Jl. Tawangrejo Kartoharjo, Kota Madiun",
                "2.1 km"
            ),
            Fasilitas(
                "Klinik Handi",
                "Jl. Merbabu Kartoharjo, Kota Madiun",
                "2.5 km"
            )
        )

        // Adapter fasilitas
        adapter = FasilitasAdapter(daftarFasilitas) { fasilitas ->
            fasilitasTerpilih = fasilitas
            btnLanjut.isEnabled = true
        }

        recyclerFasilitas.layoutManager = LinearLayoutManager(this)
        recyclerFasilitas.adapter = adapter

        // Tombol lanjut dinonaktifkan sebelum memilih fasilitas
        btnLanjut.isEnabled = false

        // Tombol lanjut ke halaman pilih poli
        btnLanjut.setOnClickListener {
            fasilitasTerpilih?.let { fasilitas ->

                val intent = Intent(
                    this,
                    BuatJanjiPoliActivity::class.java
                )

                intent.putExtra(
                    "NAMA_FASILITAS",
                    fasilitas.nama
                )

                startActivity(intent)
            }
        }

        // Tombol kembali
        val btnBack = findViewById<ImageButton>(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }
    }

    // Fungsi navigasi Bottom Navigation
    private fun bukaTabBeranda(tab: String) {
        when (tab) {
            "BERANDA" -> {
                startActivity(Intent(this, BerandaActivity::class.java))
            }

            "AI_KONSUL" -> {
                startActivity(Intent(this, AiKonsulActivity::class.java))
            }

            "NOTIFIKASI" -> {
                startActivity(Intent(this, NotifikasiActivity::class.java))
            }

            "PROFILE" -> {
                Toast.makeText(
                    this,
                    "Halaman Profil belum tersedia",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
