package com.example.toko_kelontong.ui.cashier

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.CartItem
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.GhostButton
import com.example.toko_kelontong.ui.components.ListCard
import com.example.toko_kelontong.ui.components.LocalScreenBottomInset
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme

/** Langkah 2 dari 3: periksa keranjang (disimpan di server). */
@Composable
fun CashierCartScreen(
    viewModel: CashierViewModel,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val cart = state.cart
    CashierEventEffect(viewModel)

    ScreenLayout(
        title = "Keranjang",
        subtitle = "Periksa jumlah sebelum bayar",
        onBack = onBack,
        actions = {
            if (cart.items.isNotEmpty()) {
                SquareIconButton(LarisIcons.Trash, "Kosongkan keranjang", viewModel::clearCart)
            }
        },
    ) {
        StepIndicator(current = 2)
        if (cart.items.isEmpty()) {
            Column(Modifier.weight(1f)) {
                EmptyState(LarisIcons.Box, "Keranjang masih kosong", "Pilih produk dulu di layar kasir.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = LarisDimens.screenPadding,
                    end = LarisDimens.screenPadding,
                    top = LarisDimens.sectionSpacing,
                    bottom = LarisDimens.sectionSpacing,
                ),
                verticalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing + 2.dp),
            ) {
                items(cart.items, key = { it.productId }) { item ->
                    CartLine(
                        item = item,
                        busy = state.cartBusy,
                        onIncrement = { viewModel.increment(item) },
                        onDecrement = { viewModel.decrement(item) },
                    )
                }
                item {
                    GhostButton("Tambah produk lain", onClick = onBack, leadingIcon = LarisIcons.Plus)
                }
                item {
                    CashierCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SummaryRow("Jumlah item", "${formatQuantity(cart.jumlahItem)} item")
                            SummaryRow("Subtotal", formatRupiah(cart.total))
                            HorizontalDivider(color = LarisTheme.colors.line)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total", style = MaterialTheme.typography.titleMedium)
                                Text(formatRupiah(cart.total), style = MaterialTheme.typography.headlineMedium)
                            }
                        }
                    }
                }
            }
        }
        PrimaryButton(
            text = "Lanjut bayar",
            amount = formatRupiah(cart.total),
            onClick = onNext,
            enabled = cart.items.isNotEmpty() && !state.cartBusy,
            modifier = Modifier.padding(
                start = LarisDimens.screenPadding,
                end = LarisDimens.screenPadding,
                top = LarisDimens.itemSpacing,
                bottom = LocalScreenBottomInset.current,
            ),
        )
    }
}

/**
 * ".cline": foto, nama, harga per satuan dan stok; di bawahnya stepper jumlah (".qty") di kiri
 * dan subtotal di kanan.
 */
@Composable
private fun CartLine(
    item: CartItem,
    busy: Boolean,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    val colors = LarisTheme.colors
    ListCard {
        ProductImage(imageUrl = item.gambar, toneKey = item.productId, modifier = Modifier.size(56.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(item.namaProduk, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.5.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                "${formatRupiah(item.hargaJual)} / ${item.satuan} · stok ${formatQuantity(item.stokTersedia)}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.ink3,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    Modifier.background(colors.paper, RoundedCornerShape(13.dp)).padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StepperButton(
                        icon = if (item.qty <= 1) LarisIcons.Trash else LarisIcons.Minus,
                        description = if (item.qty <= 1) "Hapus ${item.namaProduk}" else "Kurangi",
                        enabled = !busy,
                        onClick = onDecrement,
                    )
                    Text(
                        if (item.bolehDesimal) "${formatQuantity(item.qty)} ${item.satuan}" else formatQuantity(item.qty),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(min = 34.dp).padding(horizontal = 4.dp),
                    )
                    StepperButton(LarisIcons.Plus, "Tambah", enabled = !busy && !item.batasStok, onClick = onIncrement)
                }
                Text(formatRupiah(item.subtotal), style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold))
            }
            if (item.batasStok) {
                Text("Batas stok tercapai", style = MaterialTheme.typography.labelSmall, color = colors.onLime)
            }
        }
    }
}

/** Tombol kotak putih kecil di dalam stepper (".qty button"). */
@Composable
private fun StepperButton(icon: ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(32.dp).alpha(if (enabled) 1f else 0.4f),
        shape = RoundedCornerShape(10.dp),
        color = colors.card,
        contentColor = colors.ink,
        shadowElevation = 1.dp,
    ) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, description, Modifier.size(16.dp)) }
    }
}
