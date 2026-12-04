package com.example.toko_kelontong.ui.common

import androidx.compose.ui.graphics.Color

private val hexPattern = Regex("^#[0-9A-Fa-f]{6}$")

fun parseHexColor(hex: String?): Color? =
    hex?.takeIf(hexPattern::matches)?.let { Color(it.substring(1).toLong(16) or 0xFF000000) }
