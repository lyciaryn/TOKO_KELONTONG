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
    fun barLabel_showsWeekdayFor7DaysAndDateEvery6DaysFor30() {
        assertEquals("Sab", HomeMath.barLabel("2026-12-05", 0, 7))
        assertEquals("6", HomeMath.barLabel("2026-11-06", 0, 30))
        assertEquals("", HomeMath.barLabel("2026-11-07", 1, 30))
        assertEquals("6", HomeMath.barLabel("2026-12-06", 29, 30))
    }

    @Test
    fun firstNameAndAverage() {
        assertEquals("Dimas", HomeMath.firstName("Dimas Prasetyo"))
        assertEquals(0.0, HomeMath.average(10_000.0, 0), 0.0)
        assertEquals(5_000.0, HomeMath.average(10_000.0, 2), 0.0)
    }
}
