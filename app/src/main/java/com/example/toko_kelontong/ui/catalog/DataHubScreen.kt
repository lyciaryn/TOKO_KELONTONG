package com.example.toko_kelontong.ui.catalog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.toko_kelontong.ui.components.LarisTabs
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.report.ExportContent
import com.example.toko_kelontong.ui.report.ExportViewModel
import com.example.toko_kelontong.ui.report.ImportContent
import com.example.toko_kelontong.ui.report.ImportViewModel
import com.example.toko_kelontong.ui.theme.LarisDimens

enum class DataTab(val key: String, val label: String) {
    Kategori("kategori", "Kategori"),
    Impor("impor", "Impor"),
    Ekspor("ekspor", "Ekspor");

    companion object {
        fun fromKey(key: String?): DataTab = entries.firstOrNull { it.key == key } ?: Kategori
    }
}

@Composable
fun DataHubScreen(
    initialTab: DataTab,
    canManage: Boolean,
    categoryViewModel: CategoryViewModel,
    importViewModel: ImportViewModel,
    exportViewModel: ExportViewModel,
    onShowProducts: (Int?) -> Unit,
    onBack: () -> Unit,
) {
    var tab by rememberSaveable { mutableStateOf(initialTab) }
    val activeTab = if (canManage) tab else DataTab.Kategori

    ScreenLayout(
        title = "Kategori & data",
        subtitle = "Kelola kategori, impor, dan ekspor",
        onBack = onBack,
    ) {
        if (canManage) {
            LarisTabs(
                options = DataTab.entries,
                selected = activeTab,
                label = { it.label },
                onSelect = { tab = it },
                modifier = Modifier.padding(horizontal = LarisDimens.screenPadding),
            )
        }
        Box(Modifier.weight(1f).padding(top = LarisDimens.sectionSpacing)) {
            when (activeTab) {
                DataTab.Kategori -> CategoryListContent(categoryViewModel, canManage, onShowProducts)
                DataTab.Impor -> ImportContent(importViewModel, onShowProducts = { onShowProducts(null) })
                DataTab.Ekspor -> ExportContent(exportViewModel)
            }
        }
    }
}
