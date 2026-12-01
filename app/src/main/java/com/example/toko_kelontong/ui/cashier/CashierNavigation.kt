package com.example.toko_kelontong.ui.cashier

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.example.toko_kelontong.AppContainer
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.navigation.detailScreen
import com.example.toko_kelontong.ui.navigation.navigateToTab
import com.example.toko_kelontong.ui.navigation.tabScreen

/**
 * Alur kasir: Kasir (tab, langkah 1) -> Keranjang -> Bayar -> Sukses.
 * Keempat layar memakai satu [CashierViewModel] yang di-scope ke Activity,
 * sehingga keranjang, metode bayar, dan hasil transaksi terbagi di antara layar.
 */
fun NavGraphBuilder.cashierGraph(container: AppContainer, navController: NavHostController) {
    tabScreen(Routes.CASHIER, navController) {
        CashierScreen(
            viewModel = cashierViewModel(container),
            onNext = { navController.navigate(Routes.CASHIER_CART) },
        )
    }
    detailScreen(Routes.CASHIER_CART) {
        CashierCartScreen(
            viewModel = cashierViewModel(container),
            onBack = { navController.popBackStack() },
            onNext = { navController.navigate(Routes.CASHIER_PAY) },
        )
    }
    detailScreen(Routes.CASHIER_PAY) {
        CashierPayScreen(
            viewModel = cashierViewModel(container),
            onBack = { navController.popBackStack() },
            onSaved = {
                // Buang layar keranjang dan bayar dari back stack.
                navController.navigate(Routes.CASHIER_SUCCESS) { popUpTo(Routes.CASHIER) }
            },
        )
    }
    detailScreen(Routes.CASHIER_SUCCESS) {
        val viewModel = cashierViewModel(container)
        CashierSuccessScreen(
            viewModel = viewModel,
            onNewTransaction = {
                viewModel.startNewTransaction()
                navController.popBackStack(Routes.CASHIER, inclusive = false)
            },
            // TODO FR-09: buka detail transaksi (GET /transaksi/{id}) setelah layar riwayat dibuat.
            onViewReceipt = { navController.navigateToTab(Routes.HISTORY) },
        )
    }
}

@Composable
private fun cashierViewModel(container: AppContainer): CashierViewModel {
    val activity = LocalActivity.current as ComponentActivity
    return viewModel(
        viewModelStoreOwner = activity,
        factory = viewModelFactory {
            initializer {
                CashierViewModel(
                    cashierRepository = container.cashierRepository,
                    productRepository = container.productRepository,
                    categoryRepository = container.categoryRepository,
                    session = container.sessionManager.session,
                )
            }
        },
    )
}
