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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.QrCode
import androidx.compose.material.icons.outlined.RemoveShoppingCart
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.outlined.TrendingUp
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
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.components.screenContentPadding
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow

/** Label, ikon, dan warna kotak ikon untuk satu tipe notifikasi (seperti daftar NT di prototype). */
internal data class GayaTipe(val label: String, val ikon: ImageVector, val latar: Color, val isi: Color)

@Composable
internal fun gayaTipe(tipe: String): GayaTipe {
    val c = LarisTheme.colors
    return when (tipe) {
        "stok_menipis" -> GayaTipe("Stok menipis", Icons.Outlined.Inventory2, c.accent, c.onLime)
        "stok_habis" -> GayaTipe("Stok habis", Icons.Outlined.RemoveShoppingCart, c.dangerSoft, c.danger)
        "kedaluwarsa" -> GayaTipe("Kedaluwarsa", Icons.Outlined.EventBusy, c.accent, c.onLime)
        "transaksi_besar" -> GayaTipe("Transaksi besar", Icons.Outlined.TrendingUp, c.sage, c.onSage)
        "tutup_kas" -> GayaTipe("Tutup kas", Icons.Outlined.AccountBalanceWallet, c.mist, c.onAccent)
        "jam_operasional" -> GayaTipe("Jam operasional", Icons.Outlined.Schedule, c.mist, c.onAccent)
        "pembayaran" -> GayaTipe("Pembayaran", Icons.Outlined.QrCode, c.mist, c.onAccent)
        "keamanan" -> GayaTipe("Keamanan", Icons.Outlined.Lock, c.dangerSoft, c.danger)
        "akun_kasir" -> GayaTipe("Akun kasir", Icons.Outlined.Group, c.sage, c.onSage)
        "impor" -> GayaTipe("Impor data", Icons.Outlined.Description, c.mist, c.onAccent)
        "perubahan_harga" -> GayaTipe("Perubahan harga", Icons.Outlined.Sell, c.accent, c.onLime)
        // Tipe baru dari server yang belum dikenal aplikasi tetap tampil dengan ikon umum.
        else -> GayaTipe("Notifikasi", Icons.Outlined.Notifications, c.track, c.ink)
    }
}

/**
 * Layar Notifikasi sesuai prototype: filter Semua / Belum dibaca, tombol "Tandai semua dibaca",
 * lalu daftar dikelompokkan "Hari ini" dan "Sebelumnya". [onBuka] dipanggil setelah baris
 * ditandai dibaca, supaya navigasi bisa membuka layar yang berhubungan.
 */
@Composable
fun NotifikasiScreen(viewModel: NotifikasiViewModel, onBack: () -> Unit, onBuka: (Notifikasi) -> Unit) {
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
    ) {
        Box(Modifier.padding(horizontal = LarisDimens.screenPadding, vertical = 8.dp)) {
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
                    icon = Icons.Outlined.NotificationsNone,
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
    val colors = LarisTheme.colors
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
                        icon = Icons.Outlined.DoneAll,
                        enabled = !state.menandaiSemua,
                    )
                }
            }
        }

        kelompok.forEach { (judul, isi) ->
            item(key = "judul-$judul") {
                Row(Modifier.padding(top = 8.dp, bottom = 2.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(judul.uppercase(), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = colors.ink3)
                    Text("${isi.size}", style = MaterialTheme.typography.labelMedium, color = colors.ink3)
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
    val colors = LarisTheme.colors
    val gaya = gayaTipe(n.tipe)
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().softShadow(MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        color = colors.card,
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
                Box(Modifier.padding(top = 6.dp).size(9.dp).background(colors.ink, CircleShape))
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
