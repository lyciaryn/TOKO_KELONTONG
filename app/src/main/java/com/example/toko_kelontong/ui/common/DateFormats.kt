package com.example.toko_kelontong.ui.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val indonesia: Locale = Locale.forLanguageTag("id-ID")
private const val ISO_PATTERN = "yyyy-MM-dd"
private const val DISPLAY_PATTERN = "d MMM yyyy"

private fun formatter(pattern: String, locale: Locale = Locale.US) =
    SimpleDateFormat(pattern, locale).apply {
        timeZone = TimeZone.getTimeZone("UTC")
        isLenient = false
    }

fun todayIso(): String = SimpleDateFormat(ISO_PATTERN, Locale.US).format(Date())

fun millisToIso(millis: Long): String = formatter(ISO_PATTERN).format(Date(millis))

fun isoToMillis(iso: String): Long? = runCatching { formatter(ISO_PATTERN).parse(iso)?.time }.getOrNull()

fun isoToDisplay(iso: String): String =
    isoToMillis(iso)?.let { formatter(DISPLAY_PATTERN, indonesia).format(Date(it)) } ?: iso
