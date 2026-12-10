package com.example.appsdokter

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class EmergencyContactActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        StatusBars.apply(this, findViewById(android.R.id.content))

        setContentView(R.layout.activity_emergency_contact)

        val btnKembaliPilihan = findViewById<android.widget.ImageView>(R.id.btnKembaliPilihan)
        val btnHubungiFasilitas = findViewById<Button>(R.id.btnHubungiFasilitas)
        val btnCariFasilitas = findViewById<Button>(R.id.btnCariFasilitas)
        val btnKembaliBantuan = findViewById<Button>(R.id.btnKembaliBantuan)

        btnKembaliPilihan.setOnClickListener {
            finish()
        }

        btnCariFasilitas.setOnClickListener {
            val intent = Intent(this, NearbyFacilityActivity::class.java)
            startActivity(intent)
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
    }
}