package com.example.toko_kelontong.ui.stok

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.toko_kelontong.AppContainer

/**
 * Menyiapkan [IsiStokViewModel] untuk satu kali buka lembar Isi stok. [sesi] naik setiap lembar
 * dibuka, jadi isian lama tidak terbawa saat produk yang sama dibuka lagi.
 */
@Composable
fun LembarIsiStokProduk(
    container: AppContainer,
    idProduk: Int,
    sesi: Int,
    onTutup: () -> Unit,
    onSelesai: () -> Unit,
) {
    val viewModel: IsiStokViewModel = viewModel(
        key = "isi-stok-$idProduk-$sesi",
        factory = viewModelFactory {
            initializer { IsiStokViewModel(container.productRepository, container.stokMasukRepository, idProduk) }
        },
    )
    LembarIsiStok(viewModel, onDismiss = onTutup, onSelesai = onSelesai)
}
