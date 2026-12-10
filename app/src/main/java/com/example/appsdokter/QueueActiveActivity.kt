package com.example.appsdokter

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class QueueActiveActivity : AppCompatActivity() {

    private var queueTimer: CountDownTimer? = null

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val firestore by lazy { FirebaseFirestore.getInstance() }

    private lateinit var tvBadgeAntrean: TextView
    private lateinit var tvNomorAntrean: TextView
    private lateinit var tvPoliFasilitas: TextView
    private lateinit var tvWaktuTunggu: TextView
    private lateinit var tvAntreanSaatIni: TextView
    private lateinit var tvSisaAntrean: TextView
    private lateinit var tvLokasiPoli: TextView
    private lateinit var tvDokterPoli: TextView
    private lateinit var tvJamPoli: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_queue_active)
        StatusBars.apply(this, findViewById(android.R.id.content))

        val btnKembali = findViewById<ImageView>(R.id.btnKembali)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)

        tvBadgeAntrean = findViewById(R.id.tvBadgeAntrean)
        tvNomorAntrean = findViewById(R.id.tvNomorAntrean)
        tvPoliFasilitas = findViewById(R.id.tvPoliFasilitas)
        tvWaktuTunggu = findViewById(R.id.tvWaktuTunggu)
        tvAntreanSaatIni = findViewById(R.id.tvAntreanSaatIni)
        tvSisaAntrean = findViewById(R.id.tvSisaAntrean)
        tvLokasiPoli = findViewById(R.id.tvLokasiPoli)
        tvDokterPoli = findViewById(R.id.tvDokterPoli)
        tvJamPoli = findViewById(R.id.tvJamPoli)

        btnKembali.setOnClickListener {
            finish()
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.menu_beranda -> bukaTabBeranda("BERANDA")
                R.id.menu_ai_konsul -> bukaTabBeranda("AI_KONSUL")
                R.id.menu_notifikasi -> bukaTabBeranda("NOTIFIKASI")
                R.id.menu_profil -> bukaTabBeranda("PROFILE")
            }
            true
        }

        // Muat data janji temu aktif
        muatDataAntrean()

        // Mulai simulasi hitung mundur 10 detik menuju panggilan antrean
        mulaiTimerAntrean()
    }

    private fun muatDataAntrean() {
        val prefs = getSharedPreferences("JanjiTemu", MODE_PRIVATE)
        val poliLokal = prefs.getString("poli", null)
        val fasilitasLokal = prefs.getString("fasilitas", null)
        val dokterLokal = prefs.getString("nama_dokter", null)
        val tanggalLokal = prefs.getString("tanggal", null)
        val jamLokal = prefs.getString("jam", null)
        val statusLokal = prefs.getString("status", null)

        if (!dokterLokal.isNullOrEmpty()) {
            tampilkanData(
                poli = poliLokal ?: "Poli Umum",
                fasilitas = fasilitasLokal ?: "-",
                dokter = dokterLokal,
                tanggal = tanggalLokal ?: "-",
                jam = jamLokal ?: "",
                status = statusLokal ?: "Terjadwal"
            )
        }

        // Sinkronisasi dari Firestore jika user login
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("janji_temu")
            .whereEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { snapshot ->
                val doc = snapshot.documents.maxByOrNull { it.getLong("createdAt") ?: 0L }
                    ?: return@addOnSuccessListener

                val poli = doc.getString("poli") ?: "Poli Umum"
                val fasilitas = doc.getString("fasilitas") ?: "-"
                val dokter = doc.getString("nama_dokter") ?: "Dokter"
                val tanggal = doc.getString("tanggal") ?: "-"
                val jam = doc.getString("jam") ?: ""
                val status = doc.getString("status") ?: "Terjadwal"

                tampilkanData(poli, fasilitas, dokter, tanggal, jam, status)
            }
    }

    private fun tampilkanData(
        poli: String,
        fasilitas: String,
        dokter: String,
        tanggal: String,
        jam: String,
        status: String
    ) {
        tvBadgeAntrean.text = status
        tvPoliFasilitas.text = "$poli – $fasilitas"
        tvLokasiPoli.text = fasilitas
        tvDokterPoli.text = dokter
        tvJamPoli.text = if (jam.isNotEmpty()) "$tanggal • $jam" else tanggal
    }

    private fun mulaiTimerAntrean() {
        Toast.makeText(
            this,
            "Simulasi antrean dimulai: pengingat akan muncul dalam 10 detik",
            Toast.LENGTH_SHORT
        ).show()

        queueTimer?.cancel()
        queueTimer = object : CountDownTimer(10_000L, 1_000L) {
            override fun onTick(millisUntilFinished: Long) {
                // Timer berjalan 10 detik di latar depan
            }

            override fun onFinish() {
                // Update tampilan status menjadi dipanggil
                tvBadgeAntrean.text = "Dipanggil"
                tvWaktuTunggu.text = "Sekarang"
                tvAntreanSaatIni.text = tvNomorAntrean.text
                tvSisaAntrean.text = "0 orang"

                NotificationHelper.showHeadsUpNotification(
                    context = this@QueueActiveActivity,
                    notificationId = 1002,
                    title = "Giliran Antrean Anda Tiba!",
                    message = "Nomor antrean Anda sedang dipanggil. Silakan segera menuju ${tvPoliFasilitas.text}."
                )
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        queueTimer?.cancel()
    }

    private fun bukaTabBeranda(targetTab: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("TARGET_TAB", targetTab)
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
        finish()
    }
}