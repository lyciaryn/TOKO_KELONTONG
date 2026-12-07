package com.example.toko_kelontong.ui.cashier

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.QrCode
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.toko_kelontong.data.model.QrisAccount
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.Banner
import com.example.toko_kelontong.ui.components.GhostButton
import com.example.toko_kelontong.ui.components.InfoBox
import com.example.toko_kelontong.ui.components.LarisTextField
import com.example.toko_kelontong.ui.components.LocalScreenBottomInset
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.SegmentOption
import com.example.toko_kelontong.ui.components.SegmentedControl
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme
import kotlinx.coroutines.delay

private val MethodOptions = listOf(
    SegmentOption(PaymentMethod.Tunai, PaymentMethod.Tunai.label, Icons.Outlined.Payments),
    SegmentOption(PaymentMethod.Transfer, PaymentMethod.Transfer.label, Icons.Outlined.AccountBalance),
    SegmentOption(PaymentMethod.Qris, PaymentMethod.Qris.label, Icons.Outlined.QrCode),
)

/** Langkah 3 dari 3: pembayaran. [onSaved] dipanggil setelah POST /transaksi berhasil. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CashierPayScreen(
    viewModel: CashierViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = LarisTheme.colors

    LaunchedEffect(Unit) { viewModel.onPayScreenShown() }
    CashierEventEffect(viewModel, onSaved = onSaved)

    ScreenLayout(
        title = "Pembayaran",
        subtitle = "Langkah terakhir, lalu simpan",
        onBack = onBack,
        modifier = Modifier.imePadding(),
    ) {
        StepIndicator(current = 3)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = LarisDimens.screenPadding, vertical = LarisDimens.sectionSpacing),
            verticalArrangement = Arrangement.spacedBy(LarisDimens.sectionSpacing),
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("TOTAL TAGIHAN", style = MaterialTheme.typography.labelSmall, color = colors.ink3)
                Text(formatRupiah(state.total), style = MaterialTheme.typography.headlineLarge)
                Text(
                    "${formatQuantity(state.cart.jumlahItem)} item dari ${state.cart.jumlahProduk} produk",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.ink2,
                )
            }

            Text("Metode bayar", style = MaterialTheme.typography.labelMedium, color = colors.ink2)
            SegmentedControl(
                // Metode yang dimatikan pemilik dibuat pudar; kalau diketuk, ViewModel menampilkan alasannya.
                options = MethodOptions.map { it.copy(redup = state.paymentMethods?.infoOf(it.value)?.aktif == false) },
                selected = state.paymentMethod,
                onSelect = viewModel::onPaymentMethodChange,
            )
            state.paymentMethods?.keteranganNonaktif?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = colors.ink3)
            }

            when (state.paymentMethod) {
                PaymentMethod.Tunai -> CashSection(state, viewModel)
                PaymentMethod.Transfer -> InfoBox("Pastikan dana transfer sudah masuk ke rekening toko sebelum menyimpan.")
                PaymentMethod.Qris -> QrisCard(
                    account = state.paymentMethods?.qris?.akun,
                    total = state.total,
                    confirmed = state.qrisConfirmed,
                    onConfirmedChange = viewModel::onQrisConfirmedChange,
                )
            }

            LarisTextField(
                label = "Catatan (opsional)",
                value = state.note,
                onValueChange = viewModel::onNoteChange,
                placeholder = "mis. kembalian kurang Rp500, diganti permen",
                hint = "Tampil di struk dan riwayat transaksi · ${state.note.length}/${CashierMath.MAKS_CATATAN}",
            )

            OrderSummary(state, onEdit = onBack)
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
            val error = state.saveError ?: state.closedMessage.takeIf { !state.storeOpen }
            if (error != null) Banner(error, isError = true)
            PrimaryButton(
                text = if (state.isSaving) "Menyimpan…" else "Simpan transaksi",
                onClick = viewModel::submit,
                enabled = state.cart.items.isNotEmpty() && !state.isSaving && state.storeOpen,
                leadingIcon = Icons.Rounded.Check,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CashSection(state: CashierUiState, viewModel: CashierViewModel) {
    val colors = LarisTheme.colors
    LarisTextField(
        label = "Uang diterima",
        value = state.cashReceived,
        onValueChange = viewModel::onCashReceivedChange,
        placeholder = "0",
        keyboardType = KeyboardType.Number,
        hint = state.cashReceived.takeIf { it.isNotEmpty() }?.let { formatRupiah(state.cashReceivedAmount) },
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
        verticalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
    ) {
        QuickAmountChip("Uang pas") { viewModel.setCashReceived(Math.round(state.total)) }
        CashierMath.quickCashOptions(state.total).forEach { amount ->
            QuickAmountChip(formatRupiah(amount.toDouble())) { viewModel.setCashReceived(amount) }
        }
    }
    val hasInput = state.cashReceived.isNotEmpty()
    val short = hasInput && state.cashReceivedAmount < state.total
    CashierCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                when {
                    !hasInput -> "Kembalian dihitung otomatis"
                    short -> "Uang masih kurang"
                    else -> "Kembalian"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (short) colors.danger else colors.ink2,
            )
            Text(
                when {
                    !hasInput -> "–"
                    short -> formatRupiah(state.total - state.cashReceivedAmount)
                    else -> formatRupiah(state.change)
                },
                style = MaterialTheme.typography.titleLarge,
                color = if (short) colors.danger else colors.ink,
            )
        }
    }
}

@Composable
private fun QuickAmountChip(label: String, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    Surface(onClick = onClick, shape = MaterialTheme.shapes.small, color = colors.card, contentColor = colors.ink) {
        Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
    }
}

/** Kartu QRIS dari GET /pembayaran/metode + centang "Dana sudah masuk" (wajib untuk QRIS). */
@Composable
private fun QrisCard(account: QrisAccount?, total: Double, confirmed: Boolean, onConfirmedChange: (Boolean) -> Unit) {
    val colors = LarisTheme.colors
    var layarPenuh by rememberSaveable { mutableStateOf(false) }
    if (layarPenuh && account != null) {
        QrisLayarPenuh(
            account = account,
            total = total,
            onTutup = { layarPenuh = false },
            onSudahDibayar = {
                onConfirmedChange(true)
                layarPenuh = false
            },
        )
    }
    CashierCard {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
        ) {
            if (account == null) {
                Text("Akun QRIS belum tersedia.", style = MaterialTheme.typography.bodySmall, color = colors.ink3)
            } else {
                Text(account.namaMerchant, style = MaterialTheme.typography.titleMedium)
                Text(
                    listOf(account.kotaMerchant, "NMID ${account.nmid}").filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.ink3,
                )
                if (!account.gambarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = account.gambarUrl,
                        contentDescription = "Kode QRIS ${account.namaQris}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(200.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(Color.White),
                    )
                }
                Text(
                    "Minta pembeli scan dan bayar, lalu cek dana sudah masuk.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.ink2,
                    textAlign = TextAlign.Center,
                )
                if (!confirmed) MenungguPembayaran()
                if (!account.gambarUrl.isNullOrBlank()) {
                    GhostButton(
                        "Tampilkan layar penuh ke pembeli",
                        onClick = { layarPenuh = true },
                        leadingIcon = Icons.Outlined.QrCode,
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .background(if (confirmed) colors.sage else colors.track)
                    .clickable { onConfirmedChange(!confirmed) }
                    .padding(end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = confirmed,
                    onCheckedChange = onConfirmedChange,
                    colors = CheckboxDefaults.colors(checkedColor = colors.onSage, checkmarkColor = colors.card),
                )
                Text(
                    "Dana sudah masuk",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (confirmed) colors.onSage else colors.ink,
                )
            }
        }
    }
}

/** ".qris-wait": titik berdenyut + lama menunggu sejak QRIS dipilih, supaya kasir tahu sudah berapa lama. */
@Composable
private fun MenungguPembayaran() {
    val colors = LarisTheme.colors
    val mulai = rememberSaveable { System.currentTimeMillis() }
    var detik by remember { mutableLongStateOf(0L) }
    LaunchedEffect(mulai) {
        while (true) {
            detik = (System.currentTimeMillis() - mulai) / 1000
            delay(1000)
        }
    }
    val denyut by rememberInfiniteTransition(label = "denyut").animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "alpha",
    )
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(8.dp).alpha(denyut).background(colors.onSage, CircleShape))
        Text(
            "Menunggu pembeli scan dan bayar · ${CashierMath.formatTimer(detik)}",
            style = MaterialTheme.typography.bodySmall,
            color = colors.ink2,
        )
    }
}

@Composable
private fun OrderSummary(state: CashierUiState, onEdit: () -> Unit) {
    CashierCard {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Ringkasan", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onEdit) { Text("Ubah") }
            }
            state.cart.items.forEach { line ->
                SummaryRow("${formatQuantity(line.qty)}× ${line.namaProduk}", formatRupiah(line.subtotal))
            }
        }
    }
}
