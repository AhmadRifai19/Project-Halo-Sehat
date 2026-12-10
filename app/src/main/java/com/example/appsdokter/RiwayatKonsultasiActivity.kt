package com.example.appsdokter

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RiwayatKonsultasiActivity : AppCompatActivity() {

    private lateinit var etCariRiwayat: EditText
    private lateinit var tvJumlahRiwayat: TextView

    private lateinit var filterSemua: TextView
    private lateinit var filterSelesai: TextView
    private lateinit var filterDibatalkan: TextView

    private lateinit var cardRiwayat1: android.view.View
    private lateinit var cardRiwayat2: android.view.View
    private lateinit var cardRiwayat3: android.view.View

    private var filterAktif = "Semua"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_riwayat_konsultasi)

        StatusBars.apply(this, findViewById(android.R.id.content))

        // INISIALISASI KOMPONEN
        etCariRiwayat = findViewById(R.id.etCariRiwayat)
        tvJumlahRiwayat = findViewById(R.id.tvJumlahRiwayat)

        filterSemua = findViewById(R.id.filterSemua)
        filterSelesai = findViewById(R.id.filterSelesai)
        filterDibatalkan = findViewById(R.id.filterDibatalkan)

        cardRiwayat1 = findViewById(R.id.cardRiwayat1)
        cardRiwayat2 = findViewById(R.id.cardRiwayat2)
        cardRiwayat3 = findViewById(R.id.cardRiwayat3)

        // TOMBOL KEMBALI
        findViewById<ImageView>(R.id.btnBackRiwayat)
            .setOnClickListener {
                finish()
            }

        // FILTER SEMUA
        filterSemua.setOnClickListener {
            filterAktif = "Semua"
            aturTampilanFilter()
            cariRiwayat()
        }

        // FILTER SELESAI
        filterSelesai.setOnClickListener {
            filterAktif = "Selesai"
            aturTampilanFilter()
            cariRiwayat()
        }

        // FILTER DIBATALKAN
        filterDibatalkan.setOnClickListener {
            filterAktif = "Dibatalkan"
            aturTampilanFilter()
            cariRiwayat()
        }

        // PENCARIAN
        etCariRiwayat.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                cariRiwayat()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // TOMBOL DETAIL RIWAYAT
        findViewById<TextView>(R.id.btnRingkasan1)
            .setOnClickListener {
                tampilkanDetail(
                    "dr. Maya Putri",
                    "12 Okt 2026",
                    "Dokter umum",
                    "10.00 WIB",
                    "Selesai"
                )
            }

        findViewById<TextView>(R.id.btnRingkasan2)
            .setOnClickListener {
                tampilkanDetail(
                    "dr. Raka Pratama, Sp.PD",
                    "05 Okt 2026",
                    "Spesialis penyakit dalam",
                    "14.30 WIB",
                    "Selesai"
                )
            }

        findViewById<TextView>(R.id.btnRingkasan3)
            .setOnClickListener {
                tampilkanDetail(
                    "dr. Maya Putri",
                    "28 Sep 2026",
                    "Dokter umum",
                    "09.00 WIB",
                    "Dibatalkan"
                )
            }

        aturTampilanFilter()
        cariRiwayat()
    }

    // MENGATUR TAMPILAN FILTER
    private fun aturTampilanFilter() {

        val semuaFilter = listOf(
            filterSemua,
            filterSelesai,
            filterDibatalkan
        )

        semuaFilter.forEach { filter ->
            filter.setBackgroundResource(
                R.drawable.bg_panel_kontak
            )
            filter.setTextColor(
                android.graphics.Color.parseColor("#63758A")
            )
        }

        val filterTerpilih = when (filterAktif) {
            "Selesai" -> filterSelesai
            "Dibatalkan" -> filterDibatalkan
            else -> filterSemua
        }

        filterTerpilih.setBackgroundResource(
            R.drawable.bg_button_primary_kontak
        )

        filterTerpilih.setTextColor(
            android.graphics.Color.WHITE
        )
    }

    // FUNGSI PENCARIAN DAN FILTER
    private fun cariRiwayat() {

        val kataKunci = etCariRiwayat.text.toString()
            .trim()
            .lowercase()

        val dataRiwayat = listOf(
            Riwayat(
                cardRiwayat1,
                "dr. Maya Putri",
                "Dokter umum",
                "Selesai"
            ),
            Riwayat(
                cardRiwayat2,
                "dr. Raka Pratama, Sp.PD",
                "Spesialis penyakit dalam",
                "Selesai"
            ),
            Riwayat(
                cardRiwayat3,
                "dr. Maya Putri",
                "Dokter umum",
                "Dibatalkan"
            )
        )

        var jumlahTampil = 0

        dataRiwayat.forEach { data ->

            val cocokPencarian =
                data.namaDokter.lowercase().contains(kataKunci) ||
                        data.spesialis.lowercase().contains(kataKunci)

            val cocokFilter =
                filterAktif == "Semua" ||
                        data.status == filterAktif

            val tampil = cocokPencarian && cocokFilter

            data.card.visibility =
                if (tampil) android.view.View.VISIBLE
                else android.view.View.GONE

            if (tampil) jumlahTampil++
        }

        tvJumlahRiwayat.text = "$jumlahTampil contoh"
    }

    // MENAMPILKAN DETAIL SEMENTARA
    private fun tampilkanDetail(
        dokter: String,
        tanggal: String,
        spesialis: String,
        waktu: String,
        status: String
    ) {

        val pesan = """
            Dokter: $dokter
            Tanggal: $tanggal
            Spesialis: $spesialis
            Waktu: $waktu
            Status: $status
            
            Data ini merupakan contoh.
        """.trimIndent()

        android.app.AlertDialog.Builder(this)
            .setTitle("Detail Konsultasi")
            .setMessage(pesan)
            .setPositiveButton("Tutup", null)
            .show()
    }

    // MODEL DATA RIWAYAT
    data class Riwayat(
        val card: android.view.View,
        val namaDokter: String,
        val spesialis: String,
        val status: String
    )
}