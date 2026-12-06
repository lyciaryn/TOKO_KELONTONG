package com.example.toko_kelontong.ui.common

import android.util.Patterns

/** Validasi input di sisi aplikasi (FR-10). Mengembalikan pesan error, atau null bila valid. */
object Validators {

    fun required(value: String, label: String): String? =
        if (value.isBlank()) "$label wajib diisi" else null

    fun email(value: String): String? = when {
        value.isBlank() -> "Email wajib diisi"
        !Patterns.EMAIL_ADDRESS.matcher(value.trim()).matches() -> "Format email belum benar"
        else -> null
    }

    fun password(value: String): String? = when {
        value.isBlank() -> "Password wajib diisi"
        value.length < MIN_PASSWORD -> "Password minimal $MIN_PASSWORD karakter"
        else -> null
    }

    /** Nama orang (pemilik, kasir): minimal 3 huruf, seperti prototype. */
    fun nama(value: String): String? =
        if (value.trim().length < 3) "Nama minimal 3 huruf" else null

    /** Password akun baru di form Daftar: minimal 8 karakter dan ada angkanya. */
    fun passwordBaru(value: String): String? = password(value)
        ?: if (value.none { it.isDigit() }) "Tambahkan minimal 1 angka" else null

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
    /** Nama toko di Profil toko: minimal 3 huruf, sama dengan aturan API. */
    fun namaToko(value: String): String? = when {
        value.isBlank() -> "Nama toko wajib diisi"
        value.trim().length < 3 -> "Nama toko minimal 3 huruf"
        else -> null
    }

    fun alamatToko(value: String): String? = when {
        value.isBlank() -> "Alamat wajib diisi"
        value.trim().length < 8 -> "Tulis alamat lengkap, minimal 8 karakter"
        else -> null
    }

    /** Nomor WhatsApp toko boleh pakai spasi, tanda hubung, atau +62; yang dihitung hanya angkanya. */
    fun noWhatsapp(value: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "Nomor WhatsApp wajib diisi"
            !Regex("^\\+?[0-9][0-9 -]*$").matches(v) -> "Hanya angka, spasi, dan tanda hubung"
            v.count { it.isDigit() } < 10 -> "Nomor minimal 10 digit"
            else -> null
        }
    }

    /**
     * Skor kekuatan password 0..4 untuk meter di layar Daftar:
     * +1 kalau minimal 8 karakter, +1 ada angka, +1 ada huruf besar & kecil, +1 ada simbol.
     * Hanya petunjuk untuk pengguna; syarat wajibnya tetap minimal 8 karakter.
     */
    fun kekuatanPassword(password: String): Int {
        if (password.isEmpty()) return 0
        var skor = 0
        if (password.length >= MIN_PASSWORD) skor++
        if (password.any { it.isDigit() }) skor++
        if (password.any { it.isUpperCase() } && password.any { it.isLowerCase() }) skor++
        if (password.any { !it.isLetterOrDigit() }) skor++
        return skor
    }

    fun labelKekuatan(skor: Int): String = when (skor) {
        1 -> "Lemah"
        2 -> "Cukup"
        3 -> "Kuat"
        4 -> "Sangat kuat"
        else -> "Kekuatan"
    }

    private const val MIN_PASSWORD = 8
}
