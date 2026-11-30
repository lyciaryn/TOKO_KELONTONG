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
    val noHp: String = "",
    val password: String = "",
    val konfirmasi: String = "",
    val namaError: String? = null,
    val emailError: String? = null,
    val noHpError: String? = null,
    val passwordError: String? = null,
    val konfirmasiError: String? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    /** Terisi nama kasir baru setelah berhasil disimpan. Layar memakainya untuk kembali ke daftar. */
    val kasirBaru: String? = null,
)

class TambahKasirViewModel(private val repository: KasirRepository) : ViewModel() {

    private val _state = MutableStateFlow(TambahKasirUiState())
    val state: StateFlow<TambahKasirUiState> = _state.asStateFlow()

    fun ubahNama(v: String) = _state.update { it.copy(nama = v, namaError = null) }
    fun ubahEmail(v: String) = _state.update { it.copy(email = v, emailError = null) }
    fun ubahNoHp(v: String) = _state.update { it.copy(noHp = v, noHpError = null) }
    fun ubahPassword(v: String) = _state.update { it.copy(password = v, passwordError = null) }
    fun ubahKonfirmasi(v: String) = _state.update { it.copy(konfirmasi = v, konfirmasiError = null) }

    fun simpan() {
        val s = _state.value
        if (s.isSaving) return

        val dicek = s.copy(
            namaError = Validators.required(s.nama, "Nama"),
            emailError = Validators.email(s.email),
            noHpError = Validators.noHp(s.noHp),
            passwordError = Validators.password(s.password),
            konfirmasiError = Validators.konfirmasiPassword(s.password, s.konfirmasi),
        )
        val adaError = listOf(
            dicek.namaError, dicek.emailError, dicek.noHpError, dicek.passwordError, dicek.konfirmasiError,
        ).any { it != null }
        if (adaError) {
            _state.value = dicek
            return
        }

        _state.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            val result = repository.tambah(
                nama = s.nama.trim(),
                email = s.email.trim(),
                noHp = s.noHp.trim(),
                password = s.password,
                konfirmasi = s.konfirmasi,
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
                        noHpError = result.fieldErrors["no_hp"],
                        passwordError = result.fieldErrors["password"],
                    )
                }
            }
        }
    }
}
