package com.example.toko_kelontong.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.toko_kelontong.ui.components.JenisToast
import com.example.toko_kelontong.ui.components.LocalToast
import kotlinx.coroutines.flow.Flow

sealed interface FormEvent {
    data class Success(val message: String) : FormEvent
    data class Failure(val message: String) : FormEvent
}

@Composable
fun CollectFormEvents(events: Flow<FormEvent>, onSuccess: () -> Unit = {}) {
    val toast = LocalToast.current
    LaunchedEffect(events) {
        events.collect { event ->
            when (event) {
                is FormEvent.Success -> {
                    toast.tampilkan(event.message)
                    onSuccess()
                }
                is FormEvent.Failure -> toast.tampilkan(event.message, JenisToast.Error)
            }
        }
    }
}
