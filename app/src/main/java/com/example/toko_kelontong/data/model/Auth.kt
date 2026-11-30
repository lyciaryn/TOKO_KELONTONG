package com.example.toko_kelontong.data.model

import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("id_pengguna") val id: Int = 0,
    val nama: String = "",
    val email: String = "",
    @SerializedName("peran") val role: String = "",
) {
    val isOwner: Boolean get() = role.equals("pemilik", ignoreCase = true)
}

data class AuthData(
    val token: String = "",
    @SerializedName("pengguna") val user: User = User(),
)

data class LoginRequest(
    val email: String,
    val password: String,
)

data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String,
)
