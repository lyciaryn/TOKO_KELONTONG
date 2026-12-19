package com.example.toko_kelontong.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.ui.common.rememberKurangiGerak
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.LocalDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.min
import kotlin.math.roundToInt

private val Lime = Color(0xFFEFF0A3)
private val Terang = Color(0xFFF6F5FA)
private val Tinta = Color(0xFF212121)

/** Pegangan dianggap sampai bila sudah digeser 86% lintasan. */
private const val AMBANG = 0.86f

/**
 * Tombol geser untuk konfirmasi (".btn.gesek"): jalur pil gelap, pegangan bulat lime berpanah
 * di kiri. Pegangan digeser ke kanan; di belakangnya ada isian lime tipis. Begitu sampai ujung,
 * panah berubah jadi centang, ponsel bergetar, lalu [onKonfirmasi] dipanggil.
 *
 * Kalau proses gagal (misalnya password salah), pegangan memantul balik ke kiri. Ketukan biasa
 * tidak mengonfirmasi: pegangan hanya "menyenggol" ke kanan sebagai petunjuk. Pembaca layar
 * (TalkBack) tetap bisa menekan tombol ini langsung.
 *
 * @param sibuk true selama permintaan ke server berjalan (spinner tampil di tengah jalur).
 */
@Composable
fun TombolGeser(
    label: String,
    onKonfirmasi: () -> Unit,
    deskripsi: String,
    modifier: Modifier = Modifier,
    sub: String? = null,
    sibuk: Boolean = false,
    enabled: Boolean = true,
) {
    val gelap = LocalDarkTheme.current
    val colors = LarisTheme.colors
    val kurangiGerak = rememberKurangiGerak()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val konfirmasi by rememberUpdatedState(onKonfirmasi)
    val sibukSekarang by rememberUpdatedState(sibuk)

    val geser = remember { Animatable(0f) }
    var maks by remember { mutableStateOf(1f) }
    var menyeret by remember { mutableStateOf(false) }
    var selesai by remember { mutableStateOf(false) }

    val p = (geser.value / maks).coerceIn(0f, 1f)
    val dekat = p >= AMBANG

    fun kembali() {
        selesai = false
        scope.launch { geser.animateTo(0f, if (kurangiGerak) tween(150) else tween(600, easing = LarisPegas)) }
    }

    fun sampai() {
        selesai = true
        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
        scope.launch {
            geser.animateTo(maks, tween(220, easing = LarisEase))
            if (!kurangiGerak) delay(240)
            konfirmasi()
            // Tunggu proses mulai lalu selesai. Bila tidak pernah sibuk (mis. gagal validasi),
            // atau sudah tidak sibuk lagi tapi layar masih di sini, pegangan memantul balik.
            val mulai = withTimeoutOrNull(600) { snapshotFlow { sibukSekarang }.first { it } }
            if (mulai != null) snapshotFlow { sibukSekarang }.first { !it }
            delay(150)
            kembali()
        }
    }

    fun senggol() {
        if (kurangiGerak || selesai) return
        scope.launch {
            geser.animateTo(
                0f,
                keyframes {
                    durationMillis = 700
                    with(density) { 42.dp.toPx() } at 245 using LarisPegas
                    with(density) { (-4).dp.toPx() } at 455
                },
            )
        }
    }

    val bentuk = RoundedCornerShape(21.dp)
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(64.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .clip(bentuk)
            .background(if (gelap) Color(0xFF2E2E35) else Tinta)
            .innerShadow(bentuk, Shadow(radius = 6.dp, offset = DpOffset(0.dp, 2.dp), color = Color.Black.copy(alpha = if (gelap) 0.45f else 0.35f)))
            .border(1.5.dp, if (gelap) colors.line else Color.White.copy(alpha = 0.06f), bentuk)
            .pointerInput(enabled) {
                if (enabled) detectTapGestures { if (!sibukSekarang) senggol() }
            }
            .semantics {
                role = Role.Button
                contentDescription = "$deskripsi. Geser ke kanan, atau ketuk dua kali dengan pembaca layar."
                if (!enabled) disabled()
                onClick {
                    if (enabled && !selesai && !sibukSekarang) sampai()
                    true
                }
            },
    ) {
        val ukuranPegangan = 52.dp
        val jarakTepi = 6.dp
        maks = with(density) { (maxWidth - ukuranPegangan - jarakTepi * 2).toPx() }
        val geserDp = with(density) { geser.value.coerceAtLeast(0f).toDp() }

        // Isian lime di belakang pegangan.
        Box(
            Modifier
                .fillMaxHeight()
                .width(geserDp + 64.dp)
                .clip(bentuk)
                .background(Brush.horizontalGradient(listOf(Lime.copy(alpha = 0.08f), Lime.copy(alpha = 0.30f)))),
        )

        // Label + sub + tiga panah.
        val tampakLabel = if (sibuk) 0f else (1f - p * 1.7f).coerceIn(0f, 1f)
        Row(
            Modifier
                .fillMaxHeight()
                .padding(start = 72.dp, end = 24.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = tampakLabel
                    translationX = p * 18.dp.toPx()
                },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TeksBerkilau(label, kurangiGerak)
                if (sub != null) {
                    Text(
                        sub,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                        color = Terang.copy(alpha = 0.62f),
                        maxLines = 1,
                    )
                }
            }
            Panah(kurangiGerak, Modifier.padding(start = 10.dp))
        }

        if (sibuk) {
            CircularProgressIndicator(
                color = Terang,
                strokeWidth = 2.5.dp,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = (maxWidth - 64.dp) / 2 - 10.dp)
                    .size(20.dp),
            )
        }

        // Pegangan lime.
        val skala by animateFloatAsState(if (menyeret) 1.06f else 1f, if (kurangiGerak) snap() else tween(200), label = "skala")
        val ikonMaju by animateFloatAsState(if (dekat && !selesai) 1f else 0f, tween(300, easing = LarisPegas), label = "maju")
        val centang by animateFloatAsState(if (selesai) 1f else 0f, if (kurangiGerak) snap() else tween(300, easing = LarisPegas), label = "centang")
        Box(
            Modifier
                .padding(jarakTepi)
                .offset { IntOffset(geser.value.roundToInt(), 0) }
                .size(ukuranPegangan)
                .graphicsLayer {
                    scaleX = skala
                    scaleY = skala
                }
                .dropShadow(
                    CircleShape,
                    if (menyeret) {
                        Shadow(radius = 22.dp, spread = (-10).dp, offset = DpOffset(0.dp, 14.dp), color = Color.Black.copy(alpha = 0.8f))
                    } else {
                        Shadow(radius = 14.dp, spread = (-6).dp, offset = DpOffset(0.dp, 6.dp), color = Color.Black.copy(alpha = 0.7f))
                    },
                )
                .clip(CircleShape)
                .background(Lime)
                .innerShadow(CircleShape, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-3).dp), color = Color.Black.copy(alpha = 0.12f)))
                .innerShadow(CircleShape, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = Color.White.copy(alpha = 0.7f)))
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = { if (!selesai && !sibukSekarang) menyeret = true },
                        onDragEnd = {
                            if (!menyeret) return@detectHorizontalDragGestures
                            menyeret = false
                            if (geser.value >= maks * AMBANG) sampai() else kembali()
                        },
                        onDragCancel = {
                            if (menyeret) {
                                menyeret = false
                                kembali()
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            if (!menyeret) return@detectHorizontalDragGestures
                            change.consume()
                            // Lewat ujung: hanya meregang sedikit (maks. 10px).
                            val mentah = (geser.value + dragAmount).coerceAtLeast(0f)
                            val nilai = if (mentah > maks) maks + min(10f, (mentah - maks) * 0.15f) else mentah
                            scope.launch { geser.snapTo(nilai) }
                        },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                LarisIcons.ChevR, null, tint = Tinta,
                modifier = Modifier.size(24.dp).graphicsLayer {
                    translationX = 3.dp.toPx() * ikonMaju
                    alpha = 1f - centang
                    val s = 1f - 0.6f * centang
                    scaleX = s
                    scaleY = s
                },
            )
            Icon(
                LarisIcons.Check, null, tint = Tinta,
                modifier = Modifier.size(24.dp).graphicsLayer {
                    alpha = centang
                    val s = 0.4f + 0.6f * centang
                    scaleX = s
                    scaleY = s
                },
            )
        }
    }
}

/** Teks label dengan kilau lime yang menyapu dari kiri ke kanan (".gs-txt"). */
@Composable
private fun TeksBerkilau(teks: String, kurangiGerak: Boolean) {
    val gaya = MaterialTheme.typography.labelLarge.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Black, letterSpacing = 0.16.sp)
    if (kurangiGerak) {
        Text(teks, style = gaya, color = Terang, maxLines = 1)
        return
    }
    val sapu = rememberInfiniteTransition(label = "kilau")
    val t by sapu.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "t")
    val lebar = with(LocalDensity.current) { 220.dp.toPx() }
    val x = -lebar + t * lebar * 2.5f
    Text(
        teks,
        maxLines = 1,
        style = gaya.copy(
            brush = Brush.linearGradient(
                0.38f to Terang, 0.5f to Lime, 0.62f to Terang,
                start = Offset(x, 0f),
                end = Offset(x + lebar, lebar * 0.36f),
            ),
        ),
    )
}

/** Tiga panah kecil lime yang berkedip bergantian (".gs-chev"). */
@Composable
private fun Panah(kurangiGerak: Boolean, modifier: Modifier = Modifier) {
    val kedip = rememberInfiniteTransition(label = "panah")
    Row(modifier) {
        repeat(3) { i ->
            val t by kedip.animateFloat(
                0f, 1f,
                infiniteRepeatable(tween(1400, delayMillis = 0, easing = LarisEase), RepeatMode.Restart, initialStartOffset = androidx.compose.animation.core.StartOffset(i * 150)),
                label = "p$i",
            )
            // 0 -> 0.5 -> 1: redup, terang + geser 3dp, redup lagi.
            val nyala = if (kurangiGerak) 1f else 1f - kotlin.math.abs(t - 0.5f) * 2f
            Icon(
                LarisIcons.ChevR, null, tint = Lime,
                modifier = Modifier
                    .offset(x = (-7 * i).dp)
                    .size(15.dp)
                    .graphicsLayer {
                        alpha = 0.25f + 0.75f * nyala
                        translationX = 3.dp.toPx() * nyala
                    },
            )
        }
    }
}
