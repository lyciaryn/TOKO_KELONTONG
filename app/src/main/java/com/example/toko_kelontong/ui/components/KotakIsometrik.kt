package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.toko_kelontong.ui.theme.LarisTheme
import kotlin.math.abs

/**
 * Menggelapkan (k < 0) atau menerangkan (k > 0) warna sebanyak |k|, sama dengan fungsi
 * shade() di prototype. Dipakai untuk sisi-sisi kotak dan gradasi kartu.
 */
fun Color.campur(k: Float): Color = lerp(this, if (k < 0) Color.Black else Color.White, abs(k)).copy(alpha = alpha)

/** Warna kategori untuk produk: sama seperti thumbnail lama (urutan tone berdasarkan id kategori). */
@Composable
fun warnaKategori(idKategori: Int?): Color {
    val tones = LarisTheme.colors.tones
    return if (idKategori == null) LarisTheme.colors.mist else tones[idKategori.mod(tones.size)]
}

/**
 * Kotak kardus isometrik (pengganti ikon kotak datar), digambar dengan Canvas
 * dari path yang sama dengan SVG prototype (kanvas 48 x 48).
 * Tutup lebih terang, sisi kiri sedikit gelap, sisi kanan paling gelap, ada selotip putih.
 */
@Composable
fun KotakIsometrik(warna: Color, modifier: Modifier = Modifier, ukuran: Dp = 42.dp) {
    val garis = warna.campur(-0.62f)
    Canvas(modifier.size(ukuran)) {
        scale(size.width / 48f, size.height / 48f, pivot = Offset.Zero) {
            // Bayangan di lantai.
            drawOval(Color(0x29212121), topLeft = Offset(10f, 38.3f), size = Size(28f, 6.4f))

            val tutup = Path().apply { moveTo(24f, 7f); lineTo(39f, 15f); lineTo(24f, 23f); lineTo(9f, 15f); close() }
            val kiri = Path().apply { moveTo(9f, 15f); lineTo(24f, 23f); lineTo(24f, 39f); lineTo(9f, 31f); close() }
            val kanan = Path().apply { moveTo(39f, 15f); lineTo(24f, 23f); lineTo(24f, 39f); lineTo(39f, 31f); close() }
            val tepi = Stroke(width = 1.3f, join = StrokeJoin.Round)
            listOf(tutup to warna.campur(0.5f), kiri to warna.campur(-0.04f), kanan to warna.campur(-0.2f)).forEach { (sisi, isi) ->
                drawPath(sisi, isi)
                drawPath(sisi, garis, style = tepi)
            }

            val selotip = Path().apply {
                moveTo(14.8f, 12f); lineTo(18.6f, 10f); lineTo(33.4f, 18f); lineTo(29.6f, 20f); close()
                moveTo(29.6f, 20f); lineTo(33.4f, 18f); lineTo(33.4f, 25f); lineTo(29.6f, 27f); close()
            }
            drawPath(selotip, Color.White.copy(alpha = 0.55f))
            drawLine(garis.copy(alpha = 0.55f), Offset(12f, 28.6f), Offset(15.6f, 30.5f), strokeWidth = 1.3f, cap = StrokeCap.Round)
        }
    }
}

/**
 * Thumbnail produk 3D (".t3d"): ubin bergradasi warna kategori dengan kotak isometrik di
 * tengahnya, atau foto produk bila ada. [angkat] 0..1 membuat kotak naik dan miring sedikit
 * (dipakai saat kartu ditekan).
 */
@Composable
fun ThumbnailIsometrik(
    warna: Color,
    modifier: Modifier = Modifier,
    imageUrl: String? = null,
    ukuran: Dp = 62.dp,
    radius: Dp = 19.dp,
    ukuranKotak: Dp = 42.dp,
    angkat: Float = 0f,
) {
    val bentuk = RoundedCornerShape(radius)
    Box(
        modifier
            .size(ukuran)
            .dropShadow(bentuk, Shadow(radius = 14.dp, spread = (-8).dp, offset = DpOffset(0.dp, 9.dp), color = Color(0x66212121)))
            .clip(bentuk)
            .background(
                // 155 derajat: terang di kiri atas, warna asli di kanan bawah.
                Brush.linearGradient(listOf(warna.campur(0.55f), warna.campur(-0.04f)), start = Offset.Zero, end = Offset.Infinite),
            )
            .innerShadow(bentuk, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.5.dp), color = Color.White.copy(alpha = 0.75f)))
            .innerShadow(bentuk, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-3).dp), color = Color(0x14212121))),
        contentAlignment = Alignment.Center,
    ) {
        if (imageUrl.isNullOrBlank()) {
            KotakIsometrik(
                warna,
                ukuran = ukuranKotak,
                modifier = Modifier.graphicsLayer {
                    translationY = -3.dp.toPx() * angkat
                    rotationZ = -4f * angkat
                    scaleX = 1f + 0.04f * angkat
                    scaleY = 1f + 0.04f * angkat
                },
            )
        } else {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
