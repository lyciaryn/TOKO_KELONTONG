package com.example.toko_kelontong.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.ReportSummary
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.ReportRepository
import com.example.toko_kelontong.ui.common.FormEvent
import com.example.toko_kelontong.ui.common.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class ExportPeriod(val label: String) {
    Today("Hari ini"),
    Week("7 hari terakhir"),
    Month("Bulan ini"),
}

enum class ExportFormat(val label: String, val badge: String, val description: String, val extension: String) {
    Excel("Excel", "XLS", ".xlsx, 2 sheet", "xlsx"),
    Csv("CSV", "CSV", "Teks, koma", "csv"),
}

data class ExportedReport(
    val name: String,
    val sizeBytes: Int,
    val transactions: Int,
    val format: ExportFormat,
    val location: String,
)

data class ExportUiState(
    val period: ExportPeriod = ExportPeriod.Week,
    val format: ExportFormat = ExportFormat.Excel,
    val summary: UiState<ReportSummary> = UiState.Loading,
    val exporting: Boolean = false,
    val exported: ExportedReport? = null,
)

class ExportViewModel(private val repository: ReportRepository) : ViewModel() {

    private val _state = MutableStateFlow(ExportUiState())
    val state: StateFlow<ExportUiState> = _state.asStateFlow()

    private val _events = Channel<FormEvent>(Channel.BUFFERED)
    val events: Flow<FormEvent> = _events.receiveAsFlow()

    private var summaryJob: Job? = null

    init {
        loadSummary()
    }

    fun onPeriodChange(period: ExportPeriod) {
        _state.update { it.copy(period = period) }
        loadSummary()
    }

    fun onFormatChange(format: ExportFormat) = _state.update { it.copy(format = format) }

    fun dismissExported() = _state.update { it.copy(exported = null) }

    fun loadSummary() {
        summaryJob?.cancel()
        summaryJob = viewModelScope.launch {
            _state.update { it.copy(summary = UiState.Loading) }
            val (from, to) = dateRange(_state.value.period)
            val summary = when (val result = repository.getSummary(from, to)) {
                is ApiResult.Error -> UiState.Error(result.message)
                is ApiResult.Success -> result.data?.let { UiState.Success(it) } ?: UiState.Empty
            }
            _state.update { it.copy(summary = summary) }
        }
    }

    fun export(save: (String, ByteArray) -> String) {
        val current = _state.value
        val summary = (current.summary as? UiState.Success)?.data ?: return
        if (current.exporting) return
        viewModelScope.launch {
            _state.update { it.copy(exporting = true) }
            val (from, to) = dateRange(current.period)
            val name = fileName(current.period, current.format)
            when (val result = repository.export(from, to, current.format.extension)) {
                is ApiResult.Error -> _events.send(FormEvent.Failure(result.message))
                is ApiResult.Success -> {
                    val bytes = result.data ?: ByteArray(0)
                    withContext(Dispatchers.IO) { runCatching { save(name, bytes) } }
                        .onSuccess { location ->
                            val report = ExportedReport(name, bytes.size, summary.jumlahTransaksi, current.format, location)
                            _state.update { it.copy(exported = report) }
                        }
                        .onFailure { _events.send(FormEvent.Failure("Gagal menyimpan berkas")) }
                }
            }
            _state.update { it.copy(exporting = false) }
        }
    }

    fun copyCsv(copy: (String) -> Unit) {
        viewModelScope.launch {
            val (from, to) = dateRange(_state.value.period)
            val event = when (val result = repository.export(from, to, ExportFormat.Csv.extension)) {
                is ApiResult.Error -> FormEvent.Failure(result.message)
                is ApiResult.Success -> {
                    // Papan klip Android menolak teks sekitar 1 MB ke atas dengan melempar exception.
                    runCatching { copy((result.data ?: ByteArray(0)).decodeToString()) }.fold(
                        { FormEvent.Success("Isi laporan CSV disalin") },
                        { FormEvent.Failure("Laporan terlalu besar untuk disalin. Pakai berkas yang sudah diekspor.") },
                    )
                }
            }
            _events.send(event)
        }
    }

    private fun fileName(period: ExportPeriod, format: ExportFormat): String {
        val today = dateFormat().format(Calendar.getInstance().time)
        val label = when (period) {
            ExportPeriod.Today -> today
            ExportPeriod.Week -> "7hari_$today"
            ExportPeriod.Month -> today.take(7)
        }
        return "laporan_penjualan_$label.${format.extension}"
    }

    private fun dateRange(period: ExportPeriod): Pair<String, String> {
        val format = dateFormat()
        val calendar = Calendar.getInstance()
        val to = format.format(calendar.time)
        when (period) {
            ExportPeriod.Today -> Unit
            ExportPeriod.Week -> calendar.add(Calendar.DAY_OF_YEAR, -6)
            ExportPeriod.Month -> calendar.set(Calendar.DAY_OF_MONTH, 1)
        }
        return format.format(calendar.time) to to
    }

    private fun dateFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
}
