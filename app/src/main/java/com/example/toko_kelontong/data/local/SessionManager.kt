package com.example.toko_kelontong.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.toko_kelontong.data.model.Pengguna
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

data class Session(
    val token: String? = null,
    val peran: String? = null,
    val nama: String? = null,
    val email: String? = null,
) {
    val isLoggedIn: Boolean get() = !token.isNullOrBlank()
    val isPemilik: Boolean get() = peran == "pemilik"
    val isKasir: Boolean get() = peran == "kasir"

    /** Peran untuk ditampilkan di layar, mis. "pemilik" -> "Pemilik". */
    val labelPeran: String
        get() = peran?.takeIf { it.isNotBlank() }?.replaceFirstChar { it.uppercase() } ?: "-"
}

/**
 * Menyimpan token dan data user di DataStore.
 * Catatan: DataStore tidak terenkripsi; cukup untuk tugas, bukan untuk produksi.
 */
class SessionManager(context: Context) {

    private val store = context.applicationContext.sessionDataStore

    val session: Flow<Session> = store.data.map { prefs ->
        Session(
            token = prefs[KEY_TOKEN],
            peran = prefs[KEY_PERAN],
            nama = prefs[KEY_NAMA],
            email = prefs[KEY_EMAIL],
        )
    }

    suspend fun save(token: String, pengguna: Pengguna) {
        store.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_PERAN] = pengguna.peran
            prefs[KEY_NAMA] = pengguna.nama
            prefs[KEY_EMAIL] = pengguna.email
        }
    }

    /** Perbarui nama/email/peran di sesi tanpa mengganti token. */
    suspend fun perbaruiPengguna(pengguna: Pengguna) {
        store.edit { prefs ->
            prefs[KEY_PERAN] = pengguna.peran
            prefs[KEY_NAMA] = pengguna.nama
            prefs[KEY_EMAIL] = pengguna.email
        }
    }

    suspend fun clear() {
        store.edit { it.clear() }
    }

    private companion object {
        val KEY_TOKEN = stringPreferencesKey("token")
        val KEY_PERAN = stringPreferencesKey("peran")
        val KEY_NAMA = stringPreferencesKey("nama")
        val KEY_EMAIL = stringPreferencesKey("email")
    }
}
