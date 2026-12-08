package com.example.toko_kelontong.ui.toko

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.toko_kelontong.data.model.AkunQris
import com.example.toko_kelontong.ui.account.Bagian
import com.example.toko_kelontong.ui.cashier.KartuQris
import com.example.toko_kelontong.ui.common.CollectFormEvents
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.components.DangerButton
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.GhostButton
import com.example.toko_kelontong.ui.components.InfoBox
import com.example.toko_kelontong.ui.components.LarisSheet
import com.example.toko_kelontong.ui.components.LarisTextField
import com.example.toko_kelontong.ui.components.PillTone
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.ScreenScrollColumn
import com.example.toko_kelontong.ui.components.SheetActions
import com.example.toko_kelontong.ui.components.SheetHeading
import com.example.toko_kelontong.ui.components.SheetIcon
import com.example.toko_kelontong.ui.components.SheetTitle
import com.example.toko_kelontong.ui.components.SkeletonBlock
import com.example.toko_kelontong.ui.components.SmallButton
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.components.StatusPill
import com.example.toko_kelontong.ui.components.SwitchGroup
import com.example.toko_kelontong.ui.components.SwitchRow
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow
import kotlinx.coroutines.launch

/**
 * Layar "Pembayaran & QRIS" sesuai prototype: tiga saklar metode bayar, lalu daftar QRIS toko.
 * Hanya satu QRIS yang dipakai di kasir (dipilih lewat tombol bulat di kiri).
 */
@Composable
fun MetodePembayaranScreen(viewModel: MetodePembayaranViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectFormEvents(viewModel.events)

    ScreenLayout(title = "Pembayaran & QRIS", subtitle = "Metode yang bisa dipakai kasir", onBack = onBack) {
        when (val muat = state.muat) {
            UiState.Loading, UiState.Empty -> KerangkaMemuat()
            is UiState.Error -> ErrorState(muat.message, viewModel::muat)
            is UiState.Success -> Isi(state, viewModel)
        }
    }

    state.pasang?.let { LembarPasangQris(it, viewModel) }
    state.konfirmasiCopot?.let { LembarCopot(it, state, viewModel) }
    state.lihat?.let { akun ->
        LarisSheet(onDismiss = { viewModel.lihat(null) }) {
            KartuQris(
                namaQris = akun.namaQris,
                namaToko = akun.namaMerchant.ifBlank { akun.namaQris },
                nmid = akun.nmid,
                gambarUrl = akun.gambarUrl,
                ukuranQr = 236.dp,
            )
            PrimaryButton("Tutup", { viewModel.lihat(null) }, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ColumnScope.Isi(state: MetodePembayaranUiState, viewModel: MetodePembayaranViewModel) {
    val colors = LarisTheme.colors
    val data = state.data
    val qrisDipakai = data.qrisDipakai

    ScreenScrollColumn(Modifier.weight(1f)) {
        Bagian("Metode pembayaran", "Minimal satu metode harus aktif supaya kasir tetap bisa menerima pembayaran.") {
            SwitchGroup {
                SwitchRow(
                    "Tunai", "Kembalian dihitung otomatis di kasir", data.tunaiAktif,
                    { viewModel.ubahSaklar(Metode.Tunai, it) }, enabled = !state.sibuk, icon = LarisIcons.Wallet,
                )
                SwitchRow(
                    "Transfer bank", "Kasir konfirmasi setelah dana masuk", data.transferAktif,
                    { viewModel.ubahSaklar(Metode.Transfer, it) }, showDivider = true, enabled = !state.sibuk, icon = LarisIcons.Card,
                )
                SwitchRow(
                    "QRIS",
                    qrisDipakai?.let { "Memakai ${it.namaQris}" } ?: "Pasang QRIS di bawah supaya bisa dipakai",
                    data.qrisAktif,
                    { viewModel.ubahSaklar(Metode.Qris, it) }, showDivider = true, enabled = !state.sibuk, icon = LarisIcons.Qr,
                )
            }
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "QRIS",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.ink3,
                modifier = Modifier.weight(1f),
            )
            SmallButton("Pasang QRIS", viewModel::bukaPasang, icon = LarisIcons.Plus)
        }

        if (data.akunQris.isEmpty()) {
            EmptyState(
                icon = LarisIcons.Qr,
                title = "Belum ada QRIS",
                message = "Pasang gambar QRIS dari bank atau e-wallet toko supaya pembeli bisa bayar dengan scan.",
            )
        } else {
            // ".qitem": tiap QRIS kartu sendiri; yang dipakai di kasir diberi bingkai hitam.
            Column(verticalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing)) {
                data.akunQris.forEach { akun ->
                    BarisQris(
                        akun = akun,
                        enabled = !state.sibuk,
                        onPakai = { viewModel.pakai(akun) },
                        onLihat = { viewModel.lihat(akun) },
                        onCopot = { viewModel.mintaCopot(akun) },
                    )
                }
            }
        }

        InfoBox("QRIS di sini statis: kode dari bank ditampilkan apa adanya, lalu kasir mengonfirmasi setelah dana masuk. Hanya satu QRIS yang aktif di kasir.")
    }
}

@Composable
private fun BarisQris(akun: AkunQris, enabled: Boolean, onPakai: () -> Unit, onLihat: () -> Unit, onCopot: () -> Unit) {
    val colors = LarisTheme.colors
    val bentuk = RoundedCornerShape(20.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .softShadow(bentuk)
            .background(colors.card, bentuk)
            .then(if (akun.dipakaiDiKasir) Modifier.border(2.dp, colors.ink, bentuk) else Modifier)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // ".radio": bulatan 26; yang aktif hitam dengan titik lime.
        Box(
            Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(if (akun.dipakaiDiKasir) colors.primary else Color.Transparent)
                .then(if (akun.dipakaiDiKasir) Modifier else Modifier.border(2.dp, colors.line, CircleShape))
                .clickable(enabled = enabled && !akun.dipakaiDiKasir, onClickLabel = "Gunakan ${akun.namaQris}", onClick = onPakai),
            contentAlignment = Alignment.Center,
        ) {
            if (akun.dipakaiDiKasir) Box(Modifier.size(10.dp).background(colors.primaryIcon, CircleShape))
        }
        Box(
            Modifier.size(60.dp).clip(RoundedCornerShape(14.dp)).background(Color.White).border(1.dp, colors.line, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(model = akun.gambarUrl, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.padding(5.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(akun.namaQris, style = MaterialTheme.typography.titleMedium, color = colors.ink)
            Text(
                "NMID ${akun.nmid}" + if (akun.terverifikasi) " · terverifikasi" else "",
                style = MaterialTheme.typography.bodySmall,
                color = colors.ink3,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (akun.dipakaiDiKasir) StatusPill("Dipakai di kasir", PillTone.Strong, Modifier.padding(top = 3.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SquareIconButton(LarisIcons.Eye, "Lihat ${akun.namaQris}", onLihat, size = 36.dp)
            SquareIconButton(LarisIcons.Trash, "Copot ${akun.namaQris}", onCopot, size = 36.dp)
        }
    }
}

@Composable
private fun LembarPasangQris(p: PasangQrisState, viewModel: MetodePembayaranViewModel) {
    val colors = LarisTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Galeri bawaan Android (photo picker), tanpa izin penyimpanan.
    val pilihGambar = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            viewModel.mulaiMembaca()
            scope.launch { viewModel.hasilBaca(bacaQrisDariGambar(context, uri)) }
        }
    }
    val buka = { pilihGambar.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }

    LarisSheet(onDismiss = viewModel::tutupPasang) {
        SheetTitle("Pasang QRIS")

        when {
            p.membaca -> Surface(Modifier.fillMaxWidth().height(180.dp), shape = MaterialTheme.shapes.large, color = colors.track) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    CircularProgressIndicator(color = colors.ink, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
                    Text("Mencari kode QR di gambar…", style = MaterialTheme.typography.bodySmall, color = colors.ink2, modifier = Modifier.padding(top = 12.dp))
                }
            }
            p.kotak != null && p.foto != null -> {
                PotongQris(p.foto, p.kotak, viewModel::ubahKotak)
                Text(
                    "Geser kotak ke kode QR, tarik sudut kanan bawah untuk mengubah ukuran.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.ink3,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GhostButton("Batal", viewModel::batalPotong, Modifier.weight(1f))
                    PrimaryButton(
                        "Terapkan",
                        onClick = {
                            val foto = p.foto
                            val kotak = p.kotak
                            viewModel.mulaiMembaca()
                            scope.launch { viewModel.hasilBaca(bacaQrisDariPotongan(foto, kotak)) }
                        },
                        modifier = Modifier.weight(1f),
                        leadingIcon = LarisIcons.Check,
                    )
                }
            }
            p.gambar == null && p.foto != null -> {
                // Gambar terbuka tapi kodenya tidak terdeteksi: tawarkan potong manual.
                Image(p.foto.asImageBitmap(), "Gambar asli QRIS", Modifier.fillMaxWidth(0.6f).align(Alignment.CenterHorizontally).clip(MaterialTheme.shapes.large))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GhostButton("Ganti gambar", buka, Modifier.weight(1f), leadingIcon = LarisIcons.Image)
                    PrimaryButton("Atur potongan", viewModel::mulaiPotong, Modifier.weight(1f), leadingIcon = Icons.Outlined.Crop)
                }
            }
            p.gambar == null -> Surface(
                onClick = buka,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = colors.card,
                border = BorderStroke(1.dp, if (p.masalah != null) colors.danger else colors.line),
            ) {
                Column(Modifier.padding(vertical = 28.dp, horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(LarisIcons.Upload, null, tint = colors.ink, modifier = Modifier.size(28.dp))
                    Text("Unggah foto atau poster QRIS", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
                    Text(
                        "Boleh poster lengkap dengan logo dan tulisan. Kode QR-nya dipotong otomatis.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.ink3,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            else -> {
                GambarQr(p.gambar.bytes, Modifier.fillMaxWidth(0.6f).align(Alignment.CenterHorizontally))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(if (p.manual) "Dipotong manual" else "Dipotong otomatis", if (p.manual) PillTone.Neutral else PillTone.Positive)
                    if (p.info != null && p.masalah == null) StatusPill("QRIS statis", PillTone.Positive)
                }
                if (p.info != null && p.masalah == null) {
                    Text(
                        "Terbaca sebagai ${p.info.namaMerchant.ifBlank { "merchant" }}" +
                            (if (p.info.kota.isNotBlank()) ", ${p.info.kota}" else "") +
                            (if (p.info.nmid.isNotBlank()) " · NMID ${p.info.nmid}" else ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSage,
                        modifier = Modifier.fillMaxWidth().background(colors.sage, MaterialTheme.shapes.medium).padding(12.dp),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GhostButton("Ganti gambar", buka, Modifier.weight(1f), leadingIcon = LarisIcons.Image)
                    if (p.foto != null) GhostButton("Atur potongan", viewModel::mulaiPotong, Modifier.weight(1f), leadingIcon = Icons.Outlined.Crop)
                }
            }
        }

        p.masalah?.let { PesanMasalah(it) }

        LarisTextField(
            label = "Nama QRIS",
            value = p.nama,
            onValueChange = viewModel::ubahNama,
            placeholder = "mis. QRIS BRI Toko Berkah Sari",
            error = p.namaError,
            enabled = !p.menyimpan,
        )
        Row(
            Modifier.fillMaxWidth().toggleable(p.pakaiDiKasir, role = Role.Checkbox, onValueChange = viewModel::ubahPakaiDiKasir),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = p.pakaiDiKasir,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(checkedColor = colors.ink, checkmarkColor = colors.accent),
            )
            Text("Langsung gunakan di kasir", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 10.dp))
        }
        PrimaryButton(
            text = if (p.menyimpan) "Memasang…" else "Pasang QRIS",
            onClick = viewModel::pasang,
            modifier = Modifier.fillMaxWidth(),
            enabled = !p.menyimpan && !p.membaca,
            leadingIcon = if (p.menyimpan) null else LarisIcons.Check,
        )
    }
}

@Composable
private fun LembarCopot(akun: AkunQris, state: MetodePembayaranUiState, viewModel: MetodePembayaranViewModel) {
    val penjelasan = when {
        !akun.dipakaiDiKasir -> "Gambar QRIS ini akan dihapus dari toko."
        state.data.akunQris.size > 1 -> "QRIS ini sedang dipakai. Setelah dicopot, pilih QRIS lain sebagai aktif supaya kasir tetap bisa menerima QRIS."
        else -> "Ini satu-satunya QRIS. Setelah dicopot, pilihan QRIS di kasir nonaktif sampai Anda memasang yang baru."
    }
    LarisSheet(onDismiss = viewModel::tutupKonfirmasi) {
        SheetIcon(LarisIcons.Trash)
        SheetHeading("Copot ${akun.namaQris}?", penjelasan)
        SheetActions {
            GhostButton("Batal", viewModel::tutupKonfirmasi, Modifier.weight(1f), enabled = !state.sibuk)
            DangerButton(if (state.sibuk) "Mencopot…" else "Copot", viewModel::copot, Modifier.weight(1f), enabled = !state.sibuk)
        }
    }
}

/** Kode QR di atas kotak putih, supaya tetap bisa di-scan walau aplikasi memakai tema gelap. */
@Composable
private fun GambarQr(model: Any?, modifier: Modifier = Modifier.fillMaxWidth()) {
    Box(
        modifier.aspectRatio(1f).clip(MaterialTheme.shapes.large).background(Color.White).padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(model = model, contentDescription = "Kode QRIS", contentScale = ContentScale.Fit)
    }
}

@Composable
private fun PesanMasalah(teks: String) {
    val colors = LarisTheme.colors
    Row(
        Modifier.fillMaxWidth().background(colors.dangerSoft, MaterialTheme.shapes.medium).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(LarisIcons.Alert, null, tint = colors.danger, modifier = Modifier.size(18.dp))
        Text(teks, style = MaterialTheme.typography.bodySmall, color = colors.danger)
    }
}

@Composable
private fun ColumnScope.KerangkaMemuat() {
    val warna = rememberSkeletonColor()
    ScreenScrollColumn(Modifier.weight(1f)) {
        SkeletonBlock(warna, Modifier.fillMaxWidth().height(190.dp))
        SkeletonBlock(warna, Modifier.width(120.dp).height(18.dp))
        SkeletonBlock(warna, Modifier.fillMaxWidth().height(140.dp))
    }
}
