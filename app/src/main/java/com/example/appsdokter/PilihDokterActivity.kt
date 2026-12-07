package com.example.appsdokter

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class PilihDokterActivity : AppCompatActivity() {

    private var dokterTerpilih: String? = null

    private lateinit var cardDokter1: LinearLayout
    private lateinit var cardDokter2: LinearLayout
    private lateinit var cardDokter3: LinearLayout
    private lateinit var cardDokter4: LinearLayout

    private lateinit var btnKembali: Button
    private lateinit var btnPilihJadwal: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pilih_dokter)

        // Menghubungkan komponen XML
        cardDokter1 = findViewById(R.id.cardDokter1)
        cardDokter2 = findViewById(R.id.cardDokter2)
        cardDokter3 = findViewById(R.id.cardDokter3)
        cardDokter4 = findViewById(R.id.cardDokter4)

        btnKembali = findViewById(R.id.btnKembali)
        btnPilihJadwal = findViewById(R.id.btnPilihJadwal)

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

        // Tombol pilih jadwal dinonaktifkan sebelum memilih dokter
        btnPilihJadwal.isEnabled = false

        // Klik pilihan dokter
        cardDokter1.setOnClickListener {
            pilihDokter("dr. Iqbal Ganteng, Sp.PD")
        }

        cardDokter2.setOnClickListener {
            pilihDokter("dr. Arya Mohan, Sp.A")
        }

        cardDokter3.setOnClickListener {
            pilihDokter("dr. Fatah Syach, Sp.PD")
        }

        cardDokter4.setOnClickListener {
            pilihDokter("dr. Trian Tampan, Sp.PD")
        }

        // Tombol kembali
        btnKembali.setOnClickListener {
            finish()
        }

        // Tombol pilih jadwal
        btnPilihJadwal.setOnClickListener {

            if (dokterTerpilih == null) {
                Toast.makeText(
                    this,
                    "Silakan pilih dokter terlebih dahulu",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val intentJadwal = Intent(
                this,
                PilihJadwalActivity::class.java
            )

            // Mengirim nama dokter
            intentJadwal.putExtra(
                "DOKTER_TERPILIH",
                dokterTerpilih
            )

            // Mengirim nama poli
            intentJadwal.putExtra(
                "POLI_TERPILIH",
                intent.getStringExtra("POLI_TERPILIH")
            )

            // Mengirim nama fasilitas
            intentJadwal.putExtra(
                "NAMA_FASILITAS",
                intent.getStringExtra("NAMA_FASILITAS")
            )

            startActivity(intentJadwal)
        }
    }

    // Fungsi memilih dokter
    private fun pilihDokter(namaDokter: String) {
        dokterTerpilih = namaDokter

        cardDokter1.isActivated =
            namaDokter == "dr. Iqbal Ganteng, Sp.PD"

        cardDokter2.isActivated =
            namaDokter == "dr. Arya Mohan, Sp.A"

        cardDokter3.isActivated =
            namaDokter == "dr. Fatah Syach, Sp.PD"

        cardDokter4.isActivated =
            namaDokter == "dr. Trian Tampan, Sp.PD"

        // Aktifkan tombol pilih jadwal
        btnPilihJadwal.isEnabled = true
        btnPilihJadwal.background =
            getDrawable(R.drawable.bg_button_enabled)

        Toast.makeText(
            this,
            "Dokter dipilih: $namaDokter",
            Toast.LENGTH_SHORT
        ).show()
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
