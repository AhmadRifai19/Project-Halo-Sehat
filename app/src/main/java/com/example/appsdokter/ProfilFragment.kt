package com.example.appsdokter

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

class ProfilFragment : Fragment(R.layout.activity_profil) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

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

        // MENU PRIVASI DAN PERSETUJUAN DATA
        aturMenu(
            view,
            R.id.itemPrivasi,
            "Privasi dan Persetujuan Data",
            "Kelola privasi dan persetujuan data"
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

        // TOMBOL EDIT PROFIL
        view.findViewById<Button>(R.id.btnEditProfil)
            ?.setOnClickListener {
                val intent = Intent(
                    requireContext(),
                    EditProfilActivity::class.java
                )
                startActivity(intent)
            }

        // TOMBOL KELUAR - BUKA HALAMAN KONFIRMASI
        view.findViewById<TextView>(R.id.btnKeluar)
            ?.setOnClickListener {
                val intent = Intent(
                    requireContext(),
                    KeluarAkunActivity::class.java
                )
                startActivity(intent)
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
                    startActivity(
                        Intent(requireContext(), PrivasiPersetujuanActivity::class.java))
                }

                R.id.itemBantuan -> {
                    startActivity(
                        Intent(requireContext(), BantuanTentangActivity::class.java)
                    )
                }

                else -> {
                    // BUKA HALAMAN DETAIL PROFIL UNTUK MENU LAINNYA
                    val intent = Intent(requireContext(), DetailProfilActivity::class.java)
                    intent.putExtra("JUDUL", judul)
                    intent.putExtra("DESKRIPSI", deskripsi)
                    startActivity(intent)
                }
            }
        }
    }
}
