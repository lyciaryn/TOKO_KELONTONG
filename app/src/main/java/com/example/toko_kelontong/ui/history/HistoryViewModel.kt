package com.example.toko_kelontong.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.insertSeparators
import androidx.paging.map
import com.example.toko_kelontong.data.model.HistoryRange
import com.example.toko_kelontong.data.model.HistoryRow
import com.example.toko_kelontong.data.model.HistorySummary
import com.example.toko_kelontong.data.repository.HistoryFilter
import com.example.toko_kelontong.data.repository.TransactionRepository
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

/** Isi daftar Riwayat: judul hari atau satu transaksi. */
sealed interface HistoryItem {
    data class Header(val key: String) : HistoryItem
    data class Row(val row: HistoryRow) : HistoryItem
}

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class HistoryViewModel(repository: TransactionRepository) : ViewModel() {

    private val _filter = MutableStateFlow(HistoryFilter())
    val filter: StateFlow<HistoryFilter> = _filter.asStateFlow()

    private val _summary = MutableStateFlow<HistorySummary?>(null)
    val summary: StateFlow<HistorySummary?> = _summary.asStateFlow()

    // Pencarian ditunda sebentar supaya tidak memanggil API di setiap ketikan.
    private val search = _filter
        .map { it.search.trim() }
        .distinctUntilChanged()
        .debounce { if (it.isEmpty()) 0L else SEARCH_DEBOUNCE_MS }

    private val range = _filter
        .map { it.range }
        .distinctUntilChanged()

    val items: Flow<PagingData<HistoryItem>> =
        combine(range, search) { range, search -> HistoryFilter(range, search) }
            .distinctUntilChanged()
            .flatMapLatest { filter ->
                _summary.value = null
                repository.history(filter) { _summary.value = it }
            }
            .map { paging -> paging.map<HistoryRow, HistoryItem> { HistoryItem.Row(it) }.withDayHeaders() }
            .cachedIn(viewModelScope)

    fun onRangeChange(range: HistoryRange) {
        _filter.update { it.copy(range = range) }
    }

    fun onSearchChange(search: String) {
        _filter.update { it.copy(search = search) }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 400L
    }
}

/** Sisipkan judul hari setiap kali tanggal berganti (data sudah urut terbaru dulu). */
private fun PagingData<HistoryItem>.withDayHeaders(): PagingData<HistoryItem> =
    insertSeparators { before, after ->
        val next = (after as? HistoryItem.Row)?.row ?: return@insertSeparators null
        val previous = (before as? HistoryItem.Row)?.row
        val nextDay = dayKey(next.waktu)
        if (previous == null || dayKey(previous.waktu) != nextDay) HistoryItem.Header(nextDay) else null
    }
