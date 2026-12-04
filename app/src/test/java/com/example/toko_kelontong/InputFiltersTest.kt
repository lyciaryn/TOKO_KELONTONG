package com.example.toko_kelontong

import com.example.toko_kelontong.ui.common.decimalOnly
import com.example.toko_kelontong.ui.common.digitsOnly
import com.example.toko_kelontong.ui.common.isoToDisplay
import com.example.toko_kelontong.ui.common.isoToMillis
import com.example.toko_kelontong.ui.common.millisToIso
import com.example.toko_kelontong.ui.common.toNumberOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class InputFiltersTest {

    @Test
    fun digitsOnlyMembuangHurufDanMembatasPanjang() {
        assertEquals("1234", "1a2-3 4".digitsOnly())
        assertEquals("123", "123456".digitsOnly(3))
    }

    @Test
    fun decimalOnlyTanpaDesimalHanyaAngka() {
        assertEquals("25", "2,5".decimalOnly(allowDecimal = false))
    }

    @Test
    fun decimalOnlyMenyatukanSeparatorMenjadiSatuKoma() {
        assertEquals("2,55", "2.5,5".decimalOnly(allowDecimal = true))
        assertEquals("12,", "12.".decimalOnly(allowDecimal = true))
    }

    @Test
    fun toNumberOrNullMembacaKoma() {
        assertEquals(2.5, "2,5".toNumberOrNull()!!, 0.0)
        assertNull("".toNumberOrNull())
    }

    @Test
    fun tanggalBolakBalikIsoDanMillis() {
        val millis = isoToMillis("2026-12-02")
        assertNotNull(millis)
        assertEquals("2026-12-02", millisToIso(millis!!))
        assertNull(isoToMillis("bukan-tanggal"))
    }

    @Test
    fun tanggalTampilDalamBahasaIndonesia() {
        assertEquals("2 Des 2026", isoToDisplay("2026-12-02"))
    }
}
