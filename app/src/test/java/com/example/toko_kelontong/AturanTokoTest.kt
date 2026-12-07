package com.example.toko_kelontong

import com.example.toko_kelontong.data.model.AturanToko
import com.example.toko_kelontong.ui.account.PilihanAturan
import com.example.toko_kelontong.ui.catalog.ProductForm
import com.example.toko_kelontong.ui.common.formatRupiah
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AturanTokoTest {

    private val gson = Gson()

    @Test
    fun respons_api_terbaca() {
        val aturan = gson.fromJson("""{"stok_minimum_default": 5, "batas_transaksi_besar": 250000}""", AturanToko::class.java)
        assertEquals(5.0, aturan.stokMinimumDefault, 0.0)
        assertEquals(250_000.0, aturan.batasTransaksiBesar, 0.0)
    }

    @Test
    fun body_put_memakai_nama_kolom_api() {
        val json = gson.toJson(AturanToko(stokMinimumDefault = 10.0, batasTransaksiBesar = 1_000_000.0))
        assertTrue(json.contains("\"stok_minimum_default\":10.0"))
        assertTrue(json.contains("\"batas_transaksi_besar\":1000000.0"))
    }

    @Test
    fun keterangan_menyebut_nilai_di_luar_chip() {
        val dasar = "Transaksi di atas nominal ini memicu alert ke pemilik."
        val pilihan = PilihanAturan.batasTransaksiBesar
        assertEquals(dasar, PilihanAturan.keterangan(dasar, 250_000.0, pilihan, PilihanAturan::labelBatas))
        assertEquals(dasar, PilihanAturan.keterangan(dasar, null, pilihan, PilihanAturan::labelBatas))
        assertEquals(
            "Sekarang ${formatRupiah(150_000.0)}. $dasar",
            PilihanAturan.keterangan(dasar, 150_000.0, pilihan, PilihanAturan::labelBatas),
        )
    }

    @Test
    fun label_stok_seperti_prototype() {
        assertEquals("≤ 5", PilihanAturan.labelStok(5.0))
        assertEquals("≤ 2,5", PilihanAturan.labelStok(2.5))
    }

    @Test
    fun form_produk_baru_memakai_stok_minimum_bawaan() {
        assertEquals("10", ProductForm().withMinStock(10.0).minStock)
        assertEquals(ProductForm.DEFAULT_MIN_STOCK, ProductForm().withMinStock(null).minStock)
    }
}
