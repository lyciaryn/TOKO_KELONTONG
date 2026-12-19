package com.example.toko_kelontong.ui.warung

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing

/**
 * Kemajuan satu bagian animasi pada garis waktu: 0 sebelum [mulai] ms, 1 setelah [selesai] ms,
 * dan di antaranya mengikuti [easing]. Easing "back" boleh sedikit lewat 1 (efek memantul).
 *
 * Contoh: tenda turun antara 950 dan 1750 ms -> `fase(waktu, 950, 1750, EaseOutBack)`.
 */
fun fase(waktu: Float, mulai: Int, selesai: Int, easing: Easing = LinearEasing): Float {
    val p = ((waktu - mulai) / (selesai - mulai)).coerceIn(0f, 1f)
    return easing.transform(p)
}
