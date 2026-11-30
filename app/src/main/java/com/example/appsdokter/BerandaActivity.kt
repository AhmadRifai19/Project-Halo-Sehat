package com.example.appsdokter

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class BerandaActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        bottomNav = findViewById(R.id.bottomNavigationView)

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.menu_beranda ->
                    gantiFragment(BerandaFragment())

                R.id.menu_ai_konsul ->
                    gantiFragment(AiKonsulFragment())

                R.id.menu_notifikasi ->
                    gantiFragment(NotifikasiFragment())

                R.id.menu_profil ->
                    gantiFragment(ProfilFragment())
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
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
