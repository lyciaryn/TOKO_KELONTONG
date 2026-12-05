package com.example.toko_kelontong.ui.home

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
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

    private fun parseDay(tanggal: String): Date? =
        runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(tanggal) }.getOrNull()

    /** Label di bawah batang: 7 hari -> "Sen", "Sel"; 30 hari -> tanggal setiap 6 hari dan hari ini. */
    fun barLabel(tanggal: String, index: Int, total: Int): String {
        val date = parseDay(tanggal) ?: return ""
        val isToday = index == total - 1
        return when {
            total <= 7 -> SimpleDateFormat("EEE", indonesia).format(date).take(3)
            index % 6 == 0 || isToday -> Calendar.getInstance().apply { time = date }
                .get(Calendar.DAY_OF_MONTH).toString()
            else -> ""
        }
    }

    /** Keterangan di bawah judul grafik saat sebuah batang diketuk, mis. "Sabtu, 5 Des". */
    fun barDay(tanggal: String): String =
        parseDay(tanggal)?.let { SimpleDateFormat("EEEE, d MMM", indonesia).format(it) } ?: tanggal
}
