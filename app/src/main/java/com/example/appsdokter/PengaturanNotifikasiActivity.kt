package com.example.appsdokter

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class PengaturanNotifikasiActivity : AppCompatActivity() {

    companion object {
        private const val PREFS_NOTIFIKASI = "preferensi_notifikasi"
        private const val DOC_NOTIFIKASI = "notifikasi"

        private const val NOTIFIKASI_APLIKASI = "notifikasi_aplikasi"
        private const val PENGINGAT_KONSULTASI = "pengingat_konsultasi"
        private const val PESAN_DOKTER = "pesan_dokter"
        private const val INFORMASI_KESEHATAN = "informasi_kesehatan"
        private const val PROMOSI = "promosi"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaturan_notifikasi)

        StatusBars.apply(this, findViewById(android.R.id.content))

        // Pastikan kanal notifikasi siap dan minta izin Android 13+
        NotificationHelper.createNotificationChannel(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                1001
            )
        }

        findViewById<ImageView>(R.id.btnBackNotifikasi).setOnClickListener {
            finish()
        }

        val switchAplikasi = findViewById<Switch>(R.id.switchNotifikasiAplikasi)
        val switchKonsultasi = findViewById<Switch>(R.id.switchPengingatKonsultasi)
        val switchPesan = findViewById<Switch>(R.id.switchPesanDokter)
        val switchKesehatan = findViewById<Switch>(R.id.switchInformasiKesehatan)
        val switchPromosi = findViewById<Switch>(R.id.switchPromosi)

        val statusAplikasi = findViewById<TextView>(R.id.tvStatusNotifikasi)
        val statusKonsultasi = findViewById<TextView>(R.id.tvStatusPengingat)
        val statusPesan = findViewById<TextView>(R.id.tvStatusPesanDokter)
        val statusKesehatan = findViewById<TextView>(R.id.tvStatusInformasiKesehatan)
        val statusPromosi = findViewById<TextView>(R.id.tvStatusPromosi)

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

        fun perbaruiSemuaStatus() {
            aturStatus(switchAplikasi, statusAplikasi)
            aturStatus(switchKonsultasi, statusKonsultasi)
            aturStatus(switchPesan, statusPesan)
            aturStatus(switchKesehatan, statusKesehatan)
            aturStatus(switchPromosi, statusPromosi)
        }

        lifecycleScope.launch {
            val defaults = mapOf(
                NOTIFIKASI_APLIKASI to true,
                PENGINGAT_KONSULTASI to true,
                PESAN_DOKTER to true,
                INFORMASI_KESEHATAN to true,
                PROMOSI to false
            )
            val data = UserSettingsRepository.load(
                this@PengaturanNotifikasiActivity,
                PREFS_NOTIFIKASI,
                DOC_NOTIFIKASI,
                defaults
            )

            switchAplikasi.isChecked = data[NOTIFIKASI_APLIKASI] ?: true
            switchKonsultasi.isChecked = data[PENGINGAT_KONSULTASI] ?: true
            switchPesan.isChecked = data[PESAN_DOKTER] ?: true
            switchKesehatan.isChecked = data[INFORMASI_KESEHATAN] ?: true
            switchPromosi.isChecked = data[PROMOSI] ?: false
            perbaruiSemuaStatus()
        }

        switchAplikasi.setOnCheckedChangeListener { _, _ -> perbaruiSemuaStatus() }
        switchKonsultasi.setOnCheckedChangeListener { _, _ -> perbaruiSemuaStatus() }
        switchPesan.setOnCheckedChangeListener { _, _ -> perbaruiSemuaStatus() }
        switchKesehatan.setOnCheckedChangeListener { _, _ -> perbaruiSemuaStatus() }
        switchPromosi.setOnCheckedChangeListener { _, _ -> perbaruiSemuaStatus() }

        findViewById<Button>(R.id.btnSimpanPreferensi).setOnClickListener {
            val values = mapOf(
                NOTIFIKASI_APLIKASI to switchAplikasi.isChecked,
                PENGINGAT_KONSULTASI to switchKonsultasi.isChecked,
                PESAN_DOKTER to switchPesan.isChecked,
                INFORMASI_KESEHATAN to switchKesehatan.isChecked,
                PROMOSI to switchPromosi.isChecked
            )

            lifecycleScope.launch {
                val berhasil = UserSettingsRepository.save(
                    this@PengaturanNotifikasiActivity,
                    PREFS_NOTIFIKASI,
                    DOC_NOTIFIKASI,
                    values
                )

                Toast.makeText(
                    this@PengaturanNotifikasiActivity,
                    if (berhasil) {
                        "Preferensi notifikasi berhasil disimpan"
                    } else {
                        "Preferensi tersimpan lokal. Akan disinkronkan saat login."
                    },
                    Toast.LENGTH_SHORT
                ).show()

                // Munculkan notifikasi nyata sebagai konfirmasi jika notifikasi aplikasi aktif
                if (switchAplikasi.isChecked) {
                    NotificationHelper.showHeadsUpNotification(
                        context = this@PengaturanNotifikasiActivity,
                        notificationId = 2001,
                        title = "Preferensi notifikasi tersimpan",
                        message = "Notifikasi untuk aplikasi sudah aktif. Pengingat konsultasi dan pesan dokter akan muncul di sini."
                    )
                }
            }
        }
    }
}
