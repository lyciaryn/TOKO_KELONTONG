package com.example.toko_kelontong

import com.example.toko_kelontong.data.model.JadwalHari
import com.example.toko_kelontong.ui.toko.JadwalToko
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JadwalTokoTest {

    /** Senin–Sabtu 06:00–21:30, Minggu 07:00–20:00; [ubah] menimpa hari tertentu. */
    private fun jadwal(vararg ubah: Pair<Int, (JadwalHari) -> JadwalHari>): List<JadwalHari> {
        val peta = ubah.toMap()
        return (1..7).map { hari ->
            val dasar = if (hari == 7) {
                JadwalHari(hari, "Minggu", true, "07:00", "20:00")
            } else {
                JadwalHari(hari, JadwalToko.NAMA_HARI[hari - 1], true, "06:00", "21:30")
            }
            peta[hari]?.invoke(dasar) ?: dasar
        }
    }

    @Test
    fun durasi_menghitung_lama_buka() {
        assertEquals("15 jam 30 mnt", JadwalToko.durasi(JadwalHari(1, "Senin", true, "06:00", "21:30")))
        assertEquals("8 jam · sampai besok", JadwalToko.durasi(JadwalHari(1, "Senin", true, "18:00", "02:00")))
        assertEquals("Libur", JadwalToko.durasi(JadwalHari(1, "Senin", false, "06:00", "21:30")))
        assertEquals("Jam sama", JadwalToko.durasi(JadwalHari(1, "Senin", true, "08:00", "08:00")))
    }

    @Test
    fun ringkasan_mengelompokkan_hari_berurutan() {
        assertEquals("Sen–Sab 06.00–21.30 · Min 07.00–20.00", JadwalToko.ringkasan(jadwal()))
        assertEquals(
            "Sen–Jum 06.00–21.30 · Sab, Min libur",
            JadwalToko.ringkasan(jadwal(6 to { it.copy(buka = false) }, 7 to { it.copy(buka = false) })),
        )
    }

    @Test
    fun jadwal_normal_lolos() {
        assertTrue(JadwalToko.periksa(jadwal()).isEmpty())
    }

    @Test
    fun hari_buka_wajib_punya_jam_yang_berbeda() {
        val error = JadwalToko.periksa(jadwal(1 to { it.copy(jamBuka = null) }, 2 to { it.copy(jamTutup = "06:00") }))
        assertEquals("Isi jam buka dan jam tutup", error[1])
        assertEquals("Jam buka dan tutup tidak boleh sama", error[2])
    }

    @Test
    fun lewat_tengah_malam_tidak_boleh_menabrak_hari_berikutnya() {
        val error = JadwalToko.periksa(
            jadwal(1 to { it.copy(jamBuka = "18:00", jamTutup = "02:00") }, 2 to { it.copy(jamBuka = "01:00") }),
        )
        assertEquals("Tutup 02.00 melewati jam buka Selasa (01.00)", error[1])

        // Minggu malam menyambung ke Senin.
        val minggu = JadwalToko.periksa(jadwal(7 to { it.copy(jamBuka = "20:00", jamTutup = "07:00") }))
        assertEquals("Tutup 07.00 melewati jam buka Senin (06.00)", minggu[7])
    }

    @Test
    fun minimal_satu_hari_buka() {
        val semuaLibur = jadwal().map { it.copy(buka = false) }
        assertTrue(JadwalToko.periksa(semuaLibur).containsKey(JadwalToko.ERROR_UMUM))
    }
}
