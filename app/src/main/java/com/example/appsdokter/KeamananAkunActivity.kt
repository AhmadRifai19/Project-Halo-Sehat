
package com.example.appsdokter

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class KeamananAkunActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_keamanan_akun)

        // Tombol kembali
        findViewById<ImageView>(R.id.btnBackKeamanan).setOnClickListener {
            finish()
        }

        // Komponen kata sandi
        val passwordLama = findViewById<EditText>(R.id.etPasswordLama)
        val passwordBaru = findViewById<EditText>(R.id.etPasswordBaru)
        val konfirmasiPassword = findViewById<EditText>(R.id.etKonfirmasiPassword)

        // Tombol perbarui kata sandi
        findViewById<Button>(R.id.btnPerbaruiPassword).setOnClickListener {

            val lama = passwordLama.text.toString().trim()
            val baru = passwordBaru.text.toString().trim()
            val konfirmasi = konfirmasiPassword.text.toString().trim()

            when {
                lama.isEmpty() -> {
                    passwordLama.error = "Masukkan kata sandi saat ini"
                }

                baru.length < 8 -> {
                    passwordBaru.error = "Minimal 8 karakter"
                }

                baru != konfirmasi -> {
                    konfirmasiPassword.error = "Kata sandi tidak sama"
                }

                else -> {
                    Toast.makeText(
                        this,
                        "Contoh: validasi berhasil. Belum terhubung ke sistem akun.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        // Autentikasi dua langkah
        val switchAutentikasi =
            findViewById<Switch>(R.id.switchAutentikasi)

        val tvStatusAutentikasi =
            findViewById<TextView>(R.id.tvStatusAutentikasi)

        switchAutentikasi.setOnCheckedChangeListener { _, isChecked ->
            tvStatusAutentikasi.text =
                if (isChecked) "Aktif (contoh)" else "Nonaktif"

            Toast.makeText(
                this,
                if (isChecked) "Autentikasi diaktifkan (contoh)"
                else "Autentikasi dinonaktifkan (contoh)",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Tombol pengaturan verifikasi
        findViewById<Button>(R.id.btnAturVerifikasi).setOnClickListener {
            Toast.makeText(
                this,
                "Pengaturan verifikasi akan dibuat selanjutnya",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Akhiri sesi perangkat lain
        findViewById<TextView>(R.id.btnAkhiriSesi).setOnClickListener {
            Toast.makeText(
                this,
                "Fitur akhiri sesi akan dibuat selanjutnya",
                Toast.LENGTH_SHORT
            ).show()
        }

        findViewById<Button>(R.id.btnKeluarPerangkatLain).setOnClickListener {
            Toast.makeText(
                this,
                "Fitur keluar perangkat lain akan dibuat selanjutnya",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
