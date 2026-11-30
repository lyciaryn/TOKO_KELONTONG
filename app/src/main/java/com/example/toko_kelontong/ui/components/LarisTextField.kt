package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow

/**
 * Kolom isian gaya prototype Laris: label di ATAS kolom, kotak putih membulat tanpa garis,
 * pesan error di bawahnya. Untuk password (`isPassword = true`) ada tombol mata
 * untuk menampilkan/menyembunyikan isi.
 */
@Composable
fun LarisTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    enabled: Boolean = true,
) {
    val colors = LarisTheme.colors
    var tampilkan by rememberSaveable { mutableStateOf(false) }
    val shape = MaterialTheme.shapes.medium

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = colors.ink)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            isError = error != null,
            placeholder = placeholder?.let { { Text(it, color = colors.ink3) } },
            supportingText = error?.let { { Text(it) } },
            visualTransformation = if (isPassword && !tampilkan) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { tampilkan = !tampilkan }) {
                        Icon(
                            if (tampilkan) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (tampilkan) "Sembunyikan password" else "Tampilkan password",
                            tint = colors.ink2,
                        )
                    }
                }
            } else {
                null
            },
            shape = shape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.card,
                unfocusedContainerColor = colors.card,
                disabledContainerColor = colors.track,
                errorContainerColor = colors.card,
                focusedBorderColor = colors.ink,
                unfocusedBorderColor = Color.Transparent,
                errorBorderColor = colors.danger,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .softShadow(shape),
        )
    }
}
