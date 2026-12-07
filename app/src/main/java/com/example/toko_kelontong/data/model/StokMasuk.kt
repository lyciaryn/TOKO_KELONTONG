package com.example.toko_kelontong.data.model

import com.google.gson.annotations.SerializedName

/** Satu baris riwayat isi stok dari GET /api/produk/{id}/stok-masuk. */
data class StokMasuk(
    @SerializedName("id_stok_masuk") val id: Int = 0,
    /** Waktu ISO 8601, mis. "2026-12-07T09:15:00+07:00". */
    val waktu: String = "",
    /** "satuan" atau "kemasan". */
    val cara: String = "satuan",
    @SerializedName("qty_masuk") val qtyMasuk: Double = 0.0,
    @SerializedName("harga_beli_satuan") val hargaBeliSatuan: Double = 0.0,
    @SerializedName("total_belanja") val totalBelanja: Double = 0.0,
    /** null kalau diisi per satuan. */
    val kemasan: KemasanMasuk? = null,
    @SerializedName("nama_supplier") val namaSupplier: String? = null,
)

data class KemasanMasuk(
    @SerializedName("id_satuan") val idSatuan: Int = 0,
    @SerializedName("nama_satuan") val nama: String? = null,
    val singkatan: String? = null,
    val jumlah: Int = 0,
    val isi: Double = 0.0,
    val harga: Double? = null,
)

/** Body POST /api/produk/{id}/stok-masuk. Kolom yang tidak dipakai cara ini dibiarkan null (Gson tidak mengirimnya). */
data class StokMasukInput(
    val cara: String,
    @SerializedName("qty_masuk") val qtyMasuk: Double? = null,
    @SerializedName("id_satuan_kemasan") val idSatuanKemasan: Int? = null,
    @SerializedName("jumlah_kemasan") val jumlahKemasan: Int? = null,
    @SerializedName("isi_per_kemasan") val isiPerKemasan: Double? = null,
    @SerializedName("harga_per_kemasan") val hargaPerKemasan: Double? = null,
    @SerializedName("perbarui_harga_beli") val perbaruiHargaBeli: Boolean? = null,
    @SerializedName("nama_supplier") val namaSupplier: String? = null,
)

/** Isi "data" dari POST /api/produk/{id}/stok-masuk. */
data class HasilIsiStok(
    @SerializedName("stok_masuk") val stokMasuk: StokMasuk = StokMasuk(),
    val produk: Product = Product(),
    @SerializedName("harga_beli_diperbarui") val hargaBeliDiperbarui: Boolean = false,
)

data class DaftarStokMasuk(
    val data: List<StokMasuk> = emptyList(),
    val meta: PageMeta = PageMeta(),
)
