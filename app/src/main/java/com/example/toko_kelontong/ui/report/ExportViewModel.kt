package com.example.toko_kelontong.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.ReportSummary
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.ReportRepository
import com.example.toko_kelontong.ui.common.FormEvent
import com.example.toko_kelontong.ui.common.UiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class ExportPeriod(val label: String) {
    Today("Hari ini"),
    Week("7 hari"),
    Month("Bulan ini"),
}

enum class ExportFormat(val label: String, val key: String, val extension: String) {
    Excel("Excel", "xlsx", "xlsx"),
    Csv("CSV", "csv", "csv"),
}

data class ExportUiState(
    val period: ExportPeriod = ExportPeriod.Week,
    val format: ExportFormat = ExportFormat.Excel,
    val summary: UiState<ReportSummary> = UiState.Loading,
    val exporting: Boolean = false,
)

class ExportViewModel(private val repository: ReportRepository) : ViewModel() {

    private val _state = MutableStateFlow(ExportUiState())
    val state: StateFlow<ExportUiState> = _state.asStateFlow()

    private val _events = Channel<FormEvent>(Channel.BUFFERED)
    val events: Flow<FormEvent> = _events.receiveAsFlow()

    init {
        loadSummary()
    }

    fun onPeriodChange(period: ExportPeriod) {
        _state.update { it.copy(period = period) }
        loadSummary()
    }

    fun onFormatChange(format: ExportFormat) = _state.update { it.copy(format = format) }

    fun loadSummary() {
        viewModelScope.launch {
            _state.update { it.copy(summary = UiState.Loading) }
            val (from, to) = dateRange(_state.value.period)
            val summary = when (val result = repository.getSummary(from, to)) {
                is ApiResult.Error -> UiState.Error(result.message)
                is ApiResult.Success -> result.data?.let { UiState.Success(it) } ?: UiState.Empty
            }
            _state.update { it.copy(summary = summary) }
        }
    }

    fun fileName(): String {
        val (from, to) = dateRange(_state.value.period)
        return "laporan_${from}_$to.${_state.value.format.extension}"
    }

    fun export(save: (ByteArray) -> Unit) {
        if (_state.value.exporting) return
        viewModelScope.launch {
            _state.update { it.copy(exporting = true) }
            val (from, to) = dateRange(_state.value.period)
            val event = when (val result = repository.export(from, to, _state.value.format.key)) {
                is ApiResult.Error -> FormEvent.Failure(result.message)
                is ApiResult.Success -> runCatching { save(result.data ?: ByteArray(0)) }
                    .fold(
                        { FormEvent.Success("Laporan berhasil disimpan") },
                        { FormEvent.Failure("Gagal menyimpan berkas") },
                    )
            }
            _state.update { it.copy(exporting = false) }
            _events.send(event)
        }
    }

    private fun dateRange(period: ExportPeriod): Pair<String, String> {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val calendar = Calendar.getInstance()
        val to = format.format(calendar.time)
        when (period) {
            ExportPeriod.Today -> Unit
            ExportPeriod.Week -> calendar.add(Calendar.DAY_OF_YEAR, -6)
            ExportPeriod.Month -> calendar.set(Calendar.DAY_OF_MONTH, 1)
        }
        return format.format(calendar.time) to to
    }
}
