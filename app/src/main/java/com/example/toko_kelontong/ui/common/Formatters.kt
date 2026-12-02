package com.example.toko_kelontong.ui.common

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private val indonesia: Locale = Locale.forLanguageTag("id-ID")

fun formatRupiah(value: Double): String =
    NumberFormat.getCurrencyInstance(indonesia).apply { maximumFractionDigits = 0 }.format(value)

fun formatQuantity(value: Double): String =
    BigDecimal.valueOf(value).stripTrailingZeros().toPlainString().replace('.', ',')

/** Format angka dengan pemisah ribuan titik, mis. "20000" -> "20.000". */
fun formatHarga(value: String): String {
    val digits = value.filter { it.isDigit() }
    return if (digits.isEmpty()) "" else NumberFormat.getIntegerInstance(indonesia).format(digits.toLong())
}
