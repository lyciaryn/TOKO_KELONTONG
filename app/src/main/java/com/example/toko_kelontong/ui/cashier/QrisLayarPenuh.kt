package com.example.toko_kelontong.ui.cashier

import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import coil3.compose.AsyncImage
import com.example.toko_kelontong.data.model.QrisAccount
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.GhostButton
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme

/**
 * QRIS memenuhi layar supaya mudah dipindai pembeli. Selama terbuka, layar dibuat paling terang.
 * "Sudah dibayar" sama dengan mencentang "Dana sudah masuk" di layar bayar.
 */
@Composable
fun QrisLayarPenuh(
    account: QrisAccount,
    total: Double,
    onTutup: () -> Unit,
    onSudahDibayar: () -> Unit,
) {
    Dialog(
        onDismissRequest = onTutup,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        LayarPalingTerang()
        val colors = LarisTheme.colors
        Surface(Modifier.fillMaxSize(), color = colors.card) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(LarisDimens.screenPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
            ) {
                Text("TUNJUKKAN KE PEMBELI", style = MaterialTheme.typography.labelSmall, color = colors.ink3)
                Spacer(Modifier.weight(1f))
                Text(account.namaMerchant.ifBlank { account.namaQris }, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                if (account.nmid.isNotBlank()) {
                    Text("NMID ${account.nmid}", style = MaterialTheme.typography.bodySmall, color = colors.ink3)
                }
                AsyncImage(
                    model = account.gambarUrl,
                    contentDescription = "Kode QRIS ${account.namaQris}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .background(Color.White, MaterialTheme.shapes.medium)
                        .padding(12.dp),
                )
                Text(formatRupiah(total), style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Pembeli scan dengan aplikasi bank atau e-wallet apa pun yang mendukung QRIS.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.ink2,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing)) {
                    GhostButton("Tutup", onClick = onTutup, modifier = Modifier.weight(1f))
                    PrimaryButton(
                        "Sudah dibayar",
                        onClick = onSudahDibayar,
                        leadingIcon = Icons.Rounded.Check,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/** Naikkan kecerahan jendela dialog ke maksimum, lalu kembalikan saat ditutup. */
@Composable
private fun LayarPalingTerang() {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window ?: return
    DisposableEffect(window) {
        val awal = window.attributes.screenBrightness
        window.attributes = window.attributes.apply { screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL }
        onDispose { window.attributes = window.attributes.apply { screenBrightness = awal } }
    }
}
