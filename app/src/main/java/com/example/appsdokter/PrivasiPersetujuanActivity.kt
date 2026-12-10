package com.example.appsdokter

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class PrivasiPersetujuanActivity : AppCompatActivity() {

    private lateinit var switchDataKesehatan: Switch
    private lateinit var switchPersonalisasi: Switch
    private lateinit var switchAnalitik: Switch

    private lateinit var tvStatusDataKesehatan: TextView
    private lateinit var tvStatusPersonalisasi: TextView
    private lateinit var tvStatusAnalitik: TextView

    private val namaPreferensi = "preferensi_privasi"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_privasi_persetujuan)

        StatusBars.apply(this, findViewById(android.R.id.content))

        // Inisialisasi komponen
        switchDataKesehatan = findViewById(R.id.switchDataKesehatan)
        switchPersonalisasi = findViewById(R.id.switchPersonalisasi)
        switchAnalitik = findViewById(R.id.switchAnalitik)

        tvStatusDataKesehatan = findViewById(R.id.tvStatusDataKesehatan)
        tvStatusPersonalisasi = findViewById(R.id.tvStatusPersonalisasi)
        tvStatusAnalitik = findViewById(R.id.tvStatusAnalitik)

        // Mengambil pilihan yang sebelumnya disimpan
        val preferences = getSharedPreferences(namaPreferensi, MODE_PRIVATE)

        switchDataKesehatan.isChecked =
            preferences.getBoolean("data_kesehatan", false)

        switchPersonalisasi.isChecked =
            preferences.getBoolean("personalisasi", false)

        switchAnalitik.isChecked =
            preferences.getBoolean("analitik", false)

        // Memperbarui status switch
        perbaruiStatus()

        // Tombol kembali
        findViewById<ImageView>(R.id.btnBackPrivasi).setOnClickListener {
            finish()
        }

        // Perubahan switch data kesehatan
        switchDataKesehatan.setOnCheckedChangeListener { _, _ ->
            perbaruiStatus()
        }

        // Perubahan switch personalisasi
        switchPersonalisasi.setOnCheckedChangeListener { _, _ ->
            perbaruiStatus()
        }

        // Perubahan switch analitik
        switchAnalitik.setOnCheckedChangeListener { _, _ ->
            perbaruiStatus()
        }

        // Tombol simpan pilihan
        findViewById<Button>(R.id.btnSimpanPrivasi).setOnClickListener {

            preferences.edit()
                .putBoolean("data_kesehatan", switchDataKesehatan.isChecked)
                .putBoolean("personalisasi", switchPersonalisasi.isChecked)
                .putBoolean("analitik", switchAnalitik.isChecked)
                .apply()

            Toast.makeText(
                this,
                "Pilihan privasi berhasil disimpan",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Menu kebijakan privasi
        findViewById<android.view.View>(R.id.itemKebijakanPrivasi)
            .setOnClickListener {
                Toast.makeText(
                    this,
                    "Halaman kebijakan privasi akan tersedia selanjutnya",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    // Fungsi memperbarui tulisan status switch
    private fun perbaruiStatus() {

        tvStatusDataKesehatan.text =
            if (switchDataKesehatan.isChecked) "Aktif" else "Nonaktif"

        tvStatusPersonalisasi.text =
            if (switchPersonalisasi.isChecked) "Aktif" else "Nonaktif"

        tvStatusAnalitik.text =
            if (switchAnalitik.isChecked) "Aktif" else "Nonaktif"
    }
}
