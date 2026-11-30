package com.example.appsdokter

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class QueueActiveActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_queue_active)

        val btnKembali = findViewById<LinearLayout>(R.id.btnKembali)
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
    }

    private fun bukaTabBeranda(targetTab: String) {
        val intent = Intent(this, BerandaActivity::class.java).apply {
            putExtra("TARGET_TAB", targetTab)
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
        finish()
    }
}