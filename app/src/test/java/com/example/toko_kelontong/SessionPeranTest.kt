package com.example.toko_kelontong

import com.example.toko_kelontong.data.local.Session
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * "Soal" Android 9: aplikasi tahu peran pengguna yang sedang login.
 * Jalankan: ./gradlew :app:testDebugUnitTest --tests "*SessionPeranTest"
 */
class SessionPeranTest {

    @Test
    fun `isPemilik hanya true untuk peran pemilik`() {
        assertTrue(Session(token = "t", peran = "pemilik").isPemilik)
        assertFalse(Session(token = "t", peran = "kasir").isPemilik)
        assertFalse(Session(token = null, peran = null).isPemilik)
    }

    @Test
    fun `isKasir hanya true untuk peran kasir`() {
        assertTrue(Session(token = "t", peran = "kasir").isKasir)
        assertFalse(Session(token = "t", peran = "pemilik").isKasir)
        assertFalse(Session().isKasir)
    }

    @Test
    fun `labelPeran ditulis rapi untuk ditampilkan di layar`() {
        assertEquals("Pemilik", Session(peran = "pemilik").labelPeran)
        assertEquals("Kasir", Session(peran = "kasir").labelPeran)
        // Belum login / data peran hilang: jangan tampilkan "null".
        assertEquals("-", Session(peran = null).labelPeran)
        assertEquals("-", Session(peran = "").labelPeran)
    }
}
