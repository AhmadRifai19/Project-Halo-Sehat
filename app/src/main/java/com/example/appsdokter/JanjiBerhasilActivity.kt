package com.example.appsdokter

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class JanjiBerhasilActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        StatusBars.apply(this, findViewById(android.R.id.content))

        setContentView(R.layout.activity_janji_berhasil)

        val namaFasilitas = intent.getStringExtra("NAMA_FASILITAS") ?: "-"
        val namaDokter = intent.getStringExtra("DOKTER_TERPILIH") ?: "-"
        val tanggal = intent.getStringExtra("TANGGAL_TERPILIH") ?: "-"
        val waktu = intent.getStringExtra("WAKTU_TERPILIH") ?: "-"

        val tvFasilitas = findViewById<TextView>(R.id.tvFasilitas)
        val tvDokter = findViewById<TextView>(R.id.tvDokter)
        val tvTanggal = findViewById<TextView>(R.id.tvTanggal)
        val tvJam = findViewById<TextView>(R.id.tvJam)

        tvFasilitas.text = namaFasilitas
        tvDokter.text = namaDokter
        tvTanggal.text = tanggal
        tvJam.text = waktu

        // 1. Notifikasi langsung saat janji temu dibuat
        NotificationHelper.showHeadsUpNotification(
            context = this,
            notificationId = 1001,
            title = "Janji Temu Berhasil Dibuat!",
            message = "Jadwal konsultasi dengan $namaDokter di $namaFasilitas pada $tanggal pukul $waktu WIB telah dikonfirmasi."
        )

        // 2. Notifikasi pengingat otomatis muncul 8 detik kemudian (bisa ubah ke 5_000L atau 10_000L)
        jadwalkanPengingatCepat(
            fasilitas = namaFasilitas,
            dokter = namaDokter,
            tanggal = tanggal,
            waktu = waktu,
            delayMs = 8_000L
        )

        val btnSelesai = findViewById<Button>(R.id.btnSelesai)
        btnSelesai.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                putExtra("TARGET_TAB", "BERANDA")
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }
    }

    private fun jadwalkanPengingatCepat(
        fasilitas: String,
        dokter: String,
        tanggal: String,
        waktu: String,
        delayMs: Long
    ) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, AppointmentReminderReceiver::class.java).apply {
            putExtra("NAMA_FASILITAS", fasilitas)
            putExtra("DOKTER_TERPILIH", dokter)
            putExtra("TANGGAL_TERPILIH", tanggal)
            putExtra("WAKTU_TERPILIH", waktu)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            2001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val waktuTrigger = System.currentTimeMillis() + delayMs

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, waktuTrigger, pendingIntent)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, waktuTrigger, pendingIntent)
        }
    }
}