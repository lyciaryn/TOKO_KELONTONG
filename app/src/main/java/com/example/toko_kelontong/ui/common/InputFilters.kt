package com.example.toko_kelontong.ui.common

fun String.digitsOnly(maxLength: Int = Int.MAX_VALUE): String = filter { it.isDigit() }.take(maxLength)

fun String.decimalOnly(allowDecimal: Boolean): String {
    if (!allowDecimal) return digitsOnly()
    val normalized = filter { it.isDigit() || it == ',' || it == '.' }.replace('.', ',')
    val firstSeparator = normalized.indexOf(',')
    if (firstSeparator < 0) return normalized
    return normalized.substring(0, firstSeparator + 1) +
        normalized.substring(firstSeparator + 1).filter { it.isDigit() }
}

fun String.toNumberOrNull(): Double? = replace(".", "").replace(',', '.').toDoubleOrNull()
