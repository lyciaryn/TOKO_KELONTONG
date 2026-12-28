package com.example.toko_kelontong.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.toko_kelontong.data.model.JumlahStatus
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.ProductFilter
import com.example.toko_kelontong.data.repository.ProductRepository
import com.example.toko_kelontong.data.repository.ProductSort
import com.example.toko_kelontong.data.repository.StatusStok
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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
import kotlinx.coroutines.launch

data class ProductSummary(val filter: ProductFilter, val sort: ProductSort, val total: Int)

/** Isi sheet "Filter & urutkan" sebelum tombol Tampilkan ditekan. */
data class DraftFilter(
    val categoryId: Int? = null,
    val status: StatusStok = StatusStok.Semua,
    val sort: ProductSort = ProductSort.Name,
    /** Jumlah produk hasil draft ini; null selama dihitung. */
    val jumlah: Int? = null,
    val jumlahStatus: JumlahStatus? = null,
)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class ProductViewModel(private val repository: ProductRepository) : ViewModel() {

    private val _filter = MutableStateFlow(ProductFilter(categoryId = repository.consumeRequestedCategory()))
    val filter: StateFlow<ProductFilter> = _filter.asStateFlow()

    /** Bawaan Nama A–Z, sama seperti prototype. */
    private val _sort = MutableStateFlow(ProductSort.Name)
    val sort: StateFlow<ProductSort> = _sort.asStateFlow()

    private val _summary = MutableStateFlow<ProductSummary?>(null)
    val summary: StateFlow<ProductSummary?> = _summary.asStateFlow()

    private val _draft = MutableStateFlow<DraftFilter?>(null)
    val draft: StateFlow<DraftFilter?> = _draft.asStateFlow()
    private var hitungDraft: Job? = null

    private val searchTerm = _filter
        .map { it.search.trim() }
        .distinctUntilChanged()
        .debounce { if (it.isEmpty()) 0L else SEARCH_DEBOUNCE_MS }

    private val pilihan = _filter
        .map { it.categoryId to it.status }
        .distinctUntilChanged()

    val products: Flow<PagingData<Product>> =
        combine(searchTerm, pilihan, _sort, repository.version) { search, (category, status), sort, version ->
            ProductQuery(ProductFilter(search, category, status), sort, version)
        }
            .distinctUntilChanged()
            .flatMapLatest { query ->
                repository.products(query.filter, query.sort) { meta ->
                    _summary.value = ProductSummary(query.filter, query.sort, meta.total)
                }
            }
            .cachedIn(viewModelScope)

    /** Banyaknya filter tambahan yang aktif (lencana angka di tombol filter). */
    val jumlahFilterAktif: Int
        get() = (if (_filter.value.status != StatusStok.Semua) 1 else 0) + (if (_sort.value != ProductSort.Name) 1 else 0)

    fun onSearchChange(search: String) {
        _filter.update { it.copy(search = search) }
    }

    fun onCategoryChange(categoryId: Int?) {
        _filter.update { it.copy(categoryId = categoryId) }
    }

    fun hapusFilter() {
        _filter.update { it.copy(status = StatusStok.Semua) }
        _sort.value = ProductSort.Name
    }

    // ---------- Sheet Filter & urutkan ----------

    fun bukaFilter() {
        val f = _filter.value
        ubahDraft(DraftFilter(f.categoryId, f.status, _sort.value))
    }

    fun ubahDraft(baru: DraftFilter) {
        val lama = _draft.value
        _draft.value = baru.copy(jumlah = null, jumlahStatus = lama?.jumlahStatus?.takeIf { lama.categoryId == baru.categoryId })
        hitungDraft?.cancel()
        hitungDraft = viewModelScope.launch {
            if (lama != null) delay(150)
            val hasil = repository.count(_filter.value.copy(categoryId = baru.categoryId, status = baru.status))
            if (hasil is ApiResult.Success) {
                _draft.update { d -> d?.copy(jumlah = hasil.data?.total ?: 0, jumlahStatus = hasil.data?.jumlahStatus) }
            }
        }
    }

    fun aturUlangDraft() = ubahDraft(DraftFilter())

    fun terapkanDraft() {
        val d = _draft.value ?: return
        _filter.update { it.copy(categoryId = d.categoryId, status = d.status) }
        _sort.value = d.sort
        tutupFilter()
    }

    fun tutupFilter() {
        hitungDraft?.cancel()
        _draft.value = null
    }

    private data class ProductQuery(val filter: ProductFilter, val sort: ProductSort, val version: Int)

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 400L
    }
}
