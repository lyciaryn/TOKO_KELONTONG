package com.example.toko_kelontong.ui.toko

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.AkunQris
import com.example.toko_kelontong.data.model.PengaturanPembayaran
import com.example.toko_kelontong.data.model.PickedImage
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

enum class Metode(val label: String) { Tunai("Tunai"), Transfer("Transfer bank"), Qris("QRIS") }

/** Isi lembar "Pasang QRIS". */
data class PasangQrisState(
    /** true selama gambar sedang dicari kode QR-nya. */
    val membaca: Boolean = false,
    /** Potongan kode QR yang akan diunggah. */
    val gambar: PickedImage? = null,
    val payload: String? = null,
    val info: InfoQris? = null,
    /** Masalah pada gambar/kode (tidak ketemu, bukan QRIS, dinamis). Selama ada, tombol Pasang ditolak. */
    val masalah: String? = null,
    val nama: String = "",
    val namaError: String? = null,
    val pakaiDiKasir: Boolean = true,
    val menyimpan: Boolean = false,
    /** Gambar asli, dipakai untuk "Atur potongan manual". */
    val foto: Bitmap? = null,
    /** Non-null selama pemilik mengatur kotak potong di atas [foto]. */
    val kotak: KotakPotong? = null,
    /** Potongan terakhir dibuat manual (pil "Dipotong manual"). */
    val manual: Boolean = false,
)

data class MetodePembayaranUiState(
    val muat: UiState<Unit> = UiState.Loading,
    val data: PengaturanPembayaran = PengaturanPembayaran(),
    /** true selama saklar / pilih QRIS / copot sedang dikirim, supaya tidak diketuk dua kali. */
    val sibuk: Boolean = false,
    /** Lembar yang sedang terbuka (paling banyak satu). */
    val pasang: PasangQrisState? = null,
    val konfirmasiCopot: AkunQris? = null,
    val lihat: AkunQris? = null,
)

class MetodePembayaranViewModel(private val repository: TokoRepository) : ViewModel() {

    private val _state = MutableStateFlow(MetodePembayaranUiState())
    val state: StateFlow<MetodePembayaranUiState> = _state.asStateFlow()

    private val _events = Channel<FormEvent>(Channel.BUFFERED)
    val events: Flow<FormEvent> = _events.receiveAsFlow()

    init {
        muat()
    }

    fun muat() {
        _state.update { it.copy(muat = UiState.Loading) }
        viewModelScope.launch {
            when (val hasil = repository.pembayaran()) {
                is ApiResult.Success -> _state.update {
                    it.copy(muat = UiState.Success(Unit), data = hasil.data ?: PengaturanPembayaran())
                }
                is ApiResult.Error -> _state.update { it.copy(muat = UiState.Error(hasil.message)) }
            }
        }
    }

    // ---- Saklar metode ----

    fun ubahSaklar(metode: Metode, nyala: Boolean) {
        val s = _state.value
        if (s.sibuk) return
        val lama = s.data
        val baru = when (metode) {
            Metode.Tunai -> lama.copy(tunaiAktif = nyala)
            Metode.Transfer -> lama.copy(transferAktif = nyala)
            Metode.Qris -> lama.copy(qrisAktif = nyala)
        }
        // Aturan yang sama dicek server; di sini supaya pemilik langsung tahu tanpa menunggu jaringan.
        if (!nyala && baru.jumlahBisaDipakai() == 0) {
            kirim(FormEvent.Failure("${metode.label} tidak bisa dimatikan. Minimal satu metode pembayaran harus tetap aktif."))
            return
        }

        // Saklar langsung berubah di layar, lalu dikembalikan kalau server menolak.
        _state.update { it.copy(data = baru, sibuk = true) }
        viewModelScope.launch {
            when (val hasil = repository.ubahPembayaran(baru.tunaiAktif, baru.transferAktif, baru.qrisAktif)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(data = hasil.data ?: baru, sibuk = false) }
                    val catatan = if (metode == Metode.Qris && nyala && !baru.qrisSiap) {
                        ". Pasang QRIS dulu supaya muncul di kasir."
                    } else {
                        " di kasir"
                    }
                    kirim(FormEvent.Success("${metode.label} ${if (nyala) "diaktifkan" else "dimatikan"}$catatan"))
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(data = lama, sibuk = false) }
                    kirim(FormEvent.Failure(hasil.message))
                }
            }
        }
    }

    // ---- Daftar QRIS ----

    fun pakai(akun: AkunQris) {
        if (akun.dipakaiDiKasir || _state.value.sibuk) return
        jalankan { repository.pakaiQris(akun.idQris) }
    }

    fun mintaCopot(akun: AkunQris) {
        val data = _state.value.data
        if (akun.dipakaiDiKasir && data.qrisAktif && !data.tunaiAktif && !data.transferAktif) {
            kirim(FormEvent.Failure("QRIS ini satu-satunya metode bayar yang aktif. Nyalakan Tunai atau Transfer dulu sebelum mencopotnya."))
            return
        }
        _state.update { it.copy(konfirmasiCopot = akun) }
    }

    fun copot() {
        val akun = _state.value.konfirmasiCopot ?: return
        jalankan(setelahBerhasil = { it.copy(konfirmasiCopot = null) }) { repository.copotQris(akun.idQris) }
    }

    fun lihat(akun: AkunQris?) = _state.update { it.copy(lihat = akun) }

    fun tutupKonfirmasi() = _state.update { it.copy(konfirmasiCopot = null) }

    // ---- Lembar Pasang QRIS ----

    fun bukaPasang() = _state.update { it.copy(pasang = PasangQrisState()) }

    fun tutupPasang() = _state.update { if (it.pasang?.menyimpan == true) it else it.copy(pasang = null) }

    fun mulaiMembaca() = ubahPasang { it.copy(membaca = true, masalah = null) }

    /** Hasil dari [bacaQrisDariGambar]. Isi kode dibaca dulu di sini untuk pratinjau nama merchant dan NMID. */
    fun hasilBaca(hasil: HasilBacaGambar) = ubahPasang { p ->
        when (hasil) {
            is HasilBacaGambar.Gagal -> p.copy(
                membaca = false, gambar = null, payload = null, info = null, masalah = hasil.alasan,
                foto = hasil.foto, kotak = null, manual = hasil.manual,
            )
            is HasilBacaGambar.Terbaca -> {
                val info = IsiQris.baca(hasil.payload)
                p.copy(
                    membaca = false,
                    foto = hasil.foto,
                    kotak = null,
                    manual = hasil.manual,
                    gambar = hasil.gambar,
                    payload = hasil.payload,
                    info = info,
                    masalah = when {
                        info == null -> "Ini bukan QRIS. Isi kodenya: ${hasil.payload.take(60)}"
                        !info.statis -> "Ini QRIS dinamis yang hanya berlaku sekali bayar. Pakai QRIS statis dari bank atau e-wallet."
                        !info.checksumCocok -> "Kode QRIS tidak terbaca utuh. Coba foto yang lebih jelas."
                        else -> null
                    },
                    // Nama diisi otomatis dari nama merchant, kecuali pemilik sudah mengetik sendiri.
                    nama = p.nama.ifBlank { info?.namaMerchant?.takeIf { it.isNotBlank() }?.let { "QRIS ${judul(it)}" }.orEmpty() },
                )
            }
        }
    }

    /** "Atur potongan manual": tampilkan kotak potong di tengah gambar asli. */
    fun mulaiPotong() = ubahPasang { p ->
        val foto = p.foto ?: return@ubahPasang p
        p.copy(kotak = KotakPotong.tengah(foto.width, foto.height))
    }

    fun ubahKotak(kotak: KotakPotong) = ubahPasang { it.copy(kotak = kotak) }

    fun batalPotong() = ubahPasang { it.copy(kotak = null) }

    fun ubahNama(nama: String) = ubahPasang { it.copy(nama = nama, namaError = null) }

    fun ubahPakaiDiKasir(pakai: Boolean) = ubahPasang { it.copy(pakaiDiKasir = pakai) }

    fun pasang() {
        val p = _state.value.pasang ?: return
        if (p.menyimpan || p.membaca) return
        val nama = p.nama.trim()

        when {
            p.gambar == null || p.payload == null -> {
                ubahPasang { it.copy(masalah = it.masalah ?: "Pilih gambar QRIS dulu.") }
                return
            }
            p.masalah != null -> {
                kirim(FormEvent.Failure(p.masalah))
                return
            }
            nama.length < 3 -> {
                ubahPasang { it.copy(namaError = "Beri nama minimal 3 huruf, mis. nama bank") }
                return
            }
            _state.value.data.akunQris.any { it.namaQris.equals(nama, ignoreCase = true) } -> {
                ubahPasang { it.copy(namaError = "Nama ini sudah dipakai QRIS lain") }
                return
            }
        }

        ubahPasang { it.copy(menyimpan = true) }
        viewModelScope.launch {
            when (val hasil = repository.pasangQris(p.gambar!!, p.payload!!, nama, p.pakaiDiKasir)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(data = hasil.data ?: it.data, pasang = null) }
                    kirim(FormEvent.Success(hasil.message ?: "$nama terpasang"))
                }
                is ApiResult.Error -> {
                    ubahPasang {
                        it.copy(
                            menyimpan = false,
                            namaError = hasil.fieldErrors["nama_qris"],
                            masalah = hasil.fieldErrors["payload_qr"] ?: hasil.fieldErrors["gambar"] ?: it.masalah,
                        )
                    }
                    if (hasil.fieldErrors.isEmpty()) kirim(FormEvent.Failure(hasil.message))
                }
            }
        }
    }

    /** Kirim satu aksi yang membalas data pengaturan lengkap, lalu tampilkan pesan dari server. */
    private fun jalankan(
        setelahBerhasil: (MetodePembayaranUiState) -> MetodePembayaranUiState = { it },
        aksi: suspend () -> ApiResult<PengaturanPembayaran>,
    ) {
        _state.update { it.copy(sibuk = true) }
        viewModelScope.launch {
            when (val hasil = aksi()) {
                is ApiResult.Success -> {
                    _state.update { setelahBerhasil(it.copy(data = hasil.data ?: it.data, sibuk = false)) }
                    hasil.message?.let { kirim(FormEvent.Success(it)) }
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(sibuk = false, konfirmasiCopot = null) }
                    kirim(FormEvent.Failure(hasil.message))
                }
            }
        }
    }

    private fun ubahPasang(ubah: (PasangQrisState) -> PasangQrisState) =
        _state.update { s -> s.pasang?.let { s.copy(pasang = ubah(it)) } ?: s }

    private fun kirim(event: FormEvent) {
        viewModelScope.launch { _events.send(event) }
    }

    /** "TOKO BERKAH SARI" → "Toko Berkah Sari". */
    private fun judul(teks: String) =
        teks.lowercase().split(" ").joinToString(" ") { kata -> kata.replaceFirstChar { it.uppercase() } }
}
