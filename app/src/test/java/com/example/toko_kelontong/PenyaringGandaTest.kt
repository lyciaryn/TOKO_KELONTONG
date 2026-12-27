package com.example.toko_kelontong

import com.example.toko_kelontong.data.repository.PenyaringGanda
import org.junit.Assert.assertEquals
import org.junit.Test

class PenyaringGandaTest {

    private val penyaring = PenyaringGanda<Int> { it }

    @Test
    fun `baris yang bergeser ke halaman berikutnya dibuang`() {
        assertEquals(listOf(5, 4, 3), penyaring.saring(1, listOf(5, 4, 3)))
        // Satu data baru masuk, jadi baris terakhir halaman 1 terkirim lagi di halaman 2.
        assertEquals(listOf(2, 1), penyaring.saring(2, listOf(3, 2, 1)))
    }

    @Test
    fun `halaman yang dimuat ulang tetap utuh`() {
        penyaring.saring(1, listOf(5, 4, 3))
        penyaring.saring(2, listOf(2, 1))
        assertEquals(listOf(5, 4, 3), penyaring.saring(1, listOf(5, 4, 3)))
    }

    @Test
    fun `id kembar di halaman yang sama hanya tampil sekali`() {
        assertEquals(listOf(5, 4), penyaring.saring(1, listOf(5, 5, 4)))
    }
}
