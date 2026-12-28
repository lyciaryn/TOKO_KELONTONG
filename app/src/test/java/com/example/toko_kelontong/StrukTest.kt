package com.example.toko_kelontong

import com.example.toko_kelontong.data.model.Transaction
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.history.Struk
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StrukTest {

    /** Bentuk respons GET /transaksi/{id} (StrukResource di API). */
    private val json = """
        {
          "id_transaksi": 7, "no_transaksi": "TRX-261207-003", "waktu": "2026-12-07T14:03:00+07:00",
          "toko": {"nama_toko": "Toko Berkah Sari", "alamat": "Jl. Melati 5, Bandung", "no_whatsapp": "081234567890", "logo_url": null},
          "kasir": {"id_pengguna": 2, "nama": "Dimas Pratama"},
          "items": [
            {"id_produk": 1, "nama_produk": "Indomie Goreng", "satuan": "pcs", "qty": 2, "harga_jual": 3500, "subtotal": 7000},
            {"id_produk": 2, "nama_produk": "Gula Pasir Curah", "satuan": "kg", "qty": 0.5, "harga_jual": 17500, "subtotal": 8750}
          ],
          "jumlah_item": 2.5, "total": 15750, "metode_bayar": "tunai", "nama_qris": null,
          "uang_diterima": 20000, "kembalian": 4250, "catatan": "Kembalian receh", "laba_kotor": 2250
        }
    """.trimIndent()

    private val trx = Gson().fromJson(json, Transaction::class.java)

    @Test
    fun respons_struk_terbaca_lengkap() {
        assertEquals("Toko Berkah Sari", trx.toko.namaToko)
        assertEquals("Dimas Pratama", trx.kasir.nama)
        assertEquals("kg", trx.items[1].satuan)
        assertEquals(2250.0, trx.labaKotor!!, 0.0)
    }

    @Test
    fun laba_kosong_untuk_kasir() {
        val kasir = Gson().fromJson(json.replace(", \"laba_kotor\": 2250", ""), Transaction::class.java)
        assertNull(kasir.labaKotor)
    }

    @Test
    fun jumlah_utuh_pakai_kali_desimal_pakai_satuan() {
        assertEquals("2×", Struk.jumlah(trx.items[0]))
        assertEquals("0,5 kg", Struk.jumlah(trx.items[1]))
    }

    @Test
    fun label_metode() {
        assertEquals("Tunai", Struk.labelMetode(trx))
        assertEquals("Transfer bank", Struk.labelMetode(trx.copy(metodeBayar = "transfer")))
        assertEquals("QRIS · QRIS BCA", Struk.labelMetode(trx.copy(metodeBayar = "qris", namaQris = "QRIS BCA")))
        assertEquals("QRIS", Struk.labelMetode(trx.copy(metodeBayar = "qris", namaQris = null)))
    }

    @Test
    fun teks_struk_berisi_semua_bagian() {
        val teks = Struk.teks(trx)
        assertTrue(teks.startsWith("Toko Berkah Sari\nJl. Melati 5, Bandung · 081234567890\n"))
        assertTrue(teks.contains("TRX-261207-003 · 7 Des 2026, "))
        assertTrue(teks.contains("Kasir: Dimas Pratama"))
        assertTrue(teks.contains("2× Indomie Goreng  ${formatRupiah(7000.0)}"))
        assertTrue(teks.contains("0,5 kg Gula Pasir Curah  ${formatRupiah(8750.0)}"))
        assertTrue(teks.contains("Total ${formatRupiah(15750.0)}"))
        assertTrue(teks.contains("Tunai ${formatRupiah(20000.0)} · Kembali ${formatRupiah(4250.0)}"))
        assertTrue(teks.contains("Catatan: Kembalian receh"))
        assertTrue(teks.endsWith("Terima kasih sudah berbelanja"))
    }

    @Test
    fun bagian_kosong_tidak_menyisakan_baris() {
        val polos = trx.copy(catatan = null, toko = trx.toko.copy(alamat = null, noWhatsapp = ""))
        val teks = Struk.teks(polos)
        assertFalse(teks.contains("Catatan"))
        assertTrue(teks.startsWith("Toko Berkah Sari\n\n"))
    }

    @Test
    fun pola_barcode_sama_dengan_prototype() {
        // "TRX-261207-003" -> digit 261207003 lalu ditambah 0 sampai 13 digit; 4 lebar per digit.
        val pola = Struk.polaBarcode("TRX-261207-003")
        assertEquals(52, pola.size)
        assertEquals(listOf(3, 2, 1, 2), pola.take(4)) // digit 2
        assertEquals(listOf(2, 1, 2, 1), pola.drop(8).take(4)) // digit 1
    }

    @Test
    fun nama_berkas_pdf() {
        assertEquals("Struk-TRX-261207-003.pdf", Struk.namaBerkasPdf("TRX-261207-003"))
        assertEquals("Struk-TRX-1-2.pdf", Struk.namaBerkasPdf("TRX/1 2"))
    }
}
