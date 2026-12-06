package com.example.toko_kelontong.data.model

/** Status buka/tutup toko dari GET /api/toko/status (endpoint milik modul kasir). */
data class StatusToko(
    val buka: Boolean = false,
    val keterangan: String = "",
    /** Teks catatan "Toko sedang tutup" di atas grid kasir; null kalau toko buka. */
    @com.google.gson.annotations.SerializedName("pesan_tutup") val pesanTutup: String? = null,
    /** true kalau status dipaksa lewat TOKO_PAKSA_STATUS di backend. */
    val dipaksa: Boolean = false,
)

/** Satu notifikasi dari GET /api/notifikasi. Untuk sekarang hanya dipakai untuk menghitung yang belum dibaca. */
data class Notifikasi(
    @com.google.gson.annotations.SerializedName("id_notifikasi") val idNotifikasi: Int = 0,
    val judul: String = "",
    val pesan: String = "",
    val dibaca: Boolean = false,
)

/** Profil toko dari GET /api/toko. Kasir juga boleh membacanya (nama toko tampil di beberapa layar). */
data class ProfilToko(
    @com.google.gson.annotations.SerializedName("nama_toko") val namaToko: String = "",
    val alamat: String = "",
    @com.google.gson.annotations.SerializedName("no_whatsapp") val noWhatsapp: String = "",
    /** URL lengkap logo, atau null kalau toko belum punya logo. */
    @com.google.gson.annotations.SerializedName("logo_url") val logoUrl: String? = null,
)

/** Body PUT /api/toko (khusus pemilik). */
data class UbahProfilTokoRequest(
    @com.google.gson.annotations.SerializedName("nama_toko") val namaToko: String,
    val alamat: String,
    @com.google.gson.annotations.SerializedName("no_whatsapp") val noWhatsapp: String,
)

/** Jadwal satu hari dari GET /api/toko/jam-operasional. Jam berformat "06:00". */
data class JadwalHari(
    /** 1 = Senin sampai 7 = Minggu. */
    val hari: Int = 1,
    @com.google.gson.annotations.SerializedName("nama_hari") val namaHari: String = "",
    val buka: Boolean = false,
    @com.google.gson.annotations.SerializedName("jam_buka") val jamBuka: String? = null,
    @com.google.gson.annotations.SerializedName("jam_tutup") val jamTutup: String? = null,
)

/** Isi GET/PUT /api/toko/jam-operasional: jadwal 7 hari dan status toko setelahnya. */
data class JamOperasional(
    val jadwal: List<JadwalHari> = emptyList(),
    val status: StatusToko? = null,
)

/** Satu baris body PUT /api/toko/jam-operasional. */
data class JadwalHariInput(
    val hari: Int,
    val buka: Boolean,
    @com.google.gson.annotations.SerializedName("jam_buka") val jamBuka: String?,
    @com.google.gson.annotations.SerializedName("jam_tutup") val jamTutup: String?,
)

/** Body PUT /api/toko/jam-operasional (khusus pemilik). Harus berisi 7 hari. */
data class UbahJamOperasionalRequest(val jadwal: List<JadwalHariInput>)
