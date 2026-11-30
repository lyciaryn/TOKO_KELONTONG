package com.example.toko_kelontong.ui.common

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private val indonesia: Locale = Locale.forLanguageTag("id-ID")

fun formatRupiah(value: Double): String =
    NumberFormat.getCurrencyInstance(indonesia).apply { maximumFractionDigits = 0 }.format(value)

fun formatQuantity(value: Double): String =
    BigDecimal.valueOf(value).stripTrailingZeros().toPlainString().replace('.', ',')
