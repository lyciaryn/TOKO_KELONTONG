package com.example.toko_kelontong.ui.catalog

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.toko_kelontong.AppContainer
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.ui.common.appViewModel
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.navigation.detailScreen
import com.example.toko_kelontong.ui.navigation.tabScreen
import com.example.toko_kelontong.ui.report.ExportViewModel
import com.example.toko_kelontong.ui.report.ImportViewModel
import com.example.toko_kelontong.ui.stok.IsiStokScreen
import com.example.toko_kelontong.ui.stok.IsiStokViewModel

private const val ARG_ID = "id"
private const val ARG_TAB = "tab"
private const val NO_ID = -1

fun NavGraphBuilder.catalogGraph(
    container: AppContainer,
    navController: NavHostController,
    session: () -> Session,
) {
    tabScreen(Routes.PRODUCTS, navController) {
        ProductListScreen(
            productViewModel = appViewModel { ProductViewModel(container.productRepository) },
            categoryViewModel = appViewModel { CategoryViewModel(container.categoryRepository) },
            canManage = session().isPemilik,
            onAdd = { navController.navigate(Routes.productForm()) },
            onEdit = { navController.navigate(Routes.productForm(it.id)) },
            onOpenImport = { navController.navigate(Routes.categories(DataTab.Impor.key)) },
        )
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
        arguments = listOf(navArgument(ARG_ID) { type = NavType.IntType; defaultValue = NO_ID }),
    ) { entry ->
        if (session().isPemilik) {
            val productId = entry.arguments?.getInt(ARG_ID)?.takeIf { it != NO_ID }
            ProductFormScreen(
                viewModel = appViewModel {
                    ProductFormViewModel(container.productRepository, container.categoryRepository, container.tokoRepository, productId)
                },
                onBack = { navController.popBackStack() },
                onFinished = { navController.popBackStack() },
                onManageCategories = { navController.navigate(Routes.categories()) },
                onManageUnits = { navController.navigate(Routes.UNITS) },
                onIsiStok = { navController.navigate(Routes.isiStok(it)) },
            )
        } else {
            AksesDitolak(navController)
        }
    }
    detailScreen(
        route = Routes.ISI_STOK,
        arguments = listOf(navArgument(ARG_ID) { type = NavType.IntType }),
    ) { entry ->
        if (session().isPemilik) {
            val productId = entry.arguments?.getInt(ARG_ID) ?: NO_ID
            IsiStokScreen(
                viewModel = appViewModel {
                    IsiStokViewModel(container.productRepository, container.stokMasukRepository, productId)
                },
                onBack = { navController.popBackStack() },
                onSelesai = { navController.popBackStack() },
            )
        } else {
            AksesDitolak(navController)
        }
    }
}

@Composable
private fun AksesDitolak(navController: NavHostController) {
    ScreenLayout(title = "Produk", onBack = { navController.popBackStack() }) {
        EmptyState(
            icon = Icons.Outlined.Lock,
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
