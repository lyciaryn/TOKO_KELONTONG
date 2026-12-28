package com.example.toko_kelontong.data.model

import com.google.gson.annotations.SerializedName

data class Category(
    @SerializedName("id_kategori") val id: Int = 0,
    @SerializedName("nama_kategori") val nama: String = "",
    @SerializedName("warna_penanda") val warna: String? = null,
    @SerializedName("jumlah_produk") val jumlahProduk: Int = 0,
)

data class CategoryList(
    val data: List<Category> = emptyList(),
    @SerializedName("total_produk") val totalProduk: Int = 0,
)

data class Product(
    @SerializedName("id_produk") val id: Int = 0,
    @SerializedName("nama_produk") val nama: String = "",
    val barcode: String? = null,
    @SerializedName("harga_beli") val hargaBeli: Double? = null,
    @SerializedName("harga_jual") val hargaJual: Double = 0.0,
    val stok: Double = 0.0,
    @SerializedName("stok_minimum") val stokMinimum: Double = 0.0,
    @SerializedName("stok_habis") val stokHabis: Boolean = false,
    @SerializedName("stok_menipis") val stokMenipis: Boolean = false,
    @SerializedName("tgl_kedaluwarsa") val kedaluwarsa: String? = null,
    val satuan: Satuan? = null,
    @SerializedName("foto_url") val gambar: String? = null,
    @SerializedName("kategori") val category: Category? = null,
    @SerializedName("qty_di_keranjang") val qtyDiKeranjang: Double = 0.0,
    @SerializedName("terjual_30_hari") val terjual30Hari: Double = 0.0,
    /** 1, 2, atau 3 untuk tiga produk terlaris 30 hari terakhir; null untuk yang lain. */
    @SerializedName("peringkat_terlaris") val peringkatTerlaris: Int? = null,
)

data class Satuan(
    @SerializedName("id_satuan") val id: Int = 0,
    @SerializedName("nama_satuan") val nama: String = "",
    val singkatan: String = "",
    @SerializedName("boleh_desimal") val bolehDesimal: Boolean = false,
    @SerializedName("jumlah_produk") val jumlahProduk: Int = 0,
)

data class ProductPage(
    val data: List<Product> = emptyList(),
    val meta: PageMeta = PageMeta(),
)

data class PageMeta(
    @SerializedName("current_page") val currentPage: Int = 1,
    @SerializedName("last_page") val lastPage: Int = 1,
    val total: Int = 0,
    @SerializedName("jumlah_status") val jumlahStatus: JumlahStatus? = null,
)

/** Jumlah produk per status stok untuk pencarian + kategori yang sama (sheet Filter & urutkan). */
data class JumlahStatus(
    val semua: Int = 0,
    val menipis: Int = 0,
    val habis: Int = 0,
    val kedaluwarsa: Int = 0,
)
