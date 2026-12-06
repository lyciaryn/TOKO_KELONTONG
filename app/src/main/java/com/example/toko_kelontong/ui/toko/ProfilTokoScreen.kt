package com.example.toko_kelontong.ui.toko

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.toko_kelontong.ui.account.Bagian
import com.example.toko_kelontong.ui.common.CollectFormEvents
import com.example.toko_kelontong.ui.common.ImagePickResult
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.rememberImagePicker
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.FieldLink
import com.example.toko_kelontong.ui.components.LarisTextField
import com.example.toko_kelontong.ui.components.MenuGroup
import com.example.toko_kelontong.ui.components.MenuRow
import com.example.toko_kelontong.ui.components.PillTone
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.ScreenScrollColumn
import com.example.toko_kelontong.ui.components.SkeletonBlock
import com.example.toko_kelontong.ui.components.StatusPill
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.LocalDarkTheme

/**
 * Layar Profil toko sesuai prototype: kotak logo + nama toko + status buka di atas,
 * lalu kolom nama, alamat, dan nomor WhatsApp. Tombol Simpan menempel di bawah.
 */
@Composable
fun ProfilTokoScreen(
    viewModel: ProfilTokoViewModel,
    onBack: () -> Unit,
    onOpenJamOperasional: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectFormEvents(viewModel.events)

    ScreenLayout(
        title = "Profil toko",
        subtitle = "Tampil di struk dan aplikasi",
        onBack = onBack,
        modifier = Modifier.imePadding(),
    ) {
        when (val muat = state.muat) {
            UiState.Loading, UiState.Empty -> KerangkaMemuat()
            is UiState.Error -> ErrorState(muat.message, viewModel::muat)
            is UiState.Success -> IsiForm(state, viewModel, onOpenJamOperasional)
        }
    }
}

@Composable
private fun ColumnScope.IsiForm(
    state: ProfilTokoUiState,
    viewModel: ProfilTokoViewModel,
    onOpenJamOperasional: () -> Unit,
) {
    val pilihLogo = rememberImagePicker { hasil ->
        when (hasil) {
            is ImagePickResult.Picked -> viewModel.logoDipilih(hasil.image)
            is ImagePickResult.Rejected -> viewModel.logoDitolak(hasil.reason)
        }
    }

    ScreenScrollColumn(Modifier.weight(1f)) {
        HeroToko(state, onPilihLogo = pilihLogo, onHapusLogo = viewModel::hapusLogo)

        Bagian("Profil toko") {
            LarisTextField(
                "Nama toko", state.nama, viewModel::ubahNama,
                error = state.namaError, placeholder = "mis. Toko Berkah Sari",
            )
            LarisTextField(
                "Alamat", state.alamat, viewModel::ubahAlamat,
                error = state.alamatError, placeholder = "Jalan, nomor, kota",
            )
            LarisTextField(
                "Nomor WhatsApp toko", state.noWhatsapp, viewModel::ubahNoWhatsapp,
                error = state.noWhatsappError,
                placeholder = "08xx-xxxx-xxxx",
                keyboardType = KeyboardType.Phone,
                hint = "Tampil di struk untuk pembeli.",
            )
        }

        Bagian("Jam operasional") {
            MenuGroup {
                MenuRow(Icons.Outlined.Schedule, "Atur jadwal mingguan", "Jadwal buka per hari", onOpenJamOperasional)
            }
        }
    }

    PrimaryButton(
        text = if (state.menyimpan) "Menyimpan..." else "Simpan profil toko",
        onClick = viewModel::simpan,
        enabled = !state.menyimpan,
        leadingIcon = if (state.menyimpan) null else Icons.Outlined.Check,
        modifier = Modifier
            .navigationBarsPadding()
            .padding(horizontal = LarisDimens.screenPadding, vertical = 12.dp),
    )
}

/** ".store-hero": kotak logo (ketuk untuk ganti), nama toko yang ikut berubah saat diketik, dan status. */
@Composable
private fun HeroToko(state: ProfilTokoUiState, onPilihLogo: () -> Unit, onHapusLogo: () -> Unit) {
    val colors = LarisTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            KotakLogo(state.logo.model, onPilihLogo)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    state.nama.ifBlank { "Nama toko" },
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                state.status?.let {
                    StatusPill(it.keterangan, if (it.buka) PillTone.Positive else PillTone.Neutral)
                }
                if (state.logo.model != null) {
                    FieldLink("Hapus logo", onHapusLogo, icon = Icons.Outlined.Delete)
                }
            }
        }
        state.logoError?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = colors.danger)
        }
    }
}

/** ".logo-up": kotak gelap 76dp berisi logo atau ikon toko, dengan lencana kamera lime di pojok. */
@Composable
private fun KotakLogo(model: Any?, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    val bentuk = RoundedCornerShape(24.dp)
    // Sama dengan kotak di lembar Tentang: hitam di tema terang, abu gelap di tema gelap.
    val latar = if (LocalDarkTheme.current) colors.track else colors.primary
    Box(
        Modifier
            .size(76.dp)
            .clip(bentuk)
            .background(latar)
            .clickable(role = Role.Button, onClickLabel = "Ganti logo toko", onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = "Logo toko",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        } else {
            Icon(Icons.Outlined.Storefront, contentDescription = null, tint = colors.accent, modifier = Modifier.size(30.dp))
        }
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(5.dp)
                .size(24.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.accent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.PhotoCamera, contentDescription = null, tint = colors.onAccent, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun ColumnScope.KerangkaMemuat() {
    val warna = rememberSkeletonColor()
    ScreenScrollColumn(Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            SkeletonBlock(warna, Modifier.size(76.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SkeletonBlock(warna, Modifier.width(160.dp).height(20.dp))
                SkeletonBlock(warna, Modifier.width(110.dp).height(16.dp))
            }
        }
        repeat(3) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                SkeletonBlock(warna, Modifier.width(88.dp).height(12.dp))
                SkeletonBlock(warna, Modifier.fillMaxWidth().height(54.dp))
            }
        }
    }
}
