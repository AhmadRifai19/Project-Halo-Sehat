
package com.example.appsdokter

import android.os.Bundle
import android.text.InputType
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class ProfilKesehatanActivity : AppCompatActivity() {

    private val prefs by lazy {
        getSharedPreferences("ProfilKesehatan", MODE_PRIVATE)
    }

    private lateinit var tvProgres: TextView
    private lateinit var progress: ProgressBar
    private lateinit var tvAlergi: TextView
    private lateinit var tvRiwayat: TextView
    private lateinit var tvObat: TextView
    private lateinit var tvGolonganDarah: TextView
    private lateinit var tvTinggiBerat: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profil_kesehatan)

        StatusBars.apply(this, findViewById(android.R.id.content))

        tvProgres = findViewById(R.id.tvProgresKesehatan)
        progress = findViewById(R.id.progressKesehatan)
        tvAlergi = findViewById(R.id.tvStatusAlergi)
        tvRiwayat = findViewById(R.id.tvStatusRiwayat)
        tvObat = findViewById(R.id.tvStatusObat)
        tvGolonganDarah = findViewById(R.id.tvGolonganDarah)
        tvTinggiBerat = findViewById(R.id.tvTinggiBerat)

        // Tombol kembali di header Profil Kesehatan
        findViewById<ImageView>(R.id.btnBackKesehatan).setOnClickListener {
            finish()
        }

        findViewById<TextView>(R.id.btnTambahAlergi).setOnClickListener {
            tampilkanInput(
                "Alergi",
                "Contoh: alergi udang atau tidak ada",
                "alergi",
                tvAlergi
            )
        }

        findViewById<TextView>(R.id.btnTambahRiwayat).setOnClickListener {
            tampilkanInput(
                "Riwayat kesehatan",
                "Masukkan riwayat kesehatan Anda",
                "riwayat",
                tvRiwayat
            )
        }

        findViewById<TextView>(R.id.btnTambahObat).setOnClickListener {
            tampilkanInput(
                "Obat yang dikonsumsi",
                "Masukkan nama obat dan dosisnya",
                "obat",
                tvObat
            )
        }

        findViewById<TextView>(R.id.btnEditDataLainnya).setOnClickListener {
            tampilkanDataLainnya()
        }

        findViewById<Button>(R.id.btnPerbaruiProfilKesehatan)
            .setOnClickListener {
                perbaruiTampilan()
                Toast.makeText(
                    this,
                    "Data profil kesehatan telah diperbarui",
                    Toast.LENGTH_SHORT
                ).show()
            }

        lifecycleScope.launch { muatDataDariSumberUtama() }
    }

    private suspend fun muatDataDariSumberUtama() {
        val data = UserProfileRepository.loadProfile()
        val prefsEditor = prefs.edit()

        data["riwayat_alergi"]?.let { prefsEditor.putString("alergi", it) }
        data["riwayat"]?.let { prefsEditor.putString("riwayat", it) }
        data["obat"]?.let { prefsEditor.putString("obat", it) }
        data["golongan_darah"]?.let { prefsEditor.putString("golongan_darah", it) }
        data["tinggi"]?.let { prefsEditor.putString("tinggi", it) }
        data["berat"]?.let { prefsEditor.putString("berat", it) }
        prefsEditor.apply()

        perbaruiTampilan()
    }

    private fun simpanKesehatanKeFirestore(data: Map<String, String>) {
        lifecycleScope.launch {
            val berhasil = UserProfileRepository.saveProfile(data)
            if (!berhasil) {
                Toast.makeText(
                    this@ProfilKesehatanActivity,
                    "Tersimpan lokal. Data online akan disinkronkan saat login.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun tampilkanInput(
        judul: String,
        petunjuk: String,
        kunci: String,
        tampilan: TextView
    ) {
        val input = EditText(this).apply {
            hint = petunjuk
            setText(prefs.getString(kunci, ""))
            minLines = 2
            maxLines = 4
            inputType = InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_MULTI_LINE
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 8, 24, 0)
            addView(
                input,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }

        AlertDialog.Builder(this)
            .setTitle(judul)
            .setView(container)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                val isi = input.text.toString().trim()

                if (isi.isNotEmpty()) {
                    prefs.edit().putString(kunci, isi).apply()
                    val fieldFirestore = if (kunci == "alergi") "riwayat_alergi" else kunci
                    simpanKesehatanKeFirestore(mapOf(fieldFirestore to isi))
                    tampilan.text = isi
                    perbaruiTampilan()

                    Toast.makeText(
                        this,
                        "$judul berhasil disimpan",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        this,
                        "Silakan isi data terlebih dahulu",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .show()
    }

    private fun tampilkanDataLainnya() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 8, 24, 0)
        }

        fun buatInput(label: String, kunci: String): EditText {
            val editText = EditText(this).apply {
                hint = label
                setText(prefs.getString(kunci, ""))
                inputType = InputType.TYPE_CLASS_TEXT
            }

            container.addView(
                editText,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
            return editText
        }

        val golongan = buatInput("Golongan darah", "golongan_darah")
        val tinggi = buatInput("Tinggi badan (cm)", "tinggi")
        val berat = buatInput("Berat badan (kg)", "berat")

        AlertDialog.Builder(this)
            .setTitle("Data kesehatan lainnya")
            .setView(container)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                val golonganDarah = golongan.text.toString().trim()
                val tinggiBadan = tinggi.text.toString().trim()
                val beratBadan = berat.text.toString().trim()

                prefs.edit()
                    .putString("golongan_darah", golonganDarah)
                    .putString("tinggi", tinggiBadan)
                    .putString("berat", beratBadan)
                    .apply()

                simpanKesehatanKeFirestore(
                    mapOf(
                        "golongan_darah" to golonganDarah,
                        "tinggi" to tinggiBadan,
                        "berat" to beratBadan
                    )
                )

                perbaruiTampilan()

                Toast.makeText(
                    this,
                    "Data kesehatan berhasil disimpan",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }

    private fun perbaruiTampilan() {
        val alergi = prefs.getString("alergi", "") ?: ""
        val riwayat = prefs.getString("riwayat", "") ?: ""
        val obat = prefs.getString("obat", "") ?: ""

        tvAlergi.text = if (alergi.isEmpty()) "Belum diisi" else alergi
        tvRiwayat.text = if (riwayat.isEmpty()) "Belum diisi" else riwayat
        tvObat.text = if (obat.isEmpty()) "Belum diisi" else obat

        val golongan = prefs.getString("golongan_darah", "") ?: ""
        val tinggi = prefs.getString("tinggi", "") ?: ""
        val berat = prefs.getString("berat", "") ?: ""

        tvGolonganDarah.text =
            if (golongan.isEmpty()) "Belum diisi" else golongan

        tvTinggiBerat.text =
            if (tinggi.isEmpty() && berat.isEmpty()) {
                "Belum diisi"
            } else {
                "${tinggi.ifEmpty { "-" }} cm / ${berat.ifEmpty { "-" }} kg"
            }

        var jumlah = 0
        if (alergi.isNotEmpty()) jumlah++
        if (riwayat.isNotEmpty()) jumlah++
        if (obat.isNotEmpty()) jumlah++

        tvProgres.text = "$jumlah dari 3"
        progress.progress = jumlah
    }
}
