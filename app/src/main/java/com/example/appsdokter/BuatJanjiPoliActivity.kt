package com.example.appsdokter

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class BuatJanjiPoliActivity : AppCompatActivity() {

    private var poliTerpilih: String? = null

    private lateinit var cardPoliUmum: LinearLayout
    private lateinit var cardPoliPsikologi: LinearLayout
    private lateinit var cardPoliPenyakitDalam: LinearLayout
    private lateinit var cardPoliGigi: LinearLayout

    private lateinit var btnKembali: TextView
    private lateinit var btnPilihDokter: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buat_janji_poli)

        // Menerima nama fasilitas
        val namaFasilitas = intent.getStringExtra("NAMA_FASILITAS")

        Toast.makeText(
            this,
            "Fasilitas: $namaFasilitas",
            Toast.LENGTH_SHORT
        ).show()

        // Menghubungkan komponen XML
        cardPoliUmum = findViewById(R.id.cardPoliUmum)
        cardPoliPsikologi = findViewById(R.id.cardPoliPsikologi)
        cardPoliPenyakitDalam = findViewById(R.id.cardPoliPenyakitDalam)
        cardPoliGigi = findViewById(R.id.cardPoliGigi)

        btnKembali = findViewById(R.id.btnKembali)
        btnPilihDokter = findViewById(R.id.btnPilihDokter)

        // Tombol kembali
        btnKembali.setOnClickListener {
            finish()
        }

        // Memilih poli
        cardPoliUmum.setOnClickListener {
            pilihPoli("Poli Umum")
        }

        cardPoliPsikologi.setOnClickListener {
            pilihPoli("Poli Psikologi")
        }

        cardPoliPenyakitDalam.setOnClickListener {
            pilihPoli("Poli Penyakit Dalam")
        }

        cardPoliGigi.setOnClickListener {
            pilihPoli("Poli Gigi")
        }

        // Tombol lanjut memilih dokter
        btnPilihDokter.setOnClickListener {

            if (poliTerpilih == null) {

                Toast.makeText(
                    this,
                    "Silakan pilih poli terlebih dahulu",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                val intentDokter = Intent(
                    this,
                    PilihDokterActivity::class.java
                )

                intentDokter.putExtra(
                    "POLI_TERPILIH",
                    poliTerpilih
                )

                intentDokter.putExtra(
                    "NAMA_FASILITAS",
                    namaFasilitas
                )

                startActivity(intentDokter)
            }
        }
    }

    private fun pilihPoli(namaPoli: String) {

        poliTerpilih = namaPoli

        // Mengembalikan semua kartu ke kondisi normal
        cardPoliUmum.isActivated = false
        cardPoliPsikologi.isActivated = false
        cardPoliPenyakitDalam.isActivated = false
        cardPoliGigi.isActivated = false

        // Menandai kartu yang dipilih
        when (namaPoli) {
            "Poli Umum" ->
                cardPoliUmum.isActivated = true

            "Poli Psikologi" ->
                cardPoliPsikologi.isActivated = true

            "Poli Penyakit Dalam" ->
                cardPoliPenyakitDalam.isActivated = true

            "Poli Gigi" ->
                cardPoliGigi.isActivated = true
        }

        // Aktifkan tombol pilih dokter setelah poli dipilih
        btnPilihDokter.isEnabled = true
        btnPilihDokter.background = getDrawable(R.drawable.bg_button_enabled)
        btnKembali.isEnabled = true

        Toast.makeText(
            this,
            "$namaPoli berhasil dipilih",
            Toast.LENGTH_SHORT
        ).show()
    }
}
