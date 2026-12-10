package com.example.appsdokter

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class PilihJadwalActivity : AppCompatActivity() {

    private lateinit var etTanggal: EditText

    private var waktuTerpilih = "09:00"

    private val warnaNormal = 0xFFFFFFFF.toInt()
    private val warnaDipilih = 0xFFDCEEFF.toInt()

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val firestore by lazy { FirebaseFirestore.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pilih_jadwal)
        StatusBars.apply(this, findViewById(android.R.id.content))

        // Bottom Navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.menu_beranda -> bukaTabBeranda("BERANDA")
                R.id.menu_ai_konsul -> bukaTabBeranda("AI_KONSUL")
                R.id.menu_notifikasi -> bukaTabBeranda("NOTIFIKASI")
                R.id.menu_profil -> bukaTabBeranda("PROFILE")
            }
            true
        }

        val namaDokter = intent.getStringExtra("DOKTER_TERPILIH") ?: "Dokter"
        val namaPoli = intent.getStringExtra("POLI_TERPILIH") ?: "Poli Umum"
        val namaFasilitas = intent.getStringExtra("NAMA_FASILITAS") ?: "-"

        etTanggal = findViewById(R.id.etTanggal)

        val btnKembali = findViewById<Button>(R.id.btnKembali)
        val btnBuatJanji = findViewById<Button>(R.id.btnBuatJanji)
        val btnBackHeader = findViewById<ImageView>(R.id.btnBackHeader)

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

        etTanggal.setOnClickListener { tampilkanKalender() }
        etTanggal.isFocusable = false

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

        btnKembali.setOnClickListener { finish() }
        btnBackHeader.setOnClickListener { finish() }

        // Buat janji -> Simpan ke SharedPreferences & Firestore
        btnBuatJanji.setOnClickListener {
            val tanggal = etTanggal.text.toString().trim()

            if (tanggal.isEmpty()) {
                Toast.makeText(
                    this,
                    "Silakan pilih tanggal terlebih dahulu",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            btnBuatJanji.isEnabled = false
            btnBuatJanji.text = "Menyimpan..."

            val statusAwal = "Terjadwal"
            val createdAt = System.currentTimeMillis()

            // 1. Simpan lokal agar langsung tampil di Beranda
            getSharedPreferences("JanjiTemu", MODE_PRIVATE).edit()
                .putString("fasilitas", namaFasilitas)
                .putString("poli", namaPoli)
                .putString("nama_dokter", namaDokter)
                .putString("tanggal", tanggal)
                .putString("jam", "$waktuTerpilih WIB")
                .putString("status", statusAwal)
                .putLong("createdAt", createdAt)
                .apply()

            // 2. Simpan ke Firestore (jika user login)
            val uid = auth.currentUser?.uid
            val bukaHalamanBerhasil = {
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

            if (uid != null) {
                val dataJanji = hashMapOf(
                    "userId" to uid,
                    "fasilitas" to namaFasilitas,
                    "poli" to namaPoli,
                    "nama_dokter" to namaDokter,
                    "tanggal" to tanggal,
                    "jam" to "$waktuTerpilih WIB",
                    "status" to statusAwal,
                    "createdAt" to createdAt
                )

                firestore.collection("janji_temu")
                    .add(dataJanji)
                    .addOnCompleteListener {
                        bukaHalamanBerhasil()
                    }
            } else {
                bukaHalamanBerhasil()
            }
        }
    }

    private fun bukaTabBeranda(tab: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("TARGET_TAB", tab)
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
        finish()
    }

    private fun tampilkanKalender() {
        val kalender = Calendar.getInstance()
        val datePicker = DatePickerDialog(
            this,
            { _, tahun, bulan, hari ->
                val tanggal = Calendar.getInstance()
                tanggal.set(tahun, bulan, hari)
                val format = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID"))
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