package com.example.toko_kelontong.ui.kasir

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.outlined.Check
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.ui.components.Banner
import com.example.toko_kelontong.ui.components.FavrTextField
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.ScreenScrollColumn
import com.example.toko_kelontong.ui.theme.FavrDimens
import com.example.toko_kelontong.ui.theme.FavrIcons
import com.example.toko_kelontong.ui.theme.FavrTheme
import com.example.toko_kelontong.ui.theme.kaca
import com.example.toko_kelontong.ui.theme.softShadow

@Composable
fun TambahKasirScreen(
    viewModel: TambahKasirViewModel,
    onBack: () -> Unit,
    onBerhasil: (namaKasir: String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Begitu kasir berhasil dibuat, kembali ke daftar sambil membawa namanya.
    LaunchedEffect(state.kasirBaru) {
        state.kasirBaru?.let(onBerhasil)
    }

    ScreenLayout(
        title = "Tambah kasir",
        subtitle = "Buat akun untuk penjaga toko",
        onBack = onBack,
        modifier = Modifier.imePadding(),
    ) {
        ScreenScrollColumn(Modifier.weight(1f)) {
            state.errorMessage?.let { Banner(it, isError = true) }
            FavrTextField(
                "Nama kasir", state.nama, viewModel::ubahNama,
                error = state.namaError, placeholder = "mis. Budi Santoso",
            )
            FavrTextField(
                "Email untuk masuk", state.email, viewModel::ubahEmail,
                error = state.emailError, keyboardType = KeyboardType.Email, placeholder = "budi@favr.id",
            )
            FavrTextField(
                "Password sementara", state.password, viewModel::ubahPassword,
                error = state.passwordError,
                placeholder = "Minimal 8 karakter",
                hint = "Bagikan ke kasir. Kasir bisa menggantinya dari menu Akun.",
                trailing = { TombolAcak(viewModel::acakPassword) },
            )
            KartuHakAkses()
        }
        // Tombol menempel di bawah seperti ".footer" di prototype.
        PrimaryButton(
            text = if (state.isSaving) "Menyimpan..." else "Buat akun kasir",
            onClick = viewModel::simpan,
            enabled = !state.isSaving,
            leadingIcon = if (state.isSaving) null else FavrIcons.Check,
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = FavrDimens.screenPadding, vertical = 12.dp),
        )
    }
}

/** Tombol kecil "Acak" di dalam kolom password (".sfx" di prototype). */
@Composable
private fun TombolAcak(onClick: () -> Unit) {
    val colors = FavrTheme.colors
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = colors.paper,
        contentColor = colors.ink,
        modifier = Modifier.padding(end = 6.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(FavrIcons.Spark, contentDescription = null, modifier = Modifier.size(16.dp))
            Text("Acak", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp))
        }
    }
}

/** Daftar hal yang boleh dan tidak boleh dilakukan kasir (".card.perm"). */
@Composable
private fun KartuHakAkses() {
    val colors = FavrTheme.colors
    val boleh = listOf(
        "Mencatat transaksi dan scan barcode",
        "Melihat daftar produk dan stok",
        "Melihat riwayat transaksi sendiri",
    )
    val tidak = listOf(
        "Mengubah produk dan kategori",
        "Melihat laporan, impor/ekspor, kelola kasir",
    )
    Surface(
        modifier = Modifier.fillMaxWidth().kaca(MaterialTheme.shapes.extraLarge),
        shape = MaterialTheme.shapes.extraLarge,
        color = Color.Transparent,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("Hak akses kasir", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 14.sp))
            boleh.forEach { BarisHak(it, boleh = true) }
            tidak.forEach { BarisHak(it, boleh = false) }
        }
    }
}

@Composable
private fun BarisHak(teks: String, boleh: Boolean) {
    val colors = FavrTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            Modifier.size(24.dp),
            shape = MaterialTheme.shapes.extraSmall,
            color = if (boleh) colors.sage else colors.track,
            contentColor = if (boleh) colors.onAccent else colors.ink3,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(if (boleh) FavrIcons.Check else FavrIcons.X, contentDescription = null, modifier = Modifier.size(14.dp))
            }
        }
        Text(
            teks,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold),
            color = if (boleh) colors.ink else colors.ink3,
        )
    }
}
