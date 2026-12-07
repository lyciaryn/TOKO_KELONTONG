package com.example.toko_kelontong.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.Beranda
import com.example.toko_kelontong.data.model.RentangBeranda
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.ui.common.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Satu ViewModel untuk Beranda pemilik dan kasir. Keduanya memanggil endpoint yang sama
 * ([fetch] = `homeRepository::beranda`); server yang membedakan isinya sesuai peran.
 */
class HomeViewModel(private val fetch: suspend (RentangBeranda) -> ApiResult<Beranda>) : ViewModel() {

    private val _state = MutableStateFlow<UiState<Beranda>>(UiState.Loading)
    val state: StateFlow<UiState<Beranda>> = _state.asStateFlow()

    /** Chip rentang yang sedang dipilih. Bertahan selama ViewModel hidup (pindah tab tidak mereset). */
    private val _rentang = MutableStateFlow(RentangBeranda())
    val rentang: StateFlow<RentangBeranda> = _rentang.asStateFlow()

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
        job = ambil(fromPull)
    }

    /** Chip diketuk: batalkan permintaan lama supaya angka rentang sebelumnya tidak menimpa yang baru. */
    fun pilihRentang(rentang: RentangBeranda) {
        if (rentang == _rentang.value) return
        _rentang.value = rentang
        job?.cancel()
        job = ambil(fromPull = false)
    }

    private fun ambil(fromPull: Boolean): Job = viewModelScope.launch {
        if (_state.value !is UiState.Success) _state.value = UiState.Loading
        _isRefreshing.value = fromPull
        _state.value = when (val result = fetch(_rentang.value)) {
            is ApiResult.Error -> UiState.Error(result.message)
            is ApiResult.Success -> result.data?.let { UiState.Success(it) } ?: UiState.Empty
        }
        _isRefreshing.value = false
    }
}
