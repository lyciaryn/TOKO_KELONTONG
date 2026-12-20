package com.example.toko_kelontong.ui.toko

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.PickedImage
import com.example.toko_kelontong.data.model.ProfilToko
import com.example.toko_kelontong.data.model.StatusToko
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.TokoRepository
import com.example.toko_kelontong.ui.common.FormEvent
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.Validators
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Logo di form. Logo yang dipilih belum langsung diunggah; baru dikirim saat tombol Simpan ditekan,
 * sama seperti foto di form produk.
 */
data class LogoState(
    /** Logo yang sekarang tersimpan di server. */
    val urlServer: String? = null,
    /** Logo baru yang dipilih dari galeri, menunggu disimpan. */
    val baru: PickedImage? = null,
    /** true kalau pemilik menekan "Hapus logo" dan belum disimpan. */
    val dihapus: Boolean = false,
) {
    /** Yang ditampilkan di kotak logo: gambar baru (bytes), logo server, atau null (ikon toko). */
    val model: Any? get() = baru?.bytes ?: urlServer?.takeUnless { dihapus }
}

data class ProfilTokoUiState(
    /** Status memuat profil pertama kali. Success berarti form siap diisi. */
    val muat: UiState<Unit> = UiState.Loading,
    val nama: String = "",
    val alamat: String = "",
    val noWhatsapp: String = "",
    val logo: LogoState = LogoState(),
    val namaError: String? = null,
    val alamatError: String? = null,
    val noWhatsappError: String? = null,
    val logoError: String? = null,
    /** Untuk pil "Buka · tutup pukul 21.00" di bawah nama toko. Null kalau gagal dimuat. */
    val status: StatusToko? = null,
    /** "Sen–Jum 06.00–21.00 · Sab 07.00–22.00" untuk baris "Atur jadwal mingguan". */
    val ringkasanJam: String? = null,
    val menyimpan: Boolean = false,
)

class ProfilTokoViewModel(private val repository: TokoRepository) : ViewModel() {

    private val _state = MutableStateFlow(ProfilTokoUiState())
    val state: StateFlow<ProfilTokoUiState> = _state.asStateFlow()

    private val _events = Channel<FormEvent>(Channel.BUFFERED)
    val events: Flow<FormEvent> = _events.receiveAsFlow()

    init {
        muat()
    }

    fun muat() {
        _state.update { it.copy(muat = UiState.Loading) }
        viewModelScope.launch {
            when (val hasil = repository.profil()) {
                // data null = toko belum punya profil, form dibiarkan kosong.
                is ApiResult.Success -> _state.update { isiDari(it, hasil.data).copy(muat = UiState.Success(Unit)) }
                is ApiResult.Error -> _state.update { it.copy(muat = UiState.Error(hasil.message)) }
            }
        }
        // Status buka/tutup hanya hiasan; kalau gagal, pilnya tidak ditampilkan.
        viewModelScope.launch {
            val status = repository.status()
            if (status is ApiResult.Success) _state.update { it.copy(status = status.data) }
        }
        muatRingkasanJam()
    }

    /** Dipanggil lagi saat kembali dari layar Jam operasional supaya ringkasannya ikut berubah. */
    fun muatRingkasanJam() {
        viewModelScope.launch {
            val jam = repository.jamOperasional()
            if (jam is ApiResult.Success) _state.update { it.copy(ringkasanJam = jam.data?.jadwal?.let(JadwalToko::ringkasan)) }
        }
    }

    fun ubahNama(v: String) = _state.update { it.copy(nama = v, namaError = null) }
    fun ubahAlamat(v: String) = _state.update { it.copy(alamat = v, alamatError = null) }
    fun ubahNoWhatsapp(v: String) = _state.update { it.copy(noWhatsapp = v, noWhatsappError = null) }

    fun logoDipilih(gambar: PickedImage) = _state.update {
        it.copy(logo = it.logo.copy(baru = gambar, dihapus = false), logoError = null)
    }

    fun logoDitolak(alasan: String) = _state.update { it.copy(logoError = alasan) }

    fun hapusLogo() = _state.update {
        it.copy(logo = it.logo.copy(baru = null, dihapus = true), logoError = null)
    }

    fun simpan() {
        val s = _state.value
        if (s.menyimpan) return

        val dicek = s.copy(
            namaError = Validators.namaToko(s.nama),
            alamatError = Validators.alamatToko(s.alamat),
            noWhatsappError = Validators.noWhatsapp(s.noWhatsapp),
        )
        if (listOf(dicek.namaError, dicek.alamatError, dicek.noWhatsappError).any { it != null }) {
            _state.value = dicek
            return
        }

        _state.update { it.copy(menyimpan = true) }
        viewModelScope.launch {
            // Profil dulu, baru logo: di database baru, baris profil harus ada sebelum logo bisa diunggah.
            when (val hasil = repository.ubahProfil(s.nama.trim(), s.alamat.trim(), s.noWhatsapp.trim())) {
                is ApiResult.Error -> tolak(hasil)
                is ApiResult.Success -> {
                    var profil = hasil.data
                    val hasilLogo = when {
                        s.logo.baru != null -> repository.unggahLogo(s.logo.baru)
                        s.logo.dihapus && s.logo.urlServer != null -> repository.hapusLogo()
                        else -> null
                    }
                    if (hasilLogo is ApiResult.Success) profil = hasilLogo.data ?: profil

                    _state.update { isiDari(it, profil).copy(menyimpan = false) }
                    _events.send(
                        if (hasilLogo is ApiResult.Error) {
                            FormEvent.Failure("Profil tersimpan, tetapi logo gagal disimpan: ${hasilLogo.message}")
                        } else {
                            FormEvent.Success("Profil toko disimpan")
                        },
                    )
                }
            }
        }
    }

    /** Salin data dari server ke form, dan kosongkan pilihan logo yang sudah tersimpan. */
    private fun isiDari(s: ProfilTokoUiState, profil: ProfilToko?): ProfilTokoUiState {
        if (profil == null) return s
        return s.copy(
            nama = profil.namaToko,
            alamat = profil.alamat,
            noWhatsapp = profil.noWhatsapp,
            logo = LogoState(urlServer = profil.logoUrl),
        )
    }

    private suspend fun tolak(error: ApiResult.Error) {
        _state.update {
            it.copy(
                menyimpan = false,
                namaError = error.fieldErrors["nama_toko"],
                alamatError = error.fieldErrors["alamat"],
                noWhatsappError = error.fieldErrors["no_whatsapp"],
            )
        }
        _events.send(
            FormEvent.Failure(if (error.fieldErrors.isEmpty()) error.message else "Periksa lagi kolom yang ditandai merah."),
        )
    }
}
