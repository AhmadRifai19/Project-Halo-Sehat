package com.example.appsdokter

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import coil.load
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream

class EditProfilActivity : AppCompatActivity() {

    private lateinit var imgFotoProfil: ImageView
    private lateinit var tvNamaProfil: TextView
    private lateinit var etNamaTampilan: EditText
    private lateinit var btnSimpanPerubahan: Button

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val firestore by lazy { FirebaseFirestore.getInstance() }
    private val httpClient by lazy { OkHttpClient() }

    private var selectedImageUri: Uri? = null

    // Photo Picker modern (tidak perlu request permission galeri)
    private val pickMedia = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            imgFotoProfil.load(uri) {
                crossfade(true)
                placeholder(R.drawable.ic_profile_placeholder)
                error(R.drawable.ic_profile_placeholder)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profil)

        StatusBars.apply(this, findViewById(android.R.id.content))

        // Inisialisasi komponen
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnUbahFoto = findViewById<LinearLayout>(R.id.btnUbahFoto)
        imgFotoProfil = findViewById(R.id.imgFotoProfil)
        tvNamaProfil = findViewById(R.id.tvNamaProfil)
        etNamaTampilan = findViewById(R.id.etNamaTampilan)
        btnSimpanPerubahan = findViewById(R.id.btnSimpanPerubahan)

        // Muat data profil awal (SharedPreferences + Firestore)
        loadProfilData()

        // Pilih foto dari galeri
        val bukaGaleri = {
            pickMedia.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
        imgFotoProfil.setOnClickListener { bukaGaleri() }
        btnUbahFoto.setOnClickListener { bukaGaleri() }

        // Menu Identitas dan Alamat
        findViewById<LinearLayout>(R.id.itemIdentitasAlamat).setOnClickListener {
            startActivity(Intent(this, IdentitasAlamatActivity::class.java))
        }

        // Menu Kontak Akun
        findViewById<LinearLayout>(R.id.itemKontakAkun).setOnClickListener {
            startActivity(Intent(this, KontakAkunActivity::class.java))
        }

        // Menu Informasi Pribadi
        findViewById<LinearLayout>(R.id.itemInformasiPribadi).setOnClickListener {
            startActivity(Intent(this, InformasiPribadiActivity::class.java))
        }

        // Tombol Kembali
        btnBack.setOnClickListener { finish() }

        // Tombol Simpan Perubahan
        btnSimpanPerubahan.setOnClickListener {
            val namaBaru = etNamaTampilan.text.toString().trim()
            if (namaBaru.isEmpty()) {
                etNamaTampilan.error = "Nama tidak boleh kosong"
                Toast.makeText(this, "Silakan masukkan nama tampilan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            simpanPerubahan(namaBaru)
        }
    }

    private fun loadProfilData() {
        val sharedPreferences = getSharedPreferences("ProfilUser", MODE_PRIVATE)
        val namaLokal = sharedPreferences.getString("nama_tampilan", "") ?: ""
        val fotoLokal = sharedPreferences.getString("photo_url", null)

        if (namaLokal.isNotEmpty()) {
            etNamaTampilan.setText(namaLokal)
            tvNamaProfil.text = namaLokal
        }
        if (!fotoLokal.isNullOrEmpty()) {
            tampilkanFoto(fotoLokal)
        }

        // Sinkronisasi dari Firestore jika user sudah login
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val namaDb = doc.getString("nama_tampilan")
                    val fotoDb = doc.getString("photo_url")

                    if (!namaDb.isNullOrEmpty()) {
                        etNamaTampilan.setText(namaDb)
                        tvNamaProfil.text = namaDb
                        sharedPreferences.edit().putString("nama_tampilan", namaDb).apply()
                    }
                    if (!fotoDb.isNullOrEmpty()) {
                        tampilkanFoto(fotoDb)
                        sharedPreferences.edit().putString("photo_url", fotoDb).apply()
                    }
                }
            }
    }

    private fun tampilkanFoto(url: String) {
        imgFotoProfil.load(url) {
            crossfade(true)
            placeholder(R.drawable.ic_profile_placeholder)
            error(R.drawable.ic_profile_placeholder)
        }
    }

    private fun simpanPerubahan(namaBaru: String) {
        btnSimpanPerubahan.isEnabled = false
        btnSimpanPerubahan.text = "Menyimpan..."

        lifecycleScope.launch {
            try {
                val uid = auth.currentUser?.uid ?: "guest_user"
                val sharedPreferences = getSharedPreferences("ProfilUser", MODE_PRIVATE)
                var photoUrl = sharedPreferences.getString("photo_url", "") ?: ""

                // Jika user memilih foto baru, upload ke Supabase Storage
                val imageUri = selectedImageUri
                if (imageUri != null) {
                    val compressedBytes = compressImage(imageUri)
                    photoUrl = uploadToSupabase(uid, compressedBytes)
                }

                // Simpan ke SharedPreferences
                sharedPreferences.edit()
                    .putString("nama_tampilan", namaBaru)
                    .putString("photo_url", photoUrl)
                    .apply()

                // Simpan ke Firebase Firestore (jika login)
                auth.currentUser?.uid?.let { userId ->
                    val dataProfil = hashMapOf(
                        "nama_tampilan" to namaBaru,
                        "photo_url" to photoUrl
                    )
                    firestore.collection("users")
                        .document(userId)
                        .set(dataProfil, SetOptions.merge())
                        .await()
                }

                Toast.makeText(
                    this@EditProfilActivity,
                    "Profil berhasil diperbarui",
                    Toast.LENGTH_SHORT
                ).show()
                finish()

            } catch (e: Exception) {
                Toast.makeText(
                    this@EditProfilActivity,
                    "Gagal menyimpan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
                btnSimpanPerubahan.isEnabled = true
                btnSimpanPerubahan.text = "Simpan perubahan"
            }
        }
    }

    private suspend fun compressImage(uri: Uri): ByteArray = withContext(Dispatchers.IO) {
        val inputStream = contentResolver.openInputStream(uri)
            ?: throw Exception("Gagal membaca file gambar")
        val bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream.close()

        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        outputStream.toByteArray()
    }

    private suspend fun uploadToSupabase(uid: String, imageBytes: ByteArray): String =
        withContext(Dispatchers.IO) {
            val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
            val apiKey = BuildConfig.SUPABASE_KEY
            val fileName = "$uid.jpg"
            val uploadUrl = "$baseUrl/storage/v1/object/avatars/$fileName"

            val requestBody = imageBytes.toRequestBody("image/jpeg".toMediaType())
            val request = Request.Builder()
                .url(uploadUrl)
                .post(requestBody)
                .addHeader("apikey", apiKey)
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("x-upsert", "true")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string() ?: "Unknown error"
                    throw Exception("Upload gagal (${response.code}): $errorBody")
                }
            }

            // Tambahkan timestamp agar cache Coil langsung memuat foto terbaru
            "$baseUrl/storage/v1/object/public/avatars/$fileName?t=${System.currentTimeMillis()}"
        }
}