package com.example.toko_kelontong.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.Satuan
import com.example.toko_kelontong.data.model.UnitInput
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.UnitRepository
import com.example.toko_kelontong.ui.common.FormEvent
import com.example.toko_kelontong.ui.common.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UnitSheet {
    data class Editor(
        val editing: Satuan?,
        val name: String = "",
        val abbreviation: String = "",
        val allowDecimal: Boolean = false,
        val nameError: String? = null,
        val abbreviationError: String? = null,
        val formError: String? = null,
    ) : UnitSheet

    data class ConfirmDelete(val unit: Satuan) : UnitSheet
    data class InUse(val unit: Satuan) : UnitSheet
}

data class UnitSheetState(
    val sheet: UnitSheet? = null,
    val busy: Boolean = false,
)

class UnitViewModel(private val repository: UnitRepository) : ViewModel() {

    private val _units = MutableStateFlow<UiState<List<Satuan>>>(UiState.Loading)
    val units: StateFlow<UiState<List<Satuan>>> = _units.asStateFlow()

    private val _sheetState = MutableStateFlow(UnitSheetState())
    val sheetState: StateFlow<UnitSheetState> = _sheetState.asStateFlow()

    private val _events = Channel<FormEvent>(Channel.BUFFERED)
    val events: Flow<FormEvent> = _events.receiveAsFlow()

    private var loadJob: Job? = null

    init {
        load()
        viewModelScope.launch { repository.version.drop(1).collect { load() } }
    }

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val hasData = _units.value is UiState.Success
            if (!hasData) _units.value = UiState.Loading
            val next = repository.getAll().toUiState()
            if (!hasData || next !is UiState.Error) _units.value = next
        }
    }

    fun openCreate() = show(UnitSheet.Editor(editing = null))

    fun openEdit(unit: Satuan) =
        show(UnitSheet.Editor(unit, unit.nama, unit.singkatan, unit.bolehDesimal))

    fun openDelete(unit: Satuan) =
        show(if (unit.jumlahProduk > 0) UnitSheet.InUse(unit) else UnitSheet.ConfirmDelete(unit))

    fun dismissSheet() = _sheetState.update { if (it.busy) it else it.copy(sheet = null) }

    fun onNameChange(name: String) = updateEditor { it.copy(name = name, nameError = null, formError = null) }

    fun onAbbreviationChange(value: String) =
        updateEditor { it.copy(abbreviation = value, abbreviationError = null, formError = null) }

    fun onAllowDecimalChange(value: Boolean) = updateEditor { it.copy(allowDecimal = value) }

    fun save() {
        val editor = _sheetState.value.sheet as? UnitSheet.Editor ?: return
        if (_sheetState.value.busy) return
        val nameError = validateUnitName(editor.name)
        val abbreviationError = validateUnitAbbreviation(editor.abbreviation)
        if (nameError != null || abbreviationError != null) {
            updateEditor { it.copy(nameError = nameError, abbreviationError = abbreviationError) }
            return
        }
        val input = UnitInput(editor.name.trim(), editor.abbreviation.trim(), editor.allowDecimal)
        runBusy {
            val result = editor.editing?.let { repository.update(it.id, input) } ?: repository.create(input)
            when (result) {
                is ApiResult.Success -> {
                    closeSheet()
                    _events.send(FormEvent.Success(result.message ?: "Satuan disimpan"))
                }
                is ApiResult.Error -> updateEditor {
                    it.copy(
                        nameError = result.fieldErrors["nama_satuan"],
                        abbreviationError = result.fieldErrors["singkatan"],
                        formError = result.message.takeIf { result.fieldErrors.isEmpty() },
                    )
                }
            }
        }
    }

    fun confirmDelete() {
        val sheet = _sheetState.value.sheet as? UnitSheet.ConfirmDelete ?: return
        runBusy {
            when (val result = repository.delete(sheet.unit.id)) {
                is ApiResult.Success -> {
                    closeSheet()
                    _events.send(FormEvent.Success("Satuan dihapus"))
                }
                is ApiResult.Error -> {
                    closeSheet()
                    _events.send(FormEvent.Failure(result.message))
                }
            }
        }
    }

    private fun show(sheet: UnitSheet) = _sheetState.update { it.copy(sheet = sheet) }

    private fun closeSheet() = _sheetState.update { it.copy(sheet = null) }

    private fun updateEditor(change: (UnitSheet.Editor) -> UnitSheet.Editor) = _sheetState.update { state ->
        val editor = state.sheet as? UnitSheet.Editor ?: return@update state
        state.copy(sheet = change(editor))
    }

    private fun runBusy(block: suspend () -> Unit) {
        _sheetState.update { it.copy(busy = true) }
        viewModelScope.launch {
            block()
            _sheetState.update { it.copy(busy = false) }
        }
    }

    private fun ApiResult<List<Satuan>>.toUiState(): UiState<List<Satuan>> = when (this) {
        is ApiResult.Error -> UiState.Error(message)
        is ApiResult.Success -> data?.takeIf { it.isNotEmpty() }?.let { UiState.Success(it) } ?: UiState.Empty
    }
}

fun validateUnitName(name: String): String? = when {
    name.isBlank() -> "Nama satuan wajib diisi"
    name.trim().length > UNIT_NAME_MAX -> "Nama satuan maksimal $UNIT_NAME_MAX karakter"
    else -> null
}

fun validateUnitAbbreviation(value: String): String? = when {
    value.isBlank() -> "Singkatan wajib diisi"
    value.trim().length > UNIT_ABBREVIATION_MAX -> "Singkatan maksimal $UNIT_ABBREVIATION_MAX karakter"
    else -> null
}

const val UNIT_NAME_MAX = 20
const val UNIT_ABBREVIATION_MAX = 10
