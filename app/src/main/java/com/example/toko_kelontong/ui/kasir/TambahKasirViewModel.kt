package com.example.toko_kelontong.ui.kasir

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.KasirRepository
import com.example.toko_kelontong.ui.common.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TambahKasirUiState(
    val nama: String = "",
    val email: String = "",
    /** Password sementara; ditampilkan terbuka supaya bisa dibacakan ke kasir. */
    val password: String = "",
    val namaError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    /** Terisi nama kasir baru setelah berhasil disimpan. Layar memakainya untuk kembali ke daftar. */
    val kasirBaru: String? = null,
)

/**
 * Form Tambah kasir sesuai prototype: nama, email, dan password sementara (bisa diacak).
 * Nomor HP bisa diisi belakangan lewat "Ubah data" di lembar detail kasir.
 */
class TambahKasirViewModel(private val repository: KasirRepository) : ViewModel() {

    private val _state = MutableStateFlow(TambahKasirUiState())
    val state: StateFlow<TambahKasirUiState> = _state.asStateFlow()

    fun ubahNama(v: String) = _state.update { it.copy(nama = v, namaError = null) }
    fun ubahEmail(v: String) = _state.update { it.copy(email = v, emailError = null) }
    fun ubahPassword(v: String) = _state.update { it.copy(password = v, passwordError = null) }

    /** Tombol "Acak": isi password sementara seperti "toko-4821". */
    fun acakPassword() = ubahPassword(buatPasswordSementara(listOf("kasir", "toko", "laris", "warung").random()))

    fun simpan() {
        val s = _state.value
        if (s.isSaving) return

        val dicek = s.copy(
            namaError = Validators.nama(s.nama),
            emailError = Validators.email(s.email),
            passwordError = Validators.password(s.password),
        )
        if (listOf(dicek.namaError, dicek.emailError, dicek.passwordError).any { it != null }) {
            _state.value = dicek
            return
        }

        _state.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            // API meminta konfirmasi password; di form ini password terlihat, jadi cukup dikirim dua kali.
            val result = repository.tambah(
                nama = s.nama.trim(),
                email = s.email.trim(),
                noHp = "",
                password = s.password,
                konfirmasi = s.password,
            )
            when (result) {
                is ApiResult.Success -> _state.update {
                    it.copy(isSaving = false, kasirBaru = result.data?.nama ?: s.nama.trim())
                }
                is ApiResult.Error -> _state.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = result.message.takeIf { result.fieldErrors.isEmpty() },
                        namaError = result.fieldErrors["nama"],
                        emailError = result.fieldErrors["email"],
                        passwordError = result.fieldErrors["password"],
                    )
                }
            }
        }
    }
}
