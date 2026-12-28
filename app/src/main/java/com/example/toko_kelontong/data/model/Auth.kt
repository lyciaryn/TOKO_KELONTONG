package com.example.toko_kelontong.data.model

import com.google.gson.annotations.SerializedName

data class Pengguna(
    @SerializedName("id_pengguna") val idPengguna: Int = 0,
    val nama: String = "",
    val email: String = "",
    @SerializedName("no_hp") val noHp: String? = null,
    val peran: String = "",
    val status: String = "aktif",
    /** Jenis notifikasi yang dinyalakan, mis. {"stok_menipis": true}. Hanya dikirim GET auth/me. */
    @SerializedName("preferensi_notifikasi") val preferensiNotifikasi: Map<String, Boolean>? = null,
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
    /** Nama toko baru dari form "Daftar akun pemilik". */
    @SerializedName("nama_toko") val namaToko: String? = null,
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

data class PreferensiNotifikasiRequest(
    @SerializedName("preferensi_notifikasi") val preferensiNotifikasi: Map<String, Boolean>,
)

data class PreferensiNotifikasiData(
    @SerializedName("preferensi_notifikasi") val preferensiNotifikasi: Map<String, Boolean> = emptyMap(),
)
