package com.example.toko_kelontong

import com.example.toko_kelontong.data.model.Satuan
import com.example.toko_kelontong.ui.catalog.ProductField
import com.example.toko_kelontong.ui.catalog.ProductForm
import com.example.toko_kelontong.ui.catalog.margin
import com.example.toko_kelontong.ui.catalog.validate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductFormTest {

    private val pcs = Satuan(id = 1, nama = "Pcs", singkatan = "pcs")
    private val today = "2026-12-02"

    private fun validForm() = ProductForm(
        name = "Gula Pasir 1 kg",
        categoryId = 1,
        unitId = 1,
        buyPrice = "15500",
        sellPrice = "17500",
        stock = "24",
        minStock = "5",
    )

    @Test
    fun formLengkapLolosValidasi() {
        assertTrue(validForm().validate(pcs, null, today).isEmpty())
    }

    @Test
    fun formKosongMenandaiSemuaKolomWajib() {
        val errors = ProductForm(minStock = "").validate(null, null, today)
        assertEquals(
            setOf(
                ProductField.Name, ProductField.Category, ProductField.Unit, ProductField.BuyPrice,
                ProductField.SellPrice, ProductField.Stock, ProductField.MinStock,
            ),
            errors.keys,
        )
    }

    @Test
    fun namaMinimalTigaKarakter() {
        assertEquals("Nama minimal 3 karakter", validForm().copy(name = "ab").validate(pcs, null, today)[ProductField.Name])
    }

    @Test
    fun hargaJualTidakBolehDibawahHargaBeli() {
        val errors = validForm().copy(sellPrice = "1000").validate(pcs, null, today)
        assertEquals("Lebih kecil dari harga beli", errors[ProductField.SellPrice])
    }

    @Test
    fun barcodeHarusDelapanSampaiTigaBelasDigit() {
        assertNotNull(validForm().copy(barcode = "123").validate(pcs, null, today)[ProductField.Barcode])
        assertNull(validForm().copy(barcode = "8992761100036").validate(pcs, null, today)[ProductField.Barcode])
        assertNull(validForm().copy(barcode = "").validate(pcs, null, today)[ProductField.Barcode])
    }

    @Test
    fun kedaluwarsaLewatDitolakKecualiTidakBerubah() {
        val form = validForm().copy(expiry = "2026-01-01")
        assertNotNull(form.validate(pcs, null, today)[ProductField.Expiry])
        assertNull(form.validate(pcs, "2026-01-01", today)[ProductField.Expiry])
        assertNull(validForm().copy(expiry = "2027-01-01").validate(pcs, null, today)[ProductField.Expiry])
    }

    @Test
    fun marginUntungDanRugi() {
        val untung = validForm().margin()
        assertEquals(2000.0, untung?.perUnit ?: 0.0, 0.001)
        assertEquals(13, untung?.percent)
        assertTrue(validForm().copy(sellPrice = "10000").margin()?.isLoss == true)
        assertNull(validForm().copy(buyPrice = "").margin())
    }

    @Test
    fun inputMengirimBarcodeDanTanggalKosongSebagaiTeksKosong() {
        val input = validForm().toInput()
        assertEquals("", input.barcode)
        assertEquals("", input.kedaluwarsa)
        assertEquals(24.0, input.stok, 0.0)
    }

    @Test
    fun stokDesimalMemakaiKoma() {
        assertEquals(2.5, validForm().copy(stock = "2,5").toInput().stok, 0.0)
    }
}
