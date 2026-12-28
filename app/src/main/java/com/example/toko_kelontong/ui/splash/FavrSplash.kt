package com.example.toko_kelontong.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInCubic
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.toko_kelontong.ui.common.rememberKurangiGerak
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.toko_kelontong.ui.theme.FavrTheme
import com.example.toko_kelontong.ui.theme.LocalDarkTheme
import com.example.toko_kelontong.ui.warung.Barang
import com.example.toko_kelontong.ui.warung.Bendera
import com.example.toko_kelontong.ui.warung.Rak
import com.example.toko_kelontong.ui.warung.TandaFavr
import com.example.toko_kelontong.ui.warung.Tenda
import com.example.toko_kelontong.ui.warung.fase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.sin

/** Garis waktu splash dalam milidetik. */
private const val MULAI_KELUAR = 3350
private const val SELESAI = 3850

/**
 * Penghubung splash dengan layar Login: Login melaporkan posisi logonya (tujuan logo splash
 * terbang), dan menyembunyikan logonya sendiri selama logo splash belum mendarat.
 */
@Stable
class LogoLogin(sembunyi: Boolean) {
    var posisi by mutableStateOf<Rect?>(null)
    var sembunyi by mutableStateOf(sembunyi)
}

val LocalLogoLogin = staticCompositionLocalOf<LogoLogin?> { null }

/**
 * Splash "warung buka" (sekitar 4 detik), tampil sekali setiap aplikasi dibuka, di atas layar pertama.
 * Frame pertamanya sama dengan splash sistem (pintu mist + tanda di tengah), lalu:
 * pintu gulung naik, tenda dan bendera turun, tulisan "FAVR MaU Beli!" muncul, barang meloncat ke rak,
 * dan akhirnya logo terbang ke posisi logo di layar Login.
 *
 * Ketuk di mana saja untuk langsung ke bagian akhir. [tujuanLogo] null (sudah login, jadi
 * layar pertama Beranda) membuat logo memudar, bukan terbang. Animasi menunggu
 * [splashSistemHilang] supaya bagian awalnya tidak tertutup splash sistem.
 */
@Composable
fun FavrSplash(
    tujuanLogo: Rect?,
    onSelesai: () -> Unit,
    modifier: Modifier = Modifier,
    splashSistemHilang: () -> Boolean = { true },
) {
    val waktu = remember { Animatable(0f) }
    val tampak = remember { Animatable(1f) }
    var lewati by remember { mutableStateOf(false) }
    val animasiMati = rememberKurangiGerak()

    LaunchedEffect(lewati) {
        // Mulai setelah splash sistem hilang, supaya awal animasi tidak tertutup (jaga-jaga maks. 2 detik).
        withTimeoutOrNull(2000) { snapshotFlow(splashSistemHilang).first { it } }
        if (animasiMati) {
            // Animasi sistem dimatikan pengguna: cukup pudar singkat.
            tampak.animateTo(0f, tween(180))
        } else {
            if (lewati) waktu.snapTo(maxOf(waktu.value, MULAI_KELUAR.toFloat()))
            val sisa = (SELESAI - waktu.value).toInt().coerceAtLeast(0)
            waktu.animateTo(SELESAI.toFloat(), tween(sisa, easing = LinearEasing))
        }
        onSelesai()
    }

    val t = waktu.value
    val colors = FavrTheme.colors

    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .graphicsLayer { alpha = tampak.value }
            .pointerInput(Unit) { detectTapGestures { lewati = true } },
    ) {
        val skala = maxWidth / 390.dp
        val naik = maxHeight * 0.17f
        val lebarPx = constraints.maxWidth.toFloat()
        val tinggiPx = constraints.maxHeight.toFloat()

        // 1. Latar adegan, memudar di akhir supaya layar di bawahnya terlihat.
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = 1f - fase(t, 3600, SELESAI) }
                .background(colors.paper),
        )

        // 2. Dua rak dengan barang dagangan.
        val rakKeluar = fase(t, MULAI_KELUAR, MULAI_KELUAR + 350, EaseInCubic)
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 28.dp, end = 28.dp, bottom = maxHeight * 0.08f)
                .graphicsLayer {
                    translationY = rakKeluar * 80.dp.toPx()
                    alpha = 1f - rakKeluar
                },
            // Jarak papan atas ke papan bawah 130dp: barang 70 + papan 12 + celah 48.
            verticalArrangement = Arrangement.spacedBy(48.dp),
        ) {
            Rak(
                barang = listOf(Barang.Botol, Barang.Beras, Barang.MiInstan, Barang.Kaleng),
                lebarBarang = 56.dp,
                papan = fase(t, 1250, 1650, EaseOutCubic),
                muncul = { i -> fase(t, 1450 + 80 * i, 1900 + 80 * i, EaseOutBack) },
            )
            Rak(
                barang = listOf(Barang.Permen, Barang.Telur, Barang.Teh, Barang.Sabun),
                lebarBarang = 56.dp,
                papan = fase(t, 1300, 1700, EaseOutCubic),
                muncul = { i -> fase(t, 1700 + 80 * i, 2150 + 80 * i, EaseOutBack) },
            )
        }

        // 3. Tulisan "FAVR", slogan "MaU Beli!", dan keterangan di bawah logo.
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .offset(y = maxHeight / 2 - naik + 48.dp + 22.dp)
                .graphicsLayer { alpha = 1f - fase(t, MULAI_KELUAR, MULAI_KELUAR + 250) },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            KataFavr(t)
            Spacer(Modifier.height(6.dp))
            Text(
                "MaU Beli!",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontStyle = FontStyle.Italic,
                ),
                color = colors.ink,
                modifier = Modifier.graphicsLayer {
                    val p = fase(t, 1750, 2150, EaseOutBack)
                    translationY = (1f - p) * 16.dp.toPx()
                    alpha = p.coerceIn(0f, 1f)
                },
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "Kasir & stok toko kelontong",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.ink2,
                modifier = Modifier.graphicsLayer { alpha = fase(t, 2150, 2550) },
            )
        }

        // 4. Tenda dan bendera turun dari atas, lalu naik lagi saat keluar.
        val tendaTurun = fase(t, 950, 1750, EaseOutBack)
        val tendaKeluar = fase(t, MULAI_KELUAR, MULAI_KELUAR + 350, EaseInCubic)
        Column(
            Modifier
                .fillMaxWidth()
                .graphicsLayer { translationY = -size.height * ((1f - tendaTurun) + tendaKeluar) },
        ) {
            Tenda(tinggiGaris = 104.dp * skala)
            Bendera(
                modifier = Modifier.offset(y = (-4).dp),
                tinggi = 36.dp * skala,
                lengkungTali = 18.dp * skala,
                skala = { i -> fase(t, mulaiBendera(i), mulaiBendera(i) + 450, EaseOutBack) },
                sudut = { i ->
                    val mulai = mulaiBendera(i)
                    4f * sin((t - mulai) / 260f + i) * fase(t, mulai + 300, mulai + 700)
                },
            )
        }

        // 5. Pintu gulung, naik menyingkap adegan.
        Pintu(
            Modifier
                .fillMaxSize()
                .graphicsLayer { translationY = -size.height * fase(t, 750, 1450, EaseInOutCubic) },
        )

        // 6. Logo: naik sambil bergoyang, lalu mengecil dan terbang ke logo Login.
        val angkat = fase(t, 1000, 1500, EaseOutCubic)
        val terbang = fase(t, MULAI_KELUAR, SELESAI, EaseInOutCubic)
        TandaFavr(
            ukuran = 96.dp,
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    val yNaik = -naik.toPx() * angkat
                    rotationZ = goyang(fase(t, 1000, 1500))
                    if (tujuanLogo != null) {
                        translationX = (tujuanLogo.center.x - lebarPx / 2) * terbang
                        translationY = lerp(yNaik, tujuanLogo.center.y - tinggiPx / 2, terbang)
                        scaleX = lerp(1f, 0.5f, terbang)
                        scaleY = scaleX
                    } else {
                        translationY = yNaik
                        alpha = 1f - terbang
                    }
                },
        )
    }
}

/** "FAVR" dengan huruf naik satu per satu, lalu stabilo lime menyapu dari kiri ke kanan. */
@Composable
private fun KataFavr(t: Float) {
    val colors = FavrTheme.colors
    val stabilo = if (LocalDarkTheme.current) colors.onLime else colors.accent
    val gaya = MaterialTheme.typography.headlineLarge.copy(
        fontSize = 50.sp,
        lineHeight = 54.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 0.sp,
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(1.dp),
        modifier = Modifier.drawBehind {
            val sapuan = fase(t, 1750, 2150, EaseInOutCubic)
            if (sapuan <= 0f) return@drawBehind
            val tepi = 6.dp.toPx()
            val tinggi = 18.dp.toPx()
            drawRoundRect(
                color = stabilo,
                topLeft = Offset(-tepi, size.height - tinggi - 12.dp.toPx()),
                size = Size((size.width + tepi * 2) * sapuan, tinggi),
                cornerRadius = CornerRadius(4.dp.toPx()),
            )
        },
    ) {
        "FAVR".forEachIndexed { i, huruf ->
            val p = fase(t, 1300 + 70 * i, 1750 + 70 * i, EaseOutBack)
            Text(
                huruf.toString(),
                style = gaya,
                color = colors.ink,
                modifier = Modifier.graphicsLayer {
                    translationY = (1f - p) * 28.dp.toPx()
                    alpha = p.coerceIn(0f, 1f)
                },
            )
        }
    }
}

/** Pintu gulung warung: bilah-bilah mendatar, bibir bawah gelap, dan pegangan. */
@Composable
private fun Pintu(modifier: Modifier) {
    val gelap = LocalDarkTheme.current
    val colors = FavrTheme.colors
    // Sama dengan @color/splash_pintu (res/values/splash.xml dan values-night).
    val warnaPintu = if (gelap) Color(0xFF2E2E34) else Color(0xFFD8DFE9)
    val warnaBilah = Color.Black.copy(alpha = if (gelap) 0.30f else 0.07f)
    Canvas(modifier) {
        drawRect(warnaPintu)
        val jarak = 17.dp.toPx()
        val tebal = 3.dp.toPx()
        var y = jarak
        while (y < size.height) {
            drawRect(warnaBilah, Offset(0f, y), Size(size.width, tebal))
            y += jarak
        }
        val bibir = 26.dp.toPx()
        drawRect(colors.ink3, Offset(0f, size.height - bibir), Size(size.width, bibir))
        val pegangan = Size(64.dp.toPx(), 8.dp.toPx())
        drawRoundRect(
            color = colors.paper,
            topLeft = Offset((size.width - pegangan.width) / 2, size.height - (bibir + pegangan.height) / 2),
            size = pegangan,
            cornerRadius = CornerRadius(pegangan.height / 2),
        )
    }
}

/** Bendera muncul dari tengah ke pinggir, 45ms per langkah. */
private fun mulaiBendera(i: Int): Int {
    val langkahDariTengah = (abs(i - 5.5f) - 0.5f).toInt()
    return 1150 + langkahDariTengah * 45
}

/** Goyangan logo saat naik: miring -6 derajat, lalu +4, lalu tegak. */
private fun goyang(p: Float): Float = when {
    p <= 0f || p >= 1f -> 0f
    p < 0.3f -> lerp(0f, -6f, p / 0.3f)
    p < 0.65f -> lerp(-6f, 4f, (p - 0.3f) / 0.35f)
    else -> lerp(4f, 0f, (p - 0.65f) / 0.35f)
}

