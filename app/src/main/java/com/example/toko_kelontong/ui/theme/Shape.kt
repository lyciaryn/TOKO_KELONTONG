package com.example.toko_kelontong.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val FavrShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

/**
 * Skala jarak kelipatan 4: 12 di dalam satu kelompok, 16 antarkelompok, 20 tepi layar.
 * Sudut ikut mengecil sesuai ukuran: 24 kartu besar, 20 baris & ubin, 16 tombol ikon.
 */
object FavrDimens {
    val screenPadding = 20.dp
    val itemSpacing = 8.dp
    val sectionSpacing = 12.dp
    val groupSpacing = 16.dp
    /** Jarak antarubin dan antartombol yang berjajar (separuh tepi layar). */
    val tileSpacing = 10.dp
}
