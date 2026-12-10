package com.example.appsdokter

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class QueueActiveActivity : AppCompatActivity() {

    private var queueTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_queue_active)
        StatusBars.apply(this, findViewById(android.R.id.content))

        val btnKembali = findViewById<android.widget.ImageView>(R.id.btnKembali)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)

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

        // Mulai simulasi hitung mundur 10 detik menuju panggilan antrean
        mulaiTimerAntrean()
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
                NotificationHelper.showHeadsUpNotification(
                    context = this@QueueActiveActivity,
                    notificationId = 1002,
                    title = "Giliran Antrean Anda Tiba!",
                    message = "Nomor antrean Anda sedang dipanggil. Silakan segera menuju ruang poli yang dituju."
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