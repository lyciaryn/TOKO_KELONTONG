package com.example.toko_kelontong.ui.catalog

import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.toko_kelontong.AppContainer
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.ui.cashier.CashierEventEffect
import com.example.toko_kelontong.ui.cashier.cashierViewModel
import com.example.toko_kelontong.ui.common.appViewModel
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.LocalToast
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.navigation.detailScreen
import com.example.toko_kelontong.ui.navigation.tabScreen
import com.example.toko_kelontong.ui.report.ExportViewModel
import com.example.toko_kelontong.ui.report.ImportViewModel
import com.example.toko_kelontong.ui.stok.LembarIsiStokProduk
import com.example.toko_kelontong.ui.theme.LarisIcons

private const val ARG_ID = "id"
private const val ARG_NAMA = "nama"
private const val ARG_TAB = "tab"
private const val NO_ID = -1

fun NavGraphBuilder.catalogGraph(
    container: AppContainer,
    navController: NavHostController,
    session: () -> Session,
) {
    tabScreen(Routes.PRODUCTS, navController) {
        val pemilik = session().isPemilik
        var dilihat by remember { mutableStateOf<Product?>(null) }
        ProductListScreen(
            productViewModel = appViewModel { ProductViewModel(container.productRepository) },
            categoryViewModel = appViewModel { CategoryViewModel(container.categoryRepository) },
            canManage = session().isPemilik,
            onAdd = { navController.navigate(Routes.productForm()) },
            onAddDenganNama = { navController.navigate(Routes.productFormBaru(it)) },
            onEdit = { navController.navigate(Routes.productForm(it.id)) },
            onLihat = { dilihat = it },
            onOpenImport = { navController.navigate(Routes.categories(DataTab.Impor.key)) },
            onKelolaKategori = { navController.navigate(Routes.categories()) },
        )
        if (!pemilik) {
            // Keranjang kasir tersimpan di server dan dipegang CashierViewModel yang sama dengan tab Kasir.
            val kasir = cashierViewModel(container)
            val stateKasir by kasir.state.collectAsStateWithLifecycle()
            val toast = LocalToast.current
            CashierEventEffect(kasir)
            dilihat?.let { produk ->
                LembarDetailProduk(
                    product = produk,
                    menambahkan = stateKasir.cartBusy,
                    onTambah = {
                        kasir.addProduct(produk) {
                            dilihat = null
                            toast.tampilkan("${produk.nama} masuk keranjang")
                        }
                    },
                    onDismiss = { dilihat = null },
                )
            }
        }
    }
    detailScreen(
        route = Routes.CATEGORIES,
        arguments = listOf(navArgument(ARG_TAB) { type = NavType.StringType; nullable = true; defaultValue = null }),
    ) { entry ->
        DataHubScreen(
            initialTab = DataTab.fromKey(entry.arguments?.getString(ARG_TAB)),
            canManage = session().isPemilik,
            categoryViewModel = appViewModel { CategoryViewModel(container.categoryRepository) },
            importViewModel = appViewModel {
                ImportViewModel(container.reportRepository, container.categoryRepository, container.unitRepository)
            },
            exportViewModel = appViewModel { ExportViewModel(container.reportRepository) },
            onShowProducts = { navController.showProducts(it, container) },
            onBack = { navController.popBackStack() },
        )
    }
    detailScreen(Routes.UNITS) {
        UnitListScreen(
            viewModel = appViewModel { UnitViewModel(container.unitRepository) },
            canManage = session().isPemilik,
            onBack = { navController.popBackStack() },
        )
    }
    detailScreen(
        route = Routes.PRODUCT_FORM,
        arguments = listOf(
            navArgument(ARG_ID) { type = NavType.IntType; defaultValue = NO_ID },
            navArgument(ARG_NAMA) { type = NavType.StringType; nullable = true; defaultValue = null },
        ),
    ) { entry ->
        if (session().isPemilik) {
            val productId = entry.arguments?.getInt(ARG_ID)?.takeIf { it != NO_ID }
            val namaAwal = entry.arguments?.getString(ARG_NAMA).orEmpty()
            var isiStok by rememberSaveable { mutableStateOf<Int?>(null) }
            var sesiIsiStok by rememberSaveable { mutableIntStateOf(0) }
            ProductFormScreen(
                viewModel = appViewModel {
                    ProductFormViewModel(
                        container.productRepository, container.categoryRepository, container.tokoRepository,
                        productId, namaAwal, container.stokMasukRepository,
                    )
                },
                onBack = { navController.popBackStack() },
                onFinished = { navController.popBackStack() },
                onManageCategories = { navController.navigate(Routes.categories()) },
                onManageUnits = { navController.navigate(Routes.UNITS) },
                onIsiStok = {
                    sesiIsiStok++
                    isiStok = it
                },
            )
            // Isi stok tampil sebagai lembar bawah di atas form, seperti prototype.
            isiStok?.let { id ->
                LembarIsiStokProduk(container, id, sesiIsiStok, onTutup = { isiStok = null }, onSelesai = { isiStok = null })
            }
        } else {
            AksesDitolak(navController)
        }
    }
}

@Composable
private fun AksesDitolak(navController: NavHostController) {
    ScreenLayout(title = "Produk", onBack = { navController.popBackStack() }) {
        EmptyState(
            icon = LarisIcons.Lock,
            title = "Akses ditolak",
            message = "Halaman ini hanya untuk pemilik toko.",
        )
    }
}

fun NavHostController.showProducts(categoryId: Int?, container: AppContainer) {
    categoryId?.let(container.catalogChanges::requestCategory)
    navigate(Routes.PRODUCTS) {
        popUpTo(Routes.HOME)
        launchSingleTop = true
    }
}
