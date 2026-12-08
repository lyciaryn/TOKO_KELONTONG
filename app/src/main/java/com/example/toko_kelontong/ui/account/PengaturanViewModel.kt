package com.example.toko_kelontong.ui.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.AturanToko
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.AuthRepository
import com.example.toko_kelontong.data.repository.CategoryRepository
import com.example.toko_kelontong.data.repository.KasirRepository
import com.example.toko_kelontong.data.repository.ProductRepository
import com.example.toko_kelontong.data.repository.TokoRepository
import com.example.toko_kelontong.ui.toko.JadwalToko
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PengaturanUiState(
    /** Nomor HP untuk keterangan baris "Edit profil". Null kalau belum dimuat. */
    val noHp: String? = null,
    /** Pilihan notifikasi akun ini, mis. {"stok_menipis": true}. Kosong = belum dimuat. */
    val preferensi: Map<String, Boolean> = emptyMap(),
    /** "2 akun · 1 aktif" untuk baris Kelola kasir (khusus pemilik). */
    val ringkasanKasir: String? = null,
    /** Nama toko untuk keterangan baris "Profil toko" (khusus pemilik). */
    val namaToko: String? = null,
    /** "Sen–Sab 06.00–21.30 · Min libur" untuk baris "Jam operasional" (khusus pemilik). */
    val ringkasanJam: String? = null,
    /** "Aktif: Tunai, QRIS · QRIS BRI" untuk baris "Metode pembayaran & QRIS" (khusus pemilik). */
    val ringkasanPembayaran: String? = null,
    /** "18 satuan" dan "7 kategori" untuk baris Satuan dan Kategori produk (khusus pemilik). */
    val jumlahSatuan: Int? = null,
    val jumlahKategori: Int? = null,
    /** Stok minimum bawaan & batas transaksi besar (khusus pemilik). Null kalau belum dimuat. */
    val aturan: AturanToko? = null,
    /** Pesan error sekali tampil (toast), mis. gagal menyimpan pilihan notifikasi. */
    val pesanError: String? = null,
)

class PengaturanViewModel(
    private val authRepository: AuthRepository,
    private val kasirRepository: KasirRepository,
    private val tokoRepository: TokoRepository,
    private val pemilik: Boolean,
    private val productRepository: ProductRepository? = null,
    private val categoryRepository: CategoryRepository? = null,
) : ViewModel() {

    private val _state = MutableStateFlow(PengaturanUiState())
    val state: StateFlow<PengaturanUiState> = _state.asStateFlow()

    /** Ambil data akun (nomor HP + pilihan notifikasi) dan, untuk pemilik, jumlah kasir serta nama toko. */
    fun muat() {
        viewModelScope.launch {
            val hasil = authRepository.me()
            if (hasil is ApiResult.Success) {
                val pengguna = hasil.data
                _state.update {
                    it.copy(
                        noHp = pengguna?.noHp.orEmpty(),
                        preferensi = pengguna?.preferensiNotifikasi.orEmpty(),
                    )
                }
            }
        }
        if (pemilik) {
            viewModelScope.launch {
                val hasil = kasirRepository.daftar()
                if (hasil is ApiResult.Success) {
                    val daftar = hasil.data.orEmpty()
                    _state.update {
                        it.copy(ringkasanKasir = "${daftar.size} akun · ${daftar.count { k -> k.isAktif }} aktif")
                    }
                }
            }
            viewModelScope.launch {
                val hasil = tokoRepository.profil()
                if (hasil is ApiResult.Success) {
                    _state.update { it.copy(namaToko = hasil.data?.namaToko?.takeIf { n -> n.isNotBlank() }) }
                }
            }
            viewModelScope.launch {
                val hasil = tokoRepository.jamOperasional()
                if (hasil is ApiResult.Success) {
                    _state.update { it.copy(ringkasanJam = hasil.data?.jadwal?.let(JadwalToko::ringkasan)) }
                }
            }
            viewModelScope.launch {
                val satuan = productRepository?.units() as? ApiResult.Success
                if (satuan != null) _state.update { it.copy(jumlahSatuan = satuan.data?.size) }
            }
            viewModelScope.launch {
                val kategori = categoryRepository?.getAll() as? ApiResult.Success
                if (kategori != null) _state.update { it.copy(jumlahKategori = kategori.data?.data?.size) }
            }
            viewModelScope.launch {
                val hasil = tokoRepository.aturan()
                if (hasil is ApiResult.Success) _state.update { it.copy(aturan = hasil.data) }
            }
            viewModelScope.launch {
                val hasil = tokoRepository.pembayaran()
                val data = (hasil as? ApiResult.Success)?.data ?: return@launch
                val aktif = listOfNotNull(
                    "Tunai".takeIf { data.tunaiAktif },
                    "Transfer".takeIf { data.transferAktif },
                    "QRIS".takeIf { data.qrisAktif },
                )
                val qris = data.qrisDipakai?.takeIf { data.qrisAktif }?.let { " · ${it.namaQris}" }.orEmpty()
                _state.update { it.copy(ringkasanPembayaran = "Aktif: ${aktif.joinToString(", ")}$qris") }
            }
        }
    }

    /** Saklar notifikasi diketuk. Tampilan langsung berubah, lalu dikembalikan kalau server menolak. */
    fun ubahPreferensi(kunci: List<String>, nyala: Boolean) {
        val lama = _state.value.preferensi
        val perubahan = kunci.associateWith { nyala }
        _state.update { it.copy(preferensi = lama + perubahan) }

        viewModelScope.launch {
            when (val hasil = authRepository.ubahPreferensiNotifikasi(perubahan)) {
                is ApiResult.Success -> hasil.data?.let { data ->
                    _state.update { it.copy(preferensi = data.preferensiNotifikasi) }
                }
                is ApiResult.Error -> _state.update { it.copy(preferensi = lama, pesanError = hasil.message) }
            }
        }
    }

    /**
     * Chip stok minimum bawaan atau batas transaksi besar diketuk. Sama seperti saklar notifikasi:
     * tampilan langsung berubah, lalu dikembalikan kalau server menolak.
     */
    fun ubahAturan(baru: AturanToko) {
        val lama = _state.value.aturan ?: return
        _state.update { it.copy(aturan = baru) }
        viewModelScope.launch {
            when (val hasil = tokoRepository.ubahAturan(baru)) {
                is ApiResult.Success -> hasil.data?.let { data -> _state.update { it.copy(aturan = data) } }
                is ApiResult.Error -> _state.update { it.copy(aturan = lama, pesanError = hasil.message) }
            }
        }
    }

    fun pesanErrorDitampilkan() = _state.update { it.copy(pesanError = null) }
}
