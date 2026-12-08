package com.example.toko_kelontong

import com.example.toko_kelontong.ui.home.HomeMath
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeMathTest {

    @Test
    fun greeting_followsPrototypeHours() {
        assertEquals("Selamat pagi", HomeMath.greeting(7))
        assertEquals("Selamat siang", HomeMath.greeting(11))
        assertEquals("Selamat sore", HomeMath.greeting(15))
        assertEquals("Selamat malam", HomeMath.greeting(18))
    }

    @Test
    fun percentChange_isZeroWhenYesterdayIsEmpty() {
        assertEquals(25, HomeMath.percentChange(125_000.0, 100_000.0))
        assertEquals(-50, HomeMath.percentChange(50_000.0, 100_000.0))
        assertEquals(0, HomeMath.percentChange(80_000.0, 0.0))
    }

    @Test
    fun shortRupiah_usesRbAndJt() {
        assertEquals("0", HomeMath.shortRupiah(0.0))
        assertEquals("750 rb", HomeMath.shortRupiah(750_000.0))
        assertEquals("1,5 jt", HomeMath.shortRupiah(1_500_000.0))
        assertEquals("2 jt", HomeMath.shortRupiah(2_000_000.0))
    }

    @Test
    fun niceMax_roundsUpToFriendlyNumber() {
        assertEquals(1_500_000.0, HomeMath.niceMax(1_234_000.0), 0.0)
        assertEquals(100_000.0, HomeMath.niceMax(100_000.0), 0.0)
        assertEquals(1.0, HomeMath.niceMax(0.0), 0.0)
    }

    @Test
    fun barLabel_perJamSetiapTigaJam() {
        assertEquals("06", HomeMath.barLabel("jam", "2026-12-07T06:00:00+07:00", 0, 15))
        assertEquals("", HomeMath.barLabel("jam", "2026-12-07T07:00:00+07:00", 1, 15))
        assertEquals("09", HomeMath.barLabel("jam", "2026-12-07T09:00:00+07:00", 3, 15))
    }

    @Test
    fun barLabel_perHariNamaHariAtauTanggal() {
        assertEquals("Sen", HomeMath.barLabel("hari", "2026-12-07T00:00:00+07:00", 6, 7))
        // 30 batang: tanggal setiap 5 hari (supaya sekitar 7 label) dan batang terakhir.
        assertEquals("8", HomeMath.barLabel("hari", "2026-11-08T00:00:00+07:00", 0, 30))
        assertEquals("", HomeMath.barLabel("hari", "2026-11-09T00:00:00+07:00", 1, 30))
        assertEquals("7", HomeMath.barLabel("hari", "2026-12-07T00:00:00+07:00", 29, 30))
    }

    @Test
    fun barTitle_jamAtauHari() {
        assertEquals("09.00–10.00", HomeMath.barTitle("jam", "2026-12-07T09:00:00+07:00"))
        assertEquals("Senin, 7 Des", HomeMath.barTitle("hari", "2026-12-07T00:00:00+07:00"))
    }

    @Test
    fun shares_porsiMetodeBayar() {
        assertEquals(listOf(0.5f, 0.25f, 0.25f), HomeMath.shares(listOf(20_000.0, 10_000.0, 10_000.0)))
        assertEquals(listOf(0f, 0f, 0f), HomeMath.shares(listOf(0.0, 0.0, 0.0)))
    }

    @Test
    fun kedaluwarsa_sisaHariDanLabel() {
        assertEquals(3, HomeMath.daysUntil("2026-12-10", "2026-12-07"))
        assertEquals(-1, HomeMath.daysUntil("2026-12-06T00:00:00.000000Z", "2026-12-07"))
        assertEquals("Hari ini", HomeMath.expiryPill(-1))
        assertEquals("Hari ini", HomeMath.expiryPill(0))
        assertEquals("3 hari", HomeMath.expiryPill(3))
        assertEquals("13 Desember", HomeMath.expiryDate("2026-12-13"))
    }

    @Test
    fun closedCtaSubtitle_dariKeteranganStatus() {
        assertEquals("Buka lagi besok 06.00", HomeMath.closedCtaSubtitle("Tutup · buka lagi besok 06.00"))
        assertEquals("Belum ada jadwal buka", HomeMath.closedCtaSubtitle("Tutup · "))
    }

    @Test
    fun firstNameAndAverage() {
        assertEquals("Dimas", HomeMath.firstName("Dimas Prasetyo"))
        assertEquals(0.0, HomeMath.average(10_000.0, 0), 0.0)
        assertEquals(5_000.0, HomeMath.average(10_000.0, 2), 0.0)
    }
}
