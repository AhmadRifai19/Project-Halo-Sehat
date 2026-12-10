package com.example.appsdokter

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

/**
 * Repository untuk preference halaman Profil.
 *
 * Dokumen Firestore:
 *   users/{uid}/settings/privasi
 *   users/{uid}/settings/notifikasi
 *
 * SharedPreferences tetap menjadi cache lokal sehingga preferensi
 * masih bisa dibaca saat jaringan tidak tersedia.
 */
object UserSettingsRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun load(
        context: Context,
        preferenceFile: String,
        settingsDocument: String,
        defaultValues: Map<String, Boolean>
    ): Map<String, Boolean> {
        val prefs = context.getSharedPreferences(preferenceFile, Context.MODE_PRIVATE)
        val local = defaultValues.mapValues { (key, default) ->
            prefs.getBoolean(key, default)
        }
        val uid = auth.currentUser?.uid ?: return local

        return try {
            val doc = firestore.collection("users")
                .document(uid)
                .collection("settings")
                .document(settingsDocument)
                .get()
                .await()

            if (!doc.exists()) {
                local
            } else {
                val result = defaultValues.mapValues { (key, default) ->
                    doc.getBoolean(key) ?: default
                }
                saveLocal(prefs, result)
                result
            }
        } catch (e: Exception) {
            local
        }
    }

    suspend fun save(
        context: Context,
        preferenceFile: String,
        settingsDocument: String,
        values: Map<String, Boolean>
    ): Boolean {
        val prefs = context.getSharedPreferences(preferenceFile, Context.MODE_PRIVATE)
        saveLocal(prefs, values)

        val uid = auth.currentUser?.uid ?: return false

        return try {
            firestore.collection("users")
                .document(uid)
                .collection("settings")
                .document(settingsDocument)
                .set(values, SetOptions.merge())
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun saveLocal(
        prefs: android.content.SharedPreferences,
        values: Map<String, Boolean>
    ) {
        val editor = prefs.edit()
        values.forEach { (key, value) -> editor.putBoolean(key, value) }
        editor.apply()
    }
}
