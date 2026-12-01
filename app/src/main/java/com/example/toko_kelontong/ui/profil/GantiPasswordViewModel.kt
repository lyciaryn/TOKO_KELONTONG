package com.example.toko_kelontong.ui.profil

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

data class GantiPasswordUiState(
    val passwordLama: String = "",
    val passwordBaru: String = "",
    val konfirmasi: String = "",
    val passwordLamaError: String? = null,
    val passwordBaruError: String? = null,
    val konfirmasiError: String? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val pesanSukses: String? = null,
)

class GantiPasswordViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(GantiPasswordUiState())
    val state: StateFlow<GantiPasswordUiState> = _state.asStateFlow()

    /** Kosongkan form setiap kali lembar Ubah password dibuka. */
    fun mulai() {
        _state.value = GantiPasswordUiState()
    }

    fun ubahPasswordLama(nilai: String) = _state.update {
        it.copy(passwordLama = nilai, passwordLamaError = null, pesanSukses = null)
    }

    fun ubahPasswordBaru(nilai: String) = _state.update {
        it.copy(passwordBaru = nilai, passwordBaruError = null, pesanSukses = null)
    }

    fun ubahKonfirmasi(nilai: String) = _state.update {
        it.copy(konfirmasi = nilai, konfirmasiError = null, pesanSukses = null)
    }

    fun simpan() {
        val sekarang = _state.value
        if (sekarang.isSaving) return

        val lamaError = if (sekarang.passwordLama.isEmpty()) "Isi password saat ini" else null
        val baruError = when {
            sekarang.passwordBaru.length < 8 -> "Password baru minimal 8 karakter"
            sekarang.passwordBaru == sekarang.passwordLama -> "Password baru harus berbeda dari password lama"
            else -> null
        }
        val konfirmasiError = if (sekarang.konfirmasi != sekarang.passwordBaru) "Password tidak sama" else null
        if (lamaError != null || baruError != null || konfirmasiError != null) {
            _state.update {
                it.copy(
                    passwordLamaError = lamaError,
                    passwordBaruError = baruError,
                    konfirmasiError = konfirmasiError,
                )
            }
            return
        }

        _state.update { it.copy(isSaving = true, errorMessage = null, pesanSukses = null) }
        viewModelScope.launch {
            val result = repository.gantiPassword(
                passwordLama = sekarang.passwordLama,
                passwordBaru = sekarang.passwordBaru,
                konfirmasi = sekarang.konfirmasi,
            )
            when (result) {
                // Berhasil: kosongkan semua kolom supaya password tidak tertinggal di layar.
                is ApiResult.Success -> _state.value = GantiPasswordUiState(
                    pesanSukses = "Password berhasil diubah",
                )
                is ApiResult.Error -> _state.update {
                    it.copy(
                        isSaving = false,
                        // Kalau server sudah menunjuk kolom yang salah, pesan umum tidak perlu
                        // ditampilkan lagi (supaya pesan yang sama tidak muncul dua kali).
                        errorMessage = result.message.takeIf { result.fieldErrors.isEmpty() },
                        passwordLamaError = result.fieldErrors["password_lama"],
                        passwordBaruError = result.fieldErrors["password_baru"],
                    )
                }
            }
        }
    }
}
