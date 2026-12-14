package com.example.toko_kelontong.ui.warung

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.LocalDarkTheme

/** Garis tinta gambar warung, sama di tema terang dan gelap. */
internal val Tinta = Color(0xFF212121)
internal val Mawar = Color(0xFFF7E3E0)

private const val JUMLAH_GARIS = 10
private const val JUMLAH_BENDERA = 12

/**
 * Tenda bergaris warung: 10 garis tegak lime-putih dengan lengkung setengah lingkaran di bawahnya.
 * [terisi] = berapa garis yang berwarna (dipakai sebagai penanda langkah di layar Daftar);
 * garis sisanya abu-abu.
 */
@Composable
fun Tenda(
    modifier: Modifier = Modifier,
    tinggiGaris: Dp = 58.dp,
    terisi: Float = JUMLAH_GARIS.toFloat(),
) {
    val colors = LarisTheme.colors
    val gelap = LocalDarkTheme.current
    val putih = if (gelap) Color(0xFFF6F5FA) else Color.White
    // Garis yang belum terisi: di tema gelap cukup terang supaya ikon status bar (gelap) tetap terbaca.
    val kosong = if (gelap) Color(0xFF8D8F99) else colors.track
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val lengkung = maxWidth / JUMLAH_GARIS / 2
        Canvas(Modifier.fillMaxWidth().height(tinggiGaris + lengkung + 2.dp)) {
            val lebar = size.width / JUMLAH_GARIS
            val tinggi = tinggiGaris.toPx()
            val tebal = 2.dp.toPx()
            repeat(JUMLAH_GARIS) { i ->
                val warna = when {
                    i >= terisi -> kosong
                    i % 2 == 0 -> colors.accent
                    else -> putih
                }
                val kiri = i * lebar
                val kotakLengkung = Offset(kiri, tinggi - lebar / 2)
                // +1px supaya tidak ada celah tipis di antara garis.
                drawRect(warna, Offset(kiri, 0f), Size(lebar + 1f, tinggi))
                drawArc(warna, 0f, 180f, useCenter = true, topLeft = kotakLengkung, size = Size(lebar, lebar))
                drawArc(Tinta, 0f, 180f, useCenter = false, topLeft = kotakLengkung, size = Size(lebar, lebar), style = Stroke(tebal))
            }
            drawLine(Tinta, Offset(0f, tinggi), Offset(size.width, tinggi), tebal)
        }
    }
}

/**
 * Untaian 12 bendera segitiga di tali yang melengkung.
 * [skala] (0..1, boleh lewat sedikit) dan [sudut] (derajat) per bendera dipakai untuk animasi;
 * keduanya berporos di pangkal bendera yang menempel di tali.
 */
@Composable
fun Bendera(
    modifier: Modifier = Modifier,
    tinggi: Dp = 30.dp,
    lengkungTali: Dp = 14.dp,
    skala: (Int) -> Float = { 1f },
    sudut: (Int) -> Float = { 0f },
) {
    val warna = warnaBendera()
    val warnaTali = LarisTheme.colors.ink3
    Canvas(modifier.fillMaxWidth().height(tinggi + lengkungTali + 8.dp)) {
        val atasTali = 3.dp.toPx()
        val turun = lengkungTali.toPx()
        // Titik tali di posisi x: parabola, paling rendah di tengah.
        fun taliDi(x: Float): Float {
            val t = x / size.width
            return atasTali + 4 * turun * t * (1 - t)
        }

        val tali = Path().apply {
            moveTo(0f, atasTali)
            quadraticTo(size.width / 2, atasTali + 2 * turun, size.width, atasTali)
        }
        drawPath(tali, warnaTali, style = Stroke(1.5.dp.toPx()))

        val jarak = size.width / JUMLAH_BENDERA
        val setengahLebar = jarak * 0.4f
        val panjang = tinggi.toPx()
        repeat(JUMLAH_BENDERA) { i ->
            val s = skala(i)
            if (s <= 0f) return@repeat
            val x = (i + 0.5f) * jarak
            val pangkal = Offset(x, taliDi(x))
            val segitiga = Path().apply {
                moveTo(x - setengahLebar, pangkal.y)
                lineTo(x + setengahLebar, pangkal.y)
                lineTo(x, pangkal.y + panjang)
                close()
            }
            rotate(sudut(i), pivot = pangkal) {
                scale(scaleX = 1f, scaleY = s, pivot = pangkal) {
                    drawPath(segitiga, warna[i % warna.size])
                    drawPath(segitiga, Tinta, style = Stroke(2.dp.toPx(), join = StrokeJoin.Round))
                }
            }
        }
    }
}

@Composable
private fun warnaBendera(): List<Color> {
    val colors = LarisTheme.colors
    val tinta = if (LocalDarkTheme.current) Color(0xFF8D8F99) else Tinta
    val lime = colors.accent
    val sage = colors.sage
    val mist = colors.mist
    return listOf(tinta, lime, sage, mist, Mawar, lime, tinta, sage, mist, Mawar, lime, sage)
}
