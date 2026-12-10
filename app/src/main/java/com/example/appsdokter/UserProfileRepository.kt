package com.example.appsdokter

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

/**
 * Repository data profil pengguna di Firestore.
 *
 * Sumber utama: users/{uid} dengan field:
 *   nama_tampilan, photo_url, no_hp, email, nik, tempat_lahir, nama,
 *   tanggal_lahir, jenis_kelamin, alamat, riwayat_alergi, riwayat, obat,
 *   golongan_darah, tinggi, berat
 *
 * SharedPreferences dipakai sebagai cache lokal agar data masih
 * terbaca saat jaringan tidak tersedia. File prefs lama yang dipakai
 * oleh Activity lain tetap diperbarui agar tidak ada yang rusak.
 */
object UserProfileRepository {

    private const val FILE_USER = "ProfilUser"
    private const val FILE_PRIBADI = "data_pribadi"
    private const val FILE_KONTAK = "KontakUser"
    private const val FILE_KESEHATAN = "ProfilKesehatan"

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    fun userId(): String? = auth.currentUser?.uid

    fun isLoggedIn(): Boolean = auth.currentUser?.uid != null

    suspend fun loadProfile(): Map<String, String> {
        val local = readLocalProfile()
        val uid = userId() ?: return local

        return try {
            val doc = firestore.collection("users")
                .document(uid)
                .get()
                .await()

            if (!doc.exists()) local else doc.data?.toProfileMap() ?: local
        } catch (e: Exception) {
            local
        }
    }

    suspend fun saveProfile(data: Map<String, String>): Boolean {
        val uid = userId() ?: return false
        val updated = readLocalProfile().plus(data)

        return try {
            firestore.collection("users")
                .document(uid)
                .set(data, SetOptions.merge())
                .await()

            writeLocalProfile(updated)
            true
        } catch (e: Exception) {
            false
        }
    }

    // ---------- Cache lokal ----------

    private fun readLocalProfile(): Map<String, String> {
        val user = prefs(FILE_USER)
        val pribadi = prefs(FILE_PRIBADI)
        val kontak = prefs(FILE_KONTAK)
        val kesehatan = prefs(FILE_KESEHATAN)

        return mapOf(
            "nama_tampilan" to (user.getString("nama_tampilan", "") ?: ""),
            "photo_url" to (user.getString("photo_url", "") ?: ""),
            "no_hp" to (kontak.getString("nomor_hp", "") ?: ""),
            "email" to (kontak.getString("email_user", "") ?: ""),
            "nik" to (pribadi.getString("nik", "") ?: ""),
            "tempat_lahir" to (pribadi.getString("tempat_lahir", "") ?: ""),
            "nama" to (pribadi.getString("nama", "") ?: ""),
            "tanggal_lahir" to (pribadi.getString("tanggal", "") ?: ""),
            "jenis_kelamin" to (pribadi.getString("jenis_kelamin", "") ?: ""),
            "alamat" to (pribadi.getString("alamat", "") ?: ""),
            "riwayat_alergi" to (kesehatan.getString("alergi", "") ?: ""),
            "riwayat" to (kesehatan.getString("riwayat", "") ?: ""),
            "obat" to (kesehatan.getString("obat", "") ?: ""),
            "golongan_darah" to (kesehatan.getString("golongan_darah", "") ?: ""),
            "tinggi" to (kesehatan.getString("tinggi", "") ?: ""),
            "berat" to (kesehatan.getString("berat", "") ?: "")
        )
    }

    private fun writeLocalProfile(data: Map<String, String>) {
        val user = prefs(FILE_USER)
        val pribadi = prefs(FILE_PRIBADI)
        val kontak = prefs(FILE_KONTAK)
        val kesehatan = prefs(FILE_KESEHATAN)

        data["nama_tampilan"]?.let { user.edit().putString("nama_tampilan", it).apply() }
        data["photo_url"]?.let { user.edit().putString("photo_url", it).apply() }
        data["no_hp"]?.let { kontak.edit().putString("nomor_hp", it).apply() }
        data["email"]?.let { kontak.edit().putString("email_user", it).apply() }
        data["nik"]?.let { pribadi.edit().putString("nik", it).apply() }
        data["tempat_lahir"]?.let { pribadi.edit().putString("tempat_lahir", it).apply() }
        data["nama"]?.let { pribadi.edit().putString("nama", it).apply() }
        data["tanggal_lahir"]?.let { pribadi.edit().putString("tanggal", it).apply() }
        data["jenis_kelamin"]?.let { pribadi.edit().putString("jenis_kelamin", it).apply() }
        data["alamat"]?.let { pribadi.edit().putString("alamat", it).apply() }
        data["riwayat_alergi"]?.let { kesehatan.edit().putString("alergi", it).apply() }
        data["riwayat"]?.let { kesehatan.edit().putString("riwayat", it).apply() }
        data["obat"]?.let { kesehatan.edit().putString("obat", it).apply() }
        data["golongan_darah"]?.let { kesehatan.edit().putString("golongan_darah", it).apply() }
        data["tinggi"]?.let { kesehatan.edit().putString("tinggi", it).apply() }
        data["berat"]?.let { kesehatan.edit().putString("berat", it).apply() }
    }

    private fun prefs(fileName: String) =
        AppLocalContext.app().getSharedPreferences(fileName, Context.MODE_PRIVATE)
}

private fun Map<String, Any?>.toProfileMap(): Map<String, String> {
    fun s(key: String): String = (this[key] ?: "").toString().trim()
    return mapOf(
        "nama_tampilan" to s("nama_tampilan"),
        "photo_url" to s("photo_url"),
        "no_hp" to s("no_hp"),
        "email" to s("email"),
        "nik" to s("nik"),
        "tempat_lahir" to s("tempat_lahir"),
        "nama" to s("nama"),
        "tanggal_lahir" to s("tanggal_lahir"),
        "jenis_kelamin" to s("jenis_kelamin"),
        "alamat" to s("alamat"),
        "riwayat_alergi" to s("riwayat_alergi"),
        "riwayat" to s("riwayat"),
        "obat" to s("obat"),
        "golongan_darah" to s("golongan_darah"),
        "tinggi" to s("tinggi"),
        "berat" to s("berat")
    )
}

/**
 * Menyimpan application context agar repository dapat dipakai
 * dari Activity tanpa meneruskan Context berulang.
 */
object AppLocalContext {

    private var appContext: Context? = null

    fun init(context: Context) {
        if (appContext == null) appContext = context.applicationContext
    }

    fun app(): Context = appContext
        ?: throw IllegalStateException(
            "AppLocalContext belum diinisialisasi. Panggil AppLocalContext.init(...) di Application.onCreate()."
        )
}