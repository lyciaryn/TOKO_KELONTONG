package com.example.toko_kelontong.data.model

import com.google.gson.annotations.SerializedName

/*
 * Model alur kasir, mengikuti docs/API.md backend (bagian Toko dan Keranjang).
 * Semua properti punya nilai default agar Gson aman bila field tidak dikirim.
 */

/** GET /pembayaran/metode */
data class PaymentMethods(
    val tunai: PaymentMethodInfo? = null,
    val transfer: PaymentMethodInfo? = null,
    val qris: PaymentMethodInfo? = null,
    @SerializedName("keterangan_nonaktif") val keteranganNonaktif: String? = null,
)

data class PaymentMethodInfo(
    val nama: String = "",
    val aktif: Boolean = true,
    /** Pesan saat metode nonaktif diketuk. */
    val pesan: String? = null,
    /** Hanya untuk QRIS. */
    val akun: QrisAccount? = null,
)

data class QrisAccount(
    @SerializedName("id_qris") val id: Int = 0,
    @SerializedName("nama_qris") val namaQris: String = "",
    @SerializedName("nama_merchant") val namaMerchant: String = "",
    @SerializedName("kota_merchant") val kotaMerchant: String = "",
    val nmid: String = "",
    @SerializedName("payload_qr") val payloadQr: String = "",
    @SerializedName("gambar_url") val gambarUrl: String? = null,
)

/** Isi keranjang kasir yang disimpan di server; dikembalikan oleh semua endpoint /keranjang. */
data class Cart(
    val items: List<CartItem> = emptyList(),
    @SerializedName("jumlah_produk") val jumlahProduk: Int = 0,
    @SerializedName("jumlah_item") val jumlahItem: Double = 0.0,
    val total: Double = 0.0,
)

data class CartItem(
    @SerializedName("id_produk") val productId: Int = 0,
    @SerializedName("nama_produk") val namaProduk: String = "",
    val barcode: String? = null,
    @SerializedName("foto_url") val gambar: String? = null,
    /** Singkatan satuan, mis. "kg". */
    val satuan: String = "",
    @SerializedName("boleh_desimal") val bolehDesimal: Boolean = false,
    @SerializedName("harga_jual") val hargaJual: Double = 0.0,
    val qty: Double = 0.0,
    val subtotal: Double = 0.0,
    @SerializedName("stok_tersedia") val stokTersedia: Double = 0.0,
    /** true -> tombol + dimatikan dan tampil "Batas stok tercapai". */
    @SerializedName("batas_stok") val batasStok: Boolean = false,
)

/**
 * POST /keranjang: isi salah satu [productId] atau [barcode].
 * [qty] bertipe Number agar angka bulat terkirim sebagai 1, bukan 1.0
 * (satuan seperti botol menolak qty desimal).
 */
data class AddToCartRequest(
    @SerializedName("id_produk") val productId: Int? = null,
    val barcode: String? = null,
    val qty: Number = 1,
)

/** PATCH /keranjang/{id_produk}: qty akhir, bukan selisih. */
data class UpdateCartQtyRequest(val qty: Number)
