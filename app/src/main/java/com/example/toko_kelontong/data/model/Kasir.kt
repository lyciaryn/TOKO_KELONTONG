package com.example.toko_kelontong.data.model

import com.google.gson.annotations.SerializedName

/** Akun kasir seperti yang dikirim GET /api/kasir (khusus pemilik). */
data class Kasir(
    @SerializedName("id_pengguna") val idPengguna: Int = 0,
    val nama: String = "",
    val email: String = "",
    @SerializedName("no_hp") val noHp: String? = null,
    val status: String = "aktif",
    @SerializedName("terkunci_sampai") val terkunciSampai: String? = null,
) {
    val isAktif: Boolean get() = status == "aktif"
}

data class UbahStatusKasirRequest(val status: String)

data class ResetPasswordKasirRequest(
    @SerializedName("password_baru") val passwordBaru: String,
    @SerializedName("password_baru_confirmation") val passwordBaruConfirmation: String,
)
