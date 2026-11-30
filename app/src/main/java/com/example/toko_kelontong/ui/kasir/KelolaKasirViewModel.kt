package com.example.toko_kelontong.ui.kasir

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.Kasir
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.KasirRepository
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.Validators
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Dialog yang sedang terbuka di layar Kelola Kasir. Setiap jenis membawa isian sendiri. */
sealed interface DialogKasir {
    val kasir: Kasir

    data class Ubah(
        override val kasir: Kasir,
        val nama: String = kasir.nama,
        val noHp: String = kasir.noHp.orEmpty(),
        val namaError: String? = null,
        val noHpError: String? = null,
    ) : DialogKasir

    data class ResetPassword(
        override val kasir: Kasir,
        val password: String = "",
        val konfirmasi: String = "",
        val passwordError: String? = null,
        val konfirmasiError: String? = null,
    ) : DialogKasir

    data class Hapus(override val kasir: Kasir) : DialogKasir
}

data class KelolaKasirUiState(
    val cari: String = "",
    val daftar: UiState<List<Kasir>> = UiState.Loading,
    /** Id kasir yang sedang diproses (mis. status sedang diubah), supaya tombolnya dikunci. */
    val sedangDiproses: Set<Int> = emptySet(),
    /** Pesan singkat hasil aksi terakhir, mis. "Kasir dinonaktifkan." */
    val pesan: String? = null,
    /** Kasir yang sedang dibuka di lembar aksi bawah (bottom sheet). */
    val kasirDipilih: Kasir? = null,
    val dialog: DialogKasir? = null,
    val dialogMenyimpan: Boolean = false,
    /** Pesan error umum di dalam dialog, mis. kasir tidak bisa dihapus karena sudah bertransaksi. */
    val dialogError: String? = null,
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
        _state.update {
            it.copy(kasirDipilih = null, sedangDiproses = it.sedangDiproses + kasir.idPengguna, pesan = null)
        }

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

    // ---------- Lembar aksi bawah ----------

    fun pilihKasir(kasir: Kasir) = _state.update { it.copy(kasirDipilih = kasir, pesan = null) }

    fun tutupLembar() = _state.update { it.copy(kasirDipilih = null) }

    // ---------- Dialog: buka, isi, tutup ----------

    fun bukaUbah(kasir: Kasir) = bukaDialog(DialogKasir.Ubah(kasir))
    fun bukaResetPassword(kasir: Kasir) = bukaDialog(DialogKasir.ResetPassword(kasir))
    fun bukaHapus(kasir: Kasir) = bukaDialog(DialogKasir.Hapus(kasir))

    private fun bukaDialog(dialog: DialogKasir) = _state.update {
        // Lembar aksi ditutup dulu, lalu dialog yang dipilih dibuka.
        it.copy(kasirDipilih = null, dialog = dialog, dialogError = null, pesan = null)
    }

    fun tutupDialog() = _state.update {
        if (it.dialogMenyimpan) it else it.copy(dialog = null, dialogError = null)
    }

    fun isiUbah(nama: String, noHp: String) = _state.update { s ->
        val d = s.dialog as? DialogKasir.Ubah ?: return@update s
        s.copy(dialog = d.copy(nama = nama, noHp = noHp, namaError = null, noHpError = null))
    }

    fun isiResetPassword(password: String, konfirmasi: String) = _state.update { s ->
        val d = s.dialog as? DialogKasir.ResetPassword ?: return@update s
        s.copy(dialog = d.copy(password = password, konfirmasi = konfirmasi, passwordError = null, konfirmasiError = null))
    }

    /** Tombol utama dialog ditekan. Aksinya tergantung jenis dialog yang terbuka. */
    fun konfirmasiDialog() {
        val s = _state.value
        if (s.dialogMenyimpan) return
        when (val d = s.dialog) {
            is DialogKasir.Ubah -> simpanUbah(d)
            is DialogKasir.ResetPassword -> simpanResetPassword(d)
            is DialogKasir.Hapus -> jalankanHapus(d)
            null -> Unit
        }
    }

    private fun simpanUbah(d: DialogKasir.Ubah) {
        val dicek = d.copy(
            namaError = Validators.required(d.nama, "Nama"),
            noHpError = Validators.noHp(d.noHp),
        )
        if (dicek.namaError != null || dicek.noHpError != null) {
            _state.update { it.copy(dialog = dicek) }
            return
        }
        prosesDialog {
            when (val result = repository.ubah(d.kasir.idPengguna, d.nama.trim(), d.noHp.trim())) {
                is ApiResult.Success -> {
                    result.data?.let { gantiDiDaftar(it) }
                    selesai(result.message ?: "Data kasir diperbarui.")
                }
                is ApiResult.Error -> gagal(result) { dialog ->
                    (dialog as DialogKasir.Ubah).copy(
                        namaError = result.fieldErrors["nama"],
                        noHpError = result.fieldErrors["no_hp"],
                    )
                }
            }
        }
    }

    private fun simpanResetPassword(d: DialogKasir.ResetPassword) {
        val dicek = d.copy(
            passwordError = Validators.password(d.password),
            konfirmasiError = Validators.konfirmasiPassword(d.password, d.konfirmasi),
        )
        if (dicek.passwordError != null || dicek.konfirmasiError != null) {
            _state.update { it.copy(dialog = dicek) }
            return
        }
        prosesDialog {
            when (val result = repository.resetPassword(d.kasir.idPengguna, d.password, d.konfirmasi)) {
                is ApiResult.Success -> selesai(result.message ?: "Password kasir direset.")
                is ApiResult.Error -> gagal(result) { dialog ->
                    (dialog as DialogKasir.ResetPassword).copy(passwordError = result.fieldErrors["password_baru"])
                }
            }
        }
    }

    private fun jalankanHapus(d: DialogKasir.Hapus) = prosesDialog {
        when (val result = repository.hapus(d.kasir.idPengguna)) {
            is ApiResult.Success -> {
                hapusDariDaftar(d.kasir.idPengguna)
                selesai(result.message ?: "Kasir dihapus.")
            }
            // Mis. 409: kasir sudah punya transaksi. Dialog tetap terbuka dan menampilkan alasannya.
            is ApiResult.Error -> gagal(result)
        }
    }

    /** Jalankan permintaan ke server sambil menandai dialog "sedang menyimpan". */
    private fun prosesDialog(aksi: suspend () -> Unit) {
        _state.update { it.copy(dialogMenyimpan = true, dialogError = null) }
        viewModelScope.launch {
            aksi()
            _state.update { it.copy(dialogMenyimpan = false) }
        }
    }

    private fun selesai(pesan: String) = _state.update {
        it.copy(dialog = null, dialogError = null, pesan = pesan)
    }

    private fun gagal(
        result: ApiResult.Error,
        errorKolom: (DialogKasir) -> DialogKasir = { it },
    ) = _state.update { s ->
        val dialog = s.dialog ?: return@update s
        s.copy(
            dialog = errorKolom(dialog),
            dialogError = result.message.takeIf { result.fieldErrors.isEmpty() },
        )
    }

    private fun hapusDariDaftar(id: Int) = _state.update { s ->
        val daftar = s.daftar as? UiState.Success ?: return@update s
        val sisa = daftar.data.filterNot { it.idPengguna == id }
        s.copy(daftar = if (sisa.isEmpty()) UiState.Empty else UiState.Success(sisa))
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
