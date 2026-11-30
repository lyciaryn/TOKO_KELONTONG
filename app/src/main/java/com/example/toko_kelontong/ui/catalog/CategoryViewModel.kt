package com.example.toko_kelontong.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.CategoryList
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.CategoryRepository
import com.example.toko_kelontong.ui.common.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CategoryViewModel(private val repository: CategoryRepository) : ViewModel() {

    private val _categories = MutableStateFlow<UiState<CategoryList>>(UiState.Loading)
    val categories: StateFlow<UiState<CategoryList>> = _categories.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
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

    private fun ApiResult<CategoryList>.toUiState(): UiState<CategoryList> = when (this) {
        is ApiResult.Error -> UiState.Error(message)
        is ApiResult.Success -> data
            ?.takeIf { it.data.isNotEmpty() }
            ?.let { UiState.Success(it) }
            ?: UiState.Empty
    }
}
