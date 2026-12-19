package com.example.toko_kelontong.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.Satuan
import com.example.toko_kelontong.ui.common.CollectFormEvents
import com.example.toko_kelontong.ui.common.ImagePickResult
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.common.rememberImagePicker
import com.example.toko_kelontong.ui.components.DangerButton
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.FieldLink
import com.example.toko_kelontong.ui.components.GhostButton
import com.example.toko_kelontong.ui.components.ImageUploader
import com.example.toko_kelontong.ui.components.LarisDateField
import com.example.toko_kelontong.ui.components.LarisSelectField
import com.example.toko_kelontong.ui.components.LarisSheet
import com.example.toko_kelontong.ui.components.LarisTextField
import com.example.toko_kelontong.ui.components.LocalToast
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.ScreenScrollColumn
import com.example.toko_kelontong.ui.components.SheetActions
import com.example.toko_kelontong.ui.components.SheetHeading
import com.example.toko_kelontong.ui.components.SheetIcon
import com.example.toko_kelontong.ui.components.SkeletonBlock
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.stok.RiwayatIsiStok
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme

@Composable
fun ProductFormScreen(
    viewModel: ProductFormViewModel,
    onBack: () -> Unit,
    onFinished: () -> Unit,
    onManageCategories: () -> Unit,
    onManageUnits: () -> Unit,
    onIsiStok: (id: Int) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val title = if (viewModel.isEditing) "Ubah produk" else "Tambah produk"
    val subtitle = if (viewModel.isEditing) state.original?.nama else "Lengkapi data produk baru"

    CollectFormEvents(viewModel.events, onSuccess = onFinished)
    // Sementara (sebelum tampilan 6 langkah selesai): tersimpan -> tutup form seperti dulu.
    val toast = LocalToast.current
    LaunchedEffect(state.selesai) {
        state.selesai?.let {
            toast.tampilkan(if (it.baru) "${it.nama} ditambahkan" else "Perubahan ${it.nama} disimpan")
            onFinished()
        }
    }

    ScreenLayout(
        title = title,
        subtitle = subtitle,
        onBack = onBack,
        modifier = Modifier.imePadding(),
    ) {
        when (val options = state.options) {
            UiState.Loading, UiState.Empty -> ProductFormSkeleton()
            is UiState.Error -> ErrorState(options.message, viewModel::load)
            is UiState.Success -> ProductFormBody(state, options.data, viewModel, onManageCategories, onManageUnits, onIsiStok)
        }
    }
}

@Composable
private fun ColumnScope.ProductFormSkeleton() {
    val color = rememberSkeletonColor()

    ScreenScrollColumn(Modifier.weight(1f)) {
        SkeletonBlock(color, Modifier.fillMaxWidth().height(178.dp))
        SkeletonFields(color)
        SkeletonFields(color)
        SkeletonFields(color, columns = 2)
        SkeletonBlock(color, Modifier.fillMaxWidth().height(40.dp))
        SkeletonFields(color)
        SkeletonFields(color, columns = 2)
        SkeletonFields(color)
        SkeletonFields(color)
    }
    SkeletonBlock(
        color,
        Modifier
            .navigationBarsPadding()
            .padding(horizontal = LarisDimens.screenPadding, vertical = 12.dp)
            .fillMaxWidth()
            .height(54.dp),
    )
}

@Composable
private fun SkeletonFields(color: Color, columns: Int = 1) {
    Row(horizontalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing)) {
        repeat(columns) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                SkeletonBlock(color, Modifier.width(88.dp).height(12.dp))
                SkeletonBlock(color, Modifier.fillMaxWidth().height(54.dp))
            }
        }
    }
}

@Composable
private fun ColumnScope.ProductFormBody(
    state: ProductFormState,
    options: FormOptions,
    viewModel: ProductFormViewModel,
    onManageCategories: () -> Unit,
    onManageUnits: () -> Unit,
    onIsiStok: (id: Int) -> Unit,
) {
    val form = state.form
    val errors = state.errors
    val unit = options.units.firstOrNull { it.id == form.unitId }
    val pickImage = rememberImagePicker { result ->
        when (result) {
            is ImagePickResult.Picked -> viewModel.onPhotoPicked(result.image)
            is ImagePickResult.Rejected -> viewModel.onPhotoRejected(result.reason)
        }
    }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var scanning by rememberSaveable { mutableStateOf(false) }
    val toast = LocalToast.current

    ScreenScrollColumn(Modifier.weight(1f)) {
        ImageUploader(
            model = state.photo.model,
            onPick = pickImage,
            onRemove = viewModel::onPhotoRemoved,
            title = "Unggah foto produk",
            error = errors[ProductField.Photo],
        )
        LarisTextField(
            label = "Nama produk",
            value = form.name,
            onValueChange = viewModel::onNameChange,
            error = errors[ProductField.Name],
            placeholder = "mis. Gula Pasir 1 kg",
        )
        LarisSelectField(
            label = "Kategori",
            options = options.categories,
            selected = options.categories.firstOrNull { it.id == form.categoryId },
            optionLabel = { it.nama },
            onSelect = { viewModel.onCategoryChange(it.id) },
            placeholder = "Pilih kategori",
            error = errors[ProductField.Category],
            labelAction = { FieldLink("Kelola kategori", onManageCategories, icon = LarisIcons.Edit) },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing)) {
            LarisTextField(
                label = "Harga beli",
                value = form.buyPrice,
                onValueChange = viewModel::onBuyPriceChange,
                modifier = Modifier.weight(1f),
                error = errors[ProductField.BuyPrice],
                placeholder = "0",
                prefix = "Rp ",
                keyboardType = KeyboardType.Number,
            )
            LarisTextField(
                label = "Harga jual",
                value = form.sellPrice,
                onValueChange = viewModel::onSellPriceChange,
                modifier = Modifier.weight(1f),
                error = errors[ProductField.SellPrice],
                placeholder = "0",
                prefix = "Rp ",
                keyboardType = KeyboardType.Number,
            )
        }
        MarginNote(form.margin(), unit?.singkatan)
        LarisSelectField(
            label = "Satuan",
            options = options.units,
            selected = unit,
            optionLabel = Satuan::nama,
            onSelect = viewModel::onUnitChange,
            placeholder = "Pilih satuan",
            error = errors[ProductField.Unit],
            hint = "Harga jual, stok, dan stok minimum dihitung per satuan ini.",
            labelAction = { FieldLink("Kelola satuan", onManageUnits, icon = LarisIcons.Edit) },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing)) {
            LarisTextField(
                label = "Stok${unit?.let { " (${it.singkatan})" }.orEmpty()}",
                value = form.stock,
                onValueChange = viewModel::onStockChange,
                modifier = Modifier.weight(1f),
                error = errors[ProductField.Stock],
                placeholder = "0",
                keyboardType = KeyboardType.Decimal,
            )
            LarisTextField(
                label = "Stok minimum",
                value = form.minStock,
                onValueChange = viewModel::onMinStockChange,
                modifier = Modifier.weight(1f),
                error = errors[ProductField.MinStock],
                placeholder = ProductForm.DEFAULT_MIN_STOCK,
                keyboardType = KeyboardType.Decimal,
                hint = "Di bawah ini masuk alert stok menipis.",
            )
        }
        // Barang datang lebih enak dicatat lewat Isi stok: ada hitungan per dus dan riwayatnya.
        state.original?.let { produk ->
            FieldLink("Isi stok", { onIsiStok(produk.id) }, icon = LarisIcons.Plus)
            RiwayatIsiStok(state.riwayatStok, produk.satuan?.singkatan.orEmpty())
        }
        LarisDateField(
            label = "Tanggal kedaluwarsa (opsional)",
            isoDate = form.expiry,
            onChange = viewModel::onExpiryChange,
            placeholder = "dd/mm/yyyy",
            error = errors[ProductField.Expiry],
            hint = "Pemilik dan kasir diberi tahu 7 hari sebelumnya.",
        )
        LarisTextField(
            label = "Barcode (opsional)",
            value = form.barcode,
            onValueChange = viewModel::onBarcodeChange,
            error = errors[ProductField.Barcode],
            placeholder = "13 digit EAN",
            keyboardType = KeyboardType.Number,
            trailing = { ScanButton { scanning = true } },
        )
    }

    Row(
        Modifier
            .navigationBarsPadding()
            .padding(horizontal = LarisDimens.screenPadding, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (viewModel.isEditing) {
            SquareIconButton(
                icon = LarisIcons.Trash,
                contentDescription = "Hapus produk",
                onClick = { confirmDelete = true },
                danger = true,
            )
        }
        PrimaryButton(
            text = if (state.saving) "Menyimpan..." else if (viewModel.isEditing) "Simpan perubahan" else "Simpan produk",
            onClick = viewModel::save,
            enabled = !state.saving,
            leadingIcon = if (state.saving) null else LarisIcons.Check,
            modifier = Modifier.weight(1f),
        )
    }

    if (scanning) {
        BarcodeScanSheet(
            onDismiss = { scanning = false },
            onDetected = { code ->
                scanning = false
                viewModel.onBarcodeChange(code)
                toast.tampilkan("Barcode terisi dari hasil scan")
            },
        )
    }

    if (confirmDelete) {
        LarisSheet(onDismiss = { confirmDelete = false }) {
            SheetIcon(LarisIcons.Trash)
            SheetHeading(
                "Hapus ${state.original?.nama.orEmpty()}?",
                "Produk disembunyikan dari daftar. Riwayat transaksi tetap tersimpan.",
            )
            SheetActions {
                GhostButton("Batal", { confirmDelete = false }, Modifier.weight(1f), enabled = !state.saving)
                DangerButton(
                    text = if (state.saving) "Menghapus..." else "Hapus",
                    onClick = viewModel::delete,
                    modifier = Modifier.weight(1f),
                    enabled = !state.saving,
                )
            }
        }
    }
}

@Composable
private fun ScanButton(onClick: () -> Unit) {
    val colors = LarisTheme.colors
    Surface(
        onClick = onClick,
        modifier = Modifier
            .padding(end = 6.dp)
            .height(42.dp),
        shape = RoundedCornerShape(12.dp),
        color = colors.paper,
        contentColor = colors.ink,
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(LarisIcons.Scan, contentDescription = null, modifier = Modifier.size(17.dp))
            Text("Scan", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold))
        }
    }
}

@Composable
private fun MarginNote(margin: Margin?, unitLabel: String?) {
    val colors = LarisTheme.colors
    val unitName = unitLabel ?: "satuan"
    val (background, content) = when {
        margin == null -> colors.track to colors.ink2
        margin.isLoss -> colors.dangerSoft to colors.danger
        else -> colors.sage to colors.onSage
    }
    val emphasis = SpanStyle(fontWeight = FontWeight.ExtraBold, color = if (margin?.isLoss == true) colors.danger else colors.onAccent)
    val text = buildAnnotatedString {
        when {
            margin == null -> append("Isi harga beli dan jual untuk melihat untung per satuan.")
            margin.isLoss -> {
                append("Rugi ")
                withStyle(emphasis) { append(formatRupiah(-margin.perUnit)) }
                append(" per $unitName. Harga jual di bawah harga beli.")
            }
            else -> {
                append("Untung ")
                withStyle(emphasis) { append(formatRupiah(margin.perUnit)) }
                append(" per $unitName · margin ")
                withStyle(emphasis) { append("${margin.percent}%") }
            }
        }
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = background,
        contentColor = content,
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                if (margin?.isLoss == true) Icons.AutoMirrored.Outlined.TrendingDown else LarisIcons.Trend,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
            )
            Text(text, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
        }
    }
}
