package com.example.appsdokter

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import coil.load
import coil.transform.CircleCropTransformation
import kotlinx.coroutines.launch
import java.util.Calendar

class InformasiPribadiActivity : AppCompatActivity() {

    private lateinit var imgFotoInformasi: ImageView
    private lateinit var tvNamaProfil: TextView
    private lateinit var etNama: EditText
    private lateinit var etTempatLahir: EditText
    private lateinit var etAlamat: EditText
    private lateinit var tvTanggal: TextView
    private lateinit var spJenisKelamin: Spinner

    private val daftarJenisKelamin = listOf(
        "Belum diisi",
        "Laki-laki",
        "Perempuan"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_informasi_pribadi)

        StatusBars.apply(this, findViewById(android.R.id.content))

        imgFotoInformasi = findViewById(R.id.imgFotoInformasi)
        tvNamaProfil = findViewById(R.id.tvNamaProfil)
        etNama = findViewById(R.id.etNamaLengkapInformasi)
        etTempatLahir = findViewById(R.id.etTempatLahirInformasi)
        etAlamat = findViewById(R.id.etAlamatInformasi)
        tvTanggal = findViewById(R.id.tvTanggalLahir)
        spJenisKelamin = findViewById(R.id.spJenisKelaminInformasi)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            daftarJenisKelamin
        )
        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )
        spJenisKelamin.adapter = adapter

        // Tampilkan foto & nama lokal lebih dulu agar tidak kosong saat loading
        muatProfilLokal()

        lifecycleScope.launch { muatData() }

        findViewById<ImageView>(R.id.btnBackInformasi)
            .setOnClickListener { finish() }

        findViewById<Button>(R.id.btnSimpanInformasi)
            .setOnClickListener { simpanInformasi() }

        findViewById<LinearLayout>(R.id.btnPilihTanggal)
            .setOnClickListener { tampilkanDatePicker() }

        findViewById<TextView>(R.id.tvEditData)
            .setOnClickListener {
                etNama.requestFocus()
                etNama.setSelection(etNama.text.length)
                Toast.makeText(
                    this,
                    "Silakan ubah data pribadi Anda",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun muatProfilLokal() {
        val sharedPreferences = getSharedPreferences("ProfilUser", MODE_PRIVATE)
        val namaLokal = sharedPreferences.getString("nama_tampilan", "") ?: ""
        val fotoLokal = sharedPreferences.getString("photo_url", null)

        if (namaLokal.isNotEmpty()) {
            tvNamaProfil.text = namaLokal
        }
        if (!fotoLokal.isNullOrEmpty()) {
            tampilkanFoto(fotoLokal)
        }
    }

    private suspend fun muatData() {
        val data = UserProfileRepository.loadProfile()

        val namaLengkap = data["nama"].takeUnless { it.isNullOrEmpty() }
            ?: data["nama_tampilan"].takeUnless { it.isNullOrEmpty() }
            ?: ""

        etNama.setText(namaLengkap)
        if (namaLengkap.isNotEmpty()) {
            tvNamaProfil.text = data["nama_tampilan"].takeUnless { it.isNullOrEmpty() }
                ?: namaLengkap
        }

        val fotoDb = data["photo_url"]
        if (!fotoDb.isNullOrEmpty()) {
            tampilkanFoto(fotoDb)
            getSharedPreferences("ProfilUser", MODE_PRIVATE)
                .edit()
                .putString("photo_url", fotoDb)
                .apply()
        }

        etTempatLahir.setText(data["tempat_lahir"] ?: "")
        etAlamat.setText(data["alamat"] ?: "")

        val tanggal = data["tanggal_lahir"].takeUnless { it.isNullOrEmpty() }
            ?: "Belum diisi"
        tvTanggal.text = tanggal

        val jenis = data["jenis_kelamin"].takeUnless { it.isNullOrEmpty() }
            ?: "Belum diisi"
        val posisi = daftarJenisKelamin.indexOf(jenis)
        spJenisKelamin.setSelection(if (posisi >= 0) posisi else 0)
    }

    private fun tampilkanFoto(url: String) {
        imgFotoInformasi.load(url) {
            crossfade(true)
            transformations(CircleCropTransformation())
            placeholder(R.drawable.ic_profile_placeholder)
            error(R.drawable.ic_profile_placeholder)
        }
    }

    private fun tampilkanDatePicker() {
        val calendar = Calendar.getInstance()

        val datePicker = DatePickerDialog(
            this,
            { _, tahun, bulan, hari ->
                tvTanggal.text = String.format(
                    "%02d/%02d/%04d",
                    hari,
                    bulan + 1,
                    tahun
                )
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePicker.datePicker.maxDate = System.currentTimeMillis()
        datePicker.show()
    }

    private fun simpanInformasi() {
        val nama = etNama.text.toString().trim()
        val tempatLahir = etTempatLahir.text.toString().trim()
        val alamat = etAlamat.text.toString().trim()
        val tanggal = tvTanggal.text.toString().trim()
        val jenisKelamin = spJenisKelamin.selectedItem.toString()

        if (nama.isEmpty()) {
            etNama.error = "Nama lengkap wajib diisi"
            etNama.requestFocus()
            return
        }

        if (tanggal.isEmpty() || tanggal == "Belum diisi") {
            Toast.makeText(
                this,
                "Silakan isi tanggal lahir",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (jenisKelamin == "Belum diisi") {
            Toast.makeText(
                this,
                "Silakan pilih jenis kelamin",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        lifecycleScope.launch {
            val data = mapOf(
                "nama" to nama,
                "tempat_lahir" to tempatLahir,
                "alamat" to alamat,
                "tanggal_lahir" to tanggal,
                "jenis_kelamin" to jenisKelamin
            )

            val berhasil = UserProfileRepository.saveProfile(data)

            Toast.makeText(
                this@InformasiPribadiActivity,
                if (berhasil) {
                    "Informasi pribadi berhasil disimpan"
                } else {
                    "Tersimpan lokal. Akan disinkronkan saat login."
                },
                Toast.LENGTH_SHORT
            ).show()

            if (berhasil) finish()
        }
    }
}