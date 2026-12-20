package com.example.toko_kelontong.ui.home

import com.example.toko_kelontong.data.model.Beranda
import com.example.toko_kelontong.ui.common.formatRupiah
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt

/** Hitungan kecil untuk Beranda. Dipisah dari layar supaya bisa diuji tanpa emulator (HomeMathTest). */
object HomeMath {

    private val indonesia: Locale = Locale.forLanguageTag("id-ID")

    /** Sapaan sesuai jam, sama dengan prototype: < 11 pagi, < 15 siang, < 18 sore, sisanya malam. */
    fun greeting(hour: Int): String = when {
        hour < 11 -> "Selamat pagi"
        hour < 15 -> "Selamat siang"
        hour < 18 -> "Selamat sore"
        else -> "Selamat malam"
    }

    fun firstName(nama: String?): String = nama.orEmpty().trim().substringBefore(' ')

    /** Persen naik/turun dibanding kemarin. Kemarin 0 dianggap 0% (tidak bisa dibagi nol). */
    fun percentChange(today: Double, yesterday: Double): Int =
        if (yesterday == 0.0) 0 else ((today - yesterday) / yesterday * 100).roundToInt()

    fun average(total: Double, count: Int): Double = if (count == 0) 0.0 else total / count

    /** Label sumbu grafik: 1500000 -> "1,5 jt", 750000 -> "750 rb". */
    fun shortRupiah(value: Double): String = when {
        value >= 1_000_000 -> formatOneDecimal((value / 100_000).roundToInt() / 10.0) + " jt"
        value >= 1_000 -> "${(value / 1_000).roundToInt()} rb"
        else -> value.roundToInt().toString()
    }

    private fun formatOneDecimal(value: Double): String =
        if (value % 1.0 == 0.0) value.toInt().toString() else value.toString().replace('.', ',')

    /** Batas atas sumbu grafik yang "bulat", mis. 1.234.000 -> 1.500.000. */
    fun niceMax(max: Double): Double {
        if (max <= 0) return 1.0
        val power = 10.0.pow(floor(log10(max)))
        val fraction = max / power
        val step = listOf(1.0, 1.2, 1.5, 2.0, 2.5, 3.0, 4.0, 5.0, 6.0, 8.0, 10.0).first { fraction <= it }
        return step * power
    }

    /** "Minggu, 6 Desember 2026" (withYear = false untuk kasir: "Minggu, 6 Desember"). */
    fun dateLine(date: Date = Date(), withYear: Boolean = true): String =
        SimpleDateFormat(if (withYear) "EEEE, d MMMM yyyy" else "EEEE, d MMMM", indonesia).format(date)

    private fun parseIso(iso: String): Date? =
        runCatching { SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).parse(iso) }.getOrNull()

    private fun calendarOf(iso: String): Calendar? = parseIso(iso)?.let { Calendar.getInstance().apply { time = it } }

    /**
     * Label di bawah batang grafik.
     * Per jam: "06", "09", ... setiap 3 jam. Per hari: nama hari ("Sen") kalau paling banyak 7 batang,
     * kalau lebih, tanggal setiap beberapa hari (supaya muat sekitar 7 label) dan batang terakhir.
     */
    fun barLabel(per: String, mulai: String, index: Int, total: Int): String {
        val cal = calendarOf(mulai) ?: return ""
        if (per == "jam") return if (index % 3 == 0) "%02d".format(cal.get(Calendar.HOUR_OF_DAY)) else ""
        if (total <= 7) return SimpleDateFormat("EEE", indonesia).format(cal.time).take(3)
        val step = (total + 6) / 7
        return if (index % step == 0 || index == total - 1) cal.get(Calendar.DAY_OF_MONTH).toString() else ""
    }

    /** Batang yang sedang berjalan (jam sekarang atau hari ini) digambar gelap. */
    fun isCurrent(per: String, mulai: String, now: Calendar = Calendar.getInstance()): Boolean {
        val cal = calendarOf(mulai) ?: return false
        val sameDay = cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
            cal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)
        return sameDay && (per != "jam" || cal.get(Calendar.HOUR_OF_DAY) == now.get(Calendar.HOUR_OF_DAY))
    }

    /** Keterangan saat batang diketuk: "09.00–10.00" (per jam) atau "Senin, 7 Des" (per hari). */
    fun barTitle(per: String, mulai: String): String {
        val cal = calendarOf(mulai) ?: return mulai
        if (per == "jam") {
            val jam = cal.get(Calendar.HOUR_OF_DAY)
            return "%02d.00–%02d.00".format(jam, (jam + 1) % 24)
        }
        return SimpleDateFormat("EEEE, d MMM", indonesia).format(cal.time)
    }

    /** Lebar tiap metode di bilah berwarna, 0..1. Semua nol = bilah kosong. */
    fun shares(totals: List<Double>): List<Float> {
        val sum = totals.sum()
        return totals.map { if (sum > 0) (it / sum).toFloat() else 0f }
    }

    /** Sisa hari sampai kedaluwarsa ("yyyy-MM-dd"); negatif kalau sudah lewat. Null kalau tanggal tidak terbaca. */
    fun daysUntil(expiry: String?, today: String): Int? {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        val exp = expiry?.take(10)?.let { runCatching { format.parse(it) }.getOrNull() } ?: return null
        val now = runCatching { format.parse(today) }.getOrNull() ?: return null
        return ((exp.time - now.time) / 86_400_000L).toInt()
    }

    /** Pil di kartu "Segera kedaluwarsa": "Lewat", "Hari ini", atau "5 hari". */
    fun expiryPill(days: Int): String = when {
        days < 0 -> "Lewat"
        days == 0 -> "Hari ini"
        else -> "$days hari"
    }

    /** "13 Desember" (tanpa tahun), seperti kartu "Segera kedaluwarsa" di prototype. */
    fun expiryDate(expiry: String?): String {
        val tanggal = expiry?.take(10) ?: return ""
        return runCatching {
            SimpleDateFormat("d MMMM", indonesia).format(SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(tanggal)!!)
        }.getOrDefault(tanggal)
    }

    /** Teks di bawah judul grafik sebelum batang diketuk. */
    fun chartSummary(data: Beranda): String =
        if (data.grafik.per == "jam") "${data.label} per jam · ketuk batang untuk detail"
        else "${data.label} · rata-rata ${formatRupiah(data.rataRataHarian)}/hari · ketuk batang untuk detail"

    /** "Tutup · buka lagi besok 06.00" -> "Buka lagi besok 06.00" untuk tombol kasir saat toko tutup. */
    fun closedCtaSubtitle(keterangan: String): String =
        keterangan.substringAfter("·", keterangan).trim().replaceFirstChar { it.uppercase() }
            .ifBlank { "Belum ada jadwal buka" }
}
