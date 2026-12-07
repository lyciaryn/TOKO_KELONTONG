package com.example.toko_kelontong

import com.example.toko_kelontong.data.model.Beranda
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BerandaModelTest {

    private val gson = Gson()

    @Test
    fun respons_kasir_tanpa_field_pemilik() {
        val json = """
            {"label": "Hari ini", "jumlah_hari": 1, "omzet": 30000, "jumlah_transaksi": 2,
             "pembanding": {"label": "kemarin di jam yang sama", "omzet": 0, "persen": null},
             "grafik": {"per": "jam", "titik": [{"mulai": "2026-12-07T06:00:00+07:00", "omzet": 0, "jumlah_transaksi": 0}]},
             "per_metode": [{"metode": "tunai", "total": 30000, "jumlah": 2}],
             "transaksi_terbaru": [{"id_transaksi": 7, "no_transaksi": "TRX-1", "kasir": {"id_pengguna": 2, "nama": "Dimas"}}],
             "jumlah_stok_menipis": 3}
        """.trimIndent()
        val b = gson.fromJson(json, Beranda::class.java)
        assertNull(b.laba)
        assertNull(b.pembanding.persen)
        assertEquals("jam", b.grafik.per)
        assertEquals(7, b.transaksiTerbaru.first().id)
        assertEquals(3, b.jumlahStokMenipis)
        assertTrue(b.perKasir.isEmpty())
    }

    @Test
    fun respons_pemilik_lengkap() {
        val json = """
            {"laba": 51000, "pembanding": {"label": "7 hari sebelumnya", "omzet": 7000, "persen": 1400},
             "per_kasir": [{"id_pengguna": 2, "nama": "Dimas", "total": 30000, "jumlah": 2}],
             "segera_kedaluwarsa": [{"id_produk": 5, "nama_produk": "Roti", "tgl_kedaluwarsa": "2026-12-10"}]}
        """.trimIndent()
        val b = gson.fromJson(json, Beranda::class.java)
        assertEquals(51000.0, b.laba!!, 0.0)
        assertEquals(1400, b.pembanding.persen)
        assertEquals("Dimas", b.perKasir.first().nama)
        assertEquals("2026-12-10", b.segeraKedaluwarsa.first().kedaluwarsa)
    }
}
