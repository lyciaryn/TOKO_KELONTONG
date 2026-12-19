package com.example.toko_kelontong.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selectableGroup
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.rememberKurangiGerak
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.LocalDarkTheme
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private val BarHeight = 62.dp
private val BarMargin = 16.dp
private val BarClearance = 22.dp
private val LensHeight = 54.dp

/** Jumlah barang di keranjang kasir, untuk lencana di tab Kasir. */
val LocalJumlahKeranjang = compositionLocalOf { 0.0 }

/** Jenis animasi ikon saat tab dipilih, seperti prototype (lompat, goyang, cetak, angguk, putar). */
enum class GayaIkon { Lompat, Goyang, Cetak, Angguk, Putar }

data class BottomBarItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val isPrimary: Boolean = false,
    val gaya: GayaIkon = GayaIkon.Lompat,
)

@Composable
fun bottomBarInset(): Dp =
    BarHeight + BarMargin + BarClearance +
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

/**
 * Status bar mengecil (".tabbar.mini") saat daftar digulir ke bawah, dan kembali normal saat
 * digulir ke atas. Dipasang di layar tab lewat [nestedScroll].
 */
class KecilkanSaatGulir : NestedScrollConnection {
    var kecil by mutableStateOf(false)
        private set
    private var akumulasi = 0f

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        val dy = consumed.y
        if (dy == 0f) return Offset.Zero
        akumulasi = if ((akumulasi < 0) == (dy < 0)) akumulasi + dy else dy
        if (akumulasi < -18f) kecil = true
        if (akumulasi > 18f) kecil = false
        return Offset.Zero
    }
}

/** Posisi lensa terakhir (rasio 0..1 lebar bar), supaya tab baru bisa melanjutkan luncurannya. */
private var lensaTerakhir: Float? = null

/**
 * Navigation bar "pil kaca cair" (".tabbar"): pil kaca bergradasi dengan lensa bening yang
 * menandai tab aktif. Lensa meluncur dengan pegas saat tab berganti dan melebar mengikuti
 * kecepatannya.
 *
 * - Ketukan biasa langsung pindah tab.
 * - Menahan lensa (atau menggeser > 10dp) membuat lensa "terangkat": membesar, ikon di dekatnya
 *   ikut membesar, dan nama tab tampil di atasnya. Lepas = pindah ke tab terdekat.
 * - Tab Kasir selalu menonjol dengan chip lime, ditambah lencana jumlah keranjang.
 */
@Composable
fun LarisBottomBar(
    items: List<BottomBarItem>,
    selectedRoute: String,
    onSelect: (BottomBarItem) -> Unit,
    modifier: Modifier = Modifier,
    kecil: Boolean = false,
) {
    val gelap = LocalDarkTheme.current
    val colors = LarisTheme.colors
    val kurangiGerak = rememberKurangiGerak()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val jumlahKeranjang = LocalJumlahKeranjang.current
    val pilih by rememberUpdatedState(onSelect)

    val indeksAktif = items.indexOfFirst { it.route == selectedRoute }.coerceAtLeast(0)
    var lebarBar by remember { mutableStateOf(0f) }
    val lensaX = remember { Animatable(Float.NaN) }
    var terangkat by remember { mutableStateOf(false) }
    var popIndeks by remember { mutableStateOf(-1) }
    val padSisi = with(density) { 5.dp.toPx() }

    fun lebarTab() = (lebarBar - padSisi * 2) / items.size
    fun pusat(i: Int) = padSisi + lebarTab() * (i + 0.5f)
    fun terdekat(x: Float) = items.indices.minBy { abs(pusat(it) - x) }
    val pegasDiam = spring<Float>(dampingRatio = 0.585f, stiffness = 420f)
    val pegasSeret = spring<Float>(dampingRatio = 0.87f, stiffness = 900f)

    // Posisi awal lensa: lanjutkan dari tab sebelumnya lalu meluncur ke tab ini.
    LaunchedEffect(lebarBar, indeksAktif) {
        if (lebarBar <= 0f) return@LaunchedEffect
        val tujuan = pusat(indeksAktif)
        val awal = lensaTerakhir?.let { it * lebarBar }
        if (lensaX.value.isNaN()) lensaX.snapTo(awal ?: tujuan)
        lensaTerakhir = tujuan / lebarBar
        if (kurangiGerak || awal == null || abs(lensaX.value - tujuan) < 1f) {
            lensaX.snapTo(tujuan)
        } else {
            popIndeks = indeksAktif
            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
            lensaX.animateTo(tujuan, pegasDiam)
        }
    }

    val skalaKecil by animateFloatAsState(if (kecil) 0.9f else 1f, if (kurangiGerak) snap() else tween(450, easing = LarisEase), label = "kecil")

    val bentuk = RoundedCornerShape(31.dp)
    val g1 = if (gelap) Color(0xFF46464F).copy(alpha = 0.94f) else Color.White.copy(alpha = 0.93f)
    val g2 = if (gelap) Color(0xFF222228).copy(alpha = 0.94f) else Color.White.copy(alpha = 0.88f)

    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = BarMargin, end = BarMargin, bottom = BarMargin)
            .height(BarHeight)
            .graphicsLayer {
                translationY = 8.dp.toPx() * (1f - skalaKecil) * 10f
                scaleX = skalaKecil
                scaleY = skalaKecil
            },
    ) {
    Box(
        Modifier
            .fillMaxSize()
            .onSizeChanged { lebarBar = it.width.toFloat() }
            .dropShadow(bentuk, Shadow(radius = 36.dp, spread = (-16).dp, offset = DpOffset(0.dp, 18.dp), color = if (gelap) Color.Black.copy(alpha = 0.6f) else Color(0x52212121)))
            .clip(bentuk)
            .background(Brush.verticalGradient(listOf(g1, g2)))
            .innerShadow(bentuk, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = Color.White.copy(alpha = if (gelap) 0.2f else 0.95f)))
            .innerShadow(bentuk, Shadow(radius = 0.dp, spread = 1.dp, color = Color.White.copy(alpha = if (gelap) 0.1f else 0.5f)))
            .innerShadow(bentuk, Shadow(radius = 18.dp, spread = (-12).dp, offset = DpOffset(0.dp, (-10).dp), color = Color(0x2E212121)))
            // Kilau kaca miring yang bergeser mengikuti lensa.
            .drawBehind {
                val x = if (lensaX.value.isNaN()) size.width / 2 else lensaX.value
                val geser = size.width * (0.6f - x / size.width * 1.4f)
                drawRect(
                    Brush.linearGradient(
                        0.2f to Color.Transparent, 0.32f to Color.White.copy(alpha = if (gelap) 0.08f else 0.28f), 0.44f to Color.Transparent,
                        start = Offset(geser, 0f),
                        end = Offset(geser + size.width, size.height * 0.36f),
                    ),
                )
            }
            .pointerInput(items, kurangiGerak) {
                val ambang = 10.dp.toPx()
                awaitEachGesture {
                    val turun = awaitFirstDown(requireUnconsumed = false)
                    val x0 = turun.position.x
                    val lw = lebarTab() + 4.dp.toPx()
                    val diLensa = !lensaX.value.isNaN() && abs(x0 - lensaX.value) < lw / 2
                    if (diLensa && !kurangiGerak) terangkat = true
                    var bergeser = false
                    var dekat = terdekat(x0)
                    while (true) {
                        val ev = awaitPointerEvent()
                        val ch = ev.changes.firstOrNull { it.id == turun.id } ?: break
                        if (!ch.pressed) break
                        val x = ch.position.x
                        if (!bergeser && abs(x - x0) > ambang) {
                            bergeser = true
                            if (!kurangiGerak) terangkat = true
                        }
                        if (bergeser) {
                            ch.consume()
                            val tujuan = x.coerceIn(pusat(0) - 6.dp.toPx(), pusat(items.lastIndex) + 6.dp.toPx())
                            scope.launch { if (kurangiGerak) lensaX.snapTo(tujuan) else lensaX.animateTo(tujuan, pegasSeret) }
                            val baru = terdekat(tujuan)
                            if (baru != dekat) {
                                dekat = baru
                                haptic.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                            }
                        }
                    }
                    terangkat = false
                    val tujuanIndeks = if (bergeser) dekat else terdekat(x0)
                    if (tujuanIndeks != indeksAktif) {
                        // Lensa dibiarkan di posisinya sekarang; layar tab baru melanjutkan luncurannya.
                        if (!lensaX.value.isNaN() && lebarBar > 0) lensaTerakhir = lensaX.value / lebarBar
                        pilih(items[tujuanIndeks])
                    } else {
                        scope.launch { lensaX.animateTo(pusat(indeksAktif), pegasDiam) }
                    }
                }
            }
            .semantics { selectableGroup() },
    ) {
        if (lebarBar > 0f && !lensaX.value.isNaN()) {
            val v = lensaX.velocity
            val regang = min(0.34f, abs(v) / with(density) { 2600.dp.toPx() })
            val angkat by animateFloatAsState(if (terangkat) 1.14f else 1f, tween(250, easing = LarisEase), label = "angkat")
            Lensa(
                x = lensaX.value,
                lebar = with(density) { (lebarTab() + 4.dp.toPx()).toDp() },
                skalaX = (1 + regang) * angkat,
                skalaY = (1 - regang * 0.45f) * angkat,
                naik = if (terangkat) -3.dp else 0.dp,
                gelap = gelap,
            )
        }
        Row(Modifier.fillMaxSize().padding(horizontal = 5.dp)) {
            items.forEachIndexed { i, item ->
                // Ikon membesar bila lensa berada di dekatnya (efek kaca pembesar).
                val jarak = if (lensaX.value.isNaN() || lebarBar <= 0f) 9f else abs(pusat(i) - lensaX.value) / lebarTab()
                val besar = 1f + (if (terangkat) 0.34f else 0.12f) * max(0f, 1f - jarak)
                TabKaca(
                    item = item,
                    aktif = i == indeksAktif,
                    besar = besar,
                    pop = popIndeks == i,
                    onPopSelesai = { if (popIndeks == i) popIndeks = -1 },
                    badge = if (item.isPrimary && jumlahKeranjang > 0) formatQuantity(jumlahKeranjang) else null,
                    onClick = { pilih(item) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
        // Nama tab di atas lensa saat ditahan (di luar potongan pil supaya tidak terpotong).
        if (terangkat && lebarBar > 0f && !lensaX.value.isNaN()) {
            val label = items[terdekat(lensaX.value)].label
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = colors.ink,
                modifier = Modifier
                    .wrapContentSize(unbounded = true)
                    .offset { IntOffset((lensaX.value - 30.dp.toPx()).roundToInt(), (-48).dp.roundToPx()) }
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.verticalGradient(listOf(g1, g2)))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
    }
}

/**
 * Lensa kaca (".tb-lens"): pil bening dengan cahaya lime dari bawah, cincin tipis, dan kilau
 * di bagian atas.
 */
@Composable
private fun Lensa(x: Float, lebar: Dp, skalaX: Float, skalaY: Float, naik: Dp, gelap: Boolean) {
    val bentuk = RoundedCornerShape(27.dp)
    val l1 = Color.White.copy(alpha = if (gelap) 0.22f else 0.7f)
    val l2 = if (gelap) Color.White.copy(alpha = 0.03f) else Color(0xFFEFF0A3).copy(alpha = 0.35f)
    val cahaya = if (gelap) Color(0xFFEFF0A3).copy(alpha = 0.55f) else Color(0xFFD6D950).copy(alpha = 0.95f)
    val cincin = Color.White.copy(alpha = if (gelap) 0.3f else 0.9f)
    Box(
        Modifier
            .offset { IntOffset((x - lebar.toPx() / 2).roundToInt(), (4.dp + naik).roundToPx()) }
            .width(lebar)
            .height(LensHeight)
            .graphicsLayer {
                scaleX = skalaX
                scaleY = skalaY
            }
            .dropShadow(bentuk, Shadow(radius = 18.dp, spread = (-8).dp, offset = DpOffset(0.dp, 8.dp), color = Color(0x66212121)))
            .dropShadow(bentuk, Shadow(radius = 0.dp, spread = 1.dp, color = Color.Black.copy(alpha = if (gelap) 0.3f else 0.1f)))
            .clip(bentuk)
            .drawBehind {
                // Urutan sama dengan CSS: cahaya lime di bawah, lapisan kaca bening di atasnya.
                drawRect(
                    Brush.radialGradient(
                        0f to cahaya, 0.72f to cahaya.copy(alpha = 0f),
                        center = Offset(size.width / 2, size.height * 1.15f),
                        radius = size.width * 1.1f,
                    ),
                )
                drawRect(Brush.verticalGradient(0f to l1, 0.62f to l2, 1f to l2))
            }
            .innerShadow(bentuk, Shadow(radius = 0.dp, spread = 1.dp, color = cincin))
            .innerShadow(bentuk, Shadow(radius = 1.dp, offset = DpOffset(0.dp, 1.5.dp), color = cincin))
            .innerShadow(bentuk, Shadow(radius = 7.dp, offset = DpOffset(0.dp, (-3).dp), color = Color(0x47969828)))
            .drawWithContent {
                drawContent()
                // Kilau atas (".tb-lens::before").
                drawRoundRect(
                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.56f), Color.Transparent), startY = 3.dp.toPx(), endY = size.height * 0.4f),
                    topLeft = Offset(size.width * 0.14f, 3.dp.toPx()),
                    size = Size(size.width * 0.72f, size.height * 0.38f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(20.dp.toPx()),
                )
            },
    )
}

@Composable
private fun TabKaca(
    item: BottomBarItem,
    aktif: Boolean,
    besar: Float,
    pop: Boolean,
    onPopSelesai: () -> Unit,
    badge: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LarisTheme.colors
    val warna = if (aktif) colors.ink else colors.ink2
    val animasi = remember { Animatable(0f) }
    LaunchedEffect(pop) {
        if (pop) {
            animasi.snapTo(0f)
            animasi.animateTo(1f, tween(if (item.gaya == GayaIkon.Putar) 600 else 550, delayMillis = 50, easing = LarisEase))
            onPopSelesai()
        }
    }
    Column(
        modifier
            .fillMaxHeight()
            .semantics {
                role = Role.Tab
                selected = aktif
                onClick { onClick(); true }
            },
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(40.dp, 30.dp)
                .graphicsLayer {
                    scaleX = besar
                    scaleY = besar
                    translationY = (besar - 1f) * -10.dp.toPx()
                },
            contentAlignment = Alignment.Center,
        ) {
            if (item.isPrimary) {
                // Chip lime di belakang ikon Kasir.
                Box(
                    Modifier
                        .padding(horizontal = 3.dp)
                        .fillMaxSize()
                        .dropShadow(RoundedCornerShape(12.dp), Shadow(radius = 10.dp, spread = (-4).dp, offset = DpOffset(0.dp, 4.dp), color = Color(0x996E7014)))
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.accent)
                        .innerShadow(RoundedCornerShape(12.dp), Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-2).dp), color = Color(0x406E7014))),
                )
            }
            Icon(
                item.icon, null,
                tint = if (item.isPrimary) Color(0xFF212121) else warna,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer { gerakIkon(item.gaya, animasi.value, this) },
            )
            if (badge != null) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .offset(4.dp, (-4).dp)
                        .dropShadow(CircleShape, Shadow(radius = 0.dp, spread = 2.dp, color = colors.card))
                        .clip(CircleShape)
                        .background(colors.accent)
                        .defaultMinSize(20.dp, 20.dp)
                        .padding(horizontal = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(badge, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = Color(0xFF212121))
                }
            }
        }
        Text(
            item.label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, letterSpacing = 0.1.sp),
            color = warna.copy(alpha = if (aktif) 1f else 0.8f),
            modifier = Modifier.graphicsLayer {
                val s = 1f + (besar - 1f) * 0.4f
                scaleX = s
                scaleY = s
            },
        )
    }
}

/** Gerak ikon sesaat setelah tab dipilih; [t] 0..1. */
private fun gerakIkon(gaya: GayaIkon, t: Float, l: androidx.compose.ui.graphics.GraphicsLayerScope) {
    if (t <= 0f || t >= 1f) return
    fun seg(vararg titik: Pair<Float, Float>): Float {
        for (k in 1 until titik.size) {
            val (t0, v0) = titik[k - 1]
            val (t1, v1) = titik[k]
            if (t <= t1) return v0 + (v1 - v0) * ((t - t0) / (t1 - t0))
        }
        return titik.last().second
    }
    val dp = l.density
    when (gaya) {
        GayaIkon.Lompat -> {
            l.translationY = seg(0f to 0f, .22f to 1f, .48f to -6f, .72f to 1f, .86f to -1f, 1f to 0f) * dp
            l.scaleX = seg(0f to 1f, .22f to 1.18f, .48f to .92f, .72f to 1.1f, .86f to .98f, 1f to 1f)
            l.scaleY = seg(0f to 1f, .22f to .82f, .48f to 1.1f, .72f to .9f, .86f to 1.02f, 1f to 1f)
        }
        GayaIkon.Goyang -> {
            l.translationY = seg(0f to 0f, .2f to -3f, .42f to -2f, .62f to -1f, 1f to 0f) * dp
            l.rotationZ = seg(0f to 0f, .2f to -16f, .42f to 12f, .62f to -7f, .8f to 3f, 1f to 0f)
            val s = seg(0f to 1f, .2f to 1.12f, .42f to 1.1f, .62f to 1f, 1f to 1f)
            l.scaleX = s
            l.scaleY = s
        }
        GayaIkon.Cetak -> {
            l.translationY = seg(0f to 0f, .18f to 9f, .55f to -4f, .78f to 1f, 1f to 0f) * dp
            l.scaleY = seg(0f to 1f, .18f to .9f, .55f to 1.08f, .78f to .97f, 1f to 1f)
            l.alpha = seg(0f to 1f, .18f to .4f, .55f to 1f, 1f to 1f)
        }
        GayaIkon.Angguk -> {
            l.translationY = seg(0f to 0f, .25f to -3f, .5f to -2f, 1f to 0f) * dp
            l.rotationZ = seg(0f to 0f, .25f to -12f, .5f to 10f, .75f to -4f, 1f to 0f)
            val s = seg(0f to 1f, .25f to 1.12f, .5f to 1.08f, .75f to 1f, 1f to 1f)
            l.scaleX = s
            l.scaleY = s
        }
        GayaIkon.Putar -> {
            l.rotationZ = seg(0f to 0f, .6f to 380f, 1f to 360f)
            val s = seg(0f to 1f, .6f to 1.15f, 1f to 1f)
            l.scaleX = s
            l.scaleY = s
        }
    }
}
