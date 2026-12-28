package com.example.toko_kelontong.ui.notifikasi

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.Notifikasi
import com.example.toko_kelontong.ui.common.CollectFormEvents
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.SegmentOption
import com.example.toko_kelontong.ui.components.SegmentedControl
import com.example.toko_kelontong.ui.components.SkeletonBlock
import com.example.toko_kelontong.ui.components.SmallButton
import com.example.toko_kelontong.ui.components.SmallButtonStyle
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.components.screenContentPadding
import com.example.toko_kelontong.ui.theme.FavrDimens
import com.example.toko_kelontong.ui.theme.FavrIcons
import com.example.toko_kelontong.ui.theme.FavrTheme
import com.example.toko_kelontong.ui.theme.kaca
import com.example.toko_kelontong.ui.theme.softShadow

/** Label, ikon, dan warna kotak ikon untuk satu tipe notifikasi (seperti daftar NT di prototype). */
internal data class GayaTipe(val label: String, val ikon: ImageVector, val latar: Color, val isi: Color)

@Composable
internal fun gayaTipe(tipe: String): GayaTipe {
    val c = FavrTheme.colors
    return when (tipe) {
        "stok_menipis" -> GayaTipe("Stok menipis", FavrIcons.Box, c.accent, c.onLime)
        "stok_habis" -> GayaTipe("Stok habis", FavrIcons.Box, c.dangerSoft, c.danger)
        "kedaluwarsa" -> GayaTipe("Kedaluwarsa", FavrIcons.Calendar, c.accent, c.onLime)
        "transaksi_besar" -> GayaTipe("Transaksi besar", FavrIcons.Trend, c.sage, c.onSage)
        "tutup_kas" -> GayaTipe("Tutup kas", FavrIcons.Wallet, c.mist, c.onAccent)
        "jam_operasional" -> GayaTipe("Jam operasional", FavrIcons.Clock, c.mist, c.onAccent)
        "pembayaran" -> GayaTipe("Pembayaran", FavrIcons.Qr, c.mist, c.onAccent)
        "keamanan" -> GayaTipe("Keamanan", FavrIcons.Lock, c.dangerSoft, c.danger)
        "akun_kasir" -> GayaTipe("Akun kasir", FavrIcons.Users, c.sage, c.onSage)
        "impor" -> GayaTipe("Impor data", FavrIcons.File, c.mist, c.onAccent)
        "perubahan_harga" -> GayaTipe("Perubahan harga", FavrIcons.Tag, c.accent, c.onLime)
        // Tipe baru dari server yang belum dikenal aplikasi tetap tampil dengan ikon umum.
        else -> GayaTipe("Notifikasi", FavrIcons.Bell, c.track, c.ink)
    }
}

/**
 * Layar Notifikasi sesuai prototype: filter Semua / Belum dibaca, tombol "Tandai semua dibaca",
 * lalu daftar dikelompokkan "Hari ini" dan "Sebelumnya". [onBuka] dipanggil setelah baris
 * ditandai dibaca, supaya navigasi bisa membuka layar yang berhubungan.
 */
@Composable
fun NotifikasiScreen(
    viewModel: NotifikasiViewModel,
    onBack: () -> Unit,
    onBuka: (Notifikasi) -> Unit,
    /** Roda gigi di kanan atas: buka Pengaturan (bagian Notifikasi). */
    onPengaturan: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectFormEvents(viewModel.events)

    ScreenLayout(
        title = "Notifikasi",
        subtitle = when {
            state.muat !is UiState.Success -> null
            state.belumDibaca > 0 -> "${state.belumDibaca} belum dibaca"
            else -> "Semua sudah dibaca"
        },
        onBack = onBack,
        actions = { SquareIconButton(FavrIcons.Gear, "Pengaturan notifikasi", onPengaturan) },
    ) {
        Box(Modifier.padding(horizontal = FavrDimens.screenPadding, vertical = 8.dp)) {
            SegmentedControl(
                options = listOf(
                    SegmentOption(FilterNotifikasi.Semua, "Semua"),
                    SegmentOption(
                        FilterNotifikasi.BelumDibaca,
                        if (state.belumDibaca > 0) "Belum dibaca (${state.belumDibaca})" else "Belum dibaca",
                    ),
                ),
                selected = state.filter,
                onSelect = viewModel::ubahFilter,
            )
        }

        when (val muat = state.muat) {
            UiState.Loading, UiState.Empty -> KerangkaMemuat()
            is UiState.Error -> ErrorState(muat.message, viewModel::muat)
            is UiState.Success -> if (state.daftar.isEmpty()) {
                EmptyState(
                    icon = FavrIcons.Bell,
                    title = if (state.filter == FilterNotifikasi.BelumDibaca) "Tidak ada yang belum dibaca" else "Belum ada notifikasi",
                    message = "Peristiwa penting seperti stok habis, transaksi besar, atau perubahan jam buka akan muncul di sini.",
                )
            } else {
                Daftar(state, viewModel, onBuka)
            }
        }
    }
}

@Composable
private fun Daftar(state: NotifikasiUiState, viewModel: NotifikasiViewModel, onBuka: (Notifikasi) -> Unit) {
    val colors = FavrTheme.colors
    val sekarang = System.currentTimeMillis()
    val kelompok = state.daftar.groupBy { WaktuNotifikasi.kelompok(WaktuNotifikasi.keMilidetik(it.dibuatPada), sekarang) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = screenContentPadding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (state.belumDibaca > 0) {
            item(key = "aksi") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${state.total} notifikasi",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.ink3,
                        modifier = Modifier.weight(1f),
                    )
                    SmallButton(
                        text = if (state.menandaiSemua) "Menandai…" else "Tandai semua dibaca",
                        onClick = viewModel::tandaiSemuaDibaca,
                        style = SmallButtonStyle.Outline,
                        icon = FavrIcons.Checks,
                        enabled = !state.menandaiSemua,
                    )
                }
            }
        }

        kelompok.forEach { (judul, isi) ->
            item(key = "judul-$judul") {
                // ".group-h": judul di kiri, jumlah di kanan.
                Row(
                    Modifier.fillMaxWidth().padding(start = 2.dp, end = 2.dp, top = 8.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(judul, style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold), color = colors.ink2)
                    Text("${isi.size}", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold), color = colors.ink3)
                }
            }
            items(isi, key = { it.idNotifikasi }) { n ->
                BarisNotifikasi(n, sekarang) {
                    viewModel.tandaiDibaca(n)
                    onBuka(n)
                }
            }
        }

        if (state.adaLagi) {
            item(key = "muat-lagi") {
                // Begitu baris ini terlihat, halaman berikutnya diambil.
                LaunchedEffect(state.halaman) { viewModel.muatLagi() }
                Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.ink, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

@Composable
private fun BarisNotifikasi(n: Notifikasi, sekarang: Long, onClick: () -> Unit) {
    val colors = FavrTheme.colors
    val gaya = gayaTipe(n.tipe)
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().kaca(MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        color = Color.Transparent,
    ) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.size(40.dp).background(gaya.latar.copy(alpha = if (n.dibaca) 0.6f else 1f), MaterialTheme.shapes.small),
                contentAlignment = Alignment.Center,
            ) {
                Icon(gaya.ikon, contentDescription = gaya.label, tint = gaya.isi, modifier = Modifier.size(20.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    n.judul,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = if (n.dibaca) FontWeight.SemiBold else FontWeight.ExtraBold),
                    color = colors.ink,
                )
                Text(n.pesan, style = MaterialTheme.typography.bodySmall, color = colors.ink2)
                Text(
                    listOf(gaya.label, WaktuNotifikasi.relatif(WaktuNotifikasi.keMilidetik(n.dibuatPada), sekarang))
                        .filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.ink3,
                )
            }
            if (!n.dibaca) {
                // ".ndot": titik hitam bercincin lime.
                Box(
                    Modifier.padding(top = 3.dp).size(15.dp).background(colors.accent, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Box(Modifier.size(9.dp).background(colors.primary, CircleShape)) }
            }
        }
    }
}

@Composable
private fun KerangkaMemuat() {
    val warna = rememberSkeletonColor()
    Column(Modifier.padding(screenContentPadding(top = 4.dp)), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(5) { SkeletonBlock(warna, Modifier.fillMaxWidth().height(86.dp)) }
    }
}
