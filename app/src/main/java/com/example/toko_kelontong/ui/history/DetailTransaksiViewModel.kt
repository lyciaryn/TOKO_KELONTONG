package com.example.toko_kelontong.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.Transaction
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.TransactionRepository
import com.example.toko_kelontong.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Detail satu transaksi dari GET /transaksi/{id}. Kasir yang membuka transaksi kasir lain dapat 403. */
class DetailTransaksiViewModel(
    private val repository: TransactionRepository,
    private val idTransaksi: Int,
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<Transaction>>(UiState.Loading)
    val state: StateFlow<UiState<Transaction>> = _state.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = when (val hasil = repository.getDetail(idTransaksi)) {
                is ApiResult.Success -> hasil.data?.let { UiState.Success(it) } ?: UiState.Error("Transaksi tidak ditemukan.")
                is ApiResult.Error -> UiState.Error(hasil.message)
            }
        }
    }
}
