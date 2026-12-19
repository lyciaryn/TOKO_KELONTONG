package com.example.toko_kelontong.ui.warung

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.LocalDarkTheme

/** Barang dagangan yang bisa dipajang di rak. */
enum class Barang { Botol, Beras, MiInstan, Kaleng, Permen, Telur, Teh, Sabun }

/**
 * Satu rak: barang berjajar di atas papan.
 * [papan] 0..1 = papan tumbuh dari tengah; [muncul] (0..1, boleh lewat sedikit) per barang
 * membuat barang "meloncat" ke rak dari atas.
 */
@Composable
fun Rak(
    barang: List<Barang>,
    modifier: Modifier = Modifier,
    lebarBarang: Dp = 48.dp,
    papan: Float = 1f,
    muncul: (Int) -> Float = { 1f },
) {
    val warnaPapan = if (LocalDarkTheme.current) Color(0xFF3A3A41) else Color.White
    val bentukPapan = RoundedCornerShape(4.dp)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Bottom) {
            barang.forEachIndexed { i, jenis ->
                GambarBarang(
                    jenis,
                    Modifier.size(lebarBarang, lebarBarang * 1.25f).graphicsLayer {
                        val p = muncul(i)
                        scaleX = p
                        scaleY = p
                        alpha = p.coerceIn(0f, 1f)
                        translationY = -(1f - p.coerceAtMost(1f)) * 36.dp.toPx()
                        transformOrigin = TransformOrigin(0.5f, 1f)
                    },
                )
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(12.dp)
                .graphicsLayer { scaleX = papan }
                .background(warnaPapan, bentukPapan)
                .border(2.dp, Tinta, bentukPapan),
        )
    }
}

/**
 * Gambar datar satu barang, digambar di kotak 48x60 satuan (dasar barang di y = 60),
 * dengan garis tepi tinta 2dp dan isian warna pastel.
 */
@Composable
fun GambarBarang(jenis: Barang, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    val warna = WarnaBarang(lime = colors.accent, sage = colors.sage, mist = colors.mist)
    Canvas(modifier) {
        val satuan = size.width / 48f
        val garis = 2.dp.toPx() / satuan
        scale(satuan, pivot = Offset.Zero) {
            val pena = Pena(this, garis)
            when (jenis) {
                Barang.Botol -> pena.botol(warna)
                Barang.Beras -> pena.beras(warna)
                Barang.MiInstan -> pena.miInstan(warna)
                Barang.Kaleng -> pena.kaleng(warna)
                Barang.Permen -> pena.permen(warna)
                Barang.Telur -> pena.telur()
                Barang.Teh -> pena.teh(warna)
                Barang.Sabun -> pena.sabun(warna)
            }
        }
    }
}

private class WarnaBarang(val lime: Color, val sage: Color, val mist: Color)

private val Putih = Color.White

/** Alat gambar kecil: setiap bentuk diisi warna lalu diberi garis tepi tinta. */
private class Pena(private val scope: DrawScope, private val garis: Float) {

    fun isi(path: Path, warna: Color) {
        scope.drawPath(path, warna)
        scope.drawPath(path, Tinta, style = Stroke(garis, join = StrokeJoin.Round))
    }

    fun kotak(kiri: Float, atas: Float, kanan: Float, bawah: Float, sudut: Float, warna: Color) =
        isi(Path().apply { addRoundRect(RoundRect(kiri, atas, kanan, bawah, CornerRadius(sudut))) }, warna)

    fun oval(kiri: Float, atas: Float, kanan: Float, bawah: Float, warna: Color) =
        isi(Path().apply { addOval(Rect(kiri, atas, kanan, bawah)) }, warna)

    fun botol(w: WarnaBarang) {
        kotak(19f, 8f, 29f, 20f, 2f, w.sage)
        kotak(12f, 18f, 36f, 60f, 7f, w.sage)
        kotak(12f, 32f, 36f, 46f, 0f, Putih)
        kotak(18f, 2f, 30f, 9f, 2f, Tinta)
    }

    fun beras(w: WarnaBarang) {
        kotak(15f, 6f, 33f, 16f, 3f, Putih)
        kotak(6f, 13f, 42f, 60f, 11f, Putih)
        kotak(6f, 32f, 42f, 42f, 0f, w.lime)
    }

    fun miInstan(w: WarnaBarang) {
        // Bungkus bergerigi di atas dan bawah.
        val bungkus = Path().apply {
            moveTo(2f, 18f)
            for (i in 1..11) lineTo(2f + i * 4f, if (i % 2 == 1) 21f else 18f)
            lineTo(46f, 57f)
            for (i in 1..11) lineTo(46f - i * 4f, if (i % 2 == 1) 60f else 57f)
            close()
        }
        isi(bungkus, Mawar)
        val mangkuk = Path().apply {
            moveTo(13f, 35f)
            lineTo(35f, 35f)
            arcTo(Rect(13f, 24f, 35f, 46f), 0f, 180f, false)
            close()
        }
        isi(mangkuk, w.lime)
    }

    fun kaleng(w: WarnaBarang) {
        kotak(10f, 14f, 38f, 60f, 4f, w.lime)
        kotak(10f, 30f, 38f, 44f, 0f, w.sage)
        oval(10f, 9f, 38f, 19f, Putih)
    }

    fun permen(w: WarnaBarang) {
        kotak(8f, 16f, 40f, 60f, 9f, Putih)
        kotak(13f, 8f, 35f, 18f, 3f, w.sage)
        val butir = listOf(
            Offset(17f, 31f) to Mawar, Offset(28f, 29f) to w.lime, Offset(22f, 40f) to w.mist,
            Offset(32f, 43f) to w.sage, Offset(16f, 50f) to w.lime, Offset(27f, 52f) to Mawar,
        )
        butir.forEach { (pusat, warna) -> oval(pusat.x - 3.5f, pusat.y - 3.5f, pusat.x + 3.5f, pusat.y + 3.5f, warna) }
    }

    fun telur() {
        oval(15f, 30f, 33f, 54f, Putih)
        oval(3f, 36f, 21f, 60f, Putih)
        oval(27f, 36f, 45f, 60f, Putih)
    }

    fun teh(w: WarnaBarang) {
        kotak(6f, 10f, 42f, 60f, 3f, w.mist)
        oval(14f, 25f, 34f, 45f, w.lime)
        scope.drawLine(Tinta, Offset(6f, 18f), Offset(42f, 18f), garis)
    }

    fun sabun(w: WarnaBarang) {
        kotak(4f, 38f, 44f, 60f, 9f, w.sage)
        oval(13f, 43f, 35f, 55f, Putih)
    }
}
