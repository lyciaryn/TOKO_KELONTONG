package com.example.toko_kelontong.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.ImportResult
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.CategoryRepository
import com.example.toko_kelontong.data.repository.ReportRepository
import com.example.toko_kelontong.data.repository.UnitRepository
import com.example.toko_kelontong.ui.common.FormEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_FILE_BYTES = 5 * 1024 * 1024

class ImportFile(val name: String, val bytes: ByteArray)

sealed interface ImportStage {
    data object Idle : ImportStage
    data class Uploading(val fileName: String, val rows: Int?) : ImportStage
    data class Done(val fileName: String, val result: ImportResult) : ImportStage
}

data class ImportGuide(
    val categories: List<String> = emptyList(),
    val units: List<String> = emptyList(),
    val isLoading: Boolean = false,
)

data class ImportUiState(
    val stage: ImportStage = ImportStage.Idle,
    val guide: ImportGuide? = null,
)

class ImportViewModel(
    private val repository: ReportRepository,
    private val categories: CategoryRepository,
    private val units: UnitRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ImportUiState())
    val state: StateFlow<ImportUiState> = _state.asStateFlow()

    private val _events = Channel<FormEvent>(Channel.BUFFERED)
    val events: Flow<FormEvent> = _events.receiveAsFlow()

    fun import(read: () -> ImportFile) {
        if (_state.value.stage is ImportStage.Uploading) return
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) { runCatching(read) }.getOrNull()
            when {
                file == null -> _events.send(FormEvent.Failure("Berkas tidak dapat dibaca"))
                file.bytes.size > MAX_FILE_BYTES -> _events.send(FormEvent.Failure("Ukuran file maksimal 5 MB"))
                else -> upload(file)
            }
        }
    }

    fun reset() = setStage(ImportStage.Idle)

    fun downloadTemplate(format: String, save: (String, ByteArray) -> Unit) {
        viewModelScope.launch {
            val name = "template_impor_produk.$format"
            val event = when (val result = repository.importTemplate(format)) {
                is ApiResult.Error -> FormEvent.Failure(result.message)
                is ApiResult.Success -> withContext(Dispatchers.IO) {
                    runCatching { save(name, result.data ?: ByteArray(0)) }
                }.fold(
                    { FormEvent.Success("$name diunduh") },
                    { FormEvent.Failure("Gagal menyimpan template") },
                )
            }
            _events.send(event)
        }
    }

    fun openGuide() {
        _state.update { it.copy(guide = ImportGuide(isLoading = true)) }
        viewModelScope.launch {
            val categoryNames = (categories.getAll() as? ApiResult.Success)?.data?.data.orEmpty().map { it.nama }
            val unitNames = (units.getAll() as? ApiResult.Success)?.data.orEmpty().map { it.nama }
            _state.update { state ->
                if (state.guide == null) state else state.copy(guide = ImportGuide(categoryNames, unitNames))
            }
        }
    }

    fun closeGuide() = _state.update { it.copy(guide = null) }

    private suspend fun upload(file: ImportFile) {
        setStage(ImportStage.Uploading(file.name, file.rowCount()))
        when (val result = repository.importProducts(file.name, file.bytes)) {
            is ApiResult.Error -> {
                setStage(ImportStage.Idle)
                _events.send(FormEvent.Failure(result.message))
            }
            is ApiResult.Success -> {
                val report = result.data ?: ImportResult()
                setStage(ImportStage.Done(file.name, report))
                _events.send(FormEvent.Success("${report.berhasil} produk diimpor, ${report.gagal} baris gagal."))
            }
        }
    }

    private fun ImportFile.rowCount(): Int? {
        if (!name.endsWith(".csv", ignoreCase = true)) return null
        return (bytes.decodeToString().lineSequence().count { it.isNotBlank() } - 1).coerceAtLeast(0)
    }

    private fun setStage(stage: ImportStage) = _state.update { it.copy(stage = stage) }
}
