package com.example.appsdokter

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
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

            // Mengirim nama fasilitas jika tersedia
            intentJadwal.putExtra(
                "NAMA_FASILITAS",
                intent.getStringExtra("NAMA_FASILITAS")
            )

            startActivity(intentJadwal)
        }

    }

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

        // Aktifkan tombol pilih jadwal setelah dokter dipilih
        btnPilihJadwal.isEnabled = true
        btnPilihJadwal.background = getDrawable(R.drawable.bg_button_enabled)

        Toast.makeText(
            this,
            "Dokter dipilih: $namaDokter",
            Toast.LENGTH_SHORT
        ).show()
    }
}
