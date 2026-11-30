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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.LoadingView
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.ScreenScrollColumn

@Composable
fun ProfilScreen(viewModel: ProfilViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ScreenLayout(title = "Profil", subtitle = state.email, onBack = onBack) {
        when {
            state.isLoading -> LoadingView()
            state.errorMessage != null && state.nama.isEmpty() ->
                ErrorState(message = state.errorMessage!!, onRetry = viewModel::muat)
            else -> ScreenScrollColumn {
                OutlinedTextField(
                    value = state.nama,
                    onValueChange = viewModel::ubahNama,
                    label = { Text("Nama") },
                    isError = state.namaError != null,
                    supportingText = state.namaError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = state.noHp,
                    onValueChange = viewModel::ubahNoHp,
                    label = { Text("No HP (opsional)") },
                    isError = state.noHpError != null,
                    supportingText = state.noHpError?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                state.errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
                state.pesanSukses?.let {
                    Text(it, color = MaterialTheme.colorScheme.primary)
                }
                PrimaryButton(
                    text = if (state.isSaving) "Menyimpan..." else "Simpan",
                    onClick = viewModel::simpan,
                    enabled = !state.isSaving,
                )
            }
        }
    }
}
