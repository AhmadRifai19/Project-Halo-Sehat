package com.example.appsdokter

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class PengaturanNotifikasiActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaturan_notifikasi)

        StatusBars.apply(this, findViewById(android.R.id.content))

        // TOMBOL KEMBALI
        findViewById<ImageView>(R.id.btnBackNotifikasi)
            .setOnClickListener {
                finish()
            }

        // MENGAMBIL SWITCH
        val switchAplikasi = findViewById<Switch>(R.id.switchNotifikasiAplikasi)
        val switchKonsultasi = findViewById<Switch>(R.id.switchPengingatKonsultasi)
        val switchPesan = findViewById<Switch>(R.id.switchPesanDokter)
        val switchKesehatan = findViewById<Switch>(R.id.switchInformasiKesehatan)
        val switchPromosi = findViewById<Switch>(R.id.switchPromosi)

        // LABEL STATUS
        val statusAplikasi = findViewById<TextView>(R.id.tvStatusNotifikasi)
        val statusKonsultasi = findViewById<TextView>(R.id.tvStatusPengingat)
        val statusPesan = findViewById<TextView>(R.id.tvStatusPesanDokter)
        val statusKesehatan = findViewById<TextView>(R.id.tvStatusInformasiKesehatan)
        val statusPromosi = findViewById<TextView>(R.id.tvStatusPromosi)

        // FUNGSI MEMPERBARUI STATUS
        fun aturStatus(switch: Switch, status: TextView) {
            status.text = if (switch.isChecked) "Aktif" else "Nonaktif"

            status.setTextColor(
                if (switch.isChecked) {
                    android.graphics.Color.rgb(40, 121, 199)
                } else {
                    android.graphics.Color.rgb(99, 117, 138)
                }
            )
        }

        // PERUBAHAN SWITCH
        switchAplikasi.setOnCheckedChangeListener { _, _ ->
            aturStatus(switchAplikasi, statusAplikasi)
        }

        switchKonsultasi.setOnCheckedChangeListener { _, _ ->
            aturStatus(switchKonsultasi, statusKonsultasi)
        }

        switchPesan.setOnCheckedChangeListener { _, _ ->
            aturStatus(switchPesan, statusPesan)
        }

        switchKesehatan.setOnCheckedChangeListener { _, _ ->
            aturStatus(switchKesehatan, statusKesehatan)
        }

        switchPromosi.setOnCheckedChangeListener { _, _ ->
            aturStatus(switchPromosi, statusPromosi)
        }

        // TOMBOL SIMPAN
        findViewById<Button>(R.id.btnSimpanPreferensi)
            .setOnClickListener {
                Toast.makeText(
                    this,
                    "Preferensi notifikasi berhasil disimpan",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}
