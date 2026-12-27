package com.example.toko_kelontong.ui.common

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private val indonesia: Locale = Locale.forLanguageTag("id-ID")

fun formatRupiah(value: Double): String =
    NumberFormat.getCurrencyInstance(indonesia).apply { maximumFractionDigits = 0 }.format(value)

fun formatQuantity(value: Double): String =
    BigDecimal.valueOf(value).stripTrailingZeros().toPlainString().replace('.', ',')

/** Lebih dari 18 digit tidak muat di Long; 15 digit jauh di atas harga yang diterima server. */
private const val MAKS_DIGIT_HARGA = 15

/** Format angka dengan pemisah ribuan titik, mis. "20000" -> "20.000". Digit berlebih dibuang. */
fun formatHarga(value: String): String {
    val digits = value.digitsOnly(MAKS_DIGIT_HARGA)
    return if (digits.isEmpty()) "" else NumberFormat.getIntegerInstance(indonesia).format(digits.toLong())
}
