package com.example.toko_kelontong.data.model

/** Status buka/tutup toko dari GET /api/toko/status (endpoint milik modul kasir). */
data class StatusToko(
    val buka: Boolean = false,
    val keterangan: String = "",
)

/** Satu notifikasi dari GET /api/notifikasi. Untuk sekarang hanya dipakai untuk menghitung yang belum dibaca. */
data class Notifikasi(
    @com.google.gson.annotations.SerializedName("id_notifikasi") val idNotifikasi: Int = 0,
    val judul: String = "",
    val pesan: String = "",
    val dibaca: Boolean = false,
)
