package com.example.toko_kelontong.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.CashierHome
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.BarcodeScannerIcon
import com.example.toko_kelontong.ui.components.LimeNote
import com.example.toko_kelontong.ui.components.SmallButton
import com.example.toko_kelontong.ui.components.SmallButtonStyle
import com.example.toko_kelontong.ui.history.TransactionRow
import com.example.toko_kelontong.ui.kas.KartuTutupKas
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.theme.LarisTheme

@Composable
fun CashierHomeScreen(
    nama: String?,
    viewModel: HomeViewModel<CashierHome>,
    onOpenTab: (route: String) -> Unit,
    onOpenTutupKas: () -> Unit,
    onOpenTransaksi: (id: Int) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.load() }

    HomeLayout(
        nama = nama,
        state = state,
        isRefreshing = isRefreshing,
        onAvatarClick = { onOpenTab(Routes.ACCOUNT) },
        onRetry = { viewModel.load() },
        onRefresh = { viewModel.load(fromPull = true) },
    ) { data, _ ->
        Column {
            DateLine(HomeMath.dateLine(withYear = false))
            HeroCard(
                label = "Penjualan Anda hari ini",
                amount = formatRupiah(data.today.totalPenjualan),
                stats = listOf(
                    "Transaksi" to data.today.jumlahTransaksi.toString(),
                    "Item terjual" to formatQuantity(data.today.jumlahItem),
                ),
            )
            StartTransactionButton(onClick = { onOpenTab(Routes.CASHIER) })
        }

        KartuTutupKas(data.tutupKas, onClick = onOpenTutupKas)

        if (data.lowStockCount > 0) {
            LimeNote(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = LarisTheme.colors.onAccent)) {
                        append("${data.lowStockCount} produk hampir habis.")
                    }
                    append(" Kabari pemilik toko supaya segera belanja stok.")
                },
                icon = Icons.Outlined.WarningAmber,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onOpenTab(Routes.PRODUCTS) },
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeader("Transaksi terakhir Anda") {
                SmallButton("Semua", onClick = { onOpenTab(Routes.HISTORY) }, style = SmallButtonStyle.Outline)
            }
            if (data.recent.isEmpty()) {
                Text("Belum ada transaksi.", style = MaterialTheme.typography.bodyMedium, color = LarisTheme.colors.ink2)
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                data.recent.forEach { TransactionRow(it, showCashier = false, onClick = { onOpenTransaksi(it.id) }) }
            }
        }
    }
}

/** ".cta": tombol lime besar "Mulai transaksi" yang membuka tab Kasir. */
@Composable
private fun StartTransactionButton(onClick: () -> Unit) {
    val colors = LarisTheme.colors
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        shape = RoundedCornerShape(22.dp),
        color = colors.accent,
        contentColor = colors.onAccent,
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier
                    .size(50.dp)
                    .background(colors.onAccent, RoundedCornerShape(17.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(BarcodeScannerIcon, contentDescription = null, tint = colors.accent, modifier = Modifier.size(24.dp))
            }
            Column(Modifier.weight(1f)) {
                Text("Mulai transaksi", style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp))
                Text(
                    "Scan barcode atau pilih produk",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onLime,
                )
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(22.dp))
        }
    }
}
