package com.example.toko_kelontong

import com.example.toko_kelontong.data.model.Kasir
import com.example.toko_kelontong.ui.common.Validators
import com.example.toko_kelontong.ui.kasir.buatPasswordSementara
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Logika kecil di balik tampilan Kelola kasir dan Daftar yang disamakan dengan prototype.
 * Jalankan: ./gradlew :app:testDebugUnitTest --tests "*KasirTampilanTest"
 */
class KasirTampilanTest {

    private fun waktuUtc(teks: String) = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .parse(teks)!!

    @Test
    fun `ringkasan transaksi dan jumlah gagal login terbaca dari API`() {
        val json = """
            {"id_pengguna": 2, "nama": "Dimas", "email": "d@toko.test", "status": "aktif",
             "terkunci_sampai": null, "gagal_login": 2, "total_transaksi": 133,
             "transaksi_hari_ini": 3, "omzet_hari_ini": 47000}
        """.trimIndent()

        val kasir = Gson().fromJson(json, Kasir::class.java)

        assertEquals(2, kasir.gagalLogin)
        assertEquals(133, kasir.totalTransaksi)
        assertEquals(3, kasir.transaksiHariIni)
        assertEquals(47000.0, kasir.omzetHariIni, 0.0)
    }

    @Test
    fun `kasir terkunci hanya selama waktu kuncinya belum lewat`() {
        val kasir = Kasir(terkunciSampai = "2026-12-01T03:16:00.000000Z")

        assertTrue(kasir.isTerkunci(sekarang = waktuUtc("2026-12-01 03:00:00")))
        assertFalse(kasir.isTerkunci(sekarang = waktuUtc("2026-12-01 03:17:00")))
        assertFalse(Kasir(terkunciSampai = null).isTerkunci())
    }

    @Test
    fun `password sementara memenuhi syarat server`() {
        repeat(20) {
            val pw = buatPasswordSementara("laris")
            assertTrue(pw, Regex("^laris-\\d{4}$").matches(pw))
            assertNull(Validators.password(pw)) // minimal 8 karakter
        }
    }

    @Test
    fun `nama minimal 3 huruf dan password daftar wajib berisi angka`() {
        assertEquals("Nama minimal 3 huruf", Validators.nama("Al"))
        assertNull(Validators.nama("Ali"))

        assertEquals("Tambahkan minimal 1 angka", Validators.passwordBaru("rahasiaku"))
        assertNull(Validators.passwordBaru("rahasia1"))
        assertEquals("Password minimal 8 karakter", Validators.passwordBaru("abc1"))
    }
}
