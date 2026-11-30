package com.example.toko_kelontong.ui.catalog

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.example.toko_kelontong.AppContainer
import com.example.toko_kelontong.ui.common.appViewModel
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.navigation.detailScreen
import com.example.toko_kelontong.ui.navigation.tabScreen

fun NavGraphBuilder.catalogGraph(container: AppContainer, navController: NavHostController) {
    tabScreen(Routes.PRODUCTS, navController) {
        ProductListScreen(
            productViewModel = appViewModel { ProductViewModel(container.productRepository) },
            categoryViewModel = appViewModel { CategoryViewModel(container.categoryRepository) },
            onOpenCategories = { navController.navigate(Routes.CATEGORIES) },
        )
    }
    detailScreen(Routes.CATEGORIES) {
        CategoryListScreen(
            viewModel = appViewModel { CategoryViewModel(container.categoryRepository) },
            onBack = { navController.popBackStack() },
        )
    }
}
