package com.example.appsdokter

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AppointmentReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val dokter = intent.getStringExtra("DOKTER_TERPILIH") ?: "Dokter"
        val fasilitas = intent.getStringExtra("NAMA_FASILITAS") ?: "Fasilitas Kesehatan"
        val tanggal = intent.getStringExtra("TANGGAL_TERPILIH") ?: "-"
        val waktu = intent.getStringExtra("WAKTU_TERPILIH") ?: "-"

        NotificationHelper.showHeadsUpNotification(
            context = context,
            notificationId = 2001,
            title = "Pengingat Jadwal Konsultasi!",
            message = "Jangan lupa jadwal konsultasi Anda dengan $dokter di $fasilitas pada $tanggal pukul $waktu WIB."
        )
    }
}