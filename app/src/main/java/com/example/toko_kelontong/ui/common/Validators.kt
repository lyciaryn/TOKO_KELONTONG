package com.example.toko_kelontong.ui.common

import android.util.Patterns

/** Validasi input di sisi aplikasi (FR-10). Mengembalikan pesan error, atau null bila valid. */
object Validators {

    fun required(value: String, label: String): String? =
        if (value.isBlank()) "$label wajib diisi" else null

    fun email(value: String): String? = when {
        value.isBlank() -> "Email wajib diisi"
        !Patterns.EMAIL_ADDRESS.matcher(value.trim()).matches() -> "Format email tidak valid"
        else -> null
    }

    fun password(value: String): String? = when {
        value.isBlank() -> "Password wajib diisi"
        value.length < MIN_PASSWORD -> "Password minimal $MIN_PASSWORD karakter"
        else -> null
    }

    fun konfirmasiPassword(password: String, konfirmasi: String): String? = when {
        konfirmasi.isEmpty() -> "Konfirmasi password wajib diisi"
        konfirmasi != password -> "Konfirmasi password tidak sama"
        else -> null
    }

    fun noHp(value: String): String? {
        val v = value.trim()
        if (v.isEmpty()) return null
        return if (Regex("^08[0-9]{8,11}$").matches(v)) null else "No HP diawali 08, 10-13 angka"
    }
    private const val MIN_PASSWORD = 8
}
