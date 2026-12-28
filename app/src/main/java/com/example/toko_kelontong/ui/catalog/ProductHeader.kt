package com.example.toko_kelontong.ui.catalog

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.ui.common.rememberKurangiGerak
import com.example.toko_kelontong.ui.components.FavrEase
import com.example.toko_kelontong.ui.components.FavrPegas
import com.example.toko_kelontong.ui.components.SkeletonBlock
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.theme.FavrDimens
import com.example.toko_kelontong.ui.theme.FavrIcons
import com.example.toko_kelontong.ui.theme.FavrTheme
import com.example.toko_kelontong.ui.theme.softShadow

/** Satu chip kategori: titik warna (kecuali "Semua"), nama, dan jumlah produk. */
data class KategoriChip(val id: Int?, val label: String, val jumlah: Int, val warna: Color?)

/**
 * Baris chip kategori (".catbar"): bisa digeser ke samping dengan tepi memudar, lalu tombol
 * filter di ujung kanan. Tombol filter menghitam dengan lencana angka bila ada filter aktif.
 */
@Composable
fun BarisKategori(
    chips: List<KategoriChip>,
    terpilih: Int?,
    onPilih: (Int?) -> Unit,
    jumlahFilter: Int,
    onFilter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FavrTheme.colors
    val state = rememberLazyListState()
    val kurangiGerak = rememberKurangiGerak()

    // Chip terpilih digeser ke tengah, seperti centerChip() di prototype.
    LaunchedEffect(terpilih, chips.size) {
        val i = chips.indexOfFirst { it.id == terpilih }
        if (i >= 0) {
            val info = state.layoutInfo
            val lebar = info.viewportEndOffset - info.viewportStartOffset
            val geser = -(lebar / 2) + 60
            if (kurangiGerak) state.scrollToItem(i, geser) else state.animateScrollToItem(i, geser)
        }
    }

    Row(modifier.fillMaxWidth().padding(end = FavrDimens.screenPadding), verticalAlignment = Alignment.CenterVertically) {
        LazyRow(
            state = state,
            modifier = Modifier
                .weight(1f)
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    // Tepi kiri 16dp dan kanan 22dp memudar (mask-image di prototype).
                    val kiri = 16.dp.toPx() / size.width
                    val kanan = 1f - 22.dp.toPx() / size.width
                    drawRect(
                        Brush.horizontalGradient(
                            0f to Color.Transparent, kiri to Color.Black, kanan to Color.Black, 1f to Color.Transparent,
                        ),
                        blendMode = BlendMode.DstIn,
                    )
                },
            contentPadding = PaddingValues(start = FavrDimens.screenPadding, end = 14.dp, top = 3.dp, bottom = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(chips, key = { it.id ?: 0 }) { chip ->
                ChipKategori(chip, chip.id == terpilih) { onPilih(chip.id) }
            }
        }
        Spacer(Modifier.width(6.dp))
        TombolFilter(jumlahFilter, onFilter, Modifier.padding(bottom = 4.dp))
    }
}

@Composable
private fun ChipKategori(chip: KategoriChip, terpilih: Boolean, onClick: () -> Unit) {
    val colors = FavrTheme.colors
    val bentuk = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .height(36.dp)
            .then(if (terpilih) Modifier.dropShadow(bentuk, Shadow(radius = 14.dp, spread = (-8).dp, offset = DpOffset(0.dp, 6.dp), color = Color(0x8C212121))) else Modifier)
            .clip(bentuk)
            .background(if (terpilih) colors.ink else colors.kacaAtas)
            .then(if (terpilih) Modifier else Modifier.border(1.5.dp, colors.line, bentuk))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val isi = if (terpilih) colors.paper else colors.ink2
        chip.warna?.let { w ->
            Box(
                Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(w)
                    .border(1.dp, Color(0x1F212121), CircleShape),
            )
        }
        Text(chip.label, style = MaterialTheme.typography.labelMedium, color = isi)
        Text(chip.jumlah.toString(), style = MaterialTheme.typography.labelMedium, color = isi.copy(alpha = 0.5f))
    }
}

/** Tombol "Filter dan urutkan" (".fbtn"): bergaris saat diam, gelap + lencana saat ada filter aktif. */
@Composable
fun TombolFilter(jumlah: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = FavrTheme.colors
    val bentuk = RoundedCornerShape(12.dp)
    val aktif = jumlah > 0
    Box(modifier) {
        Box(
            Modifier
                .size(42.dp, 36.dp)
                .clip(bentuk)
                .background(if (aktif) colors.primary else colors.kacaAtas)
                .then(if (aktif) Modifier else Modifier.border(1.5.dp, colors.line, bentuk))
                .clickable(onClickLabel = "Filter dan urutkan", onClick = onClick)
                .semantics { contentDescription = if (aktif) "Filter dan urutkan, $jumlah aktif" else "Filter dan urutkan" },
            contentAlignment = Alignment.Center,
        ) {
            Icon(FavrIcons.Sliders, contentDescription = null, tint = if (aktif) colors.primaryIcon else colors.ink, modifier = Modifier.size(18.dp))
        }
        if (aktif) {
            val muncul = remember { androidx.compose.animation.core.Animatable(0f) }
            val kurangiGerak = rememberKurangiGerak()
            LaunchedEffect(jumlah) {
                if (kurangiGerak) muncul.snapTo(1f) else {
                    muncul.snapTo(0.4f)
                    muncul.animateTo(1f, tween(400, easing = FavrPegas))
                }
            }
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(6.dp, (-6).dp)
                    .scale(muncul.value)
                    .dropShadow(CircleShape, Shadow(radius = 0.dp, spread = 2.5.dp, color = colors.paper))
                    .clip(CircleShape)
                    .background(colors.accent)
                    .size(19.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    jumlah.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Black),
                    color = Color(0xFF212121),
                )
            }
        }
    }
}
