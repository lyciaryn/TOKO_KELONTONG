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

data class ProfilUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val email: String = "",
    val nama: String = "",
    val noHp: String = "",
    val namaError: String? = null,
    val noHpError: String? = null,
    val errorMessage: String? = null,
    val pesanSukses: String? = null,
)

class ProfilViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(ProfilUiState())
    val state: StateFlow<ProfilUiState> = _state.asStateFlow()

    init {
        muat()
    }

    /** Dipanggil setiap kali lembar Edit profil dibuka, supaya isiannya data terbaru dari server. */
    fun muat() {
        _state.update { it.copy(isLoading = true, errorMessage = null, pesanSukses = null, namaError = null, noHpError = null) }
        viewModelScope.launch {
            when (val result = repository.me()) {
                is ApiResult.Success -> {
                    val pengguna = result.data
                    _state.update {
                        it.copy(
                            isLoading = false,
                            email = pengguna?.email.orEmpty(),
                            nama = pengguna?.nama.orEmpty(),
                            noHp = pengguna?.noHp.orEmpty(),
                        )
                    }
                }
                is ApiResult.Error -> _state.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun ubahNama(nilai: String) = _state.update {
        it.copy(nama = nilai, namaError = null, pesanSukses = null)
    }

    fun ubahNoHp(nilai: String) = _state.update {
        it.copy(noHp = nilai, noHpError = null, pesanSukses = null)
    }

    fun simpan() {
        val sekarang = _state.value
        if (sekarang.isSaving) return

        val namaError = Validators.nama(sekarang.nama)
        val noHpError = Validators.noHp(sekarang.noHp)
        if (namaError != null || noHpError != null) {
            _state.update { it.copy(namaError = namaError, noHpError = noHpError) }
            return
        }

        _state.update { it.copy(isSaving = true, errorMessage = null, pesanSukses = null) }
        viewModelScope.launch {
            when (val result = repository.ubahProfil(sekarang.nama.trim(), sekarang.noHp.trim())) {
                is ApiResult.Success -> _state.update {
                    it.copy(isSaving = false, pesanSukses = "Profil diperbarui")
                }
                is ApiResult.Error -> _state.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = result.message,
                        namaError = result.fieldErrors["nama"],
                        noHpError = result.fieldErrors["no_hp"],
                    )
                }
            }
        }
    }
}
