package com.example.appsdokter

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import com.google.android.material.bottomnavigation.BottomNavigationView
import android.content.Intent

class PilihJadwalActivity : AppCompatActivity() {

    private lateinit var etTanggal: EditText

    private var waktuTerpilih = "09:00"

    private val warnaNormal = 0xFFFFFFFF.toInt()
    private val warnaDipilih = 0xFFDCEEFF.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pilih_jadwal)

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

        val namaDokter = intent.getStringExtra("DOKTER_TERPILIH")
        val namaPoli = intent.getStringExtra("POLI_TERPILIH")
        val namaFasilitas = intent.getStringExtra("NAMA_FASILITAS")

        etTanggal = findViewById(R.id.etTanggal)

        val btnKembali = findViewById<Button>(R.id.btnKembali)
        val btnBuatJanji = findViewById<Button>(R.id.btnBuatJanji)
        val btnBackHeader = findViewById<TextView>(R.id.btnBackHeader)

        Toast.makeText(
            this,
            "Fasilitas: $namaFasilitas\n" +
                    "Poli: $namaPoli\n" +
                    "Dokter: $namaDokter",
            Toast.LENGTH_LONG
        ).show()

        // Daftar pilihan waktu
        val daftarWaktu = listOf(
            R.id.slot0800 to "08:00",
            R.id.slot0900 to "09:00",
            R.id.slot1000 to "10:00",
            R.id.slot1100 to "11:00",
            R.id.slot1300 to "13:00",
            R.id.slot1400 to "14:00",
            R.id.slot1500 to "15:00",
            R.id.slot1600 to "16:00"
        )

        // Tanggal menggunakan DatePicker
        etTanggal.setOnClickListener {
            tampilkanKalender()
        }

        etTanggal.isFocusable = false

        // Pilihan jam
        daftarWaktu.forEach { (id, waktu) ->

            val slot = findViewById<TextView>(id)

            if (waktu == "10:00") {
                slot.isEnabled = false
            } else {
                slot.setOnClickListener {
                    waktuTerpilih = waktu

                    daftarWaktu.forEach { (idSlot, jam) ->
                        val item = findViewById<TextView>(idSlot)

                        if (jam == waktuTerpilih) {
                            item.setBackgroundColor(warnaDipilih)
                            item.setTextColor(0xFF2879C7.toInt())
                        } else {
                            item.setBackgroundColor(warnaNormal)
                            item.setTextColor(0xFF334155.toInt())
                        }
                    }
                }
            }
        }

        // Kembali ke halaman sebelumnya
        btnKembali.setOnClickListener {
            finish()
        }

        btnBackHeader.setOnClickListener {
            finish()
        }

        // Buat janji
        btnBuatJanji.setOnClickListener {

            val tanggal = etTanggal.text.toString()

            if (tanggal.isEmpty()) {
                Toast.makeText(
                    this,
                    "Silakan pilih tanggal terlebih dahulu",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val intentBerhasil = Intent(this, JanjiBerhasilActivity::class.java).apply {
                putExtra("NAMA_FASILITAS", namaFasilitas)
                putExtra("POLI_TERPILIH", namaPoli)
                putExtra("DOKTER_TERPILIH", namaDokter)
                putExtra("TANGGAL_TERPILIH", tanggal)
                putExtra("WAKTU_TERPILIH", waktuTerpilih)
            }
            startActivity(intentBerhasil)
            finish()
        }
    }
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
                startActivity(Intent(this, ProfilActivity::class.java))
            }
        }
    }

    private fun tampilkanKalender() {

        val kalender = Calendar.getInstance()

        val datePicker = DatePickerDialog(
            this,
            { _, tahun, bulan, hari ->

                val tanggal = Calendar.getInstance()
                tanggal.set(tahun, bulan, hari)

                val format = SimpleDateFormat(
                    "dd/MM/yyyy",
                    Locale("id", "ID")
                )

                etTanggal.setText(format.format(tanggal.time))
            },
            kalender.get(Calendar.YEAR),
            kalender.get(Calendar.MONTH),
            kalender.get(Calendar.DAY_OF_MONTH)
        )

        datePicker.datePicker.minDate = System.currentTimeMillis()

        datePicker.show()
    }
}
