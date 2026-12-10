package com.example.appsdokter

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await


class BerandaFragment : Fragment(R.layout.activity_beranda) {

    private val firestore = FirebaseFirestore.getInstance()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val cardBuatJanji = view.findViewById<LinearLayout>(
            R.id.cardBuatJanji
        )

        cardBuatJanji.setOnClickListener {
            val intent = Intent(
                requireContext(),
                ActivityPilihFasilitas::class.java
            )
            startActivity(intent)
        }

        val viewPager = view.findViewById<ViewPager2>(R.id.viewPagerBanner)
        val bannerList = listOf(
            R.drawable.ai_health_banner,
            R.drawable.ai_health_banner1,
            R.drawable.ai_health_banner2
        )
        viewPager.adapter = BannerAdapter(bannerList)

        val cardGawatDarurat = view.findViewById<LinearLayout>(R.id.cardGawatDarurat)
        cardGawatDarurat.setOnClickListener {
            val intent = Intent(requireContext(), EmergencyActivity::class.java)
            startActivity(intent)
        }

        val cardCekAntrean = view.findViewById<LinearLayout>(R.id.cardCekAntrean)
        cardCekAntrean.setOnClickListener {
            val intent = Intent(requireContext(), QueueActiveActivity::class.java)
            startActivity(intent)
        }

        tvNamaPengguna = view.findViewById(R.id.tvNamaPengguna)
        tampilkanNamaPengguna()
    }

    private lateinit var tvNamaPengguna: TextView

    /**
     * Ambil nama pengguna dari Firestore (users/{uid}, field "nama") lalu
     * tampilkan sebagai sapaan "Halo, <nama>".
     */
    private fun tampilkanNamaPengguna() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        // Default saat belum ada data.
        tvNamaPengguna.text = "Halo, pengguna"

        if (uid == null) return

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val snapshot = firestore.collection("users")
                    .document(uid)
                    .get()
                    .await()

                val nama = snapshot.getString("nama")?.trim()
                val sapaan = if (!nama.isNullOrEmpty()) {
                    "Halo, $nama"
                } else {
                    "Halo, pengguna"
                }
                tvNamaPengguna.text = sapaan
            } catch (e: Exception) {
                android.util.Log.e("Beranda", "Gagal memuat nama: ${e.message}")
            }
        }
    }
}
