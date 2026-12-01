package com.example.toko_kelontong.ui.profil

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.ui.components.Banner
import com.example.toko_kelontong.ui.components.LarisSheet
import com.example.toko_kelontong.ui.components.LarisTextField
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.SheetTitle

/**
 * Lembar "Edit profil" (prototype: Pengaturan → Edit profil). Isinya dimuat ulang dari
 * GET auth/me setiap kali dibuka. Setelah tersimpan, [onBerhasil] dipanggil dengan pesannya.
 */
@Composable
fun LembarEditProfil(
    viewModel: ProfilViewModel,
    onTutup: () -> Unit,
    onBerhasil: (pesan: String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.muat() }
    LaunchedEffect(state.pesanSukses) { state.pesanSukses?.let(onBerhasil) }

    LarisSheet(onDismiss = onTutup) {
        SheetTitle("Edit profil")
        if (state.isLoading) {
            Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@LarisSheet
        }
        state.errorMessage?.let { Banner(it, isError = true) }
        LarisTextField(
            label = "Nama lengkap",
            value = state.nama,
            onValueChange = viewModel::ubahNama,
            error = state.namaError,
        )
        LarisTextField(
            label = "Nomor HP",
            value = state.noHp,
            onValueChange = viewModel::ubahNoHp,
            placeholder = "08xxxxxxxxxx",
            error = state.noHpError,
            keyboardType = KeyboardType.Phone,
        )
        PrimaryButton(
            text = if (state.isSaving) "Menyimpan..." else "Simpan",
            onClick = viewModel::simpan,
            enabled = !state.isSaving,
        )
    }
}

/** Lembar "Ubah password". Form dikosongkan setiap kali dibuka. */
@Composable
fun LembarUbahPassword(
    viewModel: GantiPasswordViewModel,
    onTutup: () -> Unit,
    onBerhasil: (pesan: String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.mulai() }
    LaunchedEffect(state.pesanSukses) { state.pesanSukses?.let(onBerhasil) }

    LarisSheet(onDismiss = onTutup) {
        SheetTitle("Ubah password")
        state.errorMessage?.let { Banner(it, isError = true) }
        LarisTextField(
            label = "Password saat ini",
            value = state.passwordLama,
            onValueChange = viewModel::ubahPasswordLama,
            error = state.passwordLamaError,
            keyboardType = KeyboardType.Password,
            isPassword = true,
        )
        LarisTextField(
            label = "Password baru",
            value = state.passwordBaru,
            onValueChange = viewModel::ubahPasswordBaru,
            placeholder = "Minimal 8 karakter",
            error = state.passwordBaruError,
            keyboardType = KeyboardType.Password,
            isPassword = true,
        )
        LarisTextField(
            label = "Ulangi password baru",
            value = state.konfirmasi,
            onValueChange = viewModel::ubahKonfirmasi,
            error = state.konfirmasiError,
            keyboardType = KeyboardType.Password,
            isPassword = true,
        )
        PrimaryButton(
            text = if (state.isSaving) "Menyimpan..." else "Ubah password",
            onClick = viewModel::simpan,
            enabled = !state.isSaving,
        )
    }
}
