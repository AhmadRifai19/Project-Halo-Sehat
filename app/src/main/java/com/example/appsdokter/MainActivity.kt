package com.example.appsdokter

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        bottomNav = findViewById(R.id.bottomNavigationView)

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.menu_beranda -> gantiFragment(BerandaFragment())
                R.id.menu_ai_konsul -> gantiFragment(AiKonsulFragment())
                R.id.menu_notifikasi -> gantiFragment(NotifikasiFragment())
                R.id.menu_profil -> gantiFragment(ProfilFragment())
            }
            true
        }

        if (savedInstanceState == null) {
            cekTargetTab(intent)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        cekTargetTab(intent)
    }

    private fun cekTargetTab(intent: Intent?) {
        when (intent?.getStringExtra("TARGET_TAB")) {
            "AI_KONSUL" -> bottomNav.selectedItemId = R.id.menu_ai_konsul
            "NOTIFIKASI" -> bottomNav.selectedItemId = R.id.menu_notifikasi
            "PROFILE" -> bottomNav.selectedItemId = R.id.menu_profil
            else -> {
                if (bottomNav.selectedItemId == R.id.menu_beranda) {
                    gantiFragment(BerandaFragment())
                } else {
                    bottomNav.selectedItemId = R.id.menu_beranda
                }
            }
        }
    }

    private fun gantiFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}