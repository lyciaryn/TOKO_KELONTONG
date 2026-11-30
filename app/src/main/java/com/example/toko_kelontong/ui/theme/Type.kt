package com.example.toko_kelontong.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val LarisFontFamily = FontFamily.Default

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
