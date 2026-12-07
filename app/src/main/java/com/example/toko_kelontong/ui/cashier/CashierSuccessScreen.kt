package com.example.toko_kelontong.ui.cashier

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.StockWarning
import com.example.toko_kelontong.data.model.Transaction
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.GhostButton
import com.example.toko_kelontong.ui.components.LocalScreenBottomInset
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme

/** Layar "Transaksi tersimpan"; isinya dari respons POST /transaksi. */
@Composable
fun CashierSuccessScreen(
    viewModel: CashierViewModel,
    onNewTransaction: () -> Unit,
    onViewReceipt: (transactionId: Int) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = LarisTheme.colors
    val receipt = state.receipt

    // Tombol kembali sama dengan "Transaksi baru": jangan kembali ke layar bayar.
    BackHandler(onBack = onNewTransaction)

    Column(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = LarisDimens.screenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(LarisDimens.sectionSpacing),
        ) {
            Spacer(Modifier.height(36.dp))
            Box(
                Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(colors.sage),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Check, null, Modifier.size(40.dp), tint = colors.onSage)
            }
            Text("Transaksi tersimpan", style = MaterialTheme.typography.headlineMedium)
            if (receipt != null) {
                Text(
                    listOf(receipt.nomor, CashierMath.clockOf(receipt.waktu)).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.ink3,
                )
                ReceiptCard(receipt)
                if (receipt.peringatanStok.isNotEmpty()) StockWarningCard(receipt.peringatanStok)
            }
        }

        Column(
            Modifier.padding(
                start = LarisDimens.screenPadding,
                end = LarisDimens.screenPadding,
                top = LarisDimens.itemSpacing,
                bottom = LocalScreenBottomInset.current,
            ),
            verticalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
        ) {
            PrimaryButton("Transaksi baru", onClick = onNewTransaction, leadingIcon = Icons.Rounded.Add)
            GhostButton(
                "Lihat struk",
                onClick = { receipt?.let { onViewReceipt(it.id) } },
                enabled = receipt != null,
            )
        }
    }
}

@Composable
private fun ReceiptCard(receipt: Transaction) {
    val method = PaymentMethod.entries.firstOrNull { it.apiValue == receipt.metodeBayar }
    CashierCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Total", style = MaterialTheme.typography.titleMedium, color = LarisTheme.colors.ink2)
                Text(formatRupiah(receipt.total), style = MaterialTheme.typography.headlineMedium)
            }
            HorizontalDivider(color = LarisTheme.colors.line)
            SummaryRow("Metode", receipt.namaQris ?: method?.label ?: receipt.metodeBayar)
            if (receipt.metodeBayar == PaymentMethod.Tunai.apiValue) {
                SummaryRow("Uang diterima", formatRupiah(receipt.uangDiterima))
                SummaryRow("Kembalian", formatRupiah(receipt.kembalian))
            }
            SummaryRow("Stok diperbarui", "${receipt.jumlahProdukBerkurang} produk berkurang")
            receipt.catatan?.takeIf { it.isNotBlank() }?.let { SummaryRow("Catatan", it) }
        }
    }
}

/** Kotak "Peringatan stok menipis" dari field peringatan_stok. */
@Composable
private fun StockWarningCard(warnings: List<StockWarning>) {
    val colors = LarisTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.dangerSoft,
        contentColor = colors.danger,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.WarningAmber, null, Modifier.size(18.dp))
                Text("Peringatan stok menipis", style = MaterialTheme.typography.titleMedium)
            }
            warnings.forEach { Text(it.pesan, style = MaterialTheme.typography.bodySmall, color = colors.ink) }
        }
    }
}
