package com.example.toko_kelontong.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.common.rememberKurangiGerak
import com.example.toko_kelontong.ui.theme.FavrTheme
import com.example.toko_kelontong.ui.theme.bayanganLuar
import kotlinx.coroutines.delay

/** Kurva gerak prototype: --ease cubic-bezier(.2,.8,.2,1). */
val FavrEase = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)

/** Kurva pegas prototype: --spring cubic-bezier(.34,1.4,.64,1), sedikit melewati lalu kembali. */
val FavrPegas = CubicBezierEasing(0.34f, 1.4f, 0.64f, 1f)

/**
 * Kartu "3D" seperti prototype (".p3d"): gradasi terang ke gelap, kilau tipis di tepi atas,
 * pijakan (bayangan padat 5dp di bawah kartu), dan bayangan lembut.
 *
 * Saat ditekan kartu turun 3dp (pijakan menipis jadi 2dp) dan miring ke arah jari,
 * lalu muncul pantulan cahaya di titik sentuh. Kalau animasi sistem dimatikan, kartu
 * hanya turun tanpa miring.
 *
 * @param kemiringan derajat miring maksimum saat ditekan (prototype: 7).
 * @param ditekanLuar dipakai bila kartu ikut "turun" karena tombol di dalamnya ditekan.
 */
@Composable
fun Kartu3D(
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(22.dp),
    kemiringan: Float = 7f,
    onClickLabel: String? = null,
    ditekanLuar: Boolean = false,
    content: @Composable BoxScope.(ditekan: Boolean) -> Unit,
) {
    val colors = FavrTheme.colors
    val kurangiGerak = rememberKurangiGerak()
    val interaksi = remember { MutableInteractionSource() }
    val ditekan by interaksi.collectIsPressedAsState()
    val turun = ditekan || ditekanLuar

    // Titik sentuh relatif terhadap tengah kartu, -0.5..0.5.
    var titik by remember { mutableStateOf(Offset.Zero) }
    var miring by remember { mutableStateOf(false) }
    LaunchedEffect(ditekan) {
        if (ditekan) miring = true else {
            delay(140)
            miring = false
        }
    }

    val durasiTekan = tween<Dp>(180, easing = FavrEase)
    val geser by animateDpAsState(if (turun) 3.dp else 0.dp, durasiTekan, label = "geser")
    val pijakan by animateDpAsState(if (turun) 2.dp else 5.dp, durasiTekan, label = "pijakan")
    val blur by animateDpAsState(if (turun) 14.dp else 26.dp, durasiTekan, label = "blur")
    val sebar by animateDpAsState(if (turun) (-10).dp else (-16).dp, durasiTekan, label = "sebar")
    val jatuh by animateDpAsState(if (turun) 8.dp else 18.dp, durasiTekan, label = "jatuh")

    val aktifMiring = miring && !kurangiGerak
    val durasiMiring = tween<Float>(400, easing = FavrEase)
    val rotX by animateFloatAsState(if (aktifMiring) -titik.y * kemiringan * 1.6f else 0f, durasiMiring, label = "rotX")
    val rotY by animateFloatAsState(if (aktifMiring) titik.x * kemiringan else 0f, durasiMiring, label = "rotY")
    val kilau by animateFloatAsState(if (aktifMiring) 1f else 0f, tween(350), label = "kilau")

    val radius = shape.topStart
    Box(
        modifier
            .graphicsLayer {
                translationY = geser.toPx()
                rotationX = rotX
                rotationY = rotY
                cameraDistance = 12f * density
            }
            // Bayangan dan pijakan digambar di belakang kartu.
            // Pijakan: salinan kartu berwarna padat, 1dp lebih sempit, digeser ke bawah.
            // Badan kartu tembus pandang (kaca), jadi bagian pijakan yang tertutup kartu dipotong;
            // yang terlihat hanya "bibir" di bawahnya, sama seperti box-shadow di prototype.
            .drawWithCache {
                val r = radius.toPx(size, this)
                val badan = Path().apply { addRoundRect(RoundRect(Rect(Offset.Zero, size), CornerRadius(r))) }
                onDrawBehind {
                    clipPath(badan, ClipOp.Difference) {
                        val susut = 1.dp.toPx()
                        drawRoundRect(
                            color = colors.kartuPijakan,
                            topLeft = Offset(susut, pijakan.toPx() + susut),
                            size = Size(size.width - susut * 2, size.height - susut * 2),
                            cornerRadius = CornerRadius(r),
                        )
                    }
                }
            }
            .bayanganLuar(shape, Shadow(radius = blur, spread = sebar, offset = DpOffset(0.dp, jatuh), color = colors.kartuBayangan))
            .clip(shape)
            .background(Brush.verticalGradient(listOf(colors.kartuAtas, colors.kartuBawah)))
            .innerShadow(shape, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = colors.kartuKilau))
            .pointerInput(Unit) {
                // Hanya mengamati titik sentuh (tidak menghabiskan event), klik tetap diurus clickable.
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val p = event.changes.firstOrNull() ?: continue
                        if (p.pressed && !p.previousPressed && size.width > 0) {
                            titik = Offset(p.position.x / size.width - 0.5f, p.position.y / size.height - 0.5f)
                        }
                    }
                }
            }
            .then(
                if (onClick != null) {
                    Modifier.clickable(interaksi, indication = null, role = Role.Button, onClickLabel = onClickLabel, onClick = onClick)
                } else Modifier,
            )
            .drawWithContent {
                drawContent()
                if (kilau > 0f) {
                    val pusat = Offset((titik.x + 0.5f) * size.width, (titik.y + 0.5f) * size.height)
                    drawRect(
                        Brush.radialGradient(
                            listOf(colors.kartuPantulan, Color.Transparent),
                            center = pusat,
                            radius = 120.dp.toPx(),
                        ),
                        alpha = kilau,
                    )
                }
            },
    ) { content(turun) }
}

/** 0..1 untuk ikon kotak yang naik dan miring saat kartu ditekan (".p3d:active .t3d svg"), dengan pegas. */
@Composable
fun nilaiAngkat(ditekan: Boolean): Float {
    val kurangiGerak = rememberKurangiGerak()
    val angkat by animateFloatAsState(
        if (ditekan && !kurangiGerak) 1f else 0f,
        tween(500, easing = FavrPegas),
        label = "angkat",
    )
    return angkat
}
