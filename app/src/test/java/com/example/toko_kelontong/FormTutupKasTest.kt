package com.example.toko_kelontong

import com.example.toko_kelontong.data.model.PecahanInput
import com.example.toko_kelontong.data.model.PenjualanHarian
import com.example.toko_kelontong.data.model.RincianPecahan
import com.example.toko_kelontong.data.model.TutupKas
import com.example.toko_kelontong.ui.kas.FormTutupKas
import com.example.toko_kelontong.ui.kas.KolomTutupKas
import com.example.toko_kelontong.ui.kas.keteranganSelisih
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormTutupKasTest {

    private val tanpaTunai = PenjualanHarian(tunai = 0.0, qris = 42000.0, transfer = 15000.0)

    /** Contoh UC-28: modal Rp250.000, 2 × 100rb + 1 × 50rb + 3 × 2rb = Rp256.000. */
    private val contoh = FormTutupKas(modalAwal = "250.000")
        .ketik(100000, 2)
        .ketik(50000, 1)
        .ketik(2000, 3)

    @Test
    fun hitungan_sama_dengan_contoh_use_case() {
        assertEquals(256000.0, contoh.kasDihitung(), 0.0)
        assertEquals(250000.0, contoh.kasSeharusnya(tanpaTunai), 0.0)
        assertEquals(6000.0, contoh.selisih(tanpaTunai), 0.0)
        assertEquals(6000.0, contoh.kasBersih(), 0.0)
        assertEquals(63000.0, contoh.omzet(tanpaTunai), 0.0)
    }

    @Test
    fun penjualan_tunai_menambah_yang_seharusnya_ada() {
        assertEquals(0.0, contoh.selisih(tanpaTunai.copy(tunai = 6000.0)), 0.0)
    }

    @Test
    fun tombol_kurang_tidak_di_bawah_nol_dan_nol_dihapus() {
        val form = contoh.geser(2000, -1).geser(50000, -1).geser(500, -1)
        assertEquals(2, form.jumlahLembar(2000))
        assertEquals(0, form.jumlahLembar(500))
        assertTrue(50000 !in form.jumlah)
    }

    @Test
    fun selisih_wajib_diberi_catatan() {
        val errors = contoh.validasi(tanpaTunai)
        assertEquals("Ada selisih Rp6.000. Tulis penyebabnya.", errors[KolomTutupKas.Catatan]?.replace(' ', ' '))
        assertTrue(contoh.copy(catatan = "Pembeli tidak mau kembalian").validasi(tanpaTunai).isEmpty())
    }

    @Test
    fun uang_harus_dihitung_kecuali_seharusnya_nol() {
        val kosong = FormTutupKas(modalAwal = "250.000")
        assertEquals("Hitung dulu uang di laci per pecahan.", kosong.validasi(tanpaTunai)[KolomTutupKas.Pecahan])
        assertTrue(FormTutupKas(modalAwal = "0").validasi(tanpaTunai).isEmpty())
        assertEquals("Isi modal awal (boleh 0)", FormTutupKas().validasi(tanpaTunai)[KolomTutupKas.Modal])
    }

    @Test
    fun input_hanya_berisi_pecahan_yang_ada() {
        val input = contoh.copy(catatan = "  Pembeli tidak mau kembalian ").keInput()
        assertEquals(250000L, input.modalAwal)
        assertEquals(
            setOf(PecahanInput(100000, 2), PecahanInput(50000, 1), PecahanInput(2000, 3)),
            input.rincianPecahan.toSet(),
        )
        assertEquals("Pembeli tidak mau kembalian", input.catatan)
        assertNull(contoh.keInput().catatan)
    }

    @Test
    fun hitung_ulang_mulai_dari_isian_tersimpan() {
        val tersimpan = TutupKas(
            modalAwal = 250000.0,
            rincianPecahan = listOf(RincianPecahan(100000, 2, 200000), RincianPecahan(2000, 3, 6000)),
            catatan = "Belum ketemu",
        )
        val form = FormTutupKas.dari(tersimpan)
        assertEquals("250.000", form.modalAwal)
        assertEquals(206000.0, form.kasDihitung(), 0.0)
        assertEquals("Belum ketemu", form.catatan)
        assertEquals("200.000", FormTutupKas.baru(200000.0).modalAwal)
    }

    @Test
    fun keterangan_selisih() {
        assertEquals("Pas", keteranganSelisih(0.0))
        assertEquals("Lebih Rp6.000", keteranganSelisih(6000.0).replace(' ', ' '))
        assertEquals("Kurang Rp2.000", keteranganSelisih(-2000.0).replace(' ', ' '))
    }

    @Test
    fun kolom_error_dari_api() {
        assertEquals(KolomTutupKas.Pecahan, KolomTutupKas.dariApi("rincian_pecahan.0.jumlah"))
        assertEquals(KolomTutupKas.Catatan, KolomTutupKas.dariApi("catatan"))
        assertNull(KolomTutupKas.dariApi("lainnya"))
    }
}
