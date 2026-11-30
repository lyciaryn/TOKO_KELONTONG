package com.example.toko_kelontong.data.model

import com.google.gson.annotations.SerializedName

data class Pengguna(
    @SerializedName("id_pengguna") val idPengguna: Int = 0,
    val nama: String = "",
    val email: String = "",
    @SerializedName("no_hp") val noHp: String? = null,
    val peran: String = "",
    val status: String = "aktif",
) {
    val isPemilik: Boolean get() = peran == "pemilik"
}

data class AuthData(
    val token: String = "",
    @SerializedName("token_type") val tokenType: String = "Bearer",
    val pengguna: Pengguna = Pengguna(),
)

data class LoginRequest(
    val email: String,
    val password: String,
    @SerializedName("nama_perangkat") val namaPerangkat: String = "Aplikasi Android",
)

data class RegisterRequest(
    val nama: String,
    val email: String,
    @SerializedName("no_hp") val noHp: String?,
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String,
)

data class UbahProfilRequest(
    val nama: String,
    @SerializedName("no_hp") val noHp: String?,
)

data class GantiPasswordRequest(
    @SerializedName("password_lama") val passwordLama: String,
    @SerializedName("password_baru") val passwordBaru: String,
    @SerializedName("password_baru_confirmation") val passwordBaruConfirmation: String,
)
