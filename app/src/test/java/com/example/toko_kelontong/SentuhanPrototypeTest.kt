package com.example.toko_kelontong

import com.example.toko_kelontong.data.model.Notifikasi
import com.example.toko_kelontong.ui.cashier.CashierMath
import com.example.toko_kelontong.ui.notifikasi.PopUpNotifikasi
import com.example.toko_kelontong.ui.toko.KotakPotong
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SentuhanPrototypeTest {

    private fun notif(id: Int, dibaca: Boolean = false) = Notifikasi(idNotifikasi = id, judul = "N$id", dibaca = dibaca)

    @Test
    fun popUp_pemeriksaanPertamaHanyaMencatatBatas() {
        val (baru, batas) = PopUpNotifikasi.yangBaru(listOf(notif(5), notif(3)), null)
        assertTrue(baru.isEmpty())
        assertEquals(5, batas)
    }

    @Test
    fun popUp_awalnyaKosongTetapMunculSetelahnya() {
        val (awal, batas) = PopUpNotifikasi.yangBaru(emptyList(), null)
        assertTrue(awal.isEmpty())
        assertEquals(0, batas)
        val (baru, _) = PopUpNotifikasi.yangBaru(listOf(notif(152)), batas)
        assertEquals(listOf(152), baru.map { it.idNotifikasi })
    }

    @Test
    fun popUp_hanyaYangLebihBaruDanMaksimalTiga() {
        val daftar = listOf(notif(10), notif(9), notif(8), notif(7), notif(6, dibaca = true), notif(4))
        val (baru, batas) = PopUpNotifikasi.yangBaru(daftar, 5)
        assertEquals(listOf(8, 9, 10), baru.map { it.idNotifikasi })
        assertEquals(10, batas)
    }

    @Test
    fun popUp_tidakAdaYangBaru() {
        val (baru, batas) = PopUpNotifikasi.yangBaru(emptyList(), 7)
        assertTrue(baru.isEmpty())
        assertEquals(7, batas)
    }

    @Test
    fun kotakPotong_mulaiDiTengahDanTidakKeluarGambar() {
        val k = KotakPotong.tengah(1000, 500)
        assertEquals(KotakPotong(350f, 100f, 300f), k)
        assertEquals(KotakPotong(700f, 0f, 300f), k.geser(900f, -400f, 1000, 500))
        assertEquals(400f, k.ubahUkuran(1000f, 1000, 500).sisi)
        assertEquals(40f, k.ubahUkuran(-1000f, 1000, 500).sisi)
    }

    @Test
    fun timerQris() {
        assertEquals("00:00", CashierMath.formatTimer(0))
        assertEquals("01:15", CashierMath.formatTimer(75))
    }
}
