package com.example.appsdokter

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import coil.load
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfilFragment : Fragment(R.layout.activity_profil) {

    private var imgFotoProfil: ImageView? = null
    private var tvNamaProfil: TextView? = null

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val firestore by lazy { FirebaseFirestore.getInstance() }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        imgFotoProfil = view.findViewById(R.id.imgFotoProfil)
        tvNamaProfil = view.findViewById(R.id.tvNamaProfil)

        // MENU INFORMASI PRIBADI
        aturMenu(
            view,
            R.id.itemInformasiPribadi,
            "Informasi Pribadi",
            "Kelola informasi akun Anda"
        )

        // MENU IDENTITAS DAN ALAMAT
        aturMenu(
            view,
            R.id.itemIdentitas,
            "Identitas dan Alamat",
            "Kelola identitas dan alamat"
        )

        // MENU KONTAK AKUN
        aturMenu(
            view,
            R.id.itemKontak,
            "Kontak Akun",
            "Kelola email dan nomor HP"
        )

        // MENU PROFIL KESEHATAN
        aturMenu(
            view,
            R.id.itemProfilKesehatan,
            "Profil Kesehatan",
            "Kelola informasi kesehatan"
        )

        // MENU RIWAYAT KONSULTASI
        aturMenu(
            view,
            R.id.itemRiwayatKonsultasi,
            "Riwayat Konsultasi",
            "Lihat riwayat konsultasi Anda"
        )

        // MENU KEAMANAN AKUN
        aturMenu(
            view,
            R.id.itemKeamanan,
            "Keamanan Akun",
            "Kelola keamanan akun"
        )

        // MENU PENGATURAN NOTIFIKASI
        aturMenu(
            view,
            R.id.itemNotifikasi,
            "Pengaturan Notifikasi",
            "Atur pemberitahuan aplikasi"
        )

        // MENU PRIVASI DAN PERSETUJUAN DATA
        aturMenu(
            view,
            R.id.itemPrivasi,
            "Privasi dan Persetujuan Data",
            "Kelola privasi dan persetujuan data"
        )

        // MENU BANTUAN DAN TENTANG APLIKASI
        aturMenu(
            view,
            R.id.itemBantuan,
            "Bantuan dan Tentang Aplikasi",
            "Pusat bantuan dan informasi aplikasi"
        )

        // BUKA EDIT PROFIL (Tombol Edit Profil, Foto, dan Teks "Ubah foto profil")
        val bukaEditProfil = {
            startActivity(Intent(requireContext(), EditProfilActivity::class.java))
        }
        view.findViewById<Button>(R.id.btnEditProfil)?.setOnClickListener { bukaEditProfil() }
        view.findViewById<LinearLayout>(R.id.btnUbahFoto)?.setOnClickListener { bukaEditProfil() }
        imgFotoProfil?.setOnClickListener { bukaEditProfil() }

        // TOMBOL KELUAR - BUKA HALAMAN KONFIRMASI
        view.findViewById<TextView>(R.id.btnKeluar)
            ?.setOnClickListener {
                startActivity(Intent(requireContext(), KeluarAkunActivity::class.java))
            }
    }

    override fun onResume() {
        super.onResume()
        loadProfilData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        imgFotoProfil = null
        tvNamaProfil = null
    }

    private fun loadProfilData() {
        val ctx = context ?: return
        val sharedPreferences = ctx.getSharedPreferences("ProfilUser", Context.MODE_PRIVATE)
        val namaLokal = sharedPreferences.getString("nama_tampilan", "") ?: ""
        val fotoLokal = sharedPreferences.getString("photo_url", null)

        if (namaLokal.isNotEmpty()) {
            tvNamaProfil?.text = namaLokal
        }
        if (!fotoLokal.isNullOrEmpty()) {
            tampilkanFoto(fotoLokal)
        }

        // Sinkronisasi dari Firestore jika user sudah login
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                if (!isAdded || view == null) return@addOnSuccessListener

                if (doc.exists()) {
                    val namaDb = doc.getString("nama_tampilan")
                    val fotoDb = doc.getString("photo_url")

                    if (!namaDb.isNullOrEmpty()) {
                        tvNamaProfil?.text = namaDb
                        sharedPreferences.edit().putString("nama_tampilan", namaDb).apply()
                    }
                    if (!fotoDb.isNullOrEmpty()) {
                        tampilkanFoto(fotoDb)
                        sharedPreferences.edit().putString("photo_url", fotoDb).apply()
                    }
                }
            }
    }

    private fun tampilkanFoto(url: String) {
        imgFotoProfil?.load(url) {
            crossfade(true)
            placeholder(R.drawable.ic_profile_placeholder)
            error(R.drawable.ic_profile_placeholder)
        }
    }

    // FUNGSI NAVIGASI SETIAP MENU
    private fun aturMenu(
        rootView: View,
        viewId: Int,
        judul: String,
        deskripsi: String
    ) {
        val menu = rootView.findViewById<View>(viewId) ?: return

        // Mengatur judul dan deskripsi menu
        menu.findViewById<TextView>(R.id.tvMenuTitle)?.text = judul
        menu.findViewById<TextView>(R.id.tvMenuSubtitle)?.text = deskripsi

        // Set ikon khusus agar setiap menu mudah dikenali.
        val ikon = when (viewId) {
            R.id.itemInformasiPribadi -> R.drawable.ic_user_round
            R.id.itemIdentitas -> R.drawable.ic_location
            R.id.itemKontak -> R.drawable.ic_address_book
            R.id.itemProfilKesehatan -> R.drawable.ic_stethoscope
            R.id.itemRiwayatKonsultasi -> R.drawable.ic_clock
            R.id.itemKeamanan -> R.drawable.ic_shield_lock
            R.id.itemNotifikasi -> R.drawable.ic_bell
            R.id.itemPrivasi -> R.drawable.ic_shield_lock
            R.id.itemBantuan -> R.drawable.ic_help_circle
            else -> R.drawable.ic_profile_placeholder
        }
        menu.findViewById<ImageView>(R.id.ivMenuIcon)?.apply {
            setImageResource(ikon)
            setColorFilter(android.graphics.Color.rgb(40, 121, 199))
        }

        // Aksi ketika menu diklik
        menu.setOnClickListener {
            when (viewId) {
                R.id.itemInformasiPribadi -> {
                    startActivity(Intent(requireContext(), InformasiPribadiActivity::class.java))
                }
                R.id.itemIdentitas -> {
                    startActivity(Intent(requireContext(), IdentitasAlamatActivity::class.java))
                }
                R.id.itemKontak -> {
                    startActivity(Intent(requireContext(), KontakAkunActivity::class.java))
                }
                R.id.itemKeamanan -> {
                    startActivity(Intent(requireContext(), KeamananAkunActivity::class.java))
                }
                R.id.itemNotifikasi -> {
                    startActivity(Intent(requireContext(), PengaturanNotifikasiActivity::class.java))
                }
                R.id.itemProfilKesehatan -> {
                    startActivity(Intent(requireContext(), ProfilKesehatanActivity::class.java))
                }
                R.id.itemRiwayatKonsultasi -> {
                    startActivity(Intent(requireContext(), RiwayatKonsultasiActivity::class.java))
                }
                R.id.itemPrivasi -> {
                    startActivity(Intent(requireContext(), PrivasiPersetujuanActivity::class.java))
                }
                R.id.itemBantuan -> {
                    startActivity(Intent(requireContext(), BantuanTentangActivity::class.java))
                }
                else -> {
                    val intent = Intent(requireContext(), DetailProfilActivity::class.java)
                    intent.putExtra("JUDUL", judul)
                    intent.putExtra("DESKRIPSI", deskripsi)
                    startActivity(intent)
                }
            }
        }
    }
}