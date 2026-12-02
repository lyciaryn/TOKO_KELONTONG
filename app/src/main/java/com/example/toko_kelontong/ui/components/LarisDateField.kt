package com.example.toko_kelontong.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.toko_kelontong.ui.common.isoToDisplay
import com.example.toko_kelontong.ui.common.isoToMillis
import com.example.toko_kelontong.ui.common.millisToIso

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LarisDateField(
    label: String,
    isoDate: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Pilih tanggal",
    error: String? = null,
    hint: String? = null,
) {
    var open by remember { mutableStateOf(false) }

    FieldFrame(label, modifier, error, hint) {
        PickerBox(
            text = isoDate.takeIf { it.isNotBlank() }?.let(::isoToDisplay),
            placeholder = placeholder,
            trailingIcon = Icons.Outlined.CalendarMonth,
            onClick = { open = true },
            hasError = error != null,
        )
    }

    if (open) {
        val state = rememberDatePickerState(initialSelectedDateMillis = isoToMillis(isoDate))
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = {
                TextButton(onClick = {
                    open = false
                    onChange(state.selectedDateMillis?.let(::millisToIso).orEmpty())
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = {
                    open = false
                    onChange("")
                }) { Text("Hapus tanggal") }
            },
        ) { DatePicker(state) }
    }
}
