package com.example.toko_kelontong.ui.toko

import com.example.toko_kelontong.data.model.JadwalHari

/**
 * Hitungan kecil untuk layar Jam operasional. Dipisah dari ViewModel supaya bisa diuji
 * tanpa emulator (lihat JadwalTokoTest). Aturannya sama dengan validasi di server.
 */
object JadwalToko {

    val NAMA_HARI = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
    private val SINGKATAN = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    /** Kunci error untuk pesan yang berlaku ke seluruh jadwal, bukan ke satu hari. */
    const val ERROR_UMUM = 0

    /** Jadwal awal kalau server belum punya data sama sekali. */
    fun bawaan(): List<JadwalHari> = (1..7).map {
        JadwalHari(hari = it, namaHari = NAMA_HARI[it - 1], buka = false, jamBuka = "06:00", jamTutup = "21:00")
    }

    /** "06:00" → 360. */
    fun menit(jam: String): Int {
        val (j, m) = jam.split(":").map { it.toInt() }
        return j * 60 + m
    }

    /** "06:00" → "06.00", gaya penulisan jam di aplikasi. */
    fun tampil(jam: String?): String = jam?.replace(':', '.') ?: "--.--"

    /** Keterangan kanan di baris hari: "15 jam 30 mnt", "Libur", atau "... · sampai besok". */
    fun durasi(h: JadwalHari): String {
        if (!h.buka) return "Libur"
        val buka = h.jamBuka ?: return "Lengkapi jam"
        val tutup = h.jamTutup ?: return "Lengkapi jam"
        val o = menit(buka)
        val c = menit(tutup)
        if (o == c) return "Jam sama"
        val lama = if (c > o) c - o else c + 1440 - o
        val teks = "${lama / 60} jam" + if (lama % 60 != 0) " ${lama % 60} mnt" else ""
        return if (c > o) teks else "$teks · sampai besok"
    }

    /** Ringkasan satu baris untuk menu Pengaturan, mis. "Sen–Sab 06.00–21.30 · Min libur". */
    fun ringkasan(jadwal: List<JadwalHari>): String {
        val urut = jadwal.sortedBy { it.hari }
        fun kunci(h: JadwalHari) = if (h.buka) "${tampil(h.jamBuka)}–${tampil(h.jamTutup)}" else "libur"

        // Kelompokkan hari berurutan yang jamnya sama.
        val kelompok = mutableListOf<Triple<Int, Int, String>>()
        urut.forEachIndexed { i, h ->
            val k = kunci(h)
            val akhir = kelompok.lastOrNull()
            if (akhir != null && akhir.third == k && akhir.second == i - 1) {
                kelompok[kelompok.lastIndex] = akhir.copy(second = i)
            } else {
                kelompok += Triple(i, i, k)
            }
        }
        return kelompok.joinToString(" · ") { (a, b, k) ->
            val hari = when {
                b == a -> SINGKATAN[urut[a].hari - 1]
                b == a + 1 -> "${SINGKATAN[urut[a].hari - 1]}, ${SINGKATAN[urut[b].hari - 1]}"
                else -> "${SINGKATAN[urut[a].hari - 1]}–${SINGKATAN[urut[b].hari - 1]}"
            }
            "$hari $k"
        }
    }

    /**
     * Cek jadwal sebelum dikirim. Hasilnya error per hari (kunci = nomor hari 1..7),
     * plus [ERROR_UMUM] kalau semua hari libur. Map kosong berarti jadwal siap disimpan.
     */
    fun periksa(jadwal: List<JadwalHari>): Map<Int, String> {
        val error = mutableMapOf<Int, String>()
        val perHari = jadwal.associateBy { it.hari }

        jadwal.filter { it.buka }.forEach { h ->
            when {
                h.jamBuka == null || h.jamTutup == null -> error[h.hari] = "Isi jam buka dan jam tutup"
                h.jamBuka == h.jamTutup -> error[h.hari] = "Jam buka dan tutup tidak boleh sama"
            }
        }

        // Buka lewat tengah malam tidak boleh menabrak jam buka hari berikutnya.
        jadwal.filter { it.buka && it.hari !in error }.forEach { h ->
            if (menit(h.jamTutup!!) > menit(h.jamBuka!!)) return@forEach
            val besok = perHari[h.hari % 7 + 1] ?: return@forEach
            val bukaBesok = besok.jamBuka
            if (besok.buka && bukaBesok != null && menit(h.jamTutup) > menit(bukaBesok)) {
                error[h.hari] = "Tutup ${tampil(h.jamTutup)} melewati jam buka ${NAMA_HARI[besok.hari - 1]} (${tampil(bukaBesok)})"
            }
        }

        if (jadwal.none { it.buka }) {
            error[ERROR_UMUM] = "Minimal satu hari harus buka, kalau tidak transaksi tidak pernah bisa dicatat"
        }
        return error
    }
}
