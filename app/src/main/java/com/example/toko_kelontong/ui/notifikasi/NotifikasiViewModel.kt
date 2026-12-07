package com.example.toko_kelontong.ui.notifikasi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.Notifikasi
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.NotifikasiRepository
import com.example.toko_kelontong.ui.common.FormEvent
import com.example.toko_kelontong.ui.common.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FilterNotifikasi { Semua, BelumDibaca }

data class NotifikasiUiState(
    val muat: UiState<Unit> = UiState.Loading,
    val filter: FilterNotifikasi = FilterNotifikasi.Semua,
    val daftar: List<Notifikasi> = emptyList(),
    /** Dari server (semua halaman), untuk judul dan label filter. */
    val belumDibaca: Int = 0,
    val halaman: Int = 1,
    val halamanTerakhir: Int = 1,
    /** Jumlah semua notifikasi sesuai filter (bukan hanya yang sudah dimuat). */
    val total: Int = 0,
    /** true selama halaman berikutnya sedang diambil (saat daftar digulir ke bawah). */
    val memuatLagi: Boolean = false,
    val menandaiSemua: Boolean = false,
) {
    val adaLagi: Boolean get() = halaman < halamanTerakhir
}

class NotifikasiViewModel(private val repository: NotifikasiRepository) : ViewModel() {

    private val _state = MutableStateFlow(NotifikasiUiState())
    val state: StateFlow<NotifikasiUiState> = _state.asStateFlow()

    private val _events = Channel<FormEvent>(Channel.BUFFERED)
    val events: Flow<FormEvent> = _events.receiveAsFlow()

    /** Permintaan halaman pertama yang sedang berjalan; dibatalkan kalau filter diganti cepat-cepat. */
    private var permintaan: Job? = null

    init {
        muat()
    }

    /** Ambil ulang dari halaman 1, mis. saat layar dibuka atau filter diganti. */
    fun muat() {
        val filter = _state.value.filter
        permintaan?.cancel()
        _state.update { it.copy(muat = UiState.Loading, memuatLagi = false) }
        permintaan = viewModelScope.launch {
            when (val hasil = repository.daftar(1, filter == FilterNotifikasi.BelumDibaca)) {
                is ApiResult.Success -> {
                    val isi = hasil.data
                    _state.update {
                        it.copy(
                            muat = UiState.Success(Unit),
                            daftar = isi?.data.orEmpty(),
                            belumDibaca = isi?.jumlahBelumDibaca ?: 0,
                            halaman = isi?.halaman ?: 1,
                            halamanTerakhir = isi?.halamanTerakhir ?: 1,
                            total = isi?.total ?: 0,
                        )
                    }
                }
                is ApiResult.Error -> _state.update { it.copy(muat = UiState.Error(hasil.message)) }
            }
        }
    }

    fun ubahFilter(filter: FilterNotifikasi) {
        if (filter == _state.value.filter) return
        _state.update { it.copy(filter = filter) }
        muat()
    }

    /** Dipanggil saat baris terakhir terlihat. Server mengirim 20 notifikasi per halaman. */
    fun muatLagi() {
        val s = _state.value
        if (!s.adaLagi || s.memuatLagi || s.muat !is UiState.Success) return
        _state.update { it.copy(memuatLagi = true) }
        viewModelScope.launch {
            when (val hasil = repository.daftar(s.halaman + 1, s.filter == FilterNotifikasi.BelumDibaca)) {
                is ApiResult.Success -> _state.update { st ->
                    val isi = hasil.data
                    // Notifikasi baru bisa masuk di antara dua permintaan dan menggeser halaman; buang yang dobel.
                    val sudahAda = st.daftar.map { it.idNotifikasi }.toSet()
                    st.copy(
                        daftar = st.daftar + isi?.data.orEmpty().filter { it.idNotifikasi !in sudahAda },
                        halaman = isi?.halaman ?: st.halaman,
                        halamanTerakhir = isi?.halamanTerakhir ?: st.halamanTerakhir,
                        belumDibaca = isi?.jumlahBelumDibaca ?: st.belumDibaca,
                        total = isi?.total ?: st.total,
                        memuatLagi = false,
                    )
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(memuatLagi = false) }
                    _events.send(FormEvent.Failure(hasil.message))
                }
            }
        }
    }

    /**
     * Baris diketuk: langsung tampil sudah dibaca, lalu dikirim ke server. Kalau gagal pun tidak
     * dikembalikan, karena paling buruk notifikasi itu muncul lagi sebagai belum dibaca nanti.
     */
    fun tandaiDibaca(notifikasi: Notifikasi) {
        if (notifikasi.dibaca) return
        _state.update { st ->
            st.copy(
                daftar = st.daftar.map { if (it.idNotifikasi == notifikasi.idNotifikasi) it.copy(dibaca = true) else it },
                belumDibaca = (st.belumDibaca - 1).coerceAtLeast(0),
            )
        }
        viewModelScope.launch { repository.baca(notifikasi.idNotifikasi) }
    }

    fun tandaiSemuaDibaca() {
        if (_state.value.menandaiSemua) return
        _state.update { it.copy(menandaiSemua = true) }
        viewModelScope.launch {
            when (val hasil = repository.bacaSemua()) {
                is ApiResult.Success -> {
                    _state.update { st ->
                        st.copy(
                            menandaiSemua = false,
                            belumDibaca = 0,
                            // Di filter "Belum dibaca" daftarnya jadi kosong; di "Semua" tinggal diberi tanda dibaca.
                            daftar = if (st.filter == FilterNotifikasi.BelumDibaca) emptyList() else st.daftar.map { it.copy(dibaca = true) },
                            halamanTerakhir = if (st.filter == FilterNotifikasi.BelumDibaca) 1 else st.halamanTerakhir,
                            total = if (st.filter == FilterNotifikasi.BelumDibaca) 0 else st.total,
                        )
                    }
                    _events.send(FormEvent.Success("Semua notifikasi ditandai dibaca"))
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(menandaiSemua = false) }
                    _events.send(FormEvent.Failure(hasil.message))
                }
            }
        }
    }
}
