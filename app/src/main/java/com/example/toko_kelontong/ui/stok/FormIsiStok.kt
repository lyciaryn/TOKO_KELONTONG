package com.example.toko_kelontong.ui.stok

import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.model.Satuan
import com.example.toko_kelontong.data.model.StokMasuk
import com.example.toko_kelontong.data.model.StokMasukInput
import com.example.toko_kelontong.ui.common.formatHarga
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.toNumberOrNull
import kotlin.math.ceil
import kotlin.math.round

enum class CaraIsi(val apiKey: String) { Satuan("satuan"), Kemasan("kemasan") }

enum class KolomIsiStok(val apiKey: String) {
    Qty("qty_masuk"),
    Kemasan("id_satuan_kemasan"),
    Jumlah("jumlah_kemasan"),
    Isi("isi_per_kemasan"),
    Harga("harga_per_kemasan"),
    Supplier("nama_supplier");

    companion object {
        fun dariApi(key: String): KolomIsiStok? = entries.firstOrNull { it.apiKey == key }
    }
}

/**
 * Isi form "Isi stok" persis seperti yang diketik (teks), plus hitungan yang dipakai ringkasan.
 * Server menghitung ulang semuanya; hitungan di sini hanya untuk pratinjau.
 */
data class FormIsiStok(
    val cara: CaraIsi = CaraIsi.Satuan,
    val qty: String = "",
    val idKemasan: Int? = null,
    val jumlahKemasan: String = "1",
    val isi: String = "",
    /** Sudah berformat ribuan, mis. "63.000". */
    val hargaKemasan: String = "",
    val supplier: String = "",
    val perbaruiHarga: Boolean = true,
) {
    val perKemasan: Boolean get() = cara == CaraIsi.Kemasan

    /** Jumlah satuan produk yang masuk: qty, atau jumlah kemasan × isi. */
    fun jumlahMasuk(): Double {
        val nilai = if (perKemasan) {
            (jumlahKemasan.toIntOrNull() ?: 0) * (isi.toNumberOrNull() ?: 0.0)
        } else {
            qty.toNumberOrNull() ?: 0.0
        }
        return round(nilai * 100) / 100
    }

    /** Harga kemasan ÷ isi, dibulatkan ke rupiah. null kalau bukan per kemasan atau harganya kosong. */
    fun hargaPerSatuan(): Double? {
        if (!perKemasan) return null
        val harga = hargaKemasan.toNumberOrNull()?.takeIf { it > 0 } ?: return null
        val isiKemasan = isi.toNumberOrNull()?.takeIf { it > 0 } ?: return null
        return Math.round(harga / isiKemasan).toDouble()
    }

    /** Total belanja kalau harga kemasan diisi, selain itu perkiraan modal dari harga beli produk. */
    fun totalBelanja(hargaBeliProduk: Double): Double {
        val harga = hargaKemasan.toNumberOrNull()
        return if (perKemasan && harga != null && harga > 0) {
            (jumlahKemasan.toIntOrNull() ?: 0) * harga
        } else {
            jumlahMasuk() * (hargaPerSatuan() ?: hargaBeliProduk)
        }
    }

    /** Aturan yang sama dengan StokMasukRequest di server, supaya pesan muncul tanpa menunggu jaringan. */
    fun validasi(satuan: Satuan?): Map<KolomIsiStok, String> = buildMap {
        val desimal = satuan?.bolehDesimal == true
        val namaSatuan = satuan?.nama ?: "ini"
        if (perKemasan) {
            if (idKemasan == null) put(KolomIsiStok.Kemasan, "Pilih jenis kemasan")
            if ((jumlahKemasan.toIntOrNull() ?: 0) < 1) put(KolomIsiStok.Jumlah, "Minimal 1")
            val isiKemasan = isi.toNumberOrNull()
            when {
                isiKemasan == null || isiKemasan <= 0 -> put(KolomIsiStok.Isi, "Isi berapa dalam satu kemasan")
                !desimal && isiKemasan % 1.0 != 0.0 -> put(KolomIsiStok.Isi, "Satuan $namaSatuan tidak boleh desimal")
            }
        } else {
            val jumlah = qty.toNumberOrNull()
            when {
                jumlah == null || jumlah <= 0 -> put(KolomIsiStok.Qty, "Isi jumlah barang yang datang")
                !desimal && jumlah % 1.0 != 0.0 -> put(KolomIsiStok.Qty, "Satuan $namaSatuan tidak boleh desimal")
            }
        }
    }

    fun keInput(): StokMasukInput {
        val namaSupplier = supplier.trim().ifEmpty { null }
        return if (perKemasan) {
            val harga = hargaKemasan.toNumberOrNull()?.takeIf { it > 0 }
            StokMasukInput(
                cara = cara.apiKey,
                idSatuanKemasan = idKemasan,
                jumlahKemasan = jumlahKemasan.toIntOrNull(),
                isiPerKemasan = isi.toNumberOrNull(),
                hargaPerKemasan = harga,
                perbaruiHargaBeli = harga != null && perbaruiHarga,
                namaSupplier = namaSupplier,
            )
        } else {
            StokMasukInput(cara = cara.apiKey, qtyMasuk = qty.toNumberOrNull(), namaSupplier = namaSupplier)
        }
    }

    companion object {
        /** Kemasan yang masuk akal: bukan satuan desimal dan bukan satuan produk itu sendiri. */
        fun pilihanKemasan(semua: List<Satuan>, produk: Product): List<Satuan> =
            semua.filter { !it.bolehDesimal && it.id != produk.satuan?.id }.sortedBy { it.nama.lowercase() }

        /**
         * Isian awal: kemasan, isi, dan harga terakhir kali beli per kemasan, tempat beli terakhir,
         * dan jumlah satuan yang kurang supaya stok kembali ke stok minimum.
         */
        fun awal(produk: Product, riwayat: List<StokMasuk>, pilihan: List<Satuan>): FormIsiStok {
            val terakhirPerKemasan = riwayat.firstOrNull { it.kemasan != null }?.kemasan
            val kemasan = pilihan.firstOrNull { it.id == terakhirPerKemasan?.idSatuan }
                ?: pilihan.firstOrNull { it.singkatan.equals("dus", ignoreCase = true) }
                ?: pilihan.firstOrNull()
            val kurang = ceil(produk.stokMinimum - produk.stok).coerceAtLeast(1.0)
            return FormIsiStok(
                cara = if (terakhirPerKemasan != null && kemasan != null) CaraIsi.Kemasan else CaraIsi.Satuan,
                qty = formatQuantity(kurang),
                idKemasan = kemasan?.id,
                isi = terakhirPerKemasan?.isi?.let(::formatQuantity).orEmpty(),
                hargaKemasan = terakhirPerKemasan?.harga?.toLong()?.toString()?.let(::formatHarga).orEmpty(),
                supplier = riwayat.firstOrNull()?.namaSupplier.orEmpty(),
            )
        }
    }
}
