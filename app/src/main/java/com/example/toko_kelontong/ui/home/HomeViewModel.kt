package com.example.toko_kelontong.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.ui.common.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Satu ViewModel untuk dua Beranda. Alurnya sama (ambil data -> tampilkan),
 * yang beda hanya sumber datanya, jadi sumbernya dioper lewat [fetch]:
 * pemilik `homeRepository.ownerHome()`, kasir `homeRepository.cashierHome()`.
 */
class HomeViewModel<T>(private val fetch: suspend () -> ApiResult<T>) : ViewModel() {

    private val _state = MutableStateFlow<UiState<T>>(UiState.Loading)
    val state: StateFlow<UiState<T>> = _state.asStateFlow()

    /** True hanya saat pengguna menarik layar ke bawah, supaya indikator putar tampil. */
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private var job: Job? = null

    /**
     * Dipanggil setiap kali tab Beranda tampil, supaya angka ikut berubah setelah ada transaksi baru.
     * Kalau data lama sudah ada, data itu tetap tampil selama data baru diambil (tanpa skeleton).
     */
    fun load(fromPull: Boolean = false) {
        if (job?.isActive == true) return
        job = viewModelScope.launch {
            if (_state.value !is UiState.Success) _state.value = UiState.Loading
            _isRefreshing.value = fromPull
            _state.value = when (val result = fetch()) {
                is ApiResult.Error -> UiState.Error(result.message)
                is ApiResult.Success -> result.data?.let { UiState.Success(it) } ?: UiState.Empty
            }
            _isRefreshing.value = false
        }
    }
}
