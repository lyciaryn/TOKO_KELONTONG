package com.example.toko_kelontong

import com.example.toko_kelontong.ui.catalog.ProductField
import com.example.toko_kelontong.ui.catalog.ProductForm
import com.example.toko_kelontong.ui.catalog.bagianBerubah
import com.example.toko_kelontong.ui.catalog.garisTendaTerisi
import com.example.toko_kelontong.ui.catalog.hargaDenganUntung
import com.example.toko_kelontong.ui.catalog.langkahUntuk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormLangkahProdukTest {

    private val asli = ProductForm(
        name = "Susu Kental Manis",
        categoryId = 2,
        unitId = 1,
        buyPrice = "11.500",
        sellPrice = "14.000",
        stock = "4",
        minStock = "5",
    )

    @Test
    fun untungCepatDibulatkanKeAtas() {
        assertEquals(14_000L, hargaDenganUntung(11_500.0, 20))
        assertEquals(12_000L, hargaDenganUntung(10_000.0, 20))
        assertEquals(2_300L, hargaDenganUntung(2_000.0, 15))
    }

    @Test
    fun bagianBerubahHanyaYangDiubah() {
        assertTrue(asli.bagianBerubah(asli, fotoBerubah = false).isEmpty())
        assertEquals(setOf(3), asli.copy(sellPrice = "14.500").bagianBerubah(asli, false))
        assertEquals(setOf(1, 4), asli.copy(stock = "10").bagianBerubah(asli, fotoBerubah = true))
        // "4" dan "4,0" dianggap sama.
        assertTrue(asli.copy(stock = "4,0").bagianBerubah(asli, false).isEmpty())
    }

    @Test
    fun kolomMenunjukLangkahnya() {
        assertEquals(1, langkahUntuk(ProductField.Name))
        assertEquals(3, langkahUntuk(ProductField.SellPrice))
        assertEquals(5, langkahUntuk(ProductField.Barcode))
    }

    @Test
    fun tendaTerisiPenuhDiLangkahTerakhir() {
        assertEquals(2, garisTendaTerisi(1))
        assertEquals(10, garisTendaTerisi(6))
    }
}
