package com.example.toko_kelontong.ui.kas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.TutupKas
import com.example.toko_kelontong.data.model.TutupKasHariIni
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.TutupKasRepository
import com.example.toko_kelontong.ui.common.FormEvent
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.digitsOnly
import com.example.toko_kelontong.ui.common.formatHarga
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TutupKasUiState(
    val muat: UiState<Unit> = UiState.Loading,
    val hariIni: TutupKasHariIni = TutupKasHariIni(),
    val riwayat: List<TutupKas> = emptyList(),
    val form: FormTutupKas = FormTutupKas(),
    /** true: tampilkan form. false: tampilkan ringkasan "Kas hari ini sudah ditutup". */
    val mengisi: Boolean = true,
    val errors: Map<KolomTutupKas, String> = emptyMap(),
    val menyimpan: Boolean = false,
) {
    val sudahDitutup: TutupKas? get() = hariIni.tutupKas
}

class TutupKasViewModel(private val repository: TutupKasRepository) : ViewModel() {

    private val _state = MutableStateFlow(TutupKasUiState())
    val state: StateFlow<TutupKasUiState> = _state.asStateFlow()

    private val _events = Channel<FormEvent>(Channel.BUFFERED)
    val events: Flow<FormEvent> = _events.receiveAsFlow()

    init {
        muat()
    }

    /** Data hari ini dan riwayat diambil bersamaan. */
    fun muat() {
        _state.update { it.copy(muat = UiState.Loading) }
        viewModelScope.launch {
            val hariIni = async { repository.hariIni() }
            val riwayat = async { repository.riwayat() }

            val hasilHariIni = hariIni.await()
            val hasilRiwayat = riwayat.await()
            val gagal = listOf(hasilHariIni, hasilRiwayat).filterIsInstance<ApiResult.Error>().firstOrNull()
            if (gagal != null) {
                _state.update { it.copy(muat = UiState.Error(gagal.message)) }
                return@launch
            }

            val data = (hasilHariIni as ApiResult.Success).data ?: TutupKasHariIni()
            _state.update {
                it.copy(
                    muat = UiState.Success(Unit),
                    hariIni = data,
                    riwayat = (hasilRiwayat as ApiResult.Success).data.orEmpty(),
                    form = FormTutupKas.baru(data.modalAwalSaran),
                    mengisi = data.tutupKas == null,
                    errors = emptyMap(),
                )
            }
        }
    }

    fun ubahModal(nilai: String) = ubah(KolomTutupKas.Modal) { it.copy(modalAwal = formatHarga(nilai.take(11))) }
    fun geser(pecahan: Int, langkah: Int) = ubah(KolomTutupKas.Pecahan) { it.geser(pecahan, langkah) }
    fun ketik(pecahan: Int, nilai: String) = ubah(KolomTutupKas.Pecahan) {
        it.ketik(pecahan, nilai.digitsOnly(4).toIntOrNull() ?: 0)
    }
    fun kosongkan() = ubah(KolomTutupKas.Pecahan) { it.copy(jumlah = emptyMap()) }
    fun ubahCatatan(nilai: String) = ubah(KolomTutupKas.Catatan) { it.copy(catatan = nilai.take(120)) }

    /** "Hitung ulang": buka form lagi dengan isian yang tersimpan. */
    fun hitungUlang() = _state.update { s ->
        val tersimpan = s.sudahDitutup ?: return@update s
        s.copy(mengisi = true, form = FormTutupKas.dari(tersimpan), errors = emptyMap())
    }

    /** Batal hitung ulang, kembali ke ringkasan. */
    fun batalHitungUlang() = _state.update { if (it.sudahDitutup != null) it.copy(mengisi = false, errors = emptyMap()) else it }

    fun simpan() {
        val s = _state.value
        if (s.menyimpan || s.muat !is UiState.Success) return

        val errors = s.form.validasi(s.hariIni.penjualan)
        if (errors.isNotEmpty()) {
            _state.update { it.copy(errors = errors) }
            _events.trySend(FormEvent.Failure(errors.values.first()))
            return
        }

        _state.update { it.copy(menyimpan = true, errors = emptyMap()) }
        viewModelScope.launch {
            when (val hasil = repository.simpan(s.form.keInput())) {
                is ApiResult.Success -> {
                    _state.update {
                        it.copy(
                            menyimpan = false,
                            mengisi = false,
                            hariIni = it.hariIni.copy(tutupKas = hasil.data),
                        )
                    }
                    _events.send(FormEvent.Success(hasil.message ?: "Tutup kas tersimpan."))
                }
                is ApiResult.Error -> {
                    val perKolom = hasil.fieldErrors.mapNotNull { (key, pesan) ->
                        KolomTutupKas.dariApi(key)?.let { it to pesan }
                    }.toMap()
                    _state.update { it.copy(menyimpan = false, errors = perKolom) }
                    _events.send(FormEvent.Failure(hasil.message))
                }
            }
        }
    }

    private fun ubah(kolom: KolomTutupKas, ubah: (FormTutupKas) -> FormTutupKas) = _state.update {
        it.copy(form = ubah(it.form), errors = it.errors - kolom)
    }
}
