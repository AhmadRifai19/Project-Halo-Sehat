package com.example.appsdokter

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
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
import com.google.firebase.firestore.Query
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class BerandaFragment : Fragment(R.layout.activity_beranda) {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var tvNamaPengguna: TextView
    private lateinit var imgFotoProfilBeranda: ImageView

    // Komponen Janji Temu Mendatang
    private lateinit var layoutJanjiKosong: LinearLayout
    private lateinit var layoutJanjiAktif: LinearLayout
    private lateinit var tvPoliJanji: TextView
    private lateinit var tvStatusJanji: TextView
    private lateinit var tvDokterJanji: TextView
    private lateinit var tvFasilitasJanji: TextView
    private lateinit var tvWaktuJanji: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvNamaPengguna = view.findViewById(R.id.tvNamaPengguna)
        imgFotoProfilBeranda = view.findViewById(R.id.imgFotoProfilBeranda)

        layoutJanjiKosong = view.findViewById(R.id.layoutJanjiKosong)
        layoutJanjiAktif = view.findViewById(R.id.layoutJanjiAktif)
        tvPoliJanji = view.findViewById(R.id.tvPoliJanji)
        tvStatusJanji = view.findViewById(R.id.tvStatusJanji)
        tvDokterJanji = view.findViewById(R.id.tvDokterJanji)
        tvFasilitasJanji = view.findViewById(R.id.tvFasilitasJanji)
        tvWaktuJanji = view.findViewById(R.id.tvWaktuJanji)

        val bukaPilihFasilitas = {
            startActivity(Intent(requireContext(), ActivityPilihFasilitas::class.java))
        }

        // Kartu Buat Janji & Tombol Cari Dokter -> ActivityPilihFasilitas
        view.findViewById<LinearLayout>(R.id.cardBuatJanji).setOnClickListener {
            bukaPilihFasilitas()
        }
        view.findViewById<Button>(R.id.btnCariDokter).setOnClickListener {
            bukaPilihFasilitas()
        }

        // Klik kartu janji temu aktif -> buka halaman antrean aktif
        layoutJanjiAktif.setOnClickListener {
            startActivity(Intent(requireContext(), QueueActiveActivity::class.java))
        }

        val viewPager = view.findViewById<ViewPager2>(R.id.viewPagerBanner)
        val bannerList = listOf(
            R.drawable.ai_health_banner,
            R.drawable.ai_health_banner1,
            R.drawable.ai_health_banner2
        )
        viewPager.adapter = BannerAdapter(bannerList)

        view.findViewById<LinearLayout>(R.id.cardGawatDarurat).setOnClickListener {
            startActivity(Intent(requireContext(), EmergencyActivity::class.java))
        }

        view.findViewById<LinearLayout>(R.id.cardCekAntrean).setOnClickListener {
            startActivity(Intent(requireContext(), QueueActiveActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        tampilkanProfilPengguna()
        muatJanjiTemuMendatang()
    }

    private fun muatJanjiTemuMendatang() {
        val ctx = context ?: return
        val prefs = ctx.getSharedPreferences("JanjiTemu", Context.MODE_PRIVATE)
        val dokterLokal = prefs.getString("nama_dokter", null)
        val statusLokal = prefs.getString("status", "") ?: ""

        // 1. Tampilkan dari SharedPreferences dulu agar instan
        if (!dokterLokal.isNullOrEmpty() &&
            !statusLokal.equals("Selesai", ignoreCase = true) &&
            !statusLokal.equals("Dibatalkan", ignoreCase = true)
        ) {
            tampilkanJanjiAktif(
                poli = prefs.getString("poli", "Konsultasi") ?: "Konsultasi",
                dokter = dokterLokal,
                fasilitas = prefs.getString("fasilitas", "-") ?: "-",
                tanggal = prefs.getString("tanggal", "-") ?: "-",
                jam = prefs.getString("jam", "") ?: "",
                status = statusLokal.ifEmpty { "Terjadwal" }
            )
        } else {
            tampilkanJanjiKosong()
        }

        // 2. Sinkronisasi dari Firestore (sorting di Kotlin agar tidak butuh Composite Index)
        val uid = auth.currentUser?.uid ?: return

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val snapshot = firestore.collection("janji_temu")
                    .whereEqualTo("userId", uid)
                    .get()
                    .await()

                val doc = snapshot.documents.maxByOrNull { it.getLong("createdAt") ?: 0L }
                if (doc == null) {
                    if (dokterLokal.isNullOrEmpty()) tampilkanJanjiKosong()
                    return@launch
                }

                val status = doc.getString("status")?.trim().orEmpty().ifEmpty { "Terjadwal" }
                if (status.equals("Selesai", ignoreCase = true) ||
                    status.equals("Dibatalkan", ignoreCase = true)
                ) {
                    tampilkanJanjiKosong()
                    return@launch
                }

                val dokter = doc.getString("nama_dokter") ?: doc.getString("dokter") ?: "Dokter"
                val poli = doc.getString("poli") ?: doc.getString("spesialis") ?: "Konsultasi"
                val fasilitas = doc.getString("fasilitas") ?: doc.getString("rumah_sakit") ?: "-"
                val tanggal = doc.getString("tanggal") ?: "-"
                val jam = doc.getString("jam") ?: ""

                tampilkanJanjiAktif(poli, dokter, fasilitas, tanggal, jam, status)

            } catch (e: Exception) {
                android.util.Log.e("Beranda", "Gagal memuat janji temu: ${e.message}")
            }
        }
    }

    private fun tampilkanJanjiAktif(
        poli: String,
        dokter: String,
        fasilitas: String,
        tanggal: String,
        jam: String,
        status: String
    ) {
        tvPoliJanji.text = poli
        tvDokterJanji.text = dokter
        tvFasilitasJanji.text = fasilitas
        tvWaktuJanji.text = if (jam.isNotEmpty()) "$tanggal • $jam" else tanggal
        tvStatusJanji.text = status

        when {
            status.contains("menunggu", ignoreCase = true) -> {
                tvStatusJanji.setTextColor(Color.parseColor("#B45309"))
            }
            status.contains("berlangsung", ignoreCase = true) ||
                    status.contains("dipanggil", ignoreCase = true) -> {
                tvStatusJanji.setTextColor(Color.parseColor("#15803D"))
            }
            else -> {
                tvStatusJanji.setTextColor(Color.parseColor("#185FA5"))
            }
        }

        layoutJanjiKosong.visibility = View.GONE
        layoutJanjiAktif.visibility = View.VISIBLE
    }

    private fun tampilkanJanjiKosong() {
        layoutJanjiAktif.visibility = View.GONE
        layoutJanjiKosong.visibility = View.VISIBLE
    }

    private fun tampilkanProfilPengguna() {
        val ctx = context ?: return
        val sharedPreferences = ctx.getSharedPreferences("ProfilUser", Context.MODE_PRIVATE)
        val namaLokal = sharedPreferences.getString("nama_tampilan", "")?.trim() ?: ""
        val fotoLokal = sharedPreferences.getString("photo_url", null)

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