package com.example.toko_kelontong.ui.kas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.PenjualanHarian
import com.example.toko_kelontong.data.model.TutupKas
import com.example.toko_kelontong.ui.common.CollectFormEvents
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.GhostButton
import com.example.toko_kelontong.ui.components.FavrTextField
import com.example.toko_kelontong.ui.components.PillTone
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.ScreenScrollColumn
import com.example.toko_kelontong.ui.components.SkeletonBlock
import com.example.toko_kelontong.ui.components.SmallButton
import com.example.toko_kelontong.ui.components.SmallButtonStyle
import com.example.toko_kelontong.ui.components.StatusPill
import com.example.toko_kelontong.ui.components.Thumbnail
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.home.HeroCard
import com.example.toko_kelontong.ui.home.HeroPaper
import com.example.toko_kelontong.ui.theme.FavrDimens
import com.example.toko_kelontong.ui.theme.FavrIcons
import com.example.toko_kelontong.ui.theme.FavrTheme
import com.example.toko_kelontong.ui.theme.kaca
import com.example.toko_kelontong.ui.theme.softShadow
import java.text.SimpleDateFormat
import java.util.Locale

private val indonesia = Locale.forLanguageTag("id-ID")

/**
 * Layar "Tutup kas": cocokkan uang di laci dengan penjualan tunai hari ini.
 * Kalau hari ini sudah ditutup, tampil ringkasannya dengan tombol Hitung ulang.
 * Di bawahnya riwayat 7 hari terakhir (pemilik: semua, kasir: yang ia tutup).
 */
@Composable
fun TutupKasScreen(viewModel: TutupKasViewModel, pemilik: Boolean, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    CollectFormEvents(viewModel.events)

    ScreenLayout(
        title = "Tutup kas",
        subtitle = "Cocokkan uang di laci dengan catatan",
        onBack = onBack,
        modifier = Modifier.imePadding(),
        actions = {
            if (state.mengisi && state.sudahDitutup != null) {
                SmallButton("Batal", onClick = viewModel::batalHitungUlang, style = SmallButtonStyle.Outline)
            }
        },
    ) {
        when (val muat = state.muat) {
            UiState.Loading, UiState.Empty -> Kerangka()
            is UiState.Error -> ErrorState(muat.message, viewModel::muat)
            is UiState.Success -> Isi(state, viewModel, pemilik)
        }
    }
}

@Composable
private fun ColumnScope.Kerangka() {
    val color = rememberSkeletonColor()
    ScreenScrollColumn(Modifier.weight(1f)) {
        SkeletonBlock(color, Modifier.fillMaxWidth().height(170.dp))
        SkeletonBlock(color, Modifier.fillMaxWidth().height(54.dp))
        SkeletonBlock(color, Modifier.fillMaxWidth().height(320.dp))
    }
}

@Composable
private fun ColumnScope.Isi(state: TutupKasUiState, viewModel: TutupKasViewModel, pemilik: Boolean) {
    val penjualan = state.hariIni.penjualan
    val tutupKas = state.sudahDitutup

    ScreenScrollColumn(Modifier.weight(1f)) {
        HeroCard(
            label = "Penjualan tercatat · ${tanggalPanjang(state.hariIni.tanggal)}",
            amount = formatRupiah(penjualan.total),
            extra = {
                Text(
                    "${penjualan.jumlahTransaksi} transaksi hari ini",
                    style = MaterialTheme.typography.bodySmall,
                    color = HeroPaper.copy(alpha = 0.6f),
                )
            },
            stats = listOf(
                "Tunai" to formatRupiah(penjualan.tunai),
                "QRIS" to formatRupiah(penjualan.qris),
                "Transfer" to formatRupiah(penjualan.transfer),
            ),
            statsBerkotak = true,
        )

        if (!state.mengisi && tutupKas != null) {
            SudahDitutup(tutupKas, viewModel::hitungUlang)
        } else {
            Form(state, viewModel, penjualan)
        }

        Riwayat(state.riwayat, pemilik)
    }

    if (state.mengisi) {
        PrimaryButton(
            text = if (state.menyimpan) "Menyimpan..." else "Simpan tutup kas",
            onClick = viewModel::simpan,
            enabled = !state.menyimpan,
            leadingIcon = if (state.menyimpan) null else FavrIcons.Check,
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = FavrDimens.screenPadding, vertical = 12.dp)
                .fillMaxWidth(),
        )
    }
}

@Composable
private fun Form(state: TutupKasUiState, viewModel: TutupKasViewModel, penjualan: PenjualanHarian) {
    val form = state.form
    val errors = state.errors

    FavrTextField(
        label = "Modal awal di laci",
        value = form.modalAwal,
        onValueChange = viewModel::ubahModal,
        error = errors[KolomTutupKas.Modal],
        hint = "Uang kembalian yang ditaruh di laci saat toko buka.",
        placeholder = "0",
        prefix = "Rp ",
        keyboardType = KeyboardType.Number,
    )

    Kartu {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Hitung uang fisik", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Jumlah lembar atau keping per pecahan",
                    style = MaterialTheme.typography.bodySmall,
                    color = FavrTheme.colors.ink3,
                )
            }
            SmallButton("Kosongkan", onClick = viewModel::kosongkan, style = SmallButtonStyle.Outline)
        }
        state.hariIni.pecahan.forEach { pecahan ->
            BarisPecahan(
                pecahan = pecahan,
                lembar = form.jumlahLembar(pecahan),
                onGeser = { viewModel.geser(pecahan, it) },
                onKetik = { viewModel.ketik(pecahan, it) },
            )
        }
        errors[KolomTutupKas.Pecahan]?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = FavrTheme.colors.danger)
        }
    }

    Hitungan(form, penjualan)

    FavrTextField(
        label = "Catatan",
        value = form.catatan,
        onValueChange = viewModel::ubahCatatan,
        error = errors[KolomTutupKas.Catatan],
        placeholder = "Wajib diisi kalau ada selisih",
    )
}

/** "Rp100.000   [−] [ 2 ] [+]   Rp200.000" */
@Composable
private fun BarisPecahan(pecahan: Int, lembar: Int, onGeser: (Int) -> Unit, onKetik: (String) -> Unit) {
    val colors = FavrTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            formatRupiah(pecahan.toDouble()),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
            modifier = Modifier.width(92.dp),
        )
        // ".qty": latar abu muda, tombol kotak putih kecil di kiri-kanan angka.
        Surface(shape = RoundedCornerShape(13.dp), color = colors.paper) {
            Row(Modifier.padding(3.dp), verticalAlignment = Alignment.CenterVertically) {
                TombolPecahan(FavrIcons.Minus, "Kurangi ${formatRupiah(pecahan.toDouble())}") { onGeser(-1) }
                BasicTextField(
                    value = if (lembar == 0) "" else lembar.toString(),
                    onValueChange = onKetik,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        color = colors.ink,
                    ),
                    cursorBrush = SolidColor(colors.ink),
                    modifier = Modifier.width(44.dp),
                    decorationBox = { isi ->
                        if (lembar == 0) {
                            Text("0", Modifier.fillMaxWidth(), color = colors.ink3, textAlign = TextAlign.Center)
                        }
                        isi()
                    },
                )
                TombolPecahan(FavrIcons.Plus, "Tambah ${formatRupiah(pecahan.toDouble())}") { onGeser(1) }
            }
        }
        Text(
            if (lembar == 0) "–" else formatRupiah(pecahan.toDouble() * lembar),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = if (lembar == 0) colors.ink3 else colors.ink,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

/** Angka yang langsung berubah saat mengetik: fisik, seharusnya, selisih, kas bersih, omzet. */
@Composable
private fun Hitungan(form: FormTutupKas, penjualan: PenjualanHarian) {
    val colors = FavrTheme.colors
    val selisih = form.selisih(penjualan)
    Kartu {
        Baris("Uang fisik di laci", formatRupiah(form.kasDihitung()))
        Baris("Seharusnya (modal + penjualan tunai)", formatRupiah(form.kasSeharusnya(penjualan)))
        HorizontalDivider(color = colors.line)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Selisih", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text(
                when {
                    selisih > 0 -> "+${formatRupiah(selisih)}"
                    selisih < 0 -> "−${formatRupiah(-selisih)}"
                    else -> formatRupiah(0.0)
                },
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = if (selisih < 0) colors.danger else colors.ink,
            )
        }
        Baris("Kas bersih (fisik − modal)", formatRupiah(form.kasBersih()))
        Baris("Omzet hari ini (kas bersih + QRIS + transfer)", formatRupiah(form.omzet(penjualan)))
        if (form.kasDihitung() > 0) {
            PilSelisih(selisih)
        } else {
            StatusPill("Belum dihitung", PillTone.Neutral)
        }
    }
}

@Composable
private fun SudahDitutup(tutupKas: TutupKas, onHitungUlang: () -> Unit) {
    val oleh = tutupKas.ditutupOleh?.nama?.substringBefore(' ').orEmpty()
    Kartu {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Kas hari ini sudah ditutup", style = MaterialTheme.typography.titleMedium)
                Text(
                    listOf(oleh, jam(tutupKas.ditutupPada)?.let { "pukul $it" }).filterNot { it.isNullOrEmpty() }.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = FavrTheme.colors.ink3,
                )
            }
            PilSelisih(tutupKas.selisih)
        }
        Baris("Modal awal", formatRupiah(tutupKas.modalAwal))
        Baris("Uang fisik di laci", formatRupiah(tutupKas.kasDihitung))
        Baris("Seharusnya", formatRupiah(tutupKas.kasSeharusnya))
        Baris("Omzet", formatRupiah(tutupKas.omzet))
        tutupKas.catatan?.let { Baris("Catatan", it) }
        GhostButton("Hitung ulang", onClick = onHitungUlang, leadingIcon = FavrIcons.Refresh)
    }
}

@Composable
private fun Riwayat(riwayat: List<TutupKas>, pemilik: Boolean) {
    val colors = FavrTheme.colors
    Kartu {
        Column {
            Text("Riwayat tutup kas", style = MaterialTheme.typography.titleMedium)
            Text(
                "${if (pemilik) "Semua kasir" else "Yang Anda tutup"} · 7 hari terakhir",
                style = MaterialTheme.typography.bodySmall,
                color = colors.ink3,
            )
        }
        if (riwayat.isEmpty()) {
            Text("Belum ada riwayat.", style = MaterialTheme.typography.bodyMedium, color = colors.ink2)
        }
        riwayat.forEachIndexed { i, kas ->
            if (i > 0) HorizontalDivider(color = colors.line)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Thumbnail(FavrIcons.Wallet, toneKey = 0, size = 38.dp, containerColor = colors.mist)
                Column(Modifier.weight(1f)) {
                    Text(tanggalSingkat(kas.tanggal), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold))
                    Text(
                        listOfNotNull(
                            if (pemilik) kas.ditutupOleh?.nama?.substringBefore(' ') else null,
                            "fisik ${formatRupiah(kas.kasDihitung)}",
                            "${kas.jumlahTransaksi} trx",
                            kas.catatan,
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.ink3,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                PilSelisih(kas.selisih)
            }
        }
    }
}

@Composable
private fun PilSelisih(selisih: Double) {
    StatusPill(
        keteranganSelisih(selisih),
        when {
            selisih > 0 -> PillTone.Neutral
            selisih < 0 -> PillTone.Critical
            else -> PillTone.Positive
        },
    )
}

@Composable
private fun Baris(label: String, nilai: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = FavrTheme.colors.ink2, modifier = Modifier.weight(1f))
        Text(
            nilai,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
            textAlign = TextAlign.End,
            // Angka pendek; hanya catatan yang bisa panjang dan dibungkus ke baris berikutnya.
            modifier = Modifier.widthIn(max = 200.dp),
        )
    }
}

@Composable
private fun Kartu(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().kaca(MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        color = Color.Transparent,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

/** "2026-12-07" → "Senin, 7 Des" */
private fun tanggalPanjang(iso: String): String = formatTanggal(iso, "EEEE, d MMM")

/** "2026-12-06" → "Min, 6 Des" */
private fun tanggalSingkat(iso: String): String = formatTanggal(iso, "EEE, d MMM")

private fun formatTanggal(iso: String, pola: String): String = runCatching {
    val tanggal = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso)!!
    SimpleDateFormat(pola, indonesia).format(tanggal)
}.getOrDefault(iso)

/** "2026-12-07T21:05:00+07:00" → "21.05" */
private fun jam(iso: String): String? = runCatching {
    val waktu = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).parse(iso)!!
    SimpleDateFormat("HH.mm", indonesia).format(waktu)
}.getOrNull()

@Composable
private fun TombolPecahan(ikon: ImageVector, keterangan: String, onClick: () -> Unit) {
    val colors = FavrTheme.colors
    Surface(
        onClick = onClick,
        modifier = Modifier.size(32.dp),
        shape = RoundedCornerShape(10.dp),
        color = colors.card,
        contentColor = colors.ink,
        shadowElevation = 1.dp,
    ) {
        Box(contentAlignment = Alignment.Center) { Icon(ikon, keterangan, Modifier.size(16.dp)) }
    }
}
