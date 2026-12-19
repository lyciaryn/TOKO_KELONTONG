package com.example.toko_kelontong.ui.home

import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.draw.innerShadow
import com.example.toko_kelontong.ui.theme.Elevation
import com.example.toko_kelontong.ui.theme.tepiCahaya
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.data.model.StatusToko
import com.example.toko_kelontong.ui.account.LoncengNotifikasi
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.InitialAvatar
import com.example.toko_kelontong.ui.components.SkeletonBlock
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.components.screenContentPadding
import com.example.toko_kelontong.ui.theme.FavrDimens
import com.example.toko_kelontong.ui.theme.FavrIcons
import com.example.toko_kelontong.ui.theme.FavrTheme
import com.example.toko_kelontong.ui.theme.kaca
import com.example.toko_kelontong.ui.theme.softShadow
import java.util.Calendar

/* Potongan tampilan yang dipakai Beranda pemilik dan kasir. Nama kelas CSS di prototype ditulis di KDoc. */

/** Teks di atas kartu gelap ".hero-card" (latarnya FavrTheme.colors.hero). */
internal val HeroPaper = Color(0xFFF6F5FA)

/** ".eyebrow": huruf kapital kecil berjarak, mis. "SELAMAT PAGI,". */
@Composable
fun Eyebrow(text: String, color: Color = FavrTheme.colors.ink3) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, letterSpacing = 0.09.em),
        color = color,
    )
}

/** ".appbar.big" Beranda: sapaan + nama depan; di kanan lonceng notifikasi dan avatar (membuka tab Akun). */
@Composable
fun HomeHeader(nama: String?, belumDibaca: Int, onOpenNotifikasi: () -> Unit, onAvatarClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = FavrDimens.screenPadding, end = FavrDimens.screenPadding, top = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Eyebrow(HomeMath.greeting(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) + ",")
            Text(HomeMath.firstName(nama), style = MaterialTheme.typography.headlineLarge, maxLines = 1)
        }
        LoncengNotifikasi(belumDibaca, onOpenNotifikasi)
        InitialAvatar(
            nama = nama.orEmpty(),
            toneKey = 2,
            size = 44.dp,
            modifier = Modifier
                .clip(MaterialTheme.shapes.medium)
                .clickable(onClickLabel = "Buka Akun", onClick = onAvatarClick),
        )
    }
}

/** ".dateline": tanggal hari ini di atas kartu gelap. */
@Composable
fun DateLine(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = FavrTheme.colors.ink2,
        modifier = Modifier.padding(bottom = FavrDimens.sectionSpacing),
    )
}

/**
 * ".spill": status toko di bawah tanggal. Hijau saat buka; putih dengan titik merah saat tutup.
 * Kalau [onClick] diisi (pemilik), pil bisa diketuk untuk membuka Jam operasional.
 */
@Composable
fun StorePill(status: StatusToko, onClick: (() -> Unit)? = null) {
    val colors = FavrTheme.colors
    val latar = if (status.buka) colors.sage else colors.card
    val isi = if (status.buka) colors.onSage else colors.ink
    val bentuk = RoundedCornerShape(10.dp)
    Surface(
        modifier = Modifier
            .padding(bottom = FavrDimens.sectionSpacing)
            .then(if (status.buka) Modifier.tepiCahaya(bentuk) else Modifier.kaca(bentuk))
            .clip(bentuk)
            .then(if (onClick != null) Modifier.clickable(onClickLabel = "Atur jam operasional", onClick = onClick) else Modifier),
        shape = bentuk,
        color = if (status.buka) latar else Color.Transparent,
        contentColor = isi,
    ) {
        Row(
            Modifier.height(30.dp).padding(start = 11.dp, end = if (onClick != null) 6.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Box(Modifier.size(7.dp).background(if (status.buka) isi else colors.danger, CircleShape))
            Text(status.keterangan, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp))
            if (onClick != null) {
                Icon(
                    FavrIcons.ChevR,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = isi.copy(alpha = 0.6f),
                )
            }
        }
    }
}

/**
 * ".hero-card": kartu gelap berisi angka besar. [extra] untuk baris di bawah angka
 * (pita persen pemilik), [stats] untuk dua kolom di bawah garis.
 */
@Composable
fun HeroCard(
    label: String,
    amount: String,
    stats: List<Pair<String, String>>,
    extra: @Composable () -> Unit = {},
    /** Baris angka kedua (kasir: rata-rata per transaksi dan per hari). */
    moreStats: List<Pair<String, String>> = emptyList(),
    /** true = [stats] tampil sebagai kotak-kotak kecil (".cl-sys" di Tutup kas), tanpa garis pemisah. */
    statsBerkotak: Boolean = false,
) {
    val lime = FavrTheme.colors.accent
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            // Kartu omzet tetap padat (bukan kaca) supaya angka besar selalu kontras.
            .softShadow(shape, Elevation.Floating)
            .clip(shape)
            .background(FavrTheme.colors.hero)
            .drawBehind {
                // Lingkaran-lingkaran tipis di pojok kanan atas, lalu titik lime dengan cincin samar.
                val center = Offset(size.width - 40.dp.toPx(), 30.dp.toPx())
                var radius = 16.dp.toPx()
                while (radius <= 100.dp.toPx()) {
                    drawCircle(lime.copy(alpha = 0.16f), radius, center, style = Stroke(1.5.dp.toPx()))
                    radius += 16.dp.toPx()
                }
                val dot = Offset(size.width - 29.dp.toPx(), 29.dp.toPx())
                drawCircle(lime.copy(alpha = 0.18f), 13.dp.toPx(), dot)
                drawCircle(lime, 7.dp.toPx(), dot)
            }
            .innerShadow(shape, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = Color.White.copy(alpha = 0.08f)))
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Eyebrow(label, color = HeroPaper.copy(alpha = 0.6f))
        Text(
            amount,
            color = HeroPaper,
            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 38.sp, lineHeight = 42.sp, letterSpacing = (-0.03).em),
            modifier = Modifier.padding(top = 6.dp),
        )
        extra()
        if (statsBerkotak) {
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                stats.forEach { (title, value) ->
                    Column(
                        Modifier
                            .weight(1f)
                            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Text(title, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold), color = HeroPaper.copy(alpha = 0.65f))
                        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold), color = HeroPaper)
                    }
                }
            }
            return@Column
        }
        HorizontalDivider(Modifier.padding(top = 14.dp), color = HeroPaper.copy(alpha = 0.12f))
        HeroStats(stats)
        if (moreStats.isNotEmpty()) {
            HorizontalDivider(Modifier.padding(top = 10.dp), color = HeroPaper.copy(alpha = 0.12f))
            HeroStats(moreStats)
        }
    }
}

@Composable
private fun HeroStats(stats: List<Pair<String, String>>) {
    Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        stats.forEach { (title, value) ->
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp), color = HeroPaper.copy(alpha = 0.6f))
                Text(value, style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp), color = HeroPaper)
            }
        }
    }
}

/**
 * ".delta" + teks pembanding: "▲ 12% dibanding kemarin di jam yang sama".
 * Kalau periode pembanding belum ada penjualan ([percent] null), hanya teks keterangan yang tampil.
 */
@Composable
fun DeltaLine(percent: Int?, pembanding: String) {
    val colors = FavrTheme.colors
    if (percent == null) {
        Text(
            "Belum ada data pembanding ($pembanding)",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
            color = HeroPaper.copy(alpha = 0.6f),
        )
        return
    }
    val down = percent < 0
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            shape = RoundedCornerShape(7.dp),
            color = if (down) colors.dangerSoft else colors.accent,
            contentColor = if (down) colors.danger else colors.onAccent,
        ) {
            Text(
                "${if (down) "▼" else "▲"} ${kotlin.math.abs(percent)}%",
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
        Text(
            "dibanding $pembanding",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
            color = HeroPaper.copy(alpha = 0.6f),
        )
    }
}

/** Satu ".tile": angka besar di atas label kecil, latar pastel. */
@Composable
fun RowScope.StatTile(value: String, label: String, color: Color, onClick: (() -> Unit)? = null) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(20.dp))
            .background(color)
            .tepiCahaya(RoundedCornerShape(20.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        val ink = FavrTheme.colors.onAccent
        Text(value, style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp), color = ink)
        Text(label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp), color = ink.copy(alpha = 0.75f))
    }
}

/** Satu tombol ".quick": ikon di kotak kecil + label di bawahnya. */
@Composable
fun RowScope.QuickAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    val colors = FavrTheme.colors
    val shape = RoundedCornerShape(20.dp)
    Surface(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .kaca(shape),
        shape = shape,
        color = Color.Transparent,
        contentColor = colors.ink,
    ) {
        Column(
            Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Box(
                Modifier
                    .size(38.dp)
                    .background(colors.paper, RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(19.dp))
            }
            // Empat tombol sejajar terlalu sempit untuk "Tambah produk", jadi label boleh dua baris.
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                textAlign = TextAlign.Center,
                minLines = 2,
                maxLines = 2,
            )
        }
    }
}

/** ".sec-h": judul bagian huruf kapital, dengan tombol kecil di kanan. */
@Composable
fun SectionHeader(title: String, trailing: @Composable () -> Unit = {}) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 2.dp, end = 2.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 0.07.em),
            color = FavrTheme.colors.ink3,
            modifier = Modifier.weight(1f),
        )
        trailing()
    }
}

/** Kerangka abu-abu selama data pertama dimuat (pengganti ".skDash"). */
@Composable
fun HomeSkeleton() {
    val color = rememberSkeletonColor()
    Column(
        Modifier.padding(screenContentPadding()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SkeletonBlock(color, Modifier.fillMaxWidth(0.6f).height(14.dp))
        SkeletonBlock(color, Modifier.fillMaxWidth().height(190.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { SkeletonBlock(color, Modifier.weight(1f).height(72.dp)) }
        }
        SkeletonBlock(color, Modifier.fillMaxWidth().height(220.dp))
    }
}

/** Kolom isi Beranda: jarak antarbagian 14dp seperti ".stack". */
@Composable
fun HomeStack(content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
}

/**
 * Kerangka bersama Beranda: header, lalu skeleton / error / isi sesuai [state].
 * Isi bisa ditarik ke bawah untuk menyegarkan data. [content] menerima data dan
 * ScrollState (dipakai pemilik untuk menggulir ke kartu "Stok menipis").
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> HomeLayout(
    nama: String?,
    state: UiState<T>,
    isRefreshing: Boolean,
    belumDibaca: Int,
    onOpenNotifikasi: () -> Unit,
    onAvatarClick: () -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    content: @Composable ColumnScope.(data: T, scroll: ScrollState) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        HomeHeader(nama, belumDibaca, onOpenNotifikasi, onAvatarClick)
        when (state) {
            UiState.Loading -> HomeSkeleton()
            UiState.Empty -> EmptyState(FavrIcons.Home, "Belum ada data", "Ringkasan akan tampil di sini.")
            is UiState.Error -> ErrorState(state.message, onRetry)
            is UiState.Success -> {
                val scroll = rememberScrollState()
                PullToRefreshBox(isRefreshing = isRefreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scroll)
                            .padding(screenContentPadding(top = 2.dp)),
                        verticalArrangement = Arrangement.spacedBy(FavrDimens.groupSpacing),
                    ) {
                        content(state.data, scroll)
                    }
                }
            }
        }
    }
}
