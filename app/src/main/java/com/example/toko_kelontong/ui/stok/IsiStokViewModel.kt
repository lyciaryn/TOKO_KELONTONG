package com.example.toko_kelontong.ui.stok

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.model.Satuan
import com.example.toko_kelontong.data.model.StokMasuk
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.ProductRepository
import com.example.toko_kelontong.data.repository.StokMasukRepository
import com.example.toko_kelontong.ui.common.FormEvent
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.decimalOnly
import com.example.toko_kelontong.ui.common.digitsOnly
import com.example.toko_kelontong.ui.common.formatHarga
import com.example.toko_kelontong.ui.common.formatQuantity
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class IsiStokUiState(
    val muat: UiState<Unit> = UiState.Loading,
    val produk: Product = Product(),
    val pilihanKemasan: List<Satuan> = emptyList(),
    val riwayat: List<StokMasuk> = emptyList(),
    val form: FormIsiStok = FormIsiStok(),
    val errors: Map<KolomIsiStok, String> = emptyMap(),
    val menyimpan: Boolean = false,
) {
    val satuan: Satuan? get() = produk.satuan
    val kemasan: Satuan? get() = pilihanKemasan.firstOrNull { it.id == form.idKemasan }
}

class IsiStokViewModel(
    private val produkRepository: ProductRepository,
    private val repository: StokMasukRepository,
    private val idProduk: Int,
) : ViewModel() {

    private val _state = MutableStateFlow(IsiStokUiState())
    val state: StateFlow<IsiStokUiState> = _state.asStateFlow()

    private val _events = Channel<FormEvent>(Channel.BUFFERED)
    val events: Flow<FormEvent> = _events.receiveAsFlow()

    init {
        muat()
    }

    /** Produk, daftar satuan (untuk pilihan kemasan), dan riwayat diambil bersamaan. */
    fun muat() {
        _state.update { it.copy(muat = UiState.Loading) }
        viewModelScope.launch {
            val produk = async { produkRepository.get(idProduk) }
            val satuan = async { produkRepository.units() }
            val riwayat = async { repository.riwayat(idProduk) }

            val hasilProduk = produk.await()
            val hasilSatuan = satuan.await()
            val hasilRiwayat = riwayat.await()
            val gagal = listOf(hasilProduk, hasilSatuan, hasilRiwayat).filterIsInstance<ApiResult.Error>().firstOrNull()
            if (gagal != null) {
                _state.update { it.copy(muat = UiState.Error(gagal.message)) }
                return@launch
            }

            val p = (hasilProduk as ApiResult.Success).data ?: Product()
            val pilihan = FormIsiStok.pilihanKemasan((hasilSatuan as ApiResult.Success).data.orEmpty(), p)
            val daftar = (hasilRiwayat as ApiResult.Success).data.orEmpty()
            _state.update {
                it.copy(
                    muat = UiState.Success(Unit),
                    produk = p,
                    pilihanKemasan = pilihan,
                    riwayat = daftar,
                    form = FormIsiStok.awal(p, daftar, pilihan),
                )
            }
        }
    }

    fun ubahCara(cara: CaraIsi) = ubah(null) { it.copy(cara = cara) }
    fun ubahQty(nilai: String) = ubah(KolomIsiStok.Qty) { it.copy(qty = nilai.decimalOnly(bolehDesimal())) }
    fun ubahKemasan(satuan: Satuan) = ubah(KolomIsiStok.Kemasan) { it.copy(idKemasan = satuan.id) }
    fun ubahJumlahKemasan(nilai: String) = ubah(KolomIsiStok.Jumlah) { it.copy(jumlahKemasan = nilai.digitsOnly(4)) }
    fun ubahIsi(nilai: String) = ubah(KolomIsiStok.Isi) { it.copy(isi = nilai.decimalOnly(bolehDesimal())) }
    fun ubahHarga(nilai: String) = ubah(KolomIsiStok.Harga) { it.copy(hargaKemasan = formatHarga(nilai.take(13))) }
    fun ubahSupplier(nilai: String) = ubah(KolomIsiStok.Supplier) { it.copy(supplier = nilai.take(100)) }
    fun ubahPerbaruiHarga(nilai: Boolean) = ubah(null) { it.copy(perbaruiHarga = nilai) }

    /** Tombol − / + di kolom jumlah (per satuan), langkah 1 dan tidak di bawah 0. */
    fun geserQty(langkah: Int) = ubah(KolomIsiStok.Qty) {
        val baru = (it.jumlahMasuk() + langkah).coerceAtLeast(0.0)
        it.copy(qty = formatQuantity(baru))
    }

    fun simpan() {
        val s = _state.value
        if (s.menyimpan || s.muat !is UiState.Success) return

        val errors = s.form.validasi(s.satuan)
        if (errors.isNotEmpty()) {
            _state.update { it.copy(errors = errors) }
            _events.trySend(FormEvent.Failure(errors.values.first()))
            return
        }

        _state.update { it.copy(menyimpan = true, errors = emptyMap()) }
        viewModelScope.launch {
            when (val hasil = repository.isi(idProduk, s.form.keInput())) {
                is ApiResult.Success -> {
                    _state.update { it.copy(menyimpan = false) }
                    val catatan = if (hasil.data?.hargaBeliDiperbarui == true) " Harga beli ikut diperbarui." else ""
                    _events.send(FormEvent.Success((hasil.message ?: "Stok bertambah.") + catatan))
                }
                is ApiResult.Error -> {
                    val perKolom = hasil.fieldErrors.mapNotNull { (key, pesan) ->
                        KolomIsiStok.dariApi(key)?.let { it to pesan }
                    }.toMap()
                    _state.update { it.copy(menyimpan = false, errors = perKolom) }
                    _events.send(FormEvent.Failure(hasil.message))
                }
            }
        }
    }

    private fun bolehDesimal(): Boolean = _state.value.satuan?.bolehDesimal == true

    private fun ubah(kolom: KolomIsiStok?, ubah: (FormIsiStok) -> FormIsiStok) = _state.update {
        it.copy(form = ubah(it.form), errors = if (kolom == null) it.errors else it.errors - kolom)
    }
}
