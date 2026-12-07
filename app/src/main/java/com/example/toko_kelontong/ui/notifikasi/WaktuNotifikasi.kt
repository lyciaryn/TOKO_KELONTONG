package com.example.toko_kelontong.ui.notifikasi

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Waktu notifikasi untuk tampilan: "5 menit lalu", dan kelompok "Hari ini" / "Sebelumnya". */
object WaktuNotifikasi {

    const val HARI_INI = "Hari ini"
    const val SEBELUMNYA = "Sebelumnya"

    /** "2026-12-06T10:15:00+07:00" → milidetik, atau null kalau formatnya tidak dikenal. */
    fun keMilidetik(iso: String?): Long? {
        if (iso.isNullOrBlank()) return null
        return runCatching { SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).parse(iso)?.time }.getOrNull()
    }

    fun kelompok(waktu: Long?, sekarang: Long = System.currentTimeMillis()): String =
        if (waktu != null && hariSama(waktu, sekarang)) HARI_INI else SEBELUMNYA

    fun relatif(waktu: Long?, sekarang: Long = System.currentTimeMillis()): String {
        if (waktu == null) return ""
        val menit = (sekarang - waktu) / 60_000
        return when {
            menit < 1 -> "baru saja"
            menit < 60 -> "$menit menit lalu"
            menit < 24 * 60 -> "${menit / 60} jam lalu"
            menit < 2 * 24 * 60 -> "kemarin"
            menit < 7 * 24 * 60 -> "${menit / (24 * 60)} hari lalu"
            else -> SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("id-ID")).format(waktu)
        }
    }

    private fun hariSama(a: Long, b: Long): Boolean {
        val x = Calendar.getInstance().apply { timeInMillis = a }
        val y = Calendar.getInstance().apply { timeInMillis = b }
        return x.get(Calendar.YEAR) == y.get(Calendar.YEAR) && x.get(Calendar.DAY_OF_YEAR) == y.get(Calendar.DAY_OF_YEAR)
    }
}
