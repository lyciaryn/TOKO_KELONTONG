package com.example.toko_kelontong

import com.example.toko_kelontong.ui.catalog.ExpiryStatus
import com.example.toko_kelontong.ui.catalog.expiryStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExpiryTest {

    private val today = "2026-12-04"

    @Test
    fun noTagWithoutDateOrWhenStillFar() {
        assertNull(expiryStatus(null, today))
        assertNull(expiryStatus("2026-12-19", today))
    }

    @Test
    fun warnsFromFourteenDaysAndTurnsUrgentFromSeven() {
        assertEquals(ExpiryStatus("Exp 14 hari", urgent = false), expiryStatus("2026-12-18", today))
        assertEquals(ExpiryStatus("Exp 8 hari", urgent = false), expiryStatus("2026-12-12", today))
        assertEquals(ExpiryStatus("Exp 7 hari", urgent = true), expiryStatus("2026-12-11", today))
    }

    @Test
    fun labelsTodayAndPastDates() {
        assertEquals(ExpiryStatus("Exp hari ini", urgent = true), expiryStatus(today, today))
        assertEquals(ExpiryStatus("Kedaluwarsa", urgent = true), expiryStatus("2026-12-03", today))
    }
}
