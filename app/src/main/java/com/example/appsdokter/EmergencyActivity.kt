package com.example.appsdokter

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class EmergencyActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_emergency)

        val hubungiBantuan = findViewById<LinearLayout>(R.id.cardHubungi)
        val cariFasilitas = findViewById<LinearLayout>(R.id.cardFasilitas)

        hubungiBantuan.setOnClickListener {
            Toast.makeText(
                this,
                "Informasi kontak bantuan darurat",
                Toast.LENGTH_SHORT
            ).show()
        }

        cariFasilitas.setOnClickListener {
            Toast.makeText(
                this,
                "Mencari fasilitas kesehatan terdekat",
                Toast.LENGTH_SHORT
            ).show()
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.menu_beranda -> finish()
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