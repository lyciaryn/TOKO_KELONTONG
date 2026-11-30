package com.example.toko_kelontong.ui.kasir

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.ScreenScrollColumn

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

    ScreenLayout(title = "Tambah Kasir", subtitle = "Kasir login dengan email & password ini", onBack = onBack) {
        ScreenScrollColumn {
            Kolom("Nama", state.nama, viewModel::ubahNama, state.namaError)
            Kolom("Email", state.email, viewModel::ubahEmail, state.emailError, KeyboardType.Email)
            Kolom("No HP (opsional)", state.noHp, viewModel::ubahNoHp, state.noHpError, KeyboardType.Phone)
            Kolom("Password", state.password, viewModel::ubahPassword, state.passwordError, KeyboardType.Password, rahasia = true)
            Kolom(
                "Konfirmasi password", state.konfirmasi, viewModel::ubahKonfirmasi, state.konfirmasiError,
                KeyboardType.Password, rahasia = true,
            )
            state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            PrimaryButton(
                text = if (state.isSaving) "Menyimpan..." else "Simpan Kasir",
                onClick = viewModel::simpan,
                enabled = !state.isSaving,
            )
        }
    }
}

/** Satu kolom isian. `rahasia = true` menyembunyikan teks (untuk password). */
@Composable
private fun Kolom(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    keyboardType: KeyboardType = KeyboardType.Text,
    rahasia: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        visualTransformation = if (rahasia) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}
