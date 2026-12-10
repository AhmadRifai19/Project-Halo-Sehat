package com.example.appsdokter

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class PrivasiPersetujuanActivity : AppCompatActivity() {

    companion object {
        private const val PREFS_PRIVASI = "preferensi_privasi"
        private const val DOC_PRIVASI = "privasi"
        private const val DATA_KESEHATAN = "data_kesehatan"
        private const val PERSONALISASI = "personalisasi"
        private const val ANALITIK = "analitik"
    }

    private lateinit var switchDataKesehatan: Switch
    private lateinit var switchPersonalisasi: Switch
    private lateinit var switchAnalitik: Switch

    private lateinit var tvStatusDataKesehatan: TextView
    private lateinit var tvStatusPersonalisasi: TextView
    private lateinit var tvStatusAnalitik: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_privasi_persetujuan)

        StatusBars.apply(this, findViewById(android.R.id.content))

        switchDataKesehatan = findViewById(R.id.switchDataKesehatan)
        switchPersonalisasi = findViewById(R.id.switchPersonalisasi)
        switchAnalitik = findViewById(R.id.switchAnalitik)

        tvStatusDataKesehatan = findViewById(R.id.tvStatusDataKesehatan)
        tvStatusPersonalisasi = findViewById(R.id.tvStatusPersonalisasi)
        tvStatusAnalitik = findViewById(R.id.tvStatusAnalitik)

        lifecycleScope.launch {
            val data = UserSettingsRepository.load(
                this@PrivasiPersetujuanActivity,
                PREFS_PRIVASI,
                DOC_PRIVASI,
                mapOf(
                    DATA_KESEHATAN to false,
                    PERSONALISASI to false,
                    ANALITIK to false
                )
            )

            switchDataKesehatan.isChecked = data[DATA_KESEHATAN] ?: false
            switchPersonalisasi.isChecked = data[PERSONALISASI] ?: false
            switchAnalitik.isChecked = data[ANALITIK] ?: false
            perbaruiStatus()
        }

        findViewById<ImageView>(R.id.btnBackPrivasi).setOnClickListener {
            finish()
        }

        switchDataKesehatan.setOnCheckedChangeListener { _, _ -> perbaruiStatus() }
        switchPersonalisasi.setOnCheckedChangeListener { _, _ -> perbaruiStatus() }
        switchAnalitik.setOnCheckedChangeListener { _, _ -> perbaruiStatus() }

        findViewById<Button>(R.id.btnSimpanPrivasi).setOnClickListener {
            val values = mapOf(
                DATA_KESEHATAN to switchDataKesehatan.isChecked,
                PERSONALISASI to switchPersonalisasi.isChecked,
                ANALITIK to switchAnalitik.isChecked
            )

            lifecycleScope.launch {
                val berhasil = UserSettingsRepository.save(
                    this@PrivasiPersetujuanActivity,
                    PREFS_PRIVASI,
                    DOC_PRIVASI,
                    values
                )

                Toast.makeText(
                    this@PrivasiPersetujuanActivity,
                    if (berhasil) {
                        "Pilihan privasi berhasil disimpan"
                    } else {
                        "Pilihan tersimpan lokal. Akan disinkronkan saat login."
                    },
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        findViewById<android.view.View>(R.id.itemKebijakanPrivasi)
            .setOnClickListener {
                Toast.makeText(
                    this,
                    "Kebijakan Privasi akan tersedia selanjutnya",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun perbaruiStatus() {
        tvStatusDataKesehatan.text =
            if (switchDataKesehatan.isChecked) "Aktif" else "Nonaktif"

        tvStatusPersonalisasi.text =
            if (switchPersonalisasi.isChecked) "Aktif" else "Nonaktif"

        tvStatusAnalitik.text =
            if (switchAnalitik.isChecked) "Aktif" else "Nonaktif"
    }
}
