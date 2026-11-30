package com.example.toko_kelontong.ui.profil

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.ui.components.LarisTextField
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.ScreenScrollColumn

@Composable
fun GantiPasswordScreen(viewModel: GantiPasswordViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ScreenLayout(
        title = "Ganti Password",
        subtitle = "Perangkat lain akan dikeluarkan",
        onBack = onBack,
    ) {
        ScreenScrollColumn {
            KolomPassword(
                label = "Password lama",
                value = state.passwordLama,
                onValueChange = viewModel::ubahPasswordLama,
                error = state.passwordLamaError,
            )
            KolomPassword(
                label = "Password baru",
                value = state.passwordBaru,
                onValueChange = viewModel::ubahPasswordBaru,
                error = state.passwordBaruError,
            )
            KolomPassword(
                label = "Konfirmasi password baru",
                value = state.konfirmasi,
                onValueChange = viewModel::ubahKonfirmasi,
                error = state.konfirmasiError,
            )
            state.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            state.pesanSukses?.let {
                Text(it, color = MaterialTheme.colorScheme.primary)
            }
            PrimaryButton(
                text = if (state.isSaving) "Menyimpan..." else "Ganti Password",
                onClick = viewModel::simpan,
                enabled = !state.isSaving,
            )
        }
    }
}

/** Satu kolom password: memakai LarisTextField dengan tombol mata. */
@Composable
private fun KolomPassword(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
) = LarisTextField(
    label = label,
    value = value,
    onValueChange = onValueChange,
    error = error,
    keyboardType = KeyboardType.Password,
    isPassword = true,
)
