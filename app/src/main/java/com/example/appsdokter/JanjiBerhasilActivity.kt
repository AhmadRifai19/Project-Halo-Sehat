package com.example.appsdokter

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity

class JanjiBerhasilActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_janji_berhasil)

        // Mengambil data dari halaman sebelumnya
        val namaFasilitas = intent.getStringExtra("NAMA_FASILITAS")
            ?: "-"

        val namaDokter = intent.getStringExtra("DOKTER_TERPILIH")
            ?: "-"

        val tanggal = intent.getStringExtra("TANGGAL_TERPILIH")
            ?: "-"

        val waktu = intent.getStringExtra("WAKTU_TERPILIH")
            ?: "-"

        // Menghubungkan TextView dengan XML
        val tvFasilitas = findViewById<TextView>(R.id.tvFasilitas)
        val tvDokter = findViewById<TextView>(R.id.tvDokter)
        val tvTanggal = findViewById<TextView>(R.id.tvTanggal)
        val tvJam = findViewById<TextView>(R.id.tvJam)

        // Menampilkan data janji temu
        tvFasilitas.text = namaFasilitas
        tvDokter.text = namaDokter
        tvTanggal.text = tanggal
        tvJam.text = waktu


        // Tombol selesai menuju BerandaActivity
        val btnSelesai = findViewById<Button>(R.id.btnSelesai)

        btnSelesai.setOnClickListener {
            val intent = Intent(this, BerandaActivity::class.java)

            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP

            startActivity(intent)
            finish()
        }
    }
}
