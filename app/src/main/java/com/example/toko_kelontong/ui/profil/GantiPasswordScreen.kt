package com.example.toko_kelontong.ui.profil

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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

/** Satu kolom password. Dipakai 3 kali supaya kodenya tidak diulang. */
@Composable
private fun KolomPassword(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}
