package com.example.toko_kelontong.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.Dashboard
import com.example.toko_kelontong.data.model.ImportResult
import com.example.toko_kelontong.data.model.ReportSummary
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.ReportRepository
import com.example.toko_kelontong.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private fun <T> ApiResult<T>.toUiState(): UiState<T> = when (this) {
    is ApiResult.Error -> UiState.Error(message)
    is ApiResult.Success -> data?.let { UiState.Success(it) } ?: UiState.Empty
}

class DashboardViewModel(private val repository: ReportRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<Dashboard>>(UiState.Loading)
    val state: StateFlow<UiState<Dashboard>> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = repository.getDashboard().toUiState()
        }
    }
}

class ReportViewModel(private val repository: ReportRepository) : ViewModel() {
    private val _days = MutableStateFlow(7)
    val days: StateFlow<Int> = _days.asStateFlow()

    private val _state = MutableStateFlow<UiState<ReportSummary>>(UiState.Loading)
    val state: StateFlow<UiState<ReportSummary>> = _state.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        load()
    }

    fun selectDays(days: Int) {
        _days.value = days
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            val (from, to) = period()
            _state.value = repository.getSummary(from, to).toUiState()
        }
    }

    /** [save] menulis byte hasil unduhan ke berkas pilihan pengguna. */
    fun export(format: String, save: (ByteArray) -> Unit) {
        viewModelScope.launch {
            _message.value = "Mengunduh laporan..."
            val (from, to) = period()
            _message.value = when (val result = repository.export(from, to, format)) {
                is ApiResult.Error -> result.message
                is ApiResult.Success -> runCatching { save(result.data ?: ByteArray(0)) }
                    .fold({ "Laporan berhasil disimpan." }, { "Gagal menyimpan berkas." })
            }
        }
    }

    private fun period(): Pair<String, String> {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val calendar = Calendar.getInstance()
        val to = format.format(calendar.time)
        calendar.add(Calendar.DAY_OF_YEAR, -(_days.value - 1))
        return format.format(calendar.time) to to
    }
}

data class ImportUiState(
    val loading: Boolean = false,
    val result: ImportResult? = null,
    val error: String? = null,
)

class ImportViewModel(private val repository: ReportRepository) : ViewModel() {
    private val _state = MutableStateFlow(ImportUiState())
    val state: StateFlow<ImportUiState> = _state.asStateFlow()

    fun import(fileName: String, bytes: ByteArray) {
        viewModelScope.launch {
            _state.value = ImportUiState(loading = true)
            _state.value = when (val result = repository.importProducts(fileName, bytes)) {
                is ApiResult.Error -> ImportUiState(error = result.message)
                is ApiResult.Success -> ImportUiState(result = result.data)
            }
        }
    }

    fun fail(message: String) {
        _state.value = ImportUiState(error = message)
    }
}
