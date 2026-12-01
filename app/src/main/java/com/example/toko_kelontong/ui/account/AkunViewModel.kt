package com.example.toko_kelontong.ui.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.RingkasanAkunRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AkunUiState(
    /** Mis. "Tutup · buka lagi pukul 06.00". Null kalau belum/gagal dimuat. */
    val statusToko: String? = null,
    val tokoBuka: Boolean? = null,
    /** Jumlah notifikasi belum dibaca. Null kalau belum/gagal dimuat. */
    val belumDibaca: Int? = null,
)

/** Memuat data kecil di layar Akun. Kalau gagal, layar tetap tampil tanpa data itu. */
class AkunViewModel(private val repository: RingkasanAkunRepository) : ViewModel() {

    private val _state = MutableStateFlow(AkunUiState())
    val state: StateFlow<AkunUiState> = _state.asStateFlow()

    fun muat() {
        viewModelScope.launch {
            val status = repository.statusToko()
            if (status is ApiResult.Success) {
                _state.update { it.copy(statusToko = status.data?.keterangan, tokoBuka = status.data?.buka) }
            }
        }
        viewModelScope.launch {
            val jumlah = repository.jumlahBelumDibaca()
            if (jumlah is ApiResult.Success) _state.update { it.copy(belumDibaca = jumlah.data) }
        }
    }
}
