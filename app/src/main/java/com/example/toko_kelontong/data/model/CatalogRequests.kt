package com.example.toko_kelontong.data.model

import com.google.gson.annotations.SerializedName

data class ProductInput(
    @SerializedName("nama_produk") val nama: String,
    @SerializedName("id_kategori") val categoryId: Int,
    @SerializedName("id_satuan") val unitId: Int,
    @SerializedName("harga_beli") val hargaBeli: Double,
    @SerializedName("harga_jual") val hargaJual: Double,
    val stok: Double,
    @SerializedName("stok_minimum") val stokMinimum: Double,
    val barcode: String,
    @SerializedName("tgl_kedaluwarsa") val kedaluwarsa: String,
)

data class CategoryInput(
    @SerializedName("nama_kategori") val nama: String,
    @SerializedName("warna_penanda") val warna: String,
)

data class UnitInput(
    @SerializedName("nama_satuan") val nama: String,
    val singkatan: String,
    @SerializedName("boleh_desimal") val bolehDesimal: Boolean,
)
