package com.example.toko_kelontong.ui.catalog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.SegmentOption
import com.example.toko_kelontong.ui.components.SegmentedControl
import com.example.toko_kelontong.ui.report.ExportContent
import com.example.toko_kelontong.ui.report.ExportViewModel
import com.example.toko_kelontong.ui.report.ImportContent
import com.example.toko_kelontong.ui.report.ImportViewModel
import com.example.toko_kelontong.ui.theme.LarisDimens

enum class DataTab(val key: String, val label: String, val icon: ImageVector) {
    Kategori("kategori", "Kategori", Icons.Outlined.Category),
    Impor("impor", "Impor", Icons.Outlined.FileUpload),
    Ekspor("ekspor", "Ekspor", Icons.Outlined.FileDownload);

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
    onOpenUnits: () -> Unit,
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
            SegmentedControl(
                options = DataTab.entries.map { SegmentOption(it, it.label, it.icon) },
                selected = activeTab,
                onSelect = { tab = it },
                modifier = Modifier.padding(horizontal = LarisDimens.screenPadding),
            )
        }
        Box(Modifier.weight(1f).padding(top = LarisDimens.sectionSpacing)) {
            when (activeTab) {
                DataTab.Kategori -> CategoryListContent(categoryViewModel, canManage, onOpenUnits)
                DataTab.Impor -> ImportContent(importViewModel)
                DataTab.Ekspor -> ExportContent(exportViewModel)
            }
        }
    }
}
