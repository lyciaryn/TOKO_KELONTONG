package com.example.toko_kelontong

import com.example.toko_kelontong.ui.common.Validators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Meter kekuatan password di layar Daftar (0 = kosong, 4 = sangat kuat). */
class KekuatanPasswordTest {

    @Test
    fun `password kosong bernilai 0`() {
        assertEquals(0, Validators.kekuatanPassword(""))
    }

    @Test
    fun `semakin bervariasi semakin kuat`() {
        val pendek = Validators.kekuatanPassword("abc")
        val delapanHuruf = Validators.kekuatanPassword("abcdefgh")
        val denganAngka = Validators.kekuatanPassword("abcdefg1")
        val campur = Validators.kekuatanPassword("Abcdefg1")
        val lengkap = Validators.kekuatanPassword("Abcdefg1!")

        assertTrue(pendek < delapanHuruf)
        assertTrue(delapanHuruf < denganAngka)
        assertTrue(denganAngka < campur)
        assertTrue(campur < lengkap)
        assertEquals(4, lengkap)
    }

    @Test
    fun `nilai tidak pernah lebih dari 4`() {
        assertEquals(4, Validators.kekuatanPassword("SangatPanjang123!@#Sekali"))
    }

    @Test
    fun `label kekuatan`() {
        assertEquals("Kekuatan", Validators.labelKekuatan(0))
        assertEquals("Lemah", Validators.labelKekuatan(1))
        assertEquals("Cukup", Validators.labelKekuatan(2))
        assertEquals("Kuat", Validators.labelKekuatan(3))
        assertEquals("Sangat kuat", Validators.labelKekuatan(4))
    }
}
