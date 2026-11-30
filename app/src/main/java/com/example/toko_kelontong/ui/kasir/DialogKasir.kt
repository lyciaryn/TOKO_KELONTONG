package com.example.toko_kelontong.ui.kasir

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

/** Menampilkan dialog yang sesuai dengan jenis [dialog]. */
@Composable
fun DialogKasirView(
    dialog: DialogKasir,
    menyimpan: Boolean,
    errorUmum: String?,
    onIsiUbah: (nama: String, noHp: String) -> Unit,
    onIsiResetPassword: (password: String, konfirmasi: String) -> Unit,
    onKonfirmasi: () -> Unit,
    onBatal: () -> Unit,
) {
    val (judul, tombol) = when (dialog) {
        is DialogKasir.Ubah -> "Ubah data kasir" to "Simpan"
        is DialogKasir.ResetPassword -> "Reset password" to "Reset"
        is DialogKasir.Hapus -> "Hapus kasir?" to "Hapus"
    }

    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(judul) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when (dialog) {
                    is DialogKasir.Ubah -> {
                        KolomDialog("Nama", dialog.nama, { onIsiUbah(it, dialog.noHp) }, dialog.namaError)
                        KolomDialog(
                            "No HP (opsional)", dialog.noHp, { onIsiUbah(dialog.nama, it) }, dialog.noHpError,
                            keyboardType = KeyboardType.Phone,
                        )
                    }
                    is DialogKasir.ResetPassword -> {
                        Text("Password baru untuk ${dialog.kasir.nama}. Akun yang terkunci ikut dibuka, dan kasir dikeluarkan dari semua perangkat.")
                        KolomDialog(
                            "Password baru", dialog.password, { onIsiResetPassword(it, dialog.konfirmasi) },
                            dialog.passwordError, KeyboardType.Password, rahasia = true,
                        )
                        KolomDialog(
                            "Konfirmasi password", dialog.konfirmasi, { onIsiResetPassword(dialog.password, it) },
                            dialog.konfirmasiError, KeyboardType.Password, rahasia = true,
                        )
                    }
                    is DialogKasir.Hapus -> Text(
                        "Akun ${dialog.kasir.nama} akan dihapus permanen. Kasir yang sudah pernah " +
                            "bertransaksi tidak bisa dihapus, nonaktifkan saja."
                    )
                }
                errorUmum?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = onKonfirmasi, enabled = !menyimpan) {
                Text(
                    if (menyimpan) "Memproses..." else tombol,
                    color = if (dialog is DialogKasir.Hapus) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal, enabled = !menyimpan) { Text("Batal") }
        },
    )
}

@Composable
private fun KolomDialog(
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
