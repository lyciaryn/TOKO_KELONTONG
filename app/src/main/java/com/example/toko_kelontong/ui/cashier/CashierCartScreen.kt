package com.example.toko_kelontong.ui.cashier

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.example.toko_kelontong.ui.common.rememberKurangiGerak
import com.example.toko_kelontong.ui.components.Kartu3D
import com.example.toko_kelontong.ui.components.ThumbnailIsometrik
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
        LangkahKasir(current = 2, onLangkah = { if (it == 1) onBack() })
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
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
 * ".cline.c3d": kartu 3D berisi thumbnail kotak isometrik, nama, harga per satuan dan stok;
 * di bawahnya tombol jumlah 3D di kiri dan subtotal di kanan. Subtotal berkedip lime saat
 * jumlahnya berubah.
 */
@Composable
private fun CartLine(
    item: CartItem,
    busy: Boolean,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    val colors = LarisTheme.colors
    val kurangiGerak = rememberKurangiGerak()
    val kilat = remember { Animatable(0f) }
    var qtyLama by remember { mutableStateOf(item.qty) }
    LaunchedEffect(item.qty) {
        if (item.qty != qtyLama && !kurangiGerak) {
            kilat.animateTo(1f, tween(180))
            kilat.animateTo(0f, tween(420))
        }
        qtyLama = item.qty
    }
    Kartu3D(onClick = null, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ThumbnailIsometrik(
                warna = colors.tones[item.productId.mod(colors.tones.size)],
                imageUrl = realPhotoUrl(item.gambar),
                ukuran = 56.dp,
                radius = 17.dp,
                ukuranKotak = 38.dp,
            )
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
                    TombolJumlah3D(
                        teks = if (item.bolehDesimal) "${formatQuantity(item.qty)} ${item.satuan}" else formatQuantity(item.qty),
                        nilai = item.qty,
                        hapus = item.qty <= 1,
                        bolehTambah = !item.batasStok,
                        enabled = !busy,
                        onKurang = onDecrement,
                        onTambah = onIncrement,
                        namaProduk = item.namaProduk,
                    )
                    Text(
                        formatRupiah(item.subtotal),
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
                        color = lerp(colors.ink, Color(0xFF212121), kilat.value),
                        modifier = Modifier
                            .offset(x = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.accent.copy(alpha = kilat.value))
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                    )
                }
                if (item.batasStok) {
                    Text("Batas stok tercapai", style = MaterialTheme.typography.labelSmall, color = colors.onLime)
                }
            }
        }
    }
}
