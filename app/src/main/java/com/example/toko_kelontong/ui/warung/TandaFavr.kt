package com.example.toko_kelontong.ui.warung

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.ui.theme.FavrTheme
import com.example.toko_kelontong.ui.theme.LocalDarkTheme
import com.example.toko_kelontong.ui.theme.softShadow

/**
 * Simbol merek FAVR: tas belanja miring yang "melaju" (tiga garis kecepatan di kiri)
 * di atas lengkungan bergradasi mist ke lime.
 *
 * Semua koordinat memakai ruang gambar 760 x 560 (hasil jiplakan logo). Gambar yang sama
 * ada di res/drawable/ic_favr_tanda.xml (splash sistem) dan ic_launcher_foreground.xml
 * (ikon launcher), jadi kalau bentuknya diubah, ubah ketiganya.
 */
object SimbolFavr {
    /** Lebar, tinggi, dan titik tengah simbol di ruang gambar. */
    private const val LEBAR = 730f
    private const val TINGGI = 540f
    private const val TENGAH_X = 405f
    private const val TENGAH_Y = 290f

    // Warna merek: sama dengan palet aplikasi (Mist, Sage, Lime di Color.kt).
    val Mist = Color(0xFFD8DFE9)
    val Sage = Color(0xFFCFDECA)
    val Lime = Color(0xFFEFF0A3)

    private fun path(d: String) = PathParser().parsePathString(d).toPath()

    /** Tiga garis kecepatan: path, tebal garis, warna. */
    private val garisCepat = listOf(
        Triple(path("M135,212 L245,190"), 36f, Mist),
        Triple(path("M58,272 L198,262"), 40f, Sage),
        Triple(path("M102,330 L172,327"), 32f, Sage),
    )

    /** Badan tas (garis tebal terbuka, bagian bawahnya tertutup lengkungan) dan pegangannya. */
    private val badanTas = path("M200,410 L338,158 L676,206 L670,300")
    private val pegangan = path("M405,182 L405,152 A101,101 0 0 1 607,152 L607,200")

    /** Lengkungan atas (bergradasi) dan lengkungan bawah (warna tinta). */
    private val lengkungTerang = path(
        "M140,555 C170,470 300,400 470,368 C600,345 700,320 768,232 " +
            "C772,300 745,360 705,385 C600,397 420,407 300,442 C220,467 175,510 140,555 Z",
    )
    private val lengkungGelap = path(
        "M232,474 C330,440 460,412 600,400 L748,386 C725,430 692,447 640,456 C540,462 400,448 232,474 Z",
    )
    private val gradasi = Brush.horizontalGradient(listOf(Mist, Lime), startX = 140f, endX = 770f)

    /**
     * Gambar simbol di tengah area gambar. [isi] = bagian lebar/tinggi area yang dipakai simbol
     * (0.66 kira-kira sama dengan zona aman ikon adaptif).
     */
    fun DrawScope.gambar(tinta: Color, isi: Float = 0.66f) {
        val skala = minOf(size.width / LEBAR, size.height / TINGGI) * isi
        withTransform({
            translate(size.width / 2, size.height / 2)
            scale(skala, skala, pivot = Offset.Zero)
            translate(-TENGAH_X, -TENGAH_Y)
        }) {
            garisCepat.forEach { (p, tebal, warna) ->
                drawPath(p, warna, style = Stroke(width = tebal, cap = StrokeCap.Round))
            }
            val garisTas = Stroke(width = 44f, join = StrokeJoin.Round)
            drawPath(badanTas, tinta, style = garisTas)
            drawPath(pegangan, tinta, style = garisTas)
            drawPath(lengkungTerang, gradasi)
            drawPath(lengkungGelap, tinta)
        }
    }
}

/**
 * Tanda merek FAVR: kotak membulat berisi simbol tas. Di tema terang kotaknya putih dengan
 * tas hitam, di tema gelap kebalikannya (sesuai logo versi light dan dark).
 * Sudutnya sepertiga ukuran: 96dp -> 32dp, 48dp -> 16dp. Sama dengan res/drawable/ic_favr_tanda.xml.
 */
@Composable
fun TandaFavr(ukuran: Dp, modifier: Modifier = Modifier) {
    val gelap = LocalDarkTheme.current
    val bentuk = RoundedCornerShape(ukuran / 3)
    val kotak = if (gelap) Color(0xFF212121) else Color.White
    val tinta = if (gelap) Color.White else Color(0xFF212121)
    Box(
        modifier
            .size(ukuran)
            .then(if (gelap) Modifier else Modifier.softShadow(bentuk))
            .background(kotak, bentuk),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            with(SimbolFavr) { gambar(tinta, isi = 0.8f) }
        }
    }
}

/** Tulisan merek: "FAVR" tebal dengan "MaU Beli!" miring di bawahnya. */
@Composable
fun TulisanFavr(
    modifier: Modifier = Modifier,
    ukuranFavr: TextUnit = 26.sp,
    ukuranSlogan: TextUnit = 13.sp,
    rataTengah: Boolean = false,
) {
    val colors = FavrTheme.colors
    Column(
        modifier,
        horizontalAlignment = if (rataTengah) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy((-2).dp),
    ) {
        Text(
            "FAVR",
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = ukuranFavr,
                lineHeight = ukuranFavr,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
            ),
            color = colors.ink,
        )
        Text(
            "MaU Beli!",
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = ukuranSlogan,
                lineHeight = ukuranSlogan * 1.3f,
                fontWeight = FontWeight.SemiBold,
                fontStyle = FontStyle.Italic,
            ),
            color = colors.ink2,
        )
    }
}
