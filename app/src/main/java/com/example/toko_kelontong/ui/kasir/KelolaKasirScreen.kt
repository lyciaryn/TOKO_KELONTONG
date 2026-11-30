package com.example.toko_kelontong.ui.kasir

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.Kasir
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.InfoBox
import com.example.toko_kelontong.ui.components.InitialAvatar
import com.example.toko_kelontong.ui.components.ListCard
import com.example.toko_kelontong.ui.components.MenuGroup
import com.example.toko_kelontong.ui.components.MenuRow
import com.example.toko_kelontong.ui.components.PillTone
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.SearchField
import com.example.toko_kelontong.ui.components.SkeletonList
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.components.StatusPill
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
    val daftar = (state.daftar as? UiState.Success)?.data

    ScreenLayout(
        title = "Kelola kasir",
        subtitle = daftar?.let { "${it.size} akun · ${it.count { k -> k.isAktif }} aktif" },
        onBack = onBack,
        actions = { SquareIconButton(Icons.Outlined.PersonAdd, "Tambah kasir", onTambah) },
    ) {
        Column(
            Modifier.padding(horizontal = LarisDimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            InfoBox("Akun kasir hanya dibuat oleh pemilik. Kasir tidak bisa mendaftar sendiri dan tidak bisa membuka menu ini.")
            SearchField(value = state.cari, onValueChange = viewModel::ubahCari, placeholder = "Cari nama atau email")
            state.pesan?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = LarisTheme.colors.ink2)
            }
        }
        when (val isi = state.daftar) {
            UiState.Loading -> SkeletonList()
            UiState.Empty -> EmptyState(
                icon = Icons.Outlined.PersonSearch,
                title = if (state.cari.isBlank()) "Belum ada kasir" else "Kasir tidak ditemukan",
                message = if (state.cari.isBlank()) {
                    "Tekan tombol + untuk membuat akun kasir pertama."
                } else {
                    "Tidak ada kasir dengan nama atau email \"${state.cari}\"."
                },
            )
            is UiState.Error -> ErrorState(isi.message, viewModel::muat)
            is UiState.Success -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = screenContentPadding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
            ) {
                items(isi.data, key = { it.idPengguna }) { kasir ->
                    BarisKasir(kasir, onClick = { viewModel.pilihKasir(kasir) })
                }
                item {
                    PrimaryButton(
                        text = "+  Tambah akun kasir",
                        onClick = onTambah,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
    }

    // Lembar aksi bawah, muncul saat sebuah kasir diketuk.
    state.kasirDipilih?.let { kasir ->
        LembarAksiKasir(
            kasir = kasir,
            onTutup = viewModel::tutupLembar,
            onUbah = { viewModel.bukaUbah(kasir) },
            onUbahStatus = { viewModel.ubahStatus(kasir, aktif = !kasir.isAktif) },
            onResetPassword = { viewModel.bukaResetPassword(kasir) },
            onHapus = { viewModel.bukaHapus(kasir) },
        )
    }

    // Dialog ubah / reset password / hapus.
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
private fun BarisKasir(kasir: Kasir, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    Surface(onClick = onClick, color = androidx.compose.ui.graphics.Color.Transparent) {
        ListCard {
            InitialAvatar(nama = kasir.nama, toneKey = kasir.idPengguna)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(kasir.nama, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(kasir.email, style = MaterialTheme.typography.bodySmall, color = colors.ink3)
                Text(
                    if (kasir.isAktif) "Bisa masuk ke aplikasi" else "Tidak bisa masuk",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.ink2,
                )
            }
            StatusKasir(kasir)
        }
    }
}

@Composable
private fun StatusKasir(kasir: Kasir) = StatusPill(
    text = if (kasir.isAktif) "Aktif" else "Nonaktif",
    tone = if (kasir.isAktif) PillTone.Positive else PillTone.Critical,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LembarAksiKasir(
    kasir: Kasir,
    onTutup: () -> Unit,
    onUbah: () -> Unit,
    onUbahStatus: () -> Unit,
    onResetPassword: () -> Unit,
    onHapus: () -> Unit,
) {
    val colors = LarisTheme.colors
    ModalBottomSheet(onDismissRequest = onTutup, containerColor = colors.paper) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = LarisDimens.screenPadding)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                InitialAvatar(nama = kasir.nama, toneKey = kasir.idPengguna, size = 64.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(kasir.nama, style = MaterialTheme.typography.titleLarge)
                    Text(kasir.email, style = MaterialTheme.typography.bodySmall, color = colors.ink3)
                    kasir.noHp?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = colors.ink3) }
                }
                StatusKasir(kasir)
            }
            MenuGroup {
                MenuRow(Icons.Outlined.Edit, "Ubah data", "Nama dan nomor HP", onUbah)
                MenuRow(
                    icon = if (kasir.isAktif) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                    title = if (kasir.isAktif) "Nonaktifkan akun" else "Aktifkan akun",
                    subtitle = if (kasir.isAktif) "Kasir tidak bisa masuk sampai diaktifkan lagi" else "Kasir bisa masuk lagi",
                    onClick = onUbahStatus,
                    showDivider = true,
                )
                MenuRow(
                    Icons.Outlined.Key, "Reset password", "Sekaligus membuka akun yang terkunci",
                    onResetPassword, showDivider = true,
                )
                MenuRow(
                    Icons.Outlined.Delete, "Hapus akun", "Hanya untuk kasir tanpa transaksi",
                    onHapus, showDivider = true, danger = true,
                )
            }
        }
    }
}
