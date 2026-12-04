package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.LarisTheme

/**
 * Kolom isian gaya prototype Laris (".field"): label di ATAS kolom, kotak putih membulat
 * bergaris tipis, cincin lime saat fokus, dan pesan error berikon di bawahnya.
 * Untuk password (`isPassword = true`) ada tombol mata untuk menampilkan/menyembunyikan isi.
 * [trailing] bisa diisi tombol kecil sendiri, mis. "Acak" di form Tambah kasir.
 */
@Composable
fun LarisTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    error: String? = null,
    /** Keterangan abu-abu di bawah kolom, tampil kalau tidak ada error. */
    hint: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
    prefix: String? = null,
) {
    val colors = LarisTheme.colors
    var tampilkan by rememberSaveable { mutableStateOf(false) }
    var fokus by remember { mutableStateOf(false) }
    val shape = MaterialTheme.shapes.medium
    val warnaCincin = if (error != null) colors.dangerSoft else colors.accent

    FieldFrame(label, modifier, error, hint) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            isError = error != null,
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            placeholder = placeholder?.let { { Text(it, color = colors.ink3, style = MaterialTheme.typography.bodyLarge) } },
            visualTransformation = if (isPassword && !tampilkan) PasswordVisualTransformation() else VisualTransformation.None,
            prefix = prefix?.let {
                { Text(it, color = colors.ink3, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold)) }
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            trailingIcon = when {
                trailing != null -> trailing
                isPassword -> {
                    {
                        IconButton(onClick = { tampilkan = !tampilkan }) {
                            Icon(
                                if (tampilkan) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (tampilkan) "Sembunyikan password" else "Tampilkan password",
                                tint = colors.ink3,
                            )
                        }
                    }
                }
                else -> null
            },
            shape = shape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.card,
                unfocusedContainerColor = colors.card,
                disabledContainerColor = colors.track,
                errorContainerColor = colors.card,
                focusedBorderColor = colors.ink,
                unfocusedBorderColor = colors.line,
                disabledBorderColor = colors.line,
                errorBorderColor = colors.danger,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .onFocusChanged { fokus = it.isFocused }
                .focusRing(fokus, warnaCincin),
        )
    }
}
