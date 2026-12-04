package com.example.toko_kelontong.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.repository.ProductFilter
import com.example.toko_kelontong.data.repository.ProductRepository
import com.example.toko_kelontong.data.repository.ProductSort
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

data class ProductSummary(val filter: ProductFilter, val total: Int)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class ProductViewModel(repository: ProductRepository) : ViewModel() {

    private val _filter = MutableStateFlow(ProductFilter(categoryId = repository.consumeRequestedCategory()))
    val filter: StateFlow<ProductFilter> = _filter.asStateFlow()

    private val _summary = MutableStateFlow<ProductSummary?>(null)
    val summary: StateFlow<ProductSummary?> = _summary.asStateFlow()

    private val searchTerm = _filter
        .map { it.search.trim() }
        .distinctUntilChanged()
        .debounce { if (it.isEmpty()) 0L else SEARCH_DEBOUNCE_MS }

    private val categoryId = _filter
        .map { it.categoryId }
        .distinctUntilChanged()

    val products: Flow<PagingData<Product>> =
        combine(searchTerm, categoryId, repository.version) { search, category, version ->
            ProductQuery(ProductFilter(search, category), version)
        }
            .distinctUntilChanged()
            .flatMapLatest { query ->
                repository.products(query.filter, ProductSort.Newest) { total ->
                    _summary.value = ProductSummary(query.filter, total)
                }
            }
            .cachedIn(viewModelScope)

    fun onSearchChange(search: String) {
        _filter.update { it.copy(search = search) }
    }

    fun onCategoryChange(categoryId: Int?) {
        _filter.update { it.copy(categoryId = categoryId) }
    }

    private data class ProductQuery(val filter: ProductFilter, val version: Int)

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 400L
    }
}
