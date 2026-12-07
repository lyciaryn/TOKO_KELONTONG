package com.example.toko_kelontong

import com.example.toko_kelontong.ui.notifikasi.WaktuNotifikasi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar

class WaktuNotifikasiTest {

    private val menit = 60_000L

    /** Hari ini pukul 15.00 waktu lokal, supaya "jam lalu" tidak menyeberang tengah malam. */
    private val sekarang = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 15); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    @Test
    fun waktuRelatif() {
        assertEquals("baru saja", WaktuNotifikasi.relatif(sekarang - 20_000, sekarang))
        assertEquals("5 menit lalu", WaktuNotifikasi.relatif(sekarang - 5 * menit, sekarang))
        assertEquals("3 jam lalu", WaktuNotifikasi.relatif(sekarang - 180 * menit, sekarang))
        assertEquals("kemarin", WaktuNotifikasi.relatif(sekarang - 30 * 60 * menit, sekarang))
        assertEquals("4 hari lalu", WaktuNotifikasi.relatif(sekarang - 4 * 24 * 60 * menit, sekarang))
    }

    @Test
    fun kelompokHariIniDanSebelumnya() {
        assertEquals(WaktuNotifikasi.HARI_INI, WaktuNotifikasi.kelompok(sekarang - 14 * 60 * menit, sekarang))
        assertEquals(WaktuNotifikasi.SEBELUMNYA, WaktuNotifikasi.kelompok(sekarang - 16 * 60 * menit, sekarang))
        assertEquals(WaktuNotifikasi.SEBELUMNYA, WaktuNotifikasi.kelompok(null, sekarang))
    }

    @Test
    fun bacaWaktuIsoDariServer() {
        assertEquals(1_765_000_800_000L, WaktuNotifikasi.keMilidetik("2025-12-06T13:00:00+07:00"))
        assertNull(WaktuNotifikasi.keMilidetik("kemarin"))
    }
}
