package com.example.appsdokter

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import coil.load
import coil.transform.CircleCropTransformation
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class BerandaFragment : Fragment(R.layout.activity_beranda) {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var tvNamaPengguna: TextView
    private lateinit var imgFotoProfilBeranda: ImageView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvNamaPengguna = view.findViewById(R.id.tvNamaPengguna)
        imgFotoProfilBeranda = view.findViewById(R.id.imgFotoProfilBeranda)

        val cardBuatJanji = view.findViewById<LinearLayout>(R.id.cardBuatJanji)
        cardBuatJanji.setOnClickListener {
            startActivity(Intent(requireContext(), ActivityPilihFasilitas::class.java))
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
            startActivity(Intent(requireContext(), EmergencyActivity::class.java))
        }

        val cardCekAntrean = view.findViewById<LinearLayout>(R.id.cardCekAntrean)
        cardCekAntrean.setOnClickListener {
            startActivity(Intent(requireContext(), QueueActiveActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        tampilkanProfilPengguna()
    }

    private fun tampilkanProfilPengguna() {
        val ctx = context ?: return
        val sharedPreferences = ctx.getSharedPreferences("ProfilUser", Context.MODE_PRIVATE)
        val namaLokal = sharedPreferences.getString("nama_tampilan", "")?.trim() ?: ""
        val fotoLokal = sharedPreferences.getString("photo_url", null)

        // Tampilkan data lokal lebih dulu agar tidak ada jeda kosong
        tvNamaPengguna.text = if (namaLokal.isNotEmpty()) "Halo, $namaLokal" else "Halo, pengguna"
        if (!fotoLokal.isNullOrEmpty()) {
            tampilkanFoto(fotoLokal)
        }

        val uid = auth.currentUser?.uid ?: return

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val snapshot = firestore.collection("users")
                    .document(uid)
                    .get()
                    .await()

                // Prioritaskan nama_tampilan dari Edit Profil, fallback ke field nama
                val namaDb = snapshot.getString("nama_tampilan")?.trim()
                    ?.takeIf { it.isNotEmpty() }
                    ?: snapshot.getString("nama")?.trim()

                val fotoDb = snapshot.getString("photo_url")

                if (!namaDb.isNullOrEmpty()) {
                    tvNamaPengguna.text = "Halo, $namaDb"
                    sharedPreferences.edit().putString("nama_tampilan", namaDb).apply()
                }
                if (!fotoDb.isNullOrEmpty()) {
                    tampilkanFoto(fotoDb)
                    sharedPreferences.edit().putString("photo_url", fotoDb).apply()
                }
            } catch (e: Exception) {
                android.util.Log.e("Beranda", "Gagal memuat profil: ${e.message}")
            }
        }
    }

    private fun tampilkanFoto(url: String) {
        imgFotoProfilBeranda.load(url) {
            crossfade(true)
            transformations(CircleCropTransformation())
            placeholder(R.drawable.profile_avatar)
            error(R.drawable.profile_avatar)
        }
    }
}