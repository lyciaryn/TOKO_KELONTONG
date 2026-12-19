package com.example.toko_kelontong.ui.kasir

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import com.example.toko_kelontong.ui.components.rememberStatusCari
import com.example.toko_kelontong.ui.components.TombolCari
import com.example.toko_kelontong.ui.components.BarisCari
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.Kasir
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.InfoBox
import com.example.toko_kelontong.ui.components.InitialAvatar
import com.example.toko_kelontong.ui.components.ListCard
import com.example.toko_kelontong.ui.components.LocalToast
import com.example.toko_kelontong.ui.components.PillTone
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.SkeletonList
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.components.StatusPill
import com.example.toko_kelontong.ui.components.screenContentPadding
import com.example.toko_kelontong.ui.theme.FavrDimens
import com.example.toko_kelontong.ui.theme.FavrIcons
import com.example.toko_kelontong.ui.theme.FavrTheme

@Composable
fun KelolaKasirScreen(
    viewModel: KelolaKasirViewModel,
    onBack: () -> Unit,
    onTambah: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val daftar = (state.daftar as? UiState.Success)?.data
    val toast = LocalToast.current

    // Pesan hasil aksi tampil sebagai toast, lalu dihapus dari state supaya tidak muncul dua kali.
    LaunchedEffect(state.pesan) {
        state.pesan?.let {
            toast.tampilkan(it.teks, it.jenis)
            viewModel.pesanDitampilkan()
        }
    }

    val cari = rememberStatusCari(state.cari)

    ScreenLayout(
        title = "Kelola kasir",
        subtitle = daftar?.let { "${it.size} akun · ${it.count { k -> k.isAktif }} aktif" },
        onBack = onBack,
        actions = {
            Row(horizontalArrangement = Arrangement.spacedBy(FavrDimens.itemSpacing)) {
                TombolCari(cari, onHapus = { viewModel.ubahCari("") }, label = "Cari kasir")
                SquareIconButton(FavrIcons.Plus, "Tambah kasir", onTambah, primary = true)
            }
        },
    ) {
        InfoBox(
            "Akun kasir hanya dibuat oleh pemilik. Kasir tidak bisa mendaftar sendiri dan tidak bisa membuka menu ini.",
            Modifier.padding(horizontal = FavrDimens.screenPadding),
        )
        BarisCari(
            status = cari,
            value = state.cari,
            onValueChange = viewModel::ubahCari,
            placeholder = "Cari nama atau email",
            jarak = PaddingValues(start = FavrDimens.screenPadding, end = FavrDimens.screenPadding, top = 2.dp),
        )
        when (val isi = state.daftar) {
            UiState.Loading -> SkeletonList()
            UiState.Empty -> EmptyState(
                icon = FavrIcons.Search,
                title = if (state.cari.isBlank()) "Belum ada kasir" else "Kasir tidak ditemukan",
                message = if (state.cari.isBlank()) {
                    "Tambahkan akun untuk penjaga toko Anda."
                } else {
                    "Tidak ada kasir dengan nama atau email \"${state.cari}\"."
                },
            )
            is UiState.Error -> ErrorState(isi.message, viewModel::muat)
            is UiState.Success -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = screenContentPadding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(FavrDimens.itemSpacing),
            ) {
                items(isi.data, key = { it.idPengguna }) { kasir ->
                    BarisKasir(kasir, onClick = { viewModel.pilihKasir(kasir) })
                }
                item {
                    PrimaryButton(
                        text = "Tambah akun kasir",
                        onClick = onTambah,
                        leadingIcon = FavrIcons.Plus,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }
    }

    state.lembar?.let { lembar ->
        LembarKasirView(
            lembar = lembar,
            memproses = state.memproses,
            errorUmum = state.lembarError,
            onTutup = viewModel::tutupLembar,
            onUbah = viewModel::bukaUbah,
            onUbahStatus = viewModel::ubahStatus,
            onResetPassword = viewModel::resetPassword,
            onHapus = viewModel::bukaHapus,
            onKonfirmasiHapus = viewModel::hapus,
            onIsiUbah = viewModel::isiUbah,
            onSimpanUbah = viewModel::simpanUbah,
        )
    }
}

@Composable
private fun BarisKasir(kasir: Kasir, onClick: () -> Unit) {
    val colors = FavrTheme.colors
    Surface(onClick = onClick, color = Color.Transparent) {
        ListCard {
            InitialAvatar(nama = kasir.nama, toneKey = kasir.idPengguna)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(kasir.nama, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(kasir.email, style = MaterialTheme.typography.bodySmall, color = colors.ink3)
                Text(
                    if (kasir.isAktif) {
                        "Hari ini ${kasir.transaksiHariIni} transaksi · ${formatRupiah(kasir.omzetHariIni)}"
                    } else {
                        "Tidak bisa masuk"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.ink2,
                )
            }
            when {
                !kasir.isAktif -> StatusPill("Nonaktif", PillTone.Neutral)
                kasir.isTerkunci() -> StatusPill("Terkunci", PillTone.Warning)
                else -> StatusPill("Aktif", PillTone.Positive)
            }
        }
    }
}
