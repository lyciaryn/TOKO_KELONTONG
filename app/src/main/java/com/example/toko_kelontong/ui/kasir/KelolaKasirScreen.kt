package com.example.toko_kelontong.ui.kasir

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.Kasir
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.ListCard
import com.example.toko_kelontong.ui.components.PillTone
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.SearchField
import com.example.toko_kelontong.ui.components.SkeletonList
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.components.StatusPill
import com.example.toko_kelontong.ui.components.Thumbnail
import com.example.toko_kelontong.ui.components.screenContentPadding
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme

@Composable
fun KelolaKasirScreen(
    viewModel: KelolaKasirViewModel,
    onBack: () -> Unit,
    onTambah: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val jumlah = (state.daftar as? UiState.Success)?.data?.size

    ScreenLayout(
        title = "Kelola Kasir",
        subtitle = jumlah?.let { "$it kasir" },
        onBack = onBack,
        actions = { SquareIconButton(Icons.Outlined.PersonAdd, "Tambah kasir", onTambah) },
    ) {
        SearchField(
            value = state.cari,
            onValueChange = viewModel::ubahCari,
            placeholder = "Cari nama atau email",
            modifier = Modifier.padding(horizontal = LarisDimens.screenPadding),
        )
        state.pesan?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodySmall,
                color = LarisTheme.colors.ink3,
                modifier = Modifier.padding(horizontal = LarisDimens.screenPadding, vertical = 8.dp),
            )
        }
        when (val daftar = state.daftar) {
            UiState.Loading -> SkeletonList()
            UiState.Empty -> EmptyState(
                icon = Icons.Outlined.PersonSearch,
                title = if (state.cari.isBlank()) "Belum ada kasir" else "Kasir tidak ditemukan",
                message = if (state.cari.isBlank()) {
                    "Akun kasir yang kamu tambahkan akan tampil di sini."
                } else {
                    "Tidak ada kasir dengan nama atau email \"${state.cari}\"."
                },
            )
            is UiState.Error -> ErrorState(daftar.message, viewModel::muat)
            is UiState.Success -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = screenContentPadding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
            ) {
                items(daftar.data, key = { it.idPengguna }) { kasir ->
                    BarisKasir(
                        kasir = kasir,
                        sedangDiproses = kasir.idPengguna in state.sedangDiproses,
                        onUbahStatus = { aktif -> viewModel.ubahStatus(kasir, aktif) },
                        onUbah = { viewModel.bukaUbah(kasir) },
                        onResetPassword = { viewModel.bukaResetPassword(kasir) },
                        onHapus = { viewModel.bukaHapus(kasir) },
                    )
                }
            }
        }
    }

    // Dialog digambar di atas layar kalau ada yang sedang terbuka.
    state.dialog?.let { dialog ->
        DialogKasirView(
            dialog = dialog,
            menyimpan = state.dialogMenyimpan,
            errorUmum = state.dialogError,
            onIsiUbah = viewModel::isiUbah,
            onIsiResetPassword = viewModel::isiResetPassword,
            onKonfirmasi = viewModel::konfirmasiDialog,
            onBatal = viewModel::tutupDialog,
        )
    }
}

@Composable
private fun BarisKasir(
    kasir: Kasir,
    sedangDiproses: Boolean,
    onUbahStatus: (Boolean) -> Unit,
    onUbah: () -> Unit,
    onResetPassword: () -> Unit,
    onHapus: () -> Unit,
) {
    var menuTerbuka by remember { mutableStateOf(false) }

    ListCard {
        Thumbnail(fallbackIcon = Icons.Outlined.Badge, toneKey = kasir.idPengguna, size = 42.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(kasir.nama, style = MaterialTheme.typography.titleMedium)
            Text(kasir.email, style = MaterialTheme.typography.bodySmall, color = LarisTheme.colors.ink3)
            StatusPill(
                text = if (kasir.isAktif) "Aktif" else "Nonaktif",
                tone = if (kasir.isAktif) PillTone.Positive else PillTone.Critical,
            )
        }
        Switch(
            checked = kasir.isAktif,
            onCheckedChange = onUbahStatus,
            enabled = !sedangDiproses,
        )
        Box {
            IconButton(onClick = { menuTerbuka = true }) {
                Icon(Icons.Outlined.MoreVert, contentDescription = "Menu ${kasir.nama}")
            }
            DropdownMenu(expanded = menuTerbuka, onDismissRequest = { menuTerbuka = false }) {
                DropdownMenuItem(text = { Text("Ubah data") }, onClick = { menuTerbuka = false; onUbah() })
                DropdownMenuItem(text = { Text("Reset password") }, onClick = { menuTerbuka = false; onResetPassword() })
                DropdownMenuItem(
                    text = { Text("Hapus", color = MaterialTheme.colorScheme.error) },
                    onClick = { menuTerbuka = false; onHapus() },
                )
            }
        }
    }
}
