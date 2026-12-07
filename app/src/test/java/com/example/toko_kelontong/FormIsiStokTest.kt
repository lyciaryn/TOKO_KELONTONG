package com.example.toko_kelontong

import com.example.toko_kelontong.data.model.KemasanMasuk
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.model.Satuan
import com.example.toko_kelontong.data.model.StokMasuk
import com.example.toko_kelontong.ui.stok.CaraIsi
import com.example.toko_kelontong.ui.stok.FormIsiStok
import com.example.toko_kelontong.ui.stok.KolomIsiStok
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormIsiStokTest {

    private val pcs = Satuan(id = 1, nama = "Pcs", singkatan = "pcs")
    private val kg = Satuan(id = 2, nama = "Kilogram", singkatan = "kg", bolehDesimal = true)
    private val dus = Satuan(id = 3, nama = "Dus", singkatan = "dus")
    private val renteng = Satuan(id = 4, nama = "Renteng", singkatan = "rtg")
    private val air = Product(id = 9, nama = "Air Mineral", hargaBeli = 2500.0, stok = 3.0, stokMinimum = 10.0, satuan = pcs)

    private val duaDus = FormIsiStok(cara = CaraIsi.Kemasan, idKemasan = dus.id, jumlahKemasan = "2", isi = "24", hargaKemasan = "63.000")

    @Test
    fun perKemasanMenghitungJumlahDanHargaSatuan() {
        assertEquals(48.0, duaDus.jumlahMasuk(), 0.0)
        assertEquals(2625.0, duaDus.hargaPerSatuan()!!, 0.0)
        assertEquals(126_000.0, duaDus.totalBelanja(2500.0), 0.0)
    }

    @Test
    fun hargaSatuanDibulatkanKeRupiah() {
        val form = duaDus.copy(isi = "12", hargaKemasan = "50.000")
        assertEquals(4167.0, form.hargaPerSatuan()!!, 0.0)
    }

    @Test
    fun tanpaHargaKemasanPakaiHargaBeliProduk() {
        val form = duaDus.copy(hargaKemasan = "")
        assertNull(form.hargaPerSatuan())
        assertEquals(48 * 2500.0, form.totalBelanja(2500.0), 0.0)
        assertEquals(false, form.keInput().perbaruiHargaBeli)
    }

    @Test
    fun perSatuanBolehDesimalKalauSatuannyaDesimal() {
        val form = FormIsiStok(qty = "2,5")
        assertEquals(2.5, form.jumlahMasuk(), 0.0)
        assertTrue(form.validasi(kg).isEmpty())
        assertEquals("Satuan Pcs tidak boleh desimal", form.validasi(pcs)[KolomIsiStok.Qty])
    }

    @Test
    fun kolomKosongDitolak() {
        assertTrue(KolomIsiStok.Qty in FormIsiStok(qty = "").validasi(pcs))
        val salah = FormIsiStok(cara = CaraIsi.Kemasan, idKemasan = null, jumlahKemasan = "0", isi = "")
        assertEquals(setOf(KolomIsiStok.Kemasan, KolomIsiStok.Jumlah, KolomIsiStok.Isi), salah.validasi(pcs).keys)
    }

    @Test
    fun inputHanyaMengirimKolomCaraItu() {
        val satuan = FormIsiStok(qty = "10", supplier = "  Pasar LA ").keInput()
        assertEquals("satuan", satuan.cara)
        assertEquals(10.0, satuan.qtyMasuk!!, 0.0)
        assertNull(satuan.jumlahKemasan)
        assertEquals("Pasar LA", satuan.namaSupplier)

        val kemasan = duaDus.keInput()
        assertNull(kemasan.qtyMasuk)
        assertEquals(63_000.0, kemasan.hargaPerKemasan!!, 0.0)
        assertEquals(true, kemasan.perbaruiHargaBeli)
    }

    @Test
    fun pilihanKemasanTanpaSatuanProdukDanSatuanDesimal() {
        val pilihan = FormIsiStok.pilihanKemasan(listOf(renteng, pcs, kg, dus), air)
        assertEquals(listOf(dus, renteng), pilihan)
    }

    @Test
    fun isianAwalMengikutiPembelianTerakhir() {
        val riwayat = listOf(
            StokMasuk(id = 3, qtyMasuk = 5.0, namaSupplier = "Pasar LA"),
            StokMasuk(id = 2, cara = "kemasan", kemasan = KemasanMasuk(idSatuan = renteng.id, jumlah = 1, isi = 10.0, harga = 21000.0)),
        )
        val form = FormIsiStok.awal(air, riwayat, listOf(dus, renteng))
        assertEquals(CaraIsi.Kemasan, form.cara)
        assertEquals(renteng.id, form.idKemasan)
        assertEquals("10", form.isi)
        assertEquals("21.000", form.hargaKemasan)
        assertEquals("Pasar LA", form.supplier)
        // Stok 3, minimum 10: kurang 7.
        assertEquals("7", form.qty)
    }

    @Test
    fun isianAwalTanpaRiwayatPerSatuanDenganDusSebagaiKemasan() {
        val form = FormIsiStok.awal(air.copy(stok = 50.0), emptyList(), listOf(renteng, dus))
        assertEquals(CaraIsi.Satuan, form.cara)
        assertEquals(dus.id, form.idKemasan)
        assertEquals("1", form.qty)
        assertEquals("", form.supplier)
    }
}
