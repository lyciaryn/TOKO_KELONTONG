package com.example.toko_kelontong.ui.history

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val indonesia: Locale = Locale.forLanguageTag("id-ID")

/** Server mengirim waktu ISO-8601 dengan zona, mis. "2026-12-05T14:03:00+07:00". */
private fun parseWaktu(iso: String): Date? =
    runCatching { SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).parse(iso) }.getOrNull()

/** Kunci hari di zona waktu HP, dipakai untuk mengelompokkan baris. */
fun dayKey(iso: String): String =
    parseWaktu(iso)?.let { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(it) } ?: iso.take(10)

/** "14.03" */
fun formatJam(iso: String): String =
    parseWaktu(iso)?.let { SimpleDateFormat("HH.mm", indonesia).format(it) } ?: ""

/** "Hari ini", "Kemarin", atau "Jumat, 4 Desember". */
fun dayLabel(key: String, now: Calendar = Calendar.getInstance()): String {
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val today = format.format(now.time)
    val yesterday = format.format((now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }.time)
    return when (key) {
        today -> "Hari ini"
        yesterday -> "Kemarin"
        else -> runCatching { SimpleDateFormat("EEEE, d MMMM", indonesia).format(format.parse(key)!!) }
            .getOrDefault(key)
    }
}

/** "7 Des 2026, 14.03" untuk kepala struk. */
fun formatTanggalJam(iso: String): String =
    parseWaktu(iso)?.let { SimpleDateFormat("d MMM yyyy, HH.mm", indonesia).format(it) } ?: iso
