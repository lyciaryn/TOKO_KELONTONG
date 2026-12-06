package com.example.toko_kelontong

import com.example.toko_kelontong.ui.toko.IsiQris
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IsiQrisTest {

    // Payload yang sama dengan contoh di dokumentasi API (dibuat AkunQrisFactory di backend).
    private val contoh =
        "00020101021151440014ID.CO.QRIS.WWW0215ID10243001588230303UMI5204541153033605802ID5916TOKO BERKAH SARI6007BANDUNG63047CDD"

    @Test
    fun qrisStatisTerbacaLengkap() {
        val info = IsiQris.baca(contoh)!!
        assertEquals("TOKO BERKAH SARI", info.namaMerchant)
        assertEquals("BANDUNG", info.kota)
        assertEquals("ID1024300158823", info.nmid)
        assertTrue(info.statis)
        assertTrue(info.checksumCocok)
    }

    @Test
    fun checksumYangSalahTerdeteksi() {
        assertFalse(IsiQris.baca(contoh.dropLast(4) + "0000")!!.checksumCocok)
    }

    @Test
    fun qrisDinamisTerdeteksi() {
        val dinamis = contoh.replace("010211", "010212").dropLast(4)
        assertFalse(IsiQris.baca(dinamis + IsiQris.crc16(dinamis))!!.statis)
    }

    @Test
    fun qrBiasaBukanQris() {
        assertNull(IsiQris.baca("https://contoh.com"))
        assertNull(IsiQris.baca("000201010211"))
    }
}
