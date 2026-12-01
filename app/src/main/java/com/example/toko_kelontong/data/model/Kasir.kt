package com.example.toko_kelontong.data.model

import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Akun kasir seperti yang dikirim GET /api/kasir (khusus pemilik). */
data class Kasir(
    @SerializedName("id_pengguna") val idPengguna: Int = 0,
    val nama: String = "",
    val email: String = "",
    @SerializedName("no_hp") val noHp: String? = null,
    val status: String = "aktif",
    @SerializedName("terkunci_sampai") val terkunciSampai: String? = null,
    /** Berapa kali salah password sejak terakhir berhasil masuk. */
    @SerializedName("gagal_login") val gagalLogin: Int = 0,
    /** Semua transaksi yang pernah dicatat kasir ini. Kalau > 0, akunnya tidak bisa dihapus. */
    @SerializedName("total_transaksi") val totalTransaksi: Int = 0,
    @SerializedName("transaksi_hari_ini") val transaksiHariIni: Int = 0,
    @SerializedName("omzet_hari_ini") val omzetHariIni: Double = 0.0,
) {
    val isAktif: Boolean get() = status == "aktif"

    /** Waktu kunci berakhir. Server mengirim UTC, mis. "2026-12-01T03:10:00.000000Z". */
    private val batasKunci: Date?
        get() = terkunciSampai?.take(19)?.let {
            runCatching {
                SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
                    .apply { timeZone = TimeZone.getTimeZone("UTC") }
                    .parse(it)
            }.getOrNull()
        }

    /** Terkunci karena terlalu sering salah password, dan waktunya belum lewat. */
    fun isTerkunci(sekarang: Date = Date()): Boolean = batasKunci?.after(sekarang) == true

    /** Jam kunci berakhir di zona waktu HP, mis. "10.16". */
    val jamBukaKunci: String?
        get() = batasKunci?.let { SimpleDateFormat("HH.mm", Locale.forLanguageTag("id")).format(it) }
}

data class UbahStatusKasirRequest(val status: String)

data class ResetPasswordKasirRequest(
    @SerializedName("password_baru") val passwordBaru: String,
    @SerializedName("password_baru_confirmation") val passwordBaruConfirmation: String,
)
