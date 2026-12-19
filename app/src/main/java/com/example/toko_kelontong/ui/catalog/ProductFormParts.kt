package com.example.toko_kelontong.ui.catalog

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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.common.rememberKurangiGerak
import com.example.toko_kelontong.ui.common.toNumberOrNull
import com.example.toko_kelontong.ui.components.FieldError
import com.example.toko_kelontong.ui.components.KotakIsometrik
import com.example.toko_kelontong.ui.components.LarisEase
import com.example.toko_kelontong.ui.components.LarisPegas
import com.example.toko_kelontong.ui.components.campur
import com.example.toko_kelontong.ui.components.focusRing
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.LocalDarkTheme

private val Tinta = Color(0xFF212121)

/** Label, ikon, dan pertanyaan judul tiap langkah form produk. */
internal data class LangkahForm(val label: String, val ikon: ImageVector, val judul: String, val sorot: String)

internal val LANGKAH_PRODUK = listOf(
    LangkahForm("Nama & foto", LarisIcons.Tag, "Produk\napa ini?", "apa ini?"),
    LangkahForm("Rak", LarisIcons.Tagc, "Taruh di\nrak mana?", "rak mana?"),
    LangkahForm("Harga", LarisIcons.Wallet, "Berapa\nharganya?", "harganya?"),
    LangkahForm("Stok", LarisIcons.Box, "Ada berapa\nstoknya?", "stoknya?"),
    LangkahForm("Ekstra", LarisIcons.Calendar, "Sentuhan\nterakhir.", "terakhir."),
    LangkahForm("Cek & simpan", LarisIcons.Check, "Cek\nsekali lagi.", "sekali lagi."),
)

// =====================================================================
// Penanda 6 langkah (".pfs"): bulatan bernomor di atas garis.
// =====================================================================

@Composable
internal fun PenandaLangkah(
    langkah: Int,
    maksLangkah: Int,
    modeUbah: Boolean,
    onPilih: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LarisTheme.colors
    val kurangiGerak = rememberKurangiGerak()
    val isi by animateFloatAsState((langkah - 1) / 5f, if (kurangiGerak) snap() else tween(600, easing = LarisEase), label = "isi")
    BoxWithConstraints(modifier.height(44.dp).padding(horizontal = 4.dp), contentAlignment = Alignment.CenterStart) {
        val lintas = maxWidth - 28.dp
        Box(Modifier.padding(start = 14.dp).width(lintas).height(4.dp).clip(RoundedCornerShape(2.dp)).background(colors.track))
        Box(Modifier.padding(start = 14.dp).width(lintas * isi).height(4.dp).clip(RoundedCornerShape(2.dp)).background(colors.ink))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            LANGKAH_PRODUK.forEachIndexed { k, l ->
                val s = k + 1
                val status = when {
                    s < langkah -> 0
                    s == langkah -> 1
                    else -> 2
                }
                val bisa = s != langkah && (modeUbah || s <= maksLangkah)
                BulatLangkah(s, l, status, bisa) { onPilih(s) }
            }
        }
    }
}

@Composable
private fun BulatLangkah(nomor: Int, langkah: LangkahForm, status: Int, bisa: Boolean, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    val kurangiGerak = rememberKurangiGerak()
    val skala = remember { Animatable(1f) }
    LaunchedEffect(status) {
        if (status == 1 && !kurangiGerak) {
            skala.snapTo(0.6f)
            kotlinx.coroutines.delay(250)
            skala.animateTo(1.14f, tween(500, easing = LarisPegas))
        } else skala.snapTo(if (status == 1) 1.14f else 1f)
    }
    Box(
        Modifier
            .graphicsLayer {
                scaleX = skala.value
                scaleY = skala.value
            }
            .size(28.dp)
            .then(
                if (status == 1) {
                    Modifier
                        .dropShadow(CircleShape, Shadow(radius = 12.dp, spread = (-4).dp, offset = DpOffset(0.dp, 6.dp), color = Tinta.copy(alpha = 0.5f)))
                        .dropShadow(CircleShape, Shadow(radius = 0.dp, spread = 3.dp, color = colors.accent))
                } else Modifier,
            )
            .clip(CircleShape)
            .background(
                when (status) {
                    0 -> colors.accent
                    1 -> colors.primary
                    else -> colors.card
                },
            )
            .then(
                when (status) {
                    0 -> Modifier.border(2.dp, Tinta, CircleShape)
                    2 -> Modifier.border(2.dp, colors.line, CircleShape)
                    else -> Modifier
                },
            )
            .then(if (bisa) Modifier.clickable(role = Role.Button, onClickLabel = langkah.label, onClick = onClick) else Modifier)
            .semantics { contentDescription = "Langkah $nomor, ${langkah.label}" },
        contentAlignment = Alignment.Center,
    ) {
        when (status) {
            0 -> Icon(LarisIcons.Check, null, Modifier.size(13.dp), tint = Tinta)
            1 -> Icon(langkah.ikon, null, Modifier.size(14.dp), tint = colors.primaryIcon)
            else -> Text("$nomor", style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Black), color = colors.ink3)
        }
    }
}

// =====================================================================
// Pratinjau kartu produk 3D yang ikut berubah saat form diisi.
// =====================================================================

/** Data yang ditampilkan kartu pratinjau. */
internal data class IsiPratinjau(
    val nama: String,
    val harga: Double?,
    val stok: String,
    val stokRendah: Boolean,
    val kategori: String?,
    val warna: Color,
    val foto: Any?,
)

/**
 * Kartu pratinjau (".pfv"): miring 4 derajat dan melayang naik-turun pelan. Setiap ganti
 * langkah kartu "meletup" kecil; harga dan stok memantul saat angkanya berubah.
 */
@Composable
internal fun KartuPratinjau(
    isi: IsiPratinjau,
    modifier: Modifier = Modifier,
    lebar: Dp = 130.dp,
    tinggiPanggung: Dp = 86.dp,
    ukuranKotak: Dp = 62.dp,
    miring: Float = 4f,
    letupan: Int = 0,
    melayang: Boolean = true,
) {
    val colors = LarisTheme.colors
    val kurangiGerak = rememberKurangiGerak()
    val layang = rememberInfiniteTransition(label = "layang")
    val naik by layang.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(2500, easing = androidx.compose.animation.core.FastOutSlowInEasing), RepeatMode.Reverse),
        label = "naik",
    )
    val letup = remember { Animatable(1f) }
    val putar = remember { Animatable(0f) }
    LaunchedEffect(letupan) {
        if (letupan > 0 && !kurangiGerak) {
            kotlinx.coroutines.coroutineScope {
                launch { letup.animateTo(1f, keyframes { durationMillis = 550; 0.92f at 165; 1.05f at 385 }) }
                putar.animateTo(0f, keyframes { durationMillis = 550; -4f at 165; 2f at 385 })
            }
        }
    }
    val bentuk = RoundedCornerShape(24.dp)
    Column(
        modifier
            .width(lebar)
            .graphicsLayer {
                rotationZ = miring + putar.value
                translationY = if (melayang && !kurangiGerak) -7.dp.toPx() * naik else 0f
                scaleX = letup.value
                scaleY = letup.value
            }
            .drawBehind {
                drawRoundRect(colors.kartuPijakan, topLeft = Offset(1.dp.toPx(), 5.dp.toPx()), size = size.copy(width = size.width - 2.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(24.dp.toPx()))
            }
            .dropShadow(bentuk, Shadow(radius = 26.dp, spread = (-16).dp, offset = DpOffset(0.dp, 18.dp), color = colors.kartuBayangan))
            .clip(bentuk)
            .background(Brush.verticalGradient(listOf(colors.kartuAtas, colors.kartuBawah)))
            .innerShadow(bentuk, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = colors.kartuKilau))
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 13.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Box {
            PanggungPratinjau(isi.warna, isi.foto, tinggiPanggung, ukuranKotak)
            if (isi.kategori != null) {
                Row(
                    Modifier
                        .padding(5.dp)
                        .height(22.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.85f))
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(isi.warna.campur(-0.25f)))
                    Text(isi.kategori, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold), color = Tinta, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            isi.nama.ifBlank { "Nama produk" },
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp, lineHeight = 16.sp),
            color = if (isi.nama.isBlank()) colors.ink3 else colors.ink,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Memantul(isi.harga) {
            Text(
                isi.harga?.takeIf { it > 0 }?.let(::formatRupiah) ?: "Rp –",
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        Memantul(isi.stok) {
            Text(
                isi.stok,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                color = if (isi.stokRendah) colors.danger else colors.ink3,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

/** Isi membesar 12% sebentar setiap [kunci] berubah (".pf-bump"). */
@Composable
private fun Memantul(kunci: Any?, isi: @Composable () -> Unit) {
    val kurangiGerak = rememberKurangiGerak()
    val skala = remember { Animatable(1f) }
    var pertama by remember { mutableStateOf(true) }
    LaunchedEffect(kunci) {
        if (pertama) {
            pertama = false
        } else if (!kurangiGerak) {
            skala.animateTo(1f, keyframes { durationMillis = 350; 1.12f at 140 using LarisPegas })
        }
    }
    Box(Modifier.graphicsLayer { scaleX = skala.value; scaleY = skala.value; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f) }) { isi() }
}

@Composable
private fun PanggungPratinjau(warna: Color, foto: Any?, tinggi: Dp, ukuranKotak: Dp) {
    val bentuk = RoundedCornerShape(18.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .height(tinggi)
            .clip(bentuk)
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        listOf(warna.campur(0.6f), warna.campur(-0.06f)),
                        center = Offset(size.width / 2, size.height * 0.18f),
                        radius = size.width * 0.9f,
                    ),
                )
                drawOval(
                    Color.White.copy(alpha = 0.28f),
                    topLeft = Offset(-size.width * 0.3f, size.height * 0.62f),
                    size = androidx.compose.ui.geometry.Size(size.width * 1.6f, size.height),
                )
            }
            .innerShadow(bentuk, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.5.dp), color = Color.White.copy(alpha = 0.7f))),
        contentAlignment = Alignment.Center,
    ) {
        if (foto != null) {
            AsyncImage(model = foto, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            KotakIsometrik(warna, ukuran = ukuranKotak)
        }
    }
}

// =====================================================================
// Kolom isian besar di kartu form (".jb-card .ctl").
// =====================================================================

@Composable
internal fun KolomForm(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    labelEkstra: (@Composable () -> Unit)? = null,
    placeholder: String = "",
    awalan: String? = null,
    error: String? = null,
    hint: AnnotatedString? = null,
    hintKonten: (@Composable () -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    akhiran: (@Composable () -> Unit)? = null,
) {
    val colors = LarisTheme.colors
    var fokus by remember { mutableStateOf(false) }
    val bentuk = RoundedCornerShape(19.dp)
    val gaya = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.ink)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold), modifier = Modifier.weight(1f, fill = false))
            labelEkstra?.invoke()
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = gaya,
            cursorBrush = SolidColor(colors.ink),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .onFocusChanged { fokus = it.isFocused }
                .focusRing(fokus || error != null, if (error != null) colors.dangerSoft else colors.accent, cornerRadius = 19.dp)
                .background(colors.paper, bentuk)
                .then(
                    when {
                        error != null -> Modifier.border(2.dp, colors.danger, bentuk)
                        fokus -> Modifier.border(2.dp, colors.ink, bentuk)
                        else -> Modifier
                    },
                ),
            decorationBox = { isian ->
                Row(Modifier.padding(start = 18.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (awalan != null) {
                        Text(awalan, style = gaya.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold), color = colors.ink3, modifier = Modifier.padding(end = 10.dp))
                    }
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty()) Text(placeholder, style = gaya.copy(fontWeight = FontWeight.SemiBold), color = colors.ink3, maxLines = 1)
                        isian()
                    }
                    akhiran?.invoke()
                }
            },
        )
        when {
            error != null -> FieldError(error)
            hintKonten != null -> hintKonten()
            hint != null -> Text(hint, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.ink3)
        }
    }
}

/** Label kecil "opsional" abu-abu di samping judul kolom. */
@Composable
internal fun LabelOpsional() {
    val colors = LarisTheme.colors
    Text(
        "opsional",
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.ExtraBold),
        color = colors.ink3,
        modifier = Modifier
            .padding(start = 6.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(colors.track)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

/** Satuan + tombol - / + timbul di ujung kolom stok (".pf-qk"). */
@Composable
internal fun AkhiranStok(satuan: String, onKurang: () -> Unit, onTambah: () -> Unit) {
    val colors = LarisTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(satuan, style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold), color = colors.ink3, modifier = Modifier.padding(end = 8.dp))
        val bentuk = RoundedCornerShape(15.dp)
        Row(
            Modifier
                .clip(bentuk)
                .background(colors.track)
                .innerShadow(bentuk, Shadow(radius = 4.dp, offset = DpOffset(0.dp, 2.dp), color = Tinta.copy(alpha = 0.1f)))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            TombolKecil3D(LarisIcons.Minus, "Kurangi", onKurang)
            TombolKecil3D(LarisIcons.Plus, "Tambah", onTambah)
        }
    }
}

@Composable
private fun TombolKecil3D(ikon: ImageVector, deskripsi: String, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    val bentuk = RoundedCornerShape(11.dp)
    Box(
        Modifier
            .size(36.dp, 34.dp)
            .drawBehind { drawRoundRect(colors.kartuPijakan, topLeft = Offset(0f, 2.dp.toPx()), size = size, cornerRadius = androidx.compose.ui.geometry.CornerRadius(11.dp.toPx())) }
            .clip(bentuk)
            .background(Brush.verticalGradient(listOf(colors.kartuAtas, colors.kartuBawah)))
            .clickable(role = Role.Button, onClickLabel = deskripsi, onClick = onClick)
            .semantics { contentDescription = deskripsi },
        contentAlignment = Alignment.Center,
    ) {
        Icon(ikon, null, Modifier.size(15.dp), tint = colors.ink)
    }
}

// =====================================================================
// Grafik kecil: modal vs jual (".pfm") dan stok vs minimum (".pfg").
// =====================================================================

@Composable
internal fun GrafikHarga(beliTeks: String, jualTeks: String, satuan: String) {
    val colors = LarisTheme.colors
    val beli = beliTeks.toNumberOrNull() ?: 0.0
    val jual = jualTeks.toNumberOrNull() ?: 0.0
    val maks = maxOf(beli, jual, 1.0)
    val keadaan = when {
        beli <= 0 || jual <= 0 -> 0
        jual < beli -> -1
        else -> 1
    }
    val gerak = tween<Float>(450, easing = LarisEase)
    val lebarBeli by animateFloatAsState((beli / maks).toFloat(), gerak, label = "beli")
    val lebarJual by animateFloatAsState((jual / maks).toFloat(), gerak, label = "jual")
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(colors.paper).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BarisBatang("Modal", lebarBeli, colors.ink3, if (beli > 0) formatRupiah(beli) else "–", penanda = null)
        BarisBatang(
            "Jual", lebarJual,
            when (keadaan) {
                1 -> colors.accent
                -1 -> colors.danger
                else -> colors.ink3
            },
            if (jual > 0) formatRupiah(jual) else "–",
            penanda = if (keadaan != 0) lebarBeli else null,
            bergaris = keadaan == 1,
        )
        CatatanUntung(beli, jual, satuan)
    }
}

@Composable
private fun BarisBatang(label: String, lebar: Float, warna: Color, nilai: String, penanda: Float?, bergaris: Boolean = false) {
    val colors = LarisTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold), color = colors.ink3, modifier = Modifier.width(46.dp))
        BoxWithConstraints(Modifier.weight(1f).height(12.dp)) {
            Box(Modifier.fillMaxSize().clip(RoundedCornerShape(6.dp)).background(colors.track))
            Box(
                Modifier
                    .width(maxWidth * lebar.coerceIn(0f, 1f))
                    .fillMaxSize()
                    .clip(RoundedCornerShape(6.dp))
                    .background(warna)
                    .then(if (bergaris) Modifier.border(1.5.dp, Tinta.copy(alpha = 0.25f), RoundedCornerShape(6.dp)) else Modifier),
            )
            if (penanda != null) {
                Box(Modifier.offset(x = maxWidth * penanda - 1.dp, y = (-4).dp).width(2.dp).height(20.dp).clip(RoundedCornerShape(1.dp)).background(colors.ink))
            }
        }
        Text(nilai, style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold), modifier = Modifier.width(78.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
}

@Composable
private fun CatatanUntung(beli: Double, jual: Double, satuan: String) {
    val colors = LarisTheme.colors
    val untung = jual - beli
    val (ikon, warna, teks) = when {
        beli <= 0 || jual <= 0 -> Triple(LarisIcons.Trend, colors.ink2, androidx.compose.ui.text.buildAnnotatedString { append("Isi harga beli dan jual untuk melihat untung per satuan.") })
        untung < 0 -> Triple(LarisIcons.Alert, colors.danger, androidx.compose.ui.text.buildAnnotatedString {
            append("Rugi ")
            pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.ExtraBold)); append(formatRupiah(-untung)); pop()
            append(" per $satuan. Harga jual di bawah harga beli.")
        })
        else -> Triple(LarisIcons.Trend, colors.onSage, androidx.compose.ui.text.buildAnnotatedString {
            append("Untung ")
            pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.ExtraBold, color = colors.ink)); append(formatRupiah(untung)); pop()
            append(" per $satuan · margin ")
            pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.ExtraBold, color = colors.ink)); append("${Math.round(untung / beli * 100)}%"); pop()
        })
    }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.card).padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(ikon, null, Modifier.size(17.dp), tint = warna)
        Text(teks, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = warna)
    }
}

@Composable
internal fun GrafikStok(stokTeks: String, minimumTeks: String, satuan: String) {
    val colors = LarisTheme.colors
    val stok = stokTeks.toNumberOrNull()
    val minimum = minimumTeks.toNumberOrNull() ?: 0.0
    val puncak = maxOf(stok ?: 0.0, minimum * 3, 10.0)
    val keadaan = when {
        stok == null -> 0
        stok <= 0 -> -2
        stok <= minimum -> -1
        else -> 1
    }
    val gerak = tween<Float>(450, easing = LarisEase)
    val isi by animateFloatAsState(((stok ?: 0.0) / puncak).toFloat().coerceIn(0f, 1f), gerak, label = "stok")
    val tanda by animateFloatAsState((minimum / puncak).toFloat().coerceIn(0f, 1f), gerak, label = "min")
    val teks = when (keadaan) {
        0 -> "Isi stok untuk melihat posisinya terhadap stok minimum."
        -2 -> "Stok kosong. Produk tampil habis dan tidak bisa dijual."
        -1 -> "Langsung masuk alert stok menipis (minimum ${formatQuantity(minimum)} $satuan)."
        else -> "Aman, ${formatQuantity(Math.round(((stok ?: 0.0) - minimum) * 100) / 100.0)} $satuan di atas stok minimum."
    }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(colors.paper).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 14.dp).height(14.dp)) {
            Box(Modifier.fillMaxSize().clip(RoundedCornerShape(7.dp)).background(colors.track))
            Box(
                Modifier
                    .width(maxWidth * isi)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(7.dp))
                    .background(
                        when (keadaan) {
                            -2 -> colors.danger
                            -1 -> Color(0xFFF2C76B)
                            else -> colors.sage
                        },
                    )
                    .border(1.5.dp, Tinta.copy(alpha = 0.2f), RoundedCornerShape(7.dp)),
            )
            Box(Modifier.offset(x = maxWidth * tanda - 1.5.dp, y = (-5).dp).width(3.dp).height(24.dp).clip(RoundedCornerShape(2.dp)).background(colors.ink))
            Text(
                "MIN",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp),
                color = colors.ink2,
                modifier = Modifier.offset(x = maxWidth * tanda - 9.dp, y = (-20).dp),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val warna = if (keadaan < 0) colors.danger else colors.ink2
            Icon(if (keadaan == 1) LarisIcons.Check else LarisIcons.Alert, null, Modifier.padding(top = 1.dp).size(15.dp), tint = if (keadaan == 1) colors.onSage else warna)
            Text(teks, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, lineHeight = 18.sp), color = warna)
        }
    }
}

// =====================================================================
// Foto produk (".uploader.pf-up").
// =====================================================================

@Composable
internal fun UnggahFoto(model: Any?, onPilih: () -> Unit, onHapus: () -> Unit, error: String?) {
    val colors = LarisTheme.colors
    val bentuk = RoundedCornerShape(20.dp)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Foto produk", style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold))
            LabelOpsional()
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(bentuk)
                .background(colors.card)
                .then(if (error != null) Modifier.border(2.dp, colors.danger, bentuk) else Modifier.border(2.dp, colors.dropBorder, bentuk))
                .then(if (model == null) Modifier.clickable(onClickLabel = "Unggah foto produk", onClick = onPilih) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            if (model == null) {
                // Garis miring bergantian (repeating-linear-gradient 135 derajat).
                Canvas(Modifier.fillMaxSize()) {
                    val jarak = 28.dp.toPx()
                    val tebal = 14.dp.toPx()
                    var x = -size.height
                    while (x < size.width) {
                        drawLine(colors.paper, Offset(x, size.height), Offset(x + size.height, 0f), strokeWidth = tebal)
                        x += jarak
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(colors.primary), contentAlignment = Alignment.Center) {
                        Icon(LarisIcons.Camera, null, Modifier.size(24.dp), tint = colors.primaryIcon)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Unggah foto produk", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
                    Text("JPG atau PNG, maksimal 2 MB", style = MaterialTheme.typography.bodySmall, color = colors.ink3)
                }
            } else {
                AsyncImage(model = model, contentDescription = "Foto produk", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                Row(Modifier.align(Alignment.BottomEnd).padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TombolFoto(LarisIcons.Image, "Ganti foto", onPilih)
                    TombolFoto(LarisIcons.Trash, null, onHapus)
                }
            }
        }
        when {
            error != null -> FieldError(error)
            else -> Text("Tanpa foto, kartu produk memakai kotak berwarna kategori.", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = colors.ink3)
        }
    }
}

@Composable
private fun TombolFoto(ikon: ImageVector, teks: String?, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    Row(
        Modifier
            .height(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.card)
            .clickable(onClickLabel = teks ?: "Hapus foto", onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(ikon, if (teks == null) "Hapus foto" else null, Modifier.size(16.dp), tint = colors.ink)
        if (teks != null) Text(teks, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold))
    }
}

// =====================================================================
// Ringkasan (langkah 6).
// =====================================================================

internal data class BarisRingkasan(val langkah: Int, val ikon: ImageVector, val label: String, val utama: String, val keterangan: String)

@Composable
internal fun Ringkasan(baris: List<BarisRingkasan>, berubah: Set<Int>, modeUbah: Boolean, onPilih: (Int) -> Unit) {
    val colors = LarisTheme.colors
    val kurangiGerak = rememberKurangiGerak()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        baris.forEachIndexed { i, b ->
            val muncul = remember { Animatable(if (kurangiGerak) 1f else 0f) }
            LaunchedEffect(Unit) { if (!kurangiGerak) muncul.animateTo(1f, tween(450, delayMillis = i * 50, easing = LarisEase)) }
            val diubah = b.langkah in berubah
            val bentuk = RoundedCornerShape(20.dp)
            Row(
                Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = muncul.value
                        translationY = 10.dp.toPx() * (1 - muncul.value)
                    }
                    .clip(bentuk)
                    .background(colors.paper)
                    .then(if (diubah) Modifier.border(2.dp, colors.ink, bentuk) else Modifier)
                    .clickable(role = Role.Button, onClickLabel = "Ubah ${b.label}") { onPilih(b.langkah) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(colors.card)
                        .innerShadow(RoundedCornerShape(13.dp), Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-2).dp), color = colors.line)),
                    contentAlignment = Alignment.Center,
                ) { Icon(b.ikon, null, Modifier.size(18.dp), tint = colors.ink) }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(b.label.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, letterSpacing = 0.9.sp), color = colors.ink3)
                        if (diubah) {
                            Text(
                                "diubah",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                color = Tinta,
                                modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(colors.accent).padding(horizontal = 6.dp, vertical = 1.dp),
                            )
                        }
                    }
                    Text(b.utama, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp, fontWeight = FontWeight.ExtraBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(b.keterangan, style = MaterialTheme.typography.bodySmall, color = colors.ink3, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(LarisIcons.Edit, null, Modifier.size(15.dp), tint = colors.ink3)
            }
        }
        Text(
            if (modeUbah) "Ketuk bagian mana pun untuk mengubahnya, lalu geser tombol di bawah untuk menyimpan." else "Ketuk bagian mana pun kalau ada yang mau dibenahi.",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = colors.ink3,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        )
    }
}

// =====================================================================
// Percikan konfeti di layar sukses (".pf-spark").
// =====================================================================

private val ARAH_PERCIKAN = listOf(-120 to -80, 110 to -96, -140 to 10, 138 to -14, -70 to -130, 64 to -140, -100 to 70, 104 to 64)

@Composable
internal fun Percikan(modifier: Modifier = Modifier) {
    val kurangiGerak = rememberKurangiGerak()
    if (kurangiGerak) return
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(950)
        t.animateTo(1f, tween(800, easing = LarisEase))
    }
    val colors = LarisTheme.colors
    Box(modifier) {
        ARAH_PERCIKAN.forEachIndexed { i, (x, y) ->
            val p = t.value
            val nampak = when {
                p <= 0f || p >= 1f -> 0f
                p < 0.3f -> p / 0.3f
                else -> 1f - (p - 0.3f) / 0.7f
            }
            val genap = i % 2 == 1
            Box(
                Modifier
                    .offset(x = (x * p).dp - (if (genap) 4 else 6).dp, y = (y * p).dp - (if (genap) 4 else 6).dp)
                    .graphicsLayer {
                        alpha = nampak
                        val s = 0.3f + 0.7f * p
                        scaleX = s
                        scaleY = s
                        rotationZ = 45f
                    }
                    .size(if (genap) 8.dp else 12.dp)
                    .clip(if (genap) CircleShape else RoundedCornerShape(3.dp))
                    .background(if (genap) colors.sage else colors.accent)
                    .then(if (genap) Modifier else Modifier.border(2.dp, Tinta, RoundedCornerShape(3.dp))),
            )
        }
    }
}

/** Papan rak di bawah kartu pada layar sukses (".plank"). */
@Composable
internal fun PapanRak(modifier: Modifier = Modifier) {
    val gelap = LocalDarkTheme.current
    Box(
        modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (gelap) Color(0xFF3A3A41) else Color.White)
            .border(2.dp, Tinta, RoundedCornerShape(4.dp)),
    )
}
