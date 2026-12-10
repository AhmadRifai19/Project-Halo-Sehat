package com.example.appsdokter

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Status bar normal seperti HP asli: tanpa edge-to-edge.
        window.statusBarColor = android.graphics.Color.rgb(40, 121, 199)
        window.navigationBarColor = android.graphics.Color.WHITE
        window.decorView.systemUiVisibility = 0
        setContentView(R.layout.activity_main)

        NotificationHelper.createNotificationChannel(this)
        mintaIzinNotifikasi()

        // Beri padding atas status bar ke container agar tidak menabrak
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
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

    private fun mintaIzinNotifikasi() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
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