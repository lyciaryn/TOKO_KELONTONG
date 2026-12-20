package com.example.toko_kelontong

import com.example.toko_kelontong.ui.cashier.samakanBarcode
import com.google.mlkit.vision.barcode.common.Barcode
import org.junit.Assert.assertEquals
import org.junit.Test

class SamakanBarcodeTest {

    @Test
    fun upcA_diberi_nol_di_depan_supaya_sama_dengan_ean13() {
        assertEquals("0172575765971", samakanBarcode(Barcode.FORMAT_UPC_A, "172575765971"))
    }

    @Test
    fun ean13_tidak_diubah() {
        assertEquals("1136811293979", samakanBarcode(Barcode.FORMAT_EAN_13, "1136811293979"))
    }

    @Test
    fun format_lain_tidak_diubah() {
        assertEquals("ABC-123", samakanBarcode(Barcode.FORMAT_CODE_128, "ABC-123"))
        assertEquals("01234565", samakanBarcode(Barcode.FORMAT_EAN_8, "01234565"))
    }
}
