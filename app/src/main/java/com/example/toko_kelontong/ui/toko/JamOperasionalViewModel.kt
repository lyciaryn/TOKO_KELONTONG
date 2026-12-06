package com.example.toko_kelontong.ui.toko

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.JadwalHari
import com.example.toko_kelontong.data.model.JamOperasional
import com.example.toko_kelontong.data.model.StatusToko
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.TokoRepository
import com.example.toko_kelontong.ui.common.FormEvent
import com.example.toko_kelontong.ui.common.UiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JamOperasionalUiState(
    val muat: UiState<Unit> = UiState.Loading,
    /** Jadwal yang sedang diedit, selalu 7 baris urut Senin..Minggu. */
    val jadwal: List<JadwalHari> = JadwalToko.bawaan(),
    /** Error per hari (kunci 1..7) dan [JadwalToko.ERROR_UMUM]. */
    val error: Map<Int, String> = emptyMap(),
    /** Status toko dari server, untuk teks "Buka · tutup pukul 21.30". */
    val status: StatusToko? = null,
    val menyimpan: Boolean = false,
)

class JamOperasionalViewModel(private val repository: TokoRepository) : ViewModel() {

    private val _state = MutableStateFlow(JamOperasionalUiState())
    val state: StateFlow<JamOperasionalUiState> = _state.asStateFlow()

    private val _events = Channel<FormEvent>(Channel.BUFFERED)
    val events: Flow<FormEvent> = _events.receiveAsFlow()

    init {
        muat()
    }

    fun muat() {
        _state.update { it.copy(muat = UiState.Loading) }
        viewModelScope.launch {
            when (val hasil = repository.jamOperasional()) {
                is ApiResult.Success -> _state.update { isiDari(it, hasil.data).copy(muat = UiState.Success(Unit)) }
                is ApiResult.Error -> _state.update { it.copy(muat = UiState.Error(hasil.message)) }
            }
        }
    }

    fun ubahBuka(hari: Int, buka: Boolean) = ubahHari(hari) { it.copy(buka = buka) }

    fun ubahJamBuka(hari: Int, jam: String) = ubahHari(hari) { it.copy(jamBuka = jam) }

    fun ubahJamTutup(hari: Int, jam: String) = ubahHari(hari) { it.copy(jamTutup = jam) }

    /**
     * "Pakai jam ini untuk semua hari buka". Mengembalikan jumlah hari yang berubah
     * supaya layar bisa menampilkan pesan yang pas.
     */
    fun salinKeSemua(hari: Int): Int {
        val sumber = _state.value.jadwal.first { it.hari == hari }
        var berubah = 0
        _state.update { s ->
            s.copy(
                jadwal = s.jadwal.map {
                    if (it.buka && it.hari != hari && (it.jamBuka != sumber.jamBuka || it.jamTutup != sumber.jamTutup)) {
                        berubah++
                        it.copy(jamBuka = sumber.jamBuka, jamTutup = sumber.jamTutup)
                    } else {
                        it
                    }
                },
                error = emptyMap(),
            )
        }
        return berubah
    }

    fun simpan() {
        val s = _state.value
        if (s.menyimpan) return

        // Dicek di aplikasi dulu supaya pesan muncul tanpa menunggu server.
        val error = JadwalToko.periksa(s.jadwal)
        if (error.isNotEmpty()) {
            _state.update { it.copy(error = error) }
            return
        }

        _state.update { it.copy(menyimpan = true) }
        viewModelScope.launch {
            when (val hasil = repository.ubahJamOperasional(s.jadwal)) {
                is ApiResult.Success -> {
                    _state.update { isiDari(it, hasil.data).copy(menyimpan = false) }
                    _events.send(FormEvent.Success("Jam operasional disimpan"))
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(menyimpan = false, error = errorDariServer(it.jadwal, hasil.fieldErrors)) }
                    _events.send(FormEvent.Failure(hasil.message))
                }
            }
        }
    }

    private fun ubahHari(hari: Int, ubah: (JadwalHari) -> JadwalHari) = _state.update { s ->
        s.copy(
            jadwal = s.jadwal.map { if (it.hari == hari) ubah(it) else it },
            error = s.error - hari - JadwalToko.ERROR_UMUM,
        )
    }

    private fun isiDari(s: JamOperasionalUiState, data: JamOperasional?): JamOperasionalUiState {
        if (data == null) return s
        // Jam hari libur yang kosong diisi jam bawaan, supaya saat hari itu dibuka kolomnya sudah terisi.
        val bawaan = JadwalToko.bawaan().associateBy { it.hari }
        val jadwal = (1..7).map { hari ->
            val h = data.jadwal.firstOrNull { it.hari == hari } ?: bawaan.getValue(hari)
            h.copy(
                jamBuka = h.jamBuka ?: bawaan.getValue(hari).jamBuka,
                jamTutup = h.jamTutup ?: bawaan.getValue(hari).jamTutup,
            )
        }
        return s.copy(jadwal = jadwal, status = data.status ?: s.status, error = emptyMap())
    }

    /** Kunci error server "jadwal.0.jam_tutup" diubah ke nomor hari baris ke-0. */
    private fun errorDariServer(jadwal: List<JadwalHari>, fieldErrors: Map<String, String>): Map<Int, String> =
        fieldErrors.mapNotNull { (kunci, pesan) ->
            val indeks = Regex("""jadwal\.(\d+)\.""").find(kunci)?.groupValues?.get(1)?.toIntOrNull()
            when {
                indeks != null -> jadwal.getOrNull(indeks)?.hari?.let { it to pesan }
                kunci == "jadwal" -> JadwalToko.ERROR_UMUM to pesan
                else -> null
            }
        }.toMap()
}
