package com.example.toko_kelontong.data.model

import com.google.gson.annotations.SerializedName

/** Penjualan selesai per metode bayar. jumlah_transaksi hanya dikirim di /tutup-kas/hari-ini. */
data class PenjualanHarian(
    val tunai: Double = 0.0,
    val qris: Double = 0.0,
    val transfer: Double = 0.0,
    val total: Double = 0.0,
    @SerializedName("jumlah_transaksi") val jumlahTransaksi: Int = 0,
)

data class RincianPecahan(
    val pecahan: Int = 0,
    val jumlah: Int = 0,
    val subtotal: Long = 0,
)

/** Satu hasil tutup kas. Angka penjualan adalah catatan saat kas ditutup. */
data class TutupKas(
    @SerializedName("id_tutup_kas") val id: Int = 0,
    /** "2026-12-07" */
    val tanggal: String = "",
    @SerializedName("modal_awal") val modalAwal: Double = 0.0,
    @SerializedName("rincian_pecahan") val rincianPecahan: List<RincianPecahan> = emptyList(),
    @SerializedName("kas_dihitung") val kasDihitung: Double = 0.0,
    val penjualan: PenjualanHarian = PenjualanHarian(),
    @SerializedName("jumlah_transaksi") val jumlahTransaksi: Int = 0,
    @SerializedName("kas_seharusnya") val kasSeharusnya: Double = 0.0,
    /** Minus berarti uang di laci kurang. */
    val selisih: Double = 0.0,
    @SerializedName("kas_bersih") val kasBersih: Double = 0.0,
    val omzet: Double = 0.0,
    val catatan: String? = null,
    /** Waktu ISO 8601, mis. "2026-12-07T21:05:00+07:00". */
    @SerializedName("ditutup_pada") val ditutupPada: String = "",
    @SerializedName("ditutup_oleh") val ditutupOleh: DitutupOleh? = null,
)

data class DitutupOleh(
    @SerializedName("id_pengguna") val id: Int = 0,
    val nama: String = "",
)

/** Isi "data" dari GET /api/tutup-kas/hari-ini. */
data class TutupKasHariIni(
    val tanggal: String = "",
    val penjualan: PenjualanHarian = PenjualanHarian(),
    @SerializedName("modal_awal_saran") val modalAwalSaran: Double = 0.0,
    val pecahan: List<Int> = emptyList(),
    /** null kalau hari ini belum ditutup. */
    @SerializedName("tutup_kas") val tutupKas: TutupKas? = null,
)

/** Body POST /api/tutup-kas. */
data class TutupKasInput(
    @SerializedName("modal_awal") val modalAwal: Long,
    @SerializedName("rincian_pecahan") val rincianPecahan: List<PecahanInput>,
    val catatan: String?,
)

data class PecahanInput(val pecahan: Int, val jumlah: Int)

/** GET /api/tutup-kas mengembalikan {data: [...]} tanpa message. */
data class DaftarTutupKas(val data: List<TutupKas> = emptyList())
