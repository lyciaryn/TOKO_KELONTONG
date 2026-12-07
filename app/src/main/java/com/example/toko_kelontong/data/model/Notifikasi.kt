package com.example.toko_kelontong.data.model

import com.google.gson.annotations.SerializedName

/** Satu notifikasi dari GET /api/notifikasi. */
data class Notifikasi(
    @SerializedName("id_notifikasi") val idNotifikasi: Int = 0,
    /** stok_habis, stok_menipis, kedaluwarsa, transaksi_besar, tutup_kas, jam_operasional, pembayaran. */
    val tipe: String = "",
    val judul: String = "",
    val pesan: String = "",
    @SerializedName("id_produk") val idProduk: Int? = null,
    @SerializedName("id_transaksi") val idTransaksi: Int? = null,
    val dibaca: Boolean = false,
    /** Waktu ISO 8601, mis. "2026-12-06T10:15:00+07:00". */
    @SerializedName("created_at") val dibuatPada: String? = null,
)

/**
 * Isi GET /api/notifikasi. Bentuknya beda dari {message, data} biasa karena ada info halaman
 * dan jumlah belum dibaca (dihitung dari semua halaman, bukan hanya yang dikirim).
 */
data class DaftarNotifikasi(
    val data: List<Notifikasi> = emptyList(),
    @SerializedName("jumlah_belum_dibaca") val jumlahBelumDibaca: Int = 0,
    @SerializedName("current_page") val halaman: Int = 1,
    @SerializedName("last_page") val halamanTerakhir: Int = 1,
    /** Jumlah semua notifikasi sesuai filter, dari semua halaman. */
    val total: Int = 0,
)

/** Isi PATCH /api/notifikasi/baca-semua. */
data class BacaSemuaNotifikasi(
    val message: String? = null,
    @SerializedName("jumlah_ditandai") val jumlahDitandai: Int = 0,
)
