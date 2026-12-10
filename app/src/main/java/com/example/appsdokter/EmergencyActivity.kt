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
        StatusBars.apply(this, findViewById(android.R.id.content))

        findViewById<android.widget.ImageView>(R.id.btnBackEmergency).setOnClickListener { finish() }

        val hubungiBantuan = findViewById<LinearLayout>(R.id.cardHubungi)
        val cariFasilitas = findViewById<LinearLayout>(R.id.cardFasilitas)

        hubungiBantuan.setOnClickListener {
            val intent = Intent(this, EmergencyContactActivity::class.java)
            startActivity(intent)
        }

        cariFasilitas.setOnClickListener {
            val intent = Intent(this, NearbyFacilityActivity::class.java)
            startActivity(intent)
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
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("TARGET_TAB", targetTab)
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
        finish()
    }
}