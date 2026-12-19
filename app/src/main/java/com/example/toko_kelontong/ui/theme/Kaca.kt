package com.example.toko_kelontong.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.shadow.DropShadowPainter
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/*
 * Gaya kaca (glassmorphism ringan).
 *
 * Aturannya ada tiga:
 * 1. Kaca butuh latar berwarna di belakangnya. Latar polos membuat kaca terlihat abu-abu,
 *    jadi tiap layar diberi tiga cahaya lembut lewat [latarBercahaya].
 * 2. Permukaan konten (kartu, baris, tombol ikon) cukup tembus pandang tanpa blur lewat [kaca].
 *    Di belakangnya hanya ada latar yang sudah halus, jadi blur tidak menambah apa-apa
 *    selain beban gambar. Blur asli tetap hanya di navigation bar, tempat konten lewat di bawahnya.
 * 3. Yang menentukan keterbacaan tetap padat: kartu omzet, tombol utama, ubin berwarna,
 *    dan kolom isian tidak memakai modifier ini.
 */

/**
 * Permukaan kaca: bayangan lembut di luar bentuk, isi gradasi putih tembus (atas lebih pekat),
 * garis cahaya 1dp di tepi atas, dan garis tepi tipis supaya bentuknya tetap terbaca.
 *
 * Bayangan sengaja dipotong di dalam bentuk. Kalau tidak, bayangan akan terlihat menembus
 * kaca yang transparan dan membuat kartu tampak kusam.
 */
@Composable
fun Modifier.kaca(shape: Shape, elevation: Elevation = Elevation.Card): Modifier {
    val colors = FavrTheme.colors
    return this
        .bayanganLuar(shape, elevation)
        .clip(shape)
        .background(Brush.verticalGradient(listOf(colors.kacaAtas, colors.kacaBawah)))
        .innerShadow(shape, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = colors.kacaKilau))
        .border(1.dp, colors.kacaTepi, shape)
}

/**
 * Garis cahaya 1dp di tepi atas untuk permukaan berwarna padat (ubin, catatan, tombol lime),
 * supaya bahasa visualnya sama dengan kaca walaupun isinya tidak tembus.
 *
 * Digambar di atas isi (bukan di belakang), karena [androidx.compose.material3.Surface]
 * menggambar warnanya sesudah modifier yang diberikan dan akan menutupi garis ini.
 */
@Composable
fun Modifier.tepiCahaya(shape: Shape): Modifier {
    val warna = FavrTheme.colors.kacaKilauWarna
    return drawWithCache {
        val bentuk = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
        val turun = Path().apply { addPath(bentuk, Offset(0f, 1.dp.toPx())) }
        onDrawWithContent {
            drawContent()
            // Bagian bentuk yang tidak tertutup salinannya yang digeser 1dp ke bawah = garis tepi atas.
            clipPath(bentuk) { clipPath(turun, ClipOp.Difference) { drawRect(warna) } }
        }
    }
}

/** Bayangan [softShadow] yang hanya digambar di luar bentuk (aman untuk permukaan tembus). */
@Composable
fun Modifier.bayanganLuar(shape: Shape, elevation: Elevation = Elevation.Card): Modifier {
    val strength = FavrTheme.colors.shadowStrength
    return bayanganLuar(
        shape,
        Shadow(
            radius = elevation.blur,
            spread = elevation.spread,
            offset = DpOffset(0.dp, elevation.offsetY),
            color = Color.Black.copy(alpha = (elevation.alpha * strength).coerceAtMost(1f)),
        ),
    )
}

/** Sama seperti [androidx.compose.ui.draw.dropShadow], tetapi bagian di dalam [shape] dipotong. */
@Composable
fun Modifier.bayanganLuar(shape: Shape, shadow: Shadow): Modifier {
    val painter = remember(shape, shadow) { DropShadowPainter(shape, shadow) }
    return drawWithCache {
        val bentuk = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
        onDrawBehind {
            clipPath(bentuk, ClipOp.Difference) {
                with(painter) { draw(size) }
            }
        }
    }
}

/**
 * Latar layar: warna kertas ditambah tiga cahaya elips yang diam di tempat
 * (konten bergulir di atasnya). Ukurannya relatif terhadap layar, jadi komposisinya
 * sama di HP kecil maupun besar.
 */
@Composable
fun Modifier.latarBercahaya(): Modifier {
    val colors = FavrTheme.colors
    return drawBehind {
        drawRect(colors.paper)
        // (warna, pusat x, pusat y, jari-jari x, jari-jari y), semuanya pecahan ukuran layar.
        cahaya(colors.cahaya1, 1.00f, 0.00f, 0.95f, 0.46f)
        cahaya(colors.cahaya2, 0.00f, 0.50f, 0.85f, 0.42f)
        cahaya(colors.cahaya3, 1.00f, 1.00f, 1.00f, 0.44f)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.cahaya(
    warna: Color,
    px: Float,
    py: Float,
    rx: Float,
    ry: Float,
) {
    val jariX = size.width * rx
    val jariY = size.height * ry
    if (jariX <= 0f || jariY <= 0f) return
    // Gradasi radial selalu lingkaran, jadi digambar sebagai lingkaran lalu dipipihkan jadi elips.
    translate(size.width * px, size.height * py) {
        scale(scaleX = 1f, scaleY = jariY / jariX, pivot = Offset.Zero) {
            drawCircle(
                brush = Brush.radialGradient(
                    0f to warna,
                    0.74f to warna.copy(alpha = 0f),
                    center = Offset.Zero,
                    radius = jariX,
                ),
                radius = jariX,
                center = Offset.Zero,
            )
        }
    }
}
