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

/** Satu QRIS toko dari GET /api/toko/pembayaran (khusus pemilik). */
data class AkunQris(
    @com.google.gson.annotations.SerializedName("id_qris") val idQris: Int = 0,
    @com.google.gson.annotations.SerializedName("nama_qris") val namaQris: String = "",
    @com.google.gson.annotations.SerializedName("nama_merchant") val namaMerchant: String = "",
    @com.google.gson.annotations.SerializedName("kota_merchant") val kotaMerchant: String = "",
    val nmid: String = "",
    @com.google.gson.annotations.SerializedName("gambar_url") val gambarUrl: String? = null,
    val terverifikasi: Boolean = false,
    @com.google.gson.annotations.SerializedName("dipakai_di_kasir") val dipakaiDiKasir: Boolean = false,
)

/**
 * Isi semua endpoint Metode pembayaran. Setiap aksi (saklar, pasang, pakai, copot)
 * membalas data lengkap ini, jadi layar cukup mengganti isinya dengan respons terakhir.
 */
data class PengaturanPembayaran(
    @com.google.gson.annotations.SerializedName("tunai_aktif") val tunaiAktif: Boolean = true,
    @com.google.gson.annotations.SerializedName("transfer_aktif") val transferAktif: Boolean = false,
    @com.google.gson.annotations.SerializedName("qris_aktif") val qrisAktif: Boolean = false,
    /** true kalau sudah ada QRIS yang dipakai di kasir. */
    @com.google.gson.annotations.SerializedName("qris_siap") val qrisSiap: Boolean = false,
    /** QRIS yang dipakai di kasir selalu paling atas. */
    @com.google.gson.annotations.SerializedName("akun_qris") val akunQris: List<AkunQris> = emptyList(),
) {
    val qrisDipakai: AkunQris? get() = akunQris.firstOrNull { it.dipakaiDiKasir }

    /** Jumlah metode yang benar-benar bisa dipakai kasir. QRIS baru dihitung kalau sudah ada QRIS terpasang. */
    fun jumlahBisaDipakai(tunai: Boolean = tunaiAktif, transfer: Boolean = transferAktif, qris: Boolean = qrisAktif): Int =
        listOf(tunai, transfer, qris && qrisSiap).count { it }
}

/** Body PUT /api/toko/pembayaran. Ketiga saklar selalu dikirim. */
data class UbahMetodePembayaranRequest(
    @com.google.gson.annotations.SerializedName("tunai_aktif") val tunaiAktif: Boolean,
    @com.google.gson.annotations.SerializedName("transfer_aktif") val transferAktif: Boolean,
    @com.google.gson.annotations.SerializedName("qris_aktif") val qrisAktif: Boolean,
)

/** GET/PUT /api/toko/aturan (khusus pemilik). Batas 0 berarti alert transaksi besar tidak pernah dikirim. */
data class AturanToko(
    @com.google.gson.annotations.SerializedName("stok_minimum_default") val stokMinimumDefault: Double = 0.0,
    @com.google.gson.annotations.SerializedName("batas_transaksi_besar") val batasTransaksiBesar: Double = 0.0,
)
