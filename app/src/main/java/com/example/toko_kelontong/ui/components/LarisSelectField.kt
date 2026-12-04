package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.LarisTheme

@Composable
fun <T> LarisSelectField(
    label: String,
    options: List<T>,
    selected: T?,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Pilih",
    error: String? = null,
    hint: String? = null,
    labelAction: (@Composable () -> Unit)? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    val colors = LarisTheme.colors

    FieldFrame(label, modifier, error, hint, labelAction) {
        Box {
            PickerBox(
                text = selected?.let(optionLabel),
                placeholder = placeholder,
                trailingIcon = Icons.Outlined.ExpandMore,
                onClick = { expanded = true },
                hasError = error != null,
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = colors.card,
                modifier = Modifier.heightIn(max = 320.dp),
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                optionLabel(option),
                                fontWeight = if (option == selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = colors.ink,
                            )
                        },
                        onClick = {
                            expanded = false
                            onSelect(option)
                        },
                    )
                }
            }
        }
    }
}
