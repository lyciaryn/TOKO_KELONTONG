package com.example.toko_kelontong.ui.kasir

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.Kasir
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.KasirRepository
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.Validators
import com.example.toko_kelontong.ui.components.JenisToast
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

/** Lembar bawah yang sedang terbuka di layar Kelola Kasir. Setiap jenis membawa datanya sendiri. */
sealed interface LembarKasir {
    val kasir: Kasir

    /** Detail kasir: status, total transaksi, dan menu aksi. */
    data class Detail(override val kasir: Kasir) : LembarKasir

    data class Ubah(
        override val kasir: Kasir,
        val nama: String = kasir.nama,
        val noHp: String = kasir.noHp.orEmpty(),
        val namaError: String? = null,
        val noHpError: String? = null,
    ) : LembarKasir

    /** Password sementara hasil reset, untuk diberikan ke kasir. */
    data class PasswordBaru(override val kasir: Kasir, val password: String) : LembarKasir

    /** Konfirmasi hapus (kasir belum punya transaksi). */
    data class Hapus(override val kasir: Kasir) : LembarKasir

    /** Kasir sudah bertransaksi, jadi hanya bisa dinonaktifkan. */
    data class TidakBisaDihapus(override val kasir: Kasir) : LembarKasir
}

data class PesanKasir(val teks: String, val jenis: JenisToast = JenisToast.Sukses)

data class KelolaKasirUiState(
    val cari: String = "",
    val daftar: UiState<List<Kasir>> = UiState.Loading,
    val lembar: LembarKasir? = null,
    /** Sedang menunggu jawaban server untuk aksi di lembar (tombol dikunci). */
    val memproses: Boolean = false,
    /** Pesan error di dalam lembar Ubah, mis. gagal tersimpan. */
    val lembarError: String? = null,
    /** Pesan singkat sekali tampil (toast), mis. "Dimas dinonaktifkan". */
    val pesan: PesanKasir? = null,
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
            // Skeleton hanya ditampilkan kalau belum ada data sama sekali.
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

    /** Dipanggil saat kembali dari layar Tambah kasir, membawa pesan berhasilnya. */
    fun muatUlang(pesan: String? = null) {
        _state.update { it.copy(pesan = pesan?.let { p -> PesanKasir(p) }) }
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

    fun pesanDitampilkan() = _state.update { it.copy(pesan = null) }

    // ---------- Buka / tutup lembar ----------

    fun pilihKasir(kasir: Kasir) = buka(LembarKasir.Detail(kasir))
    fun bukaUbah(kasir: Kasir) = buka(LembarKasir.Ubah(kasir))

    /** Kasir yang sudah bertransaksi tidak boleh dihapus (riwayat harus utuh). */
    fun bukaHapus(kasir: Kasir) = buka(
        if (kasir.totalTransaksi > 0) LembarKasir.TidakBisaDihapus(kasir) else LembarKasir.Hapus(kasir)
    )

    private fun buka(lembar: LembarKasir) = _state.update { it.copy(lembar = lembar, lembarError = null) }

    fun tutupLembar() = _state.update { if (it.memproses) it else it.copy(lembar = null, lembarError = null) }

    // ---------- Aksi ----------

    fun ubahStatus(kasir: Kasir) {
        val aktifkan = !kasir.isAktif
        proses {
            when (val result = repository.ubahStatus(kasir.idPengguna, aktifkan)) {
                is ApiResult.Success -> {
                    val baru = result.data ?: kasir.copy(status = if (aktifkan) "aktif" else "nonaktif")
                    gantiDiDaftar(baru)
                    val nama = namaDepan(kasir)
                    selesai(
                        if (aktifkan) PesanKasir("$nama aktif kembali") else PesanKasir("$nama dinonaktifkan", JenisToast.Info)
                    )
                }
                is ApiResult.Error -> gagalToast(result)
            }
        }
    }

    /**
     * Seperti prototype: aplikasi membuat password sementara sendiri (mis. "laris-4821"),
     * mengirimnya ke server, lalu menampilkannya supaya pemilik bisa memberikannya ke kasir.
     */
    fun resetPassword(kasir: Kasir) {
        val password = buatPasswordSementara("laris")
        proses {
            when (val result = repository.resetPassword(kasir.idPengguna, password, password)) {
                is ApiResult.Success -> {
                    // Kunci akun ikut terbuka dan hitungan salah password kembali nol.
                    val baru = kasir.copy(terkunciSampai = null, gagalLogin = 0)
                    gantiDiDaftar(baru)
                    _state.update { it.copy(lembar = LembarKasir.PasswordBaru(baru, password)) }
                }
                is ApiResult.Error -> gagalToast(result)
            }
        }
    }

    fun isiUbah(nama: String, noHp: String) = _state.update { s ->
        val l = s.lembar as? LembarKasir.Ubah ?: return@update s
        s.copy(lembar = l.copy(nama = nama, noHp = noHp, namaError = null, noHpError = null))
    }

    fun simpanUbah() {
        val l = _state.value.lembar as? LembarKasir.Ubah ?: return
        val dicek = l.copy(namaError = Validators.nama(l.nama), noHpError = Validators.noHp(l.noHp))
        if (dicek.namaError != null || dicek.noHpError != null) {
            _state.update { it.copy(lembar = dicek) }
            return
        }
        proses {
            when (val result = repository.ubah(l.kasir.idPengguna, l.nama.trim(), l.noHp.trim())) {
                is ApiResult.Success -> {
                    result.data?.let { gantiDiDaftar(it) }
                    selesai(PesanKasir("Data kasir diperbarui"))
                }
                is ApiResult.Error -> _state.update { s ->
                    val ubah = s.lembar as? LembarKasir.Ubah ?: return@update s
                    s.copy(
                        lembar = ubah.copy(namaError = result.fieldErrors["nama"], noHpError = result.fieldErrors["no_hp"]),
                        lembarError = result.message.takeIf { result.fieldErrors.isEmpty() },
                    )
                }
            }
        }
    }

    fun hapus(kasir: Kasir) = proses {
        when (val result = repository.hapus(kasir.idPengguna)) {
            is ApiResult.Success -> {
                hapusDariDaftar(kasir.idPengguna)
                selesai(PesanKasir("Akun kasir dihapus"))
            }
            // 409: ternyata sudah punya transaksi (mis. data di HP belum diperbarui).
            is ApiResult.Error -> if (result.code == 409) {
                _state.update { it.copy(lembar = LembarKasir.TidakBisaDihapus(kasir)) }
            } else {
                gagalToast(result)
            }
        }
    }

    // ---------- Pembantu ----------

    /** Jalankan permintaan ke server sambil menandai lembar "sedang memproses". */
    private fun proses(aksi: suspend () -> Unit) {
        if (_state.value.memproses) return
        _state.update { it.copy(memproses = true, lembarError = null) }
        viewModelScope.launch {
            aksi()
            _state.update { it.copy(memproses = false) }
        }
    }

    private fun selesai(pesan: PesanKasir) = _state.update { it.copy(lembar = null, pesan = pesan) }

    private fun gagalToast(result: ApiResult.Error) =
        _state.update { it.copy(pesan = PesanKasir(result.message, JenisToast.Error)) }

    private fun hapusDariDaftar(id: Int) = _state.update { s ->
        val daftar = s.daftar as? UiState.Success ?: return@update s
        val sisa = daftar.data.filterNot { it.idPengguna == id }
        s.copy(daftar = if (sisa.isEmpty()) UiState.Empty else UiState.Success(sisa))
    }

    /**
     * Ganti satu baris di daftar tanpa memuat ulang dari server. Ringkasan transaksi
     * tidak ikut dikirim di jawaban ubah/status, jadi angka lamanya dipertahankan.
     */
    private fun gantiDiDaftar(baru: Kasir) = _state.update { state ->
        val daftar = state.daftar as? UiState.Success ?: return@update state
        state.copy(
            daftar = UiState.Success(
                daftar.data.map { lama ->
                    if (lama.idPengguna != baru.idPengguna) {
                        lama
                    } else {
                        baru.copy(
                            totalTransaksi = lama.totalTransaksi,
                            transaksiHariIni = lama.transaksiHariIni,
                            omzetHariIni = lama.omzetHariIni,
                        )
                    }
                }
            )
        )
    }

    private fun namaDepan(kasir: Kasir) = kasir.nama.trim().substringBefore(' ')
}

/** Password sementara yang mudah dibacakan, mis. "laris-4821" (10 karakter, ada angkanya). */
fun buatPasswordSementara(awalan: String): String = "$awalan-${Random.nextInt(1000, 10000)}"
