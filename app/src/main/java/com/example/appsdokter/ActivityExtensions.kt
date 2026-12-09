package com.example.appsdokter

import android.app.Activity
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.EditText
import android.widget.ScrollView

/**
 * Helper ekstensi untuk transisi activity yang kompatibel dengan Android 14 (API 34) ke atas
 * dan Android versi sebelumnya.
 */
fun Activity.applyTransition(enterAnim: Int, exitAnim: Int) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        overrideActivityTransition(Activity.OVERRIDE_TRANSITION_OPEN, enterAnim, exitAnim)
    } else {
        @Suppress("DEPRECATION")
        overridePendingTransition(enterAnim, exitAnim)
    }
}

/**
 * Saat sebuah input mendapat fokus, ScrollView induknya digeser agar
 * input tersebut tetap terlihat di atas keyboard.
 */
fun Activity.jagaInputTerlihat() {
    val root = window.decorView
    root.viewTreeObserver.addOnGlobalFocusChangeListener(
        ViewTreeObserver.OnGlobalFocusChangeListener { _, newFocus ->
            val input = newFocus as? EditText ?: return@OnGlobalFocusChangeListener
            val scroll = input.cariScrollView() ?: return@OnGlobalFocusChangeListener
            scroll.post {
                val lokasi = IntArray(2)
                val lokasiScroll = IntArray(2)
                input.getLocationOnScreen(lokasi)
                scroll.getLocationOnScreen(lokasiScroll)
                val posisiDalamScroll = lokasi[1] - lokasiScroll[1] + scroll.scrollY
                val target = (posisiDalamScroll - scroll.height / 3).coerceAtLeast(0)
                scroll.smoothScrollTo(0, target)
            }
        }
    )
}

private fun View.cariScrollView(): ScrollView? {
    var induk = parent
    while (induk is ViewGroup) {
        if (induk is ScrollView) return induk
        induk = induk.parent
    }
    return null
}

fun Activity.applyExitTransition(enterAnim: Int, exitAnim: Int) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        overrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE, enterAnim, exitAnim)
    } else {
        @Suppress("DEPRECATION")
        overridePendingTransition(enterAnim, exitAnim)
    }
}
