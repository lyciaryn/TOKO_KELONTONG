package com.example.toko_kelontong

import com.example.toko_kelontong.ui.common.formatHarga
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormattersTest {

    /** Spasi di format mata uang bisa berupa spasi biasa atau non-breaking, tergantung JDK. */
    private fun normalize(s: String) = s.replace(' ', ' ').replace(" ", "")

    @Test
    fun `formatRupiah memakai pemisah ribuan titik tanpa desimal`() {
        assertEquals("Rp73.500", normalize(formatRupiah(73_500.0)))
        assertEquals("Rp1.250.000", normalize(formatRupiah(1_250_000.0)))
        assertEquals("Rp0", normalize(formatRupiah(0.0)))
    }

    @Test
    fun `formatRupiah membulatkan pecahan rupiah`() {
        assertEquals("Rp1.000", normalize(formatRupiah(999.6)))
    }

    @Test
    fun `formatRupiah diawali Rp`() {
        assertTrue(formatRupiah(5_000.0).startsWith("Rp"))
    }

    @Test
    fun `formatQuantity membuang nol di belakang dan memakai koma desimal`() {
        assertEquals("2", formatQuantity(2.0))
        assertEquals("1,5", formatQuantity(1.5))
        assertEquals("0,25", formatQuantity(0.25))
        assertEquals("10", formatQuantity(10.0))
    }

    @Test
    fun `formatHarga tidak gagal untuk angka yang sangat panjang`() {
        assertEquals("20.000", formatHarga("20000"))
        assertEquals("999.999.999.999.999", formatHarga("9".repeat(25)))
    }
}
