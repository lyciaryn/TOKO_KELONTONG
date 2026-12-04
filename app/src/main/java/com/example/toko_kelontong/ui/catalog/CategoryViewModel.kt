package com.example.toko_kelontong.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.Category
import com.example.toko_kelontong.data.model.CategoryInput
import com.example.toko_kelontong.data.model.CategoryList
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.CategoryRepository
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

sealed interface CategorySheet {
    data class Editor(
        val editing: Category?,
        val name: String,
        val color: String,
        val nameError: String? = null,
        val formError: String? = null,
    ) : CategorySheet

    data class ConfirmDelete(val category: Category) : CategorySheet
    data class InUse(val category: Category) : CategorySheet
}

data class CategorySheetState(
    val sheet: CategorySheet? = null,
    val busy: Boolean = false,
)

class CategoryViewModel(private val repository: CategoryRepository) : ViewModel() {

    private val _categories = MutableStateFlow<UiState<CategoryList>>(UiState.Loading)
    val categories: StateFlow<UiState<CategoryList>> = _categories.asStateFlow()

    private val _sheetState = MutableStateFlow(CategorySheetState())
    val sheetState: StateFlow<CategorySheetState> = _sheetState.asStateFlow()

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
            val hasData = _categories.value is UiState.Success
            if (!hasData) _categories.value = UiState.Loading
            val next = repository.getAll().toUiState()
            if (!hasData || next !is UiState.Error) _categories.value = next
        }
    }

    fun openCreate() {
        val used = (_categories.value as? UiState.Success)?.data?.data.orEmpty().mapNotNull { it.warna }.toSet()
        val color = CategoryPalette.firstOrNull { it !in used } ?: CategoryPalette.first()
        show(CategorySheet.Editor(editing = null, name = "", color = color))
    }

    fun openEdit(category: Category) =
        show(CategorySheet.Editor(category, category.nama, category.warna ?: CategoryPalette.first()))

    fun openDelete(category: Category) =
        show(if (category.jumlahProduk > 0) CategorySheet.InUse(category) else CategorySheet.ConfirmDelete(category))

    fun dismissSheet() = _sheetState.update { if (it.busy) it else it.copy(sheet = null) }

    fun onNameChange(name: String) = updateEditor { it.copy(name = name, nameError = null, formError = null) }

    fun onColorChange(color: String) = updateEditor { it.copy(color = color) }

    fun save() {
        val editor = _sheetState.value.sheet as? CategorySheet.Editor ?: return
        if (_sheetState.value.busy) return
        val nameError = validateCategoryName(editor.name)
        if (nameError != null) {
            updateEditor { it.copy(nameError = nameError) }
            return
        }
        val input = CategoryInput(editor.name.trim(), editor.color)
        runBusy {
            val result = editor.editing?.let { repository.update(it.id, input) } ?: repository.create(input)
            when (result) {
                is ApiResult.Success -> {
                    closeSheet()
                    _events.send(FormEvent.Success(result.message ?: "Kategori disimpan"))
                }
                is ApiResult.Error -> updateEditor {
                    it.copy(
                        nameError = result.fieldErrors["nama_kategori"],
                        formError = result.message.takeIf { result.fieldErrors.isEmpty() },
                    )
                }
            }
        }
    }

    fun confirmDelete() {
        val sheet = _sheetState.value.sheet as? CategorySheet.ConfirmDelete ?: return
        runBusy {
            when (val result = repository.delete(sheet.category.id)) {
                is ApiResult.Success -> {
                    closeSheet()
                    _events.send(FormEvent.Success("Kategori dihapus"))
                }
                is ApiResult.Error -> {
                    closeSheet()
                    _events.send(FormEvent.Failure(result.message))
                }
            }
        }
    }

    private fun show(sheet: CategorySheet) = _sheetState.update { it.copy(sheet = sheet) }

    private fun closeSheet() = _sheetState.update { it.copy(sheet = null) }

    private fun updateEditor(change: (CategorySheet.Editor) -> CategorySheet.Editor) = _sheetState.update { state ->
        val editor = state.sheet as? CategorySheet.Editor ?: return@update state
        state.copy(sheet = change(editor))
    }

    private fun runBusy(block: suspend () -> Unit) {
        _sheetState.update { it.copy(busy = true) }
        viewModelScope.launch {
            block()
            _sheetState.update { it.copy(busy = false) }
        }
    }

    private fun ApiResult<CategoryList>.toUiState(): UiState<CategoryList> = when (this) {
        is ApiResult.Error -> UiState.Error(message)
        is ApiResult.Success -> data
            ?.takeIf { it.data.isNotEmpty() }
            ?.let { UiState.Success(it) }
            ?: UiState.Empty
    }
}

fun validateCategoryName(name: String): String? = when {
    name.isBlank() -> "Nama kategori wajib diisi"
    else -> null
}

val CategoryPalette = listOf("#CFDECA", "#D8DFE9", "#EFF0A3", "#E3EBDF", "#E7EBF2", "#F5F6D0")
