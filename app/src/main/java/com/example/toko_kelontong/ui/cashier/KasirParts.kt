package com.example.toko_kelontong.ui.cashier

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.ui.catalog.KategoriChip
import com.example.toko_kelontong.ui.catalog.TombolFilter
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.common.rememberKurangiGerak
import com.example.toko_kelontong.ui.components.Kartu3D
import com.example.toko_kelontong.ui.components.KotakIsometrik
import com.example.toko_kelontong.ui.components.LarisEase
import com.example.toko_kelontong.ui.components.LarisPegas
import com.example.toko_kelontong.ui.components.campur
import com.example.toko_kelontong.ui.components.nilaiAngkat
import com.example.toko_kelontong.ui.components.warnaKategori
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.LocalDarkTheme
import com.example.toko_kelontong.ui.theme.softShadow

private val Tinta = Color(0xFF212121)

// =====================================================================
// Baris pencarian kasir: orb bulat gelap yang melebar dengan pegas.
// =====================================================================

/**
 * Baris alat kasir (".ktool"). Berbeda dari halaman Produk: pencarian berupa orb bulat gelap
 * di kiri. Diketuk, orb melebar dengan gerak pegas (sedikit melewati lalu kembali) dan berubah
 * jadi kolom putih, ikon cari berganti panah kembali, chip kategori terdorong ke kanan sambil
 * memudar satu per satu, dan tombol filter mengecil sambil berputar.
 */
@Composable
fun KasirTool(
    search: String,
    onSearchChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    jumlahHasil: Int?,
    chips: List<KategoriChip>,
    terpilih: Int?,
    onPilih: (Int?) -> Unit,
    jumlahFilter: Int,
    onFilter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LarisTheme.colors
    val kurangiGerak = rememberKurangiGerak()
    val fokus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    var dibuka by remember { mutableStateOf(search.isNotEmpty()) }
    var difokus by remember { mutableStateOf(false) }
    val terbuka = dibuka || search.isNotEmpty()

    fun <T> gerak(ms: Int, tunda: Int = 0, pegas: Boolean = false): AnimationSpec<T> =
        if (kurangiGerak) snap() else tween(ms, tunda, if (pegas) LarisPegas else LarisEase)

    LaunchedEffect(dibuka) { if (dibuka) runCatching { fokus.requestFocus() } }

    val p by animateFloatAsState(if (terbuka) 1f else 0f, gerak(620, pegas = true), label = "orb")
    val warna by animateFloatAsState(if (terbuka) 1f else 0f, gerak(350), label = "warna")
    val radius by animateDpAsState(if (terbuka) 16.dp else 22.dp, gerak(500), label = "radius")
    val ikon by animateFloatAsState(if (terbuka) 1f else 0f, gerak(500, pegas = true), label = "ikon")
    val isian by animateFloatAsState(if (terbuka) 1f else 0f, if (terbuka) gerak(300, 200) else gerak(150), label = "isian")
    val geserIsian by animateFloatAsState(if (terbuka) 0f else 1f, if (terbuka) gerak(500, 150, pegas = true) else gerak(200), label = "geserIsian")
    val filter by animateFloatAsState(if (terbuka) 0f else 1f, gerak(400, pegas = true), label = "filter")

    BoxWithConstraints(modifier.fillMaxWidth().height(46.dp)) {
        // Chip kategori + tombol filter, mulai 46dp di kanan orb.
        Row(
            Modifier
                .fillMaxSize()
                .padding(start = LarisDimens.screenPadding + 46.dp, end = LarisDimens.screenPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LazyRow(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        val kiri = 6.dp.toPx() / size.width
                        val kanan = 1f - 18.dp.toPx() / size.width
                        drawRect(
                            Brush.horizontalGradient(0f to Color.Transparent, kiri to Color.Black, kanan to Color.Black, 1f to Color.Transparent),
                            blendMode = BlendMode.DstIn,
                        )
                    },
                userScrollEnabled = !terbuka,
                contentPadding = PaddingValues(start = 6.dp, end = 10.dp, top = 3.dp, bottom = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(chips, key = { _, c -> c.id ?: 0 }) { i, chip ->
                    // Tiap chip menyusul 28ms setelah chip sebelumnya.
                    val t by animateFloatAsState(
                        if (terbuka) 1f else 0f,
                        gerak(450, tunda = minOf(i, 6) * 28, pegas = true),
                        label = "chip$i",
                    )
                    Box(
                        Modifier.graphicsLayer {
                            translationX = 70.dp.toPx() * t
                            val s = 1f - 0.15f * t
                            scaleX = s
                            scaleY = s
                            alpha = (1f - t).coerceIn(0f, 1f)
                        },
                    ) {
                        ChipKasir(chip, chip.id == terpilih, enabled = !terbuka) { onPilih(chip.id) }
                    }
                }
            }
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier
                    .padding(bottom = 4.dp)
                    .graphicsLayer {
                        val s = 0.4f + 0.6f * filter
                        scaleX = s
                        scaleY = s
                        rotationZ = 45f * (1 - filter)
                        alpha = filter.coerceIn(0f, 1f)
                    },
            ) {
                TombolFilter(jumlahFilter, onClick = { if (!terbuka) onFilter() })
            }
        }

        // Orb pencarian.
        val lebarPenuh = maxWidth - LarisDimens.screenPadding * 2
        val lebar = 44.dp + (lebarPenuh - 44.dp) * p
        val bentuk = RoundedCornerShape(radius)
        val latar = lerp(colors.primary, colors.card, warna)
        val isi = lerp(colors.primaryIcon, colors.ink, warna)
        Row(
            Modifier
                .padding(start = LarisDimens.screenPadding, top = 1.dp)
                .width(lebar.coerceAtLeast(44.dp))
                .height(44.dp)
                .then(
                    when {
                        difokus && terbuka -> Modifier
                            .dropShadow(bentuk, Shadow(radius = 0.dp, spread = 6.dp, color = colors.accent))
                            .dropShadow(bentuk, Shadow(radius = 0.dp, spread = 2.dp, color = colors.ink))
                        terbuka -> Modifier.softShadow(bentuk)
                        else -> Modifier.dropShadow(bentuk, Shadow(radius = 16.dp, spread = (-10).dp, offset = DpOffset(0.dp, 8.dp), color = Tinta.copy(alpha = 0.6f)))
                    },
                )
                .clip(bentuk)
                .background(latar),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .clickable(onClickLabel = if (terbuka) "Tutup pencarian" else "Cari produk") {
                        if (terbuka) {
                            onSearchChange("")
                            dibuka = false
                            focusManager.clearFocus()
                        } else dibuka = true
                    }
                    .semantics { contentDescription = if (terbuka) "Tutup pencarian" else "Cari produk" },
                contentAlignment = Alignment.Center,
            ) {
                // Ikon cari keluar ke kiri sambil berputar, panah kembali masuk dari kanan.
                Icon(
                    LarisIcons.Search, null, tint = isi,
                    modifier = Modifier.size(19.dp).graphicsLayer {
                        alpha = (1f - ikon).coerceIn(0f, 1f)
                        translationX = -14.dp.toPx() * ikon
                        val s = 1f - 0.4f * ikon
                        scaleX = s
                        scaleY = s
                        rotationZ = -45f * ikon
                    },
                )
                Icon(
                    LarisIcons.ChevL, null, tint = isi,
                    modifier = Modifier.size(19.dp).graphicsLayer {
                        alpha = ikon.coerceIn(0f, 1f)
                        translationX = 14.dp.toPx() * (1 - ikon)
                        val s = 0.6f + 0.4f * ikon
                        scaleX = s
                        scaleY = s
                    },
                )
            }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .graphicsLayer {
                        alpha = isian
                        translationX = -18.dp.toPx() * geserIsian
                    },
                contentAlignment = Alignment.CenterStart,
            ) {
                if (search.isEmpty()) {
                    Text("Cari nama atau ketik barcode", style = MaterialTheme.typography.bodyLarge, color = colors.ink3, maxLines = 1)
                }
                BasicTextField(
                    value = search,
                    onValueChange = onSearchChange,
                    enabled = terbuka,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold, color = colors.ink),
                    cursorBrush = SolidColor(colors.ink),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(fokus)
                        .onFocusChanged {
                            if (difokus && !it.isFocused && search.isEmpty()) dibuka = false
                            difokus = it.isFocused
                        },
                )
            }
            if (terbuka && search.isNotEmpty()) {
                if (jumlahHasil != null) {
                    Text(
                        buildAnnotatedString {
                            append(jumlahHasil.toString())
                            withStyle(SpanStyle(color = colors.ink3, fontWeight = FontWeight.Bold)) { append(" hasil") }
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                        color = colors.ink2,
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(colors.paper)
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                    )
                }
                Muncul(kurangiGerak) {
                    Box(
                        Modifier
                            .padding(end = 7.dp)
                            .size(32.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(colors.paper)
                            .clickable(onClickLabel = "Hapus pencarian") { onSearchChange("") },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(LarisIcons.X, "Hapus pencarian", Modifier.size(15.dp), tint = colors.ink2)
                    }
                }
            }
        }
    }
}

/** Isi yang "pop" saat pertama tampil (skala 0.4 -> 1 dengan pegas). */
@Composable
private fun Muncul(kurangiGerak: Boolean, isi: @Composable () -> Unit) {
    val skala = remember { Animatable(if (kurangiGerak) 1f else 0.4f) }
    LaunchedEffect(Unit) { if (!kurangiGerak) skala.animateTo(1f, tween(350, easing = LarisPegas)) }
    Box(Modifier.scale(skala.value)) { isi() }
}

@Composable
private fun ChipKasir(chip: KategoriChip, terpilih: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    val bentuk = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .height(36.dp)
            .then(if (terpilih) Modifier.dropShadow(bentuk, Shadow(radius = 14.dp, spread = (-8).dp, offset = DpOffset(0.dp, 6.dp), color = Color(0x8C212121))) else Modifier)
            .clip(bentuk)
            .background(if (terpilih) colors.ink else colors.card)
            .then(if (terpilih) Modifier else Modifier.border(1.5.dp, colors.line, bentuk))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val isi = if (terpilih) colors.paper else colors.ink2
        chip.warna?.let { w ->
            Box(Modifier.size(9.dp).clip(CircleShape).background(w).border(1.dp, Color(0x1F212121), CircleShape))
        }
        Text(chip.label, style = MaterialTheme.typography.labelMedium, color = isi)
        Text(chip.jumlah.toString(), style = MaterialTheme.typography.labelMedium, color = isi.copy(alpha = 0.5f))
    }
}

/** Lencana filter aktif di baris ringkasan (".ktag"): gelap, teks lime, ketuk untuk menghapus. */
@Composable
fun LencanaFilter(teks: String, onHapus: () -> Unit) {
    val colors = LarisTheme.colors
    val kurangiGerak = rememberKurangiGerak()
    Muncul(kurangiGerak) {
        Row(
            Modifier
                .height(26.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(colors.primary)
                .clickable(onClickLabel = "Hapus filter $teks", onClick = onHapus)
                .padding(start = 10.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(teks, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp), color = colors.primaryIcon)
            Icon(LarisIcons.X, null, Modifier.size(12.dp).alpha(0.75f), tint = colors.primaryIcon)
        }
    }
}

// =====================================================================
// Stepper immersive: lintasan cekung, isian lime, penanda gelap meluncur.
// =====================================================================

private data class Langkah(val label: String, val ikon: ImageVector)

private val LANGKAH = listOf(
    Langkah("Pilih produk", LarisIcons.Box),
    Langkah("Keranjang", LarisIcons.Basket),
    Langkah("Bayar", LarisIcons.Wallet),
)

/**
 * Indikator 3 langkah kasir (".ksteps"). [current] 1..3; 4 = selesai (semua terisi lime).
 * Penanda gelap meluncur dari langkah sebelumnya dengan gerak pegas dan sedikit melebar di
 * tengah jalan; isian lime di belakangnya ikut memanjang. Langkah yang sudah lewat bisa
 * diketuk untuk kembali, dan Keranjang bisa diketuk dari langkah 1 bila sudah ada isinya.
 */
@Composable
fun LangkahKasir(
    current: Int,
    modifier: Modifier = Modifier,
    jumlahKeranjang: Double = 0.0,
    onLangkah: ((Int) -> Unit)? = null,
) {
    val colors = LarisTheme.colors
    val gelap = LocalDarkTheme.current
    val kurangiGerak = rememberKurangiGerak()
    val selesai = current > 3
    val i = (minOf(current, 3) - 1).toFloat()

    // Posisi penanda: mulai dari langkah sebelumnya (disimpan antar layar) lalu meluncur.
    val posisi = remember { Animatable(posisiTerakhir ?: i) }
    val regang = remember { Animatable(0f) }
    LaunchedEffect(current) {
        posisiTerakhir = i
        if (kurangiGerak || posisi.value == i) {
            posisi.snapTo(i)
        } else {
            val jalan = launchRegang(regang)
            posisi.animateTo(i, tween(700, easing = LarisPegas))
            jalan.join()
        }
    }
    val isianSelesai by animateFloatAsState(if (selesai) 1f else 0f, if (kurangiGerak) snap() else tween(800, easing = LarisEase), label = "selesai")

    val bentuk = RoundedCornerShape(19.dp)
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .padding(horizontal = LarisDimens.screenPadding)
            .padding(bottom = 12.dp)
            .clip(bentuk)
            .background(colors.track)
            // Lintasan cekung: bayangan dalam di atas, kilau tipis di bawah.
            .innerShadow(bentuk, Shadow(radius = 4.dp, offset = DpOffset(0.dp, 2.dp), color = Color.Black.copy(alpha = if (gelap) 0.4f else 0.08f)))
            .then(if (gelap) Modifier else Modifier.innerShadow(bentuk, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-1).dp), color = Color.White.copy(alpha = 0.5f))))
            .padding(5.dp),
    ) {
        val w = maxWidth / 3
        val lime = colors.accent
        // Isian lime dari kiri sampai tengah penanda (atau penuh saat selesai).
        val panjangIsian = w * (posisi.value + 0.5f) + (maxWidth - w * (posisi.value + 0.5f)) * isianSelesai
        Box(
            Modifier
                .height(40.dp)
                .width(panjangIsian)
                .alpha(if (selesai) 1f else if (gelap) 0.35f else 0.85f)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.horizontalGradient(listOf(lime.copy(alpha = if (selesai) 1f else 0.35f), lime))),
        )
        // Penanda gelap 3D.
        if (!selesai) {
            val dasar = colors.primary
            Box(
                Modifier
                    .offset(x = w * posisi.value)
                    .width(w)
                    .height(40.dp)
                    .graphicsLayer {
                        scaleX = 1f + 0.22f * regang.value
                        scaleY = 1f - 0.1f * regang.value
                    }
                    .drawBehind {
                        drawRoundRect(dasar.campur(-0.3f), topLeft = Offset(0f, 3.dp.toPx()), size = size, cornerRadius = CornerRadius(14.dp.toPx()))
                    }
                    .dropShadow(RoundedCornerShape(14.dp), Shadow(radius = 16.dp, spread = (-8).dp, offset = DpOffset(0.dp, 10.dp), color = Color.Black.copy(alpha = 0.5f)))
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.verticalGradient(listOf(lerp(dasar, Color.White, 0.14f), dasar)))
                    .innerShadow(RoundedCornerShape(14.dp), Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = Color.White.copy(alpha = 0.16f))),
            )
        }
        Row(Modifier.fillMaxWidth()) {
            LANGKAH.forEachIndexed { k, langkah ->
                val status = when {
                    selesai || k < i -> 0 // lewat
                    k.toFloat() == i -> 1 // sekarang
                    else -> 2 // belum
                }
                val bisa = onLangkah != null && !selesai && (k < i || (k == 1 && i == 0f && jumlahKeranjang > 0))
                ItemLangkah(
                    label = if (selesai && k == 2) "Selesai" else langkah.label,
                    ikon = if (status == 0) LarisIcons.Check else langkah.ikon,
                    status = status,
                    selesai = selesai,
                    tundaPop = if (selesai) k * 180 else 300,
                    badge = if (k == 1 && i == 0f && jumlahKeranjang > 0) formatQuantity(jumlahKeranjang) else null,
                    onClick = if (bisa) ({ onLangkah?.invoke(k + 1) }) else null,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** Posisi penanda terakhir, supaya layar berikutnya bisa mulai meluncur dari situ. */
private var posisiTerakhir: Float? = null

private fun kotlinx.coroutines.CoroutineScope.launchRegang(regang: Animatable<Float, *>) = launch {
    regang.snapTo(0f)
    regang.animateTo(1f, tween(315, easing = LarisEase))
    regang.animateTo(0f, tween(385, easing = LarisPegas))
}

@Composable
private fun ItemLangkah(
    label: String,
    ikon: ImageVector,
    status: Int,
    selesai: Boolean,
    tundaPop: Int,
    badge: String?,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colors = LarisTheme.colors
    val gelap = LocalDarkTheme.current
    val kurangiGerak = rememberKurangiGerak()
    val lime = colors.accent

    val warnaTeks = when {
        selesai -> Tinta
        status == 0 -> if (gelap) colors.ink else Tinta
        status == 1 -> colors.primaryIcon
        else -> colors.ink3
    }
    val (latarIkon, warnaIkon) = when {
        selesai -> Tinta to lime
        status == 0 -> if (gelap) lime to Tinta else Tinta to lime
        status == 1 -> lime to Tinta
        else -> colors.card to colors.ink3
    }
    val pop = remember { Animatable(1f) }
    LaunchedEffect(status, selesai) {
        if (!kurangiGerak && (status == 1 || selesai)) {
            pop.snapTo(0.4f)
            kotlinx.coroutines.delay(tundaPop.toLong())
            pop.animateTo(1f, tween(500, easing = LarisPegas))
        }
    }

    Box(modifier.height(40.dp)) {
        Row(
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
                .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val ledge = when {
                status == 1 && !selesai -> lime.campur(-0.4f)
                status == 2 -> colors.kartuPijakan
                else -> Color.Transparent
            }
            Box(
                Modifier
                    .scale(pop.value)
                    .size(24.dp)
                    .drawBehind { drawRoundRect(ledge, topLeft = Offset(0f, 2.dp.toPx()), size = size, cornerRadius = CornerRadius(8.dp.toPx())) }
                    .clip(RoundedCornerShape(8.dp))
                    .background(latarIkon),
                contentAlignment = Alignment.Center,
            ) {
                Icon(ikon, null, Modifier.size(15.dp), tint = warnaIkon)
            }
            Spacer(Modifier.width(6.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold),
                color = warnaTeks,
                maxLines = 1,
            )
        }
        if (badge != null) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-4).dp, y = 1.dp)
                    .dropShadow(CircleShape, Shadow(radius = 0.dp, spread = 2.dp, color = colors.track))
                    .clip(CircleShape)
                    .background(colors.danger)
                    .defaultMinSize(18.dp, 18.dp)
                    .padding(horizontal = 5.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(badge, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Black), color = if (LocalDarkTheme.current) Tinta else Color.White)
            }
        }
    }
}

// =====================================================================
// Kartu produk 3D di grid kasir.
// =====================================================================

/**
 * Kartu grid kasir (".pcard.k3d"): panggung bergradasi dengan kotak isometrik di atas lantai,
 * lencana terlaris (#1–#3), jumlah di keranjang, cap "Habis", dan tombol + lime timbul yang
 * berputar saat kartu ditekan. [ringkas] = versi 3 kolom tanpa info stok.
 *
 * [onPanggung] memberi posisi tengah panggung (koordinat root) supaya kotak bisa "terbang"
 * ke keranjang dari situ.
 */
@Composable
fun KartuKasir3D(
    product: Product,
    qtyInCart: Double,
    locked: Boolean,
    ringkas: Boolean,
    searchTerm: String,
    onAdd: (Offset) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LarisTheme.colors
    val habis = product.stokHabis || product.stok <= 0
    val sisa = (product.stok - qtyInCart).coerceAtLeast(0.0)
    val penuh = !habis && sisa <= 0.0
    val diKeranjang = qtyInCart > 0
    val unit = product.satuan?.singkatan.orEmpty()
    var pusatPanggung by remember { mutableStateOf(Offset.Zero) }
    val radiusKartu = if (ringkas) 20.dp else 24.dp

    Kartu3D(
        onClick = { onAdd(pusatPanggung) },
        modifier = modifier
            .fillMaxWidth()
            .then(if (locked) Modifier.alpha(0.5f) else Modifier),
        shape = RoundedCornerShape(radiusKartu),
        onClickLabel = "Tambah ${product.nama}",
    ) { ditekan ->
        val angkat = nilaiAngkat(ditekan)
        Column(Modifier.padding(start = if (ringkas) 6.dp else 8.dp, end = if (ringkas) 6.dp else 8.dp, top = if (ringkas) 6.dp else 8.dp, bottom = if (ringkas) 10.dp else 13.dp)) {
            Box {
                PanggungProduk(
                    product = product,
                    tinggi = if (ringkas) 74.dp else 116.dp,
                    radius = if (ringkas) 15.dp else 18.dp,
                    ukuranKotak = if (ringkas) 50.dp else 72.dp,
                    angkat = angkat,
                    abu = habis,
                    modifier = Modifier.onGloballyPositioned {
                        val p = it.positionInRoot()
                        pusatPanggung = Offset(p.x + it.size.width / 2f, p.y + it.size.height / 2f)
                    },
                )
                val peringkat = product.peringkatTerlaris
                if (peringkat != null && !ringkas) {
                    Row(
                        Modifier
                            .padding(6.dp)
                            .height(24.dp)
                            .dropShadow(RoundedCornerShape(9.dp), Shadow(radius = 0.dp, offset = DpOffset(0.dp, 2.dp), color = Tinta.copy(alpha = 0.08f)))
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color.White.copy(alpha = 0.82f))
                            .padding(start = 6.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(LarisIcons.Trend, null, Modifier.size(12.dp), tint = Tinta)
                        Text("#$peringkat", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = Tinta)
                    }
                }
                if (diKeranjang) {
                    LencanaJumlah(formatQuantity(qtyInCart), ringkas, Modifier.align(Alignment.TopEnd).padding(6.dp))
                }
                if (habis) {
                    Text(
                        "HABIS",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = if (ringkas) 10.sp else 12.sp, fontWeight = FontWeight.Black, letterSpacing = 0.7.sp),
                        color = colors.danger,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = if (ringkas) 26.dp else 50.dp)
                            .graphicsLayer { rotationZ = -8f }
                            .clip(RoundedCornerShape(9.dp))
                            .background(colors.card)
                            .border(2.dp, colors.danger, RoundedCornerShape(9.dp))
                            .padding(horizontal = if (ringkas) 8.dp else 12.dp, vertical = if (ringkas) 3.dp else 4.dp),
                    )
                }
                if (ringkas) {
                    TombolTambah3D(ditekan, habis || penuh, kecil = true, modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-1).dp, y = 6.dp))
                }
            }
            Spacer(Modifier.height(if (ringkas) 6.dp else 8.dp))
            Box {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        sorot(product.nama, searchTerm, SpanStyle(colors.onAccent, background = colors.accent)),
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = if (ringkas) 12.sp else 13.5.sp, lineHeight = if (ringkas) 15.sp else 17.sp),
                        maxLines = 2,
                        minLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = if (ringkas) 2.dp else 4.dp).alpha(if (habis) 0.5f else 1f),
                    )
                    Text(
                        formatRupiah(product.hargaJual),
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = if (ringkas) 13.sp else 15.sp, fontWeight = FontWeight.ExtraBold),
                        modifier = Modifier.padding(horizontal = if (ringkas) 2.dp else 4.dp).alpha(if (habis) 0.5f else 1f),
                    )
                    if (!ringkas) {
                        Text(
                            when {
                                habis -> "Stok habis"
                                penuh -> "Semua di keranjang"
                                else -> "Sisa ${formatQuantity(sisa)} $unit"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                            color = if (penuh) colors.ink2 else colors.ink3,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 4.dp, end = 44.dp),
                        )
                    }
                }
                if (!ringkas) {
                    TombolTambah3D(ditekan, habis || penuh, kecil = false, modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-2).dp, y = 1.dp))
                }
            }
        }
        if (diKeranjang) {
            // Bingkai gelap 2dp: produk sudah ada di keranjang.
            Box(Modifier.matchParentSize().border(2.dp, colors.ink, RoundedCornerShape(radiusKartu)))
        }
    }
}

/** Panggung produk (".k-stage"): gradasi radial warna kategori, lantai terang, kotak isometrik. */
@Composable
fun PanggungProduk(
    product: Product,
    tinggi: Dp,
    radius: Dp,
    ukuranKotak: Dp,
    angkat: Float,
    abu: Boolean,
    modifier: Modifier = Modifier,
) {
    val warna = warnaKategori(product.category?.id)
    val bentuk = RoundedCornerShape(radius)
    val foto = realPhotoUrl(product.gambar)
    val abuFilter = remember { ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) }
    Box(
        modifier
            .fillMaxWidth()
            .height(tinggi)
            .graphicsLayer { if (abu) alpha = 0.55f }
            .clip(bentuk)
            .drawBehind {
                val atas = (if (abu) lerp(warna, Color.Gray, 0.6f) else warna)
                drawRect(
                    Brush.radialGradient(
                        listOf(atas.campur(0.6f), atas.campur(-0.06f)),
                        center = Offset(size.width / 2, size.height * 0.18f),
                        radius = size.width * 0.9f,
                    ),
                )
                // Lantai: elips putih transparan di bagian bawah.
                drawOval(
                    Color.White.copy(alpha = 0.28f),
                    topLeft = Offset(-size.width * 0.3f, size.height * 0.62f),
                    size = Size(size.width * 1.6f, size.height),
                )
            }
            .innerShadow(bentuk, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.5.dp), color = Color.White.copy(alpha = 0.7f)))
            .innerShadow(bentuk, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-4).dp), color = Tinta.copy(alpha = 0.07f))),
        contentAlignment = Alignment.Center,
    ) {
        if (foto != null) {
            AsyncImage(
                model = foto,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter = if (abu) abuFilter else null,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            KotakIsometrik(
                if (abu) lerp(warna, Color.Gray, 0.7f) else warna,
                ukuran = ukuranKotak,
                modifier = Modifier
                    .dropShadow(CircleShape, Shadow(radius = 6.dp, offset = DpOffset(0.dp, 6.dp), color = Tinta.copy(alpha = 0.06f)))
                    .graphicsLayer {
                        translationY = -6.dp.toPx() * angkat
                        rotationZ = -5f * angkat
                        val s = 1f + 0.06f * angkat
                        scaleX = s
                        scaleY = s
                    },
            )
        }
    }
}

/** Lencana jumlah di keranjang (".qb"): kotak gelap timbul dengan angka terang. */
@Composable
private fun LencanaJumlah(teks: String, kecil: Boolean, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    val dasar = colors.primary
    val r = if (kecil) 9.dp else 11.dp
    val skala = remember { Animatable(1f) }
    val kurangiGerak = rememberKurangiGerak()
    LaunchedEffect(teks) {
        if (!kurangiGerak) {
            skala.snapTo(0.6f)
            skala.animateTo(1f, tween(400, easing = LarisPegas))
        }
    }
    Box(
        modifier
            .scale(skala.value)
            .defaultMinSize(if (kecil) 24.dp else 30.dp, if (kecil) 24.dp else 30.dp)
            .drawBehind { drawRoundRect(dasar.campur(-0.3f), topLeft = Offset(0f, 3.dp.toPx()), size = size, cornerRadius = CornerRadius(r.toPx())) }
            .dropShadow(RoundedCornerShape(r), Shadow(radius = 12.dp, spread = (-6).dp, offset = DpOffset(0.dp, 8.dp), color = Color.Black.copy(alpha = 0.55f)))
            .clip(RoundedCornerShape(r))
            .background(Brush.verticalGradient(listOf(lerp(dasar, Color.White, 0.18f), dasar)))
            .padding(horizontal = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(teks, style = MaterialTheme.typography.labelMedium.copy(fontSize = if (kecil) 11.5.sp else 13.sp, fontWeight = FontWeight.Black), color = colors.primaryIcon)
    }
}

/** Tombol + lime timbul (".k3d .pc-add"): turun 2dp dan berputar 90 derajat saat kartu ditekan. */
@Composable
private fun TombolTambah3D(ditekan: Boolean, mati: Boolean, kecil: Boolean, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    val kurangiGerak = rememberKurangiGerak()
    val putar by animateFloatAsState(if (ditekan && !mati && !kurangiGerak) 90f else 0f, tween(200, easing = LarisPegas), label = "putar")
    val turun by animateDpAsState(if (ditekan && !mati) 2.dp else 0.dp, tween(150), label = "turun")
    val ukuran = if (kecil) 28.dp else 36.dp
    val r = if (kecil) 10.dp else 13.dp
    val lime = colors.accent
    Box(
        modifier
            .offset(y = turun)
            .size(ukuran)
            .then(
                if (mati) Modifier else Modifier
                    .drawBehind {
                        val pijak = (if (turun > 0.dp) 1.dp else 3.dp).toPx()
                        drawRoundRect(lerp(lime, Color(0xFF4A4A20), 0.38f), topLeft = Offset(0f, pijak), size = size, cornerRadius = CornerRadius(r.toPx()))
                    }
                    .dropShadow(RoundedCornerShape(r), Shadow(radius = 12.dp, spread = (-6).dp, offset = DpOffset(0.dp, 9.dp), color = Tinta.copy(alpha = 0.45f))),
            )
            .clip(RoundedCornerShape(r))
            .background(if (mati) SolidColor(colors.track) else Brush.verticalGradient(listOf(lerp(lime, Color.White, 0.45f), lime)))
            .then(if (mati) Modifier else Modifier.innerShadow(RoundedCornerShape(r), Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = Color.White.copy(alpha = 0.7f)))),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            LarisIcons.Plus, null,
            Modifier.size(if (kecil) 15.dp else 18.dp).graphicsLayer { rotationZ = putar },
            tint = if (mati) colors.ink3 else Tinta,
        )
    }
}

private fun sorot(text: String, kata: String, gaya: SpanStyle): AnnotatedString {
    val term = kata.trim()
    val start = if (term.isEmpty()) -1 else text.indexOf(term, ignoreCase = true)
    if (start < 0) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text.substring(0, start))
        withStyle(gaya) { append(text.substring(start, start + term.length)) }
        append(text.substring(start + term.length))
    }
}

// =====================================================================
// Tombol jumlah 3D di keranjang, dengan angka yang bergulir.
// =====================================================================

/**
 * Pengatur jumlah (".q3d"): lintasan cekung berisi dua tombol timbul. Angka bergulir ke atas
 * saat bertambah dan ke bawah saat berkurang.
 */
@Composable
fun TombolJumlah3D(
    teks: String,
    nilai: Double,
    hapus: Boolean,
    bolehTambah: Boolean,
    enabled: Boolean,
    onKurang: () -> Unit,
    onTambah: () -> Unit,
    namaProduk: String,
) {
    val colors = LarisTheme.colors
    val bentuk = RoundedCornerShape(15.dp)
    Row(
        Modifier
            .clip(bentuk)
            .background(colors.track)
            .innerShadow(bentuk, Shadow(radius = 4.dp, offset = DpOffset(0.dp, 2.dp), color = Tinta.copy(alpha = 0.1f)))
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        TombolTimbul(
            ikon = if (hapus) LarisIcons.Trash else LarisIcons.Minus,
            deskripsi = if (hapus) "Hapus $namaProduk dari keranjang" else "Kurangi",
            warnaIkon = if (hapus) colors.danger else colors.ink,
            enabled = enabled,
            redup = false,
            onClick = onKurang,
        )
        AngkaBergulir(teks, nilai)
        TombolTimbul(
            ikon = LarisIcons.Plus,
            deskripsi = "Tambah",
            warnaIkon = colors.ink,
            enabled = enabled && bolehTambah,
            redup = !bolehTambah,
            onClick = onTambah,
        )
    }
}

@Composable
private fun TombolTimbul(
    ikon: ImageVector,
    deskripsi: String,
    warnaIkon: Color,
    enabled: Boolean,
    redup: Boolean,
    onClick: () -> Unit,
) {
    val colors = LarisTheme.colors
    val interaksi = remember { MutableInteractionSource() }
    val ditekan by interaksi.collectIsPressedAsState()
    val turun by animateDpAsState(if (ditekan) 2.dp else 0.dp, tween(100), label = "turun")
    val bentuk = RoundedCornerShape(11.dp)
    Box(
        Modifier
            .alpha(if (redup) 0.4f else 1f)
            .offset(y = turun)
            .size(34.dp, 32.dp)
            .drawBehind {
                val pijak = (3.dp - turun).toPx()
                drawRoundRect(colors.kartuPijakan, topLeft = Offset(0f, pijak), size = size, cornerRadius = CornerRadius(11.dp.toPx()))
            }
            .dropShadow(bentuk, Shadow(radius = 8.dp, spread = (-5).dp, offset = DpOffset(0.dp, 6.dp), color = colors.kartuBayangan))
            .clip(bentuk)
            .background(Brush.verticalGradient(listOf(colors.kartuAtas, colors.kartuBawah)))
            .innerShadow(bentuk, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = colors.kartuKilau))
            .clickable(interaksi, indication = null, enabled = enabled, role = Role.Button, onClickLabel = deskripsi, onClick = onClick)
            .semantics { contentDescription = deskripsi },
        contentAlignment = Alignment.Center,
    ) {
        Icon(ikon, null, Modifier.size(16.dp), tint = warnaIkon)
    }
}

@Composable
private fun AngkaBergulir(teks: String, nilai: Double) {
    val kurangiGerak = rememberKurangiGerak()
    var sebelumnya by remember { mutableStateOf(nilai) }
    val naik = nilai >= sebelumnya
    LaunchedEffect(nilai) { sebelumnya = nilai }
    AnimatedContent(
        targetState = teks,
        transitionSpec = {
            if (kurangiGerak) {
                fadeIn(snap()) togetherWith fadeOut(snap())
            } else if (naik) {
                (slideInVertically(tween(340, easing = LarisPegas)) { it } + fadeIn(tween(200))) togetherWith
                    (slideOutVertically(tween(300, easing = LarisEase)) { -it } + fadeOut(tween(300)))
            } else {
                (slideInVertically(tween(340, easing = LarisPegas)) { -it } + fadeIn(tween(200))) togetherWith
                    (slideOutVertically(tween(300, easing = LarisEase)) { it } + fadeOut(tween(300)))
            }
        },
        contentAlignment = Alignment.Center,
        modifier = Modifier.widthIn(min = 38.dp).height(32.dp).clip(RoundedCornerShape(4.dp)),
        label = "jumlah",
    ) { t ->
        Box(Modifier.widthIn(min = 38.dp).height(32.dp), contentAlignment = Alignment.Center) {
            Text(t, style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.5.sp, fontWeight = FontWeight.Black))
        }
    }
}
