package com.example.toko_kelontong.ui.kasir

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.Kasir
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.KasirRepository
import com.example.toko_kelontong.ui.common.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KelolaKasirUiState(
    val cari: String = "",
    val daftar: UiState<List<Kasir>> = UiState.Loading,
    /** Id kasir yang sedang diproses (mis. status sedang diubah), supaya tombolnya dikunci. */
    val sedangDiproses: Set<Int> = emptySet(),
    /** Pesan singkat hasil aksi terakhir, mis. "Kasir dinonaktifkan." */
    val pesan: String? = null,
)

class KelolaKasirViewModel(private val repository: KasirRepository) : ViewModel() {

    private val _state = MutableStateFlow(KelolaKasirUiState())
    val state: StateFlow<KelolaKasirUiState> = _state.asStateFlow()

    private var muatJob: Job? = null

    init {
        muat()
    }

    fun muat() {
        muatJob?.cancel()
        muatJob = viewModelScope.launch {
            // Spinner hanya ditampilkan kalau belum ada data sama sekali.
            if (_state.value.daftar !is UiState.Success) {
                _state.update { it.copy(daftar = UiState.Loading) }
            }
            val hasil = when (val result = repository.daftar(_state.value.cari)) {
                is ApiResult.Success -> result.data.orEmpty()
                    .let { if (it.isEmpty()) UiState.Empty else UiState.Success(it) }
                is ApiResult.Error -> UiState.Error(result.message)
            }
            _state.update { it.copy(daftar = hasil) }
        }
    }

    /** Dipanggil saat kembali dari layar lain (mis. setelah kasir baru ditambahkan). */
    fun muatUlang(pesan: String? = null) {
        _state.update { it.copy(pesan = pesan) }
        muat()
    }

    /** Dipanggil setiap ketikan di kolom cari. Pencarian baru dikirim setelah 400 ms tanpa ketikan. */
    fun ubahCari(teks: String) {
        _state.update { it.copy(cari = teks) }
        muatJob?.cancel()
        muatJob = viewModelScope.launch {
            delay(400)
            muat()
        }
    }

    fun ubahStatus(kasir: Kasir, aktif: Boolean) {
        if (kasir.idPengguna in _state.value.sedangDiproses) return
        _state.update { it.copy(sedangDiproses = it.sedangDiproses + kasir.idPengguna, pesan = null) }

        viewModelScope.launch {
            when (val result = repository.ubahStatus(kasir.idPengguna, aktif)) {
                is ApiResult.Success -> {
                    val baru = result.data ?: kasir.copy(status = if (aktif) "aktif" else "nonaktif")
                    gantiDiDaftar(baru)
                    _state.update { it.copy(pesan = result.message) }
                }
                is ApiResult.Error -> _state.update { it.copy(pesan = result.message) }
            }
            _state.update { it.copy(sedangDiproses = it.sedangDiproses - kasir.idPengguna) }
        }
    }

    /** Ganti satu baris di daftar tanpa memuat ulang seluruh daftar dari server. */
    private fun gantiDiDaftar(baru: Kasir) = _state.update { state ->
        val daftar = state.daftar
        if (daftar !is UiState.Success) return@update state
        state.copy(
            daftar = UiState.Success(
                daftar.data.map { if (it.idPengguna == baru.idPengguna) baru else it }
            )
        )
    }
}
