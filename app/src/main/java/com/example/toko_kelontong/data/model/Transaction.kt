package com.example.toko_kelontong.data.model

import com.google.gson.annotations.SerializedName

data class Transaction(
    @SerializedName("id_transaksi") val id: Int = 0,
    @SerializedName("no_transaksi") val nomor: String = "",
    val waktu: String = "",
    val total: Double = 0.0,
    @SerializedName("metode_bayar") val metodeBayar: String = "tunai",
    @SerializedName("uang_diterima") val uangDiterima: Double = 0.0,
    val kembalian: Double = 0.0,
    @SerializedName("jumlah_item") val jumlahItem: Double = 0.0,
    @SerializedName("nama_qris") val namaQris: String? = null,
    val catatan: String? = null,
    /** Kepala struk: nama toko, alamat, WhatsApp, logo. */
    val toko: TokoStruk = TokoStruk(),
    val kasir: HistoryCashier = HistoryCashier(),
    /** Hanya dikirim server kalau yang membuka pemilik. */
    @SerializedName("laba_kotor") val labaKotor: Double? = null,
    /** Hanya di respons POST /transaksi: "Stok diperbarui: N produk berkurang". */
    @SerializedName("jumlah_produk_berkurang") val jumlahProdukBerkurang: Int = 0,
    /** Hanya di respons POST /transaksi: kotak "Peringatan stok menipis". */
    @SerializedName("peringatan_stok") val peringatanStok: List<StockWarning> = emptyList(),
    val items: List<TransactionItem> = emptyList(),
)

data class TransactionItem(
    @SerializedName("id_produk") val productId: Int = 0,
    @SerializedName("nama_produk") val namaProduk: String? = null,
    val satuan: String? = null,
    val qty: Double = 0.0,
    @SerializedName("harga_jual") val hargaSatuan: Double = 0.0,
    val subtotal: Double = 0.0,
)

data class TokoStruk(
    @SerializedName("nama_toko") val namaToko: String? = null,
    val alamat: String? = null,
    @SerializedName("no_whatsapp") val noWhatsapp: String? = null,
    @SerializedName("logo_url") val logoUrl: String? = null,
)

data class TransactionRequest(
    @SerializedName("id_permintaan") val idPermintaan: String,
    @SerializedName("metode_bayar") val metodeBayar: String,
    @SerializedName("uang_diterima") val uangDiterima: Double? = null,
    @SerializedName("dana_dikonfirmasi") val danaDikonfirmasi: Boolean? = null,
    val catatan: String? = null,
)

data class StockWarning(
    @SerializedName("id_produk") val productId: Int = 0,
    @SerializedName("nama_produk") val namaProduk: String = "",
    val stok: Double = 0.0,
    val satuan: String = "",
    val habis: Boolean = false,
    /** Teks siap tampil, mis. "Gula Pasir: habis". */
    val pesan: String = "",
)
