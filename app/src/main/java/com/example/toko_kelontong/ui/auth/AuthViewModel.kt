package com.example.toko_kelontong.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.AuthData
import com.example.toko_kelontong.data.model.Pengguna
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.AuthRepository
import com.example.toko_kelontong.ui.common.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val namaError: String? = null,
    val namaTokoError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val konfirmasiError: String? = null,
    val setujuError: String? = null,
    val success: Boolean = false,
    /** Akun yang baru masuk, untuk sapaan "Halo, Fathin! Anda masuk sebagai Pemilik." */
    val pengguna: Pengguna? = null,
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        val emailError = Validators.email(email)
            ?.let { if (email.isBlank()) it else "$it, contoh: nama@toko.id" }
        val passwordError = Validators.required(password, "Password")
        if (emailError != null || passwordError != null) {
            _state.update {
                it.copy(emailError = emailError, passwordError = passwordError, errorMessage = null)
            }
            return
        }
        submit { repository.login(email.trim(), password) }
    }

    /**
     * Cek kolom milik satu langkah Daftar saja (1 nama toko, 2 nama, 3 email) dengan aturan yang sama
     * seperti [register]. Error langkah lain dibersihkan. Mengembalikan true kalau boleh lanjut.
     */
    fun cekLangkah(langkah: Int, namaToko: String, nama: String, email: String): Boolean {
        val hasil = when (langkah) {
            1 -> AuthUiState(namaTokoError = Validators.namaToko(namaToko))
            2 -> AuthUiState(namaError = Validators.nama(nama))
            3 -> AuthUiState(emailError = Validators.email(email))
            else -> AuthUiState()
        }
        _state.value = hasil
        return hasil.namaTokoError == null && hasil.namaError == null && hasil.emailError == null
    }

    fun register(
        nama: String,
        namaToko: String,
        email: String,
        password: String,
        konfirmasi: String,
        setuju: Boolean,
    ) {
        val errorBaru = AuthUiState(
            namaError = Validators.nama(nama),
            namaTokoError = Validators.namaToko(namaToko),
            emailError = Validators.email(email),
            passwordError = Validators.passwordBaru(password),
            konfirmasiError = Validators.konfirmasiPassword(password, konfirmasi),
            setujuError = if (setuju) null else "Centang persetujuan untuk melanjutkan",
        )
        val adaError = listOf(
            errorBaru.namaError, errorBaru.namaTokoError, errorBaru.emailError,
            errorBaru.passwordError, errorBaru.konfirmasiError, errorBaru.setujuError,
        ).any { it != null }
        if (adaError) {
            _state.value = errorBaru
            return
        }
        submit { repository.register(nama.trim(), email.trim(), "", password, konfirmasi, namaToko.trim()) }
    }

    private fun submit(call: suspend () -> ApiResult<AuthData>) {
        if (_state.value.isLoading) return
        _state.value = AuthUiState(isLoading = true)
        viewModelScope.launch {
            _state.value = when (val result = call()) {
                is ApiResult.Success -> AuthUiState(success = true, pengguna = result.data?.pengguna)
                is ApiResult.Error -> AuthUiState(
                    errorMessage = result.message,
                    namaError = result.fieldErrors["nama"],
                    namaTokoError = result.fieldErrors["nama_toko"],
                    emailError = result.fieldErrors["email"],
                    passwordError = result.fieldErrors["password"],
                )
            }
        }
    }
}
