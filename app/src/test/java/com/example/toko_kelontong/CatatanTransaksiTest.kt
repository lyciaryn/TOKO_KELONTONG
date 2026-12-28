package com.example.toko_kelontong

import com.example.toko_kelontong.data.model.TransactionRequest
import com.example.toko_kelontong.ui.cashier.CashierMath
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class CatatanTransaksiTest {

    @Test
    fun catatan_dirapikan_sebelum_dikirim() {
        assertEquals("Kembalian kurang Rp500", CashierMath.catatanUntukApi("  Kembalian kurang Rp500 "))
    }

    @Test
    fun catatan_kosong_dikirim_null() {
        assertNull(CashierMath.catatanUntukApi(""))
        assertNull(CashierMath.catatanUntukApi("   "))
    }

    @Test
    fun catatan_null_tidak_ikut_di_json() {
        val json = Gson().toJson(TransactionRequest("id-1", "tunai", 5000.0, catatan = null))
        assertFalse(json.contains("catatan"))
    }

    @Test
    fun catatan_terisi_ikut_di_json() {
        val json = Gson().toJson(TransactionRequest("id-1", "tunai", 5000.0, catatan = "Diganti permen"))
        assertEquals(true, json.contains("\"catatan\":\"Diganti permen\""))
    }
}
