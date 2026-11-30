package com.example.toko_kelontong.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
    val emailError: String? = null,
    val passwordError: String? = null,
    val noHpError: String? = null,
    val konfirmasiError: String? = null,
    val success: Boolean = false,
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        val emailError = Validators.email(email)
        val passwordError = Validators.required(password, "Password")
        if (emailError != null || passwordError != null) {
            _state.update {
                it.copy(emailError = emailError, passwordError = passwordError, errorMessage = null)
            }
            return
        }
        submit { repository.login(email.trim(), password) }
    }

    fun register(nama: String, email: String, noHp: String, password: String, konfirmasi: String) {
        val errorBaru = AuthUiState(
            namaError = Validators.required(nama, "Nama"),
            emailError = Validators.email(email),
            noHpError = Validators.noHp(noHp),
            passwordError = Validators.password(password),
            konfirmasiError = Validators.konfirmasiPassword(password, konfirmasi),
        )
        val adaError = listOf(
            errorBaru.namaError, errorBaru.emailError, errorBaru.noHpError,
            errorBaru.passwordError, errorBaru.konfirmasiError,
        ).any { it != null }
        if (adaError) {
            _state.value = errorBaru
            return
        }
        submit { repository.register(nama.trim(), email.trim(), noHp.trim(), password, konfirmasi) }
    }

    private fun submit(call: suspend () -> ApiResult<*>) {
        if (_state.value.isLoading) return
        _state.value = AuthUiState(isLoading = true)
        viewModelScope.launch {
            _state.value = when (val result = call()) {
                is ApiResult.Success -> AuthUiState(success = true)
                is ApiResult.Error -> AuthUiState(
                    errorMessage = result.message,
                    namaError = result.fieldErrors["nama"],
                    emailError = result.fieldErrors["email"],
                    noHpError = result.fieldErrors["no_hp"],
                    passwordError = result.fieldErrors["password"],
                )
            }
        }
    }
}
