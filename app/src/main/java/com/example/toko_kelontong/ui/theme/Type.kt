package com.example.toko_kelontong.ui.theme

import com.example.toko_kelontong.R

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Font Urbanist, sama dengan prototype (lisensi OFL, lihat licenses/Urbanist-OFL.txt).
 * File-nya satu "variable font" yang memuat semua ketebalan; setiap ketebalan dipilih
 * lewat FontVariation.weight. Di Android 7 (API 24-25) otomatis memakai ketebalan normal.
 */
private fun urbanist(weight: FontWeight) = Font(
    resId = R.font.urbanist,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

private val LarisFontFamily = FontFamily(
    listOf(
        FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold,
        FontWeight.Bold, FontWeight.ExtraBold, FontWeight.Black,
    ).map(::urbanist)
)

private fun style(size: Int, weight: FontWeight, lineHeight: Int, tracking: Double = 0.0) = TextStyle(
    fontFamily = LarisFontFamily,
    fontSize = size.sp,
    fontWeight = weight,
    lineHeight = lineHeight.sp,
    letterSpacing = tracking.sp,
)

val LarisTypography = Typography(
    headlineLarge = style(30, FontWeight.ExtraBold, 34, -0.6),
    headlineMedium = style(26, FontWeight.ExtraBold, 31, -0.4),
    titleLarge = style(19, FontWeight.ExtraBold, 23),
    titleMedium = style(15, FontWeight.Bold, 19),
    bodyLarge = style(15, FontWeight.Medium, 22),
    bodyMedium = style(14, FontWeight.Medium, 20),
    bodySmall = style(13, FontWeight.SemiBold, 17),
    labelLarge = style(15, FontWeight.ExtraBold, 20),
    labelMedium = style(13, FontWeight.Bold, 17),
    labelSmall = style(11, FontWeight.ExtraBold, 14),
)
