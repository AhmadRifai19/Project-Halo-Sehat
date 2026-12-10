package com.example.appsdokter

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class NearbyFacilityActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        StatusBars.apply(this, findViewById(android.R.id.content))

        setContentView(R.layout.activity_nearby_facility)

        val btnKembaliPilihan = findViewById<android.widget.ImageView>(R.id.btnKembaliPilihan)
        val btnHubungiFasilitas = findViewById<Button>(R.id.btnHubungiFasilitas)
        val btnPetunjukIGD = findViewById<Button>(R.id.btnPetunjukIGD)
        val btnKembaliBantuan = findViewById<Button>(R.id.btnKembaliBantuan)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)

        btnKembaliPilihan.setOnClickListener {
            finish()
        }

        btnKembaliBantuan.setOnClickListener {
            finish()
        }

        btnHubungiFasilitas.setOnClickListener {
            Toast.makeText(
                this,
                "Nomor fasilitas belum tersedia",
                Toast.LENGTH_SHORT
            ).show()
        }

        btnPetunjukIGD.setOnClickListener {
            Toast.makeText(
                this,
                "Mode simulasi: Petunjuk arah ke IGD RS Soegaten (1.2 km)",
                Toast.LENGTH_SHORT
            ).show()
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