package com.example.appsdokter

import android.app.Activity
import android.os.Build
import android.view.View
import android.view.WindowManager
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Helper status bar yang konsisten untuk halaman-halaman Profile.
 *
 * - Warna status bar disetel ke biru (#2879C7) agar menyatu dengan header.
 * - Ikon status bar (jam/sinyal/baterai) dibuat putih (tidak light) supaya
 *   jelas di atas header biru.
 * - Padding atas (status bar) dan bawah (nav bar) diteruskan ke root view
 *   sehingga konten tidak tertutup status bar.
 */
object StatusBars {

    fun apply(activity: Activity, root: View) {
        activity.window.statusBarColor =
            ContextCompat.getColor(activity, R.color.doctor_primary)
        activity.window.navigationBarColor =
            ContextCompat.getColor(activity, android.R.color.white)

        // Gambar di bawah status bar; padding diatur manual agar tidak tertutup.
        WindowCompat.setDecorFitsSystemWindows(activity.window, false)

        // Ikon status bar putih (appearanceLightStatusBars = false).
        val controller = WindowCompat.getInsetsController(activity.window, root)
        controller.isAppearanceLightStatusBars = false
        // Navigation bar putih memakai ikon/gesture gelap agar garis hitam
        // buatan layout tidak lagi terlihat di bagian bawah layar.
        controller.isAppearanceLightNavigationBars = true

        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, bars.top, v.paddingRight, bars.bottom)
            insets
        }
    }
}
