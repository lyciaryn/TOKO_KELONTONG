package com.example.toko_kelontong.ui.toko

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.JadwalHari
import com.example.toko_kelontong.ui.common.CollectFormEvents
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.InfoBox
import com.example.toko_kelontong.ui.components.JenisToast
import com.example.toko_kelontong.ui.components.LocalToast
import com.example.toko_kelontong.ui.components.PillTone
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.Saklar
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.ScreenScrollColumn
import com.example.toko_kelontong.ui.components.SkeletonBlock
import com.example.toko_kelontong.ui.components.StatusPill
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.theme.FavrDimens
import com.example.toko_kelontong.ui.theme.FavrIcons
import com.example.toko_kelontong.ui.theme.FavrTheme
import com.example.toko_kelontong.ui.theme.kaca
import com.example.toko_kelontong.ui.theme.softShadow
import java.util.Calendar

/**
 * Layar Jam operasional sesuai prototype: catatan, ringkasan "6 hari buka · 1 hari libur",
 * lalu satu kartu berisi 7 baris hari. Tiap hari punya saklar buka/libur dan dua kolom jam.
 */
@Composable
fun JamOperasionalScreen(viewModel: JamOperasionalViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectFormEvents(viewModel.events)

    ScreenLayout(title = "Jam operasional", subtitle = "Jadwal buka toko Senin–Minggu", onBack = onBack) {
        when (val muat = state.muat) {
            UiState.Loading, UiState.Empty -> KerangkaMemuat()
            is UiState.Error -> ErrorState(muat.message, viewModel::muat)
            is UiState.Success -> IsiJadwal(state, viewModel)
        }
    }
}

@Composable
private fun ColumnScope.IsiJadwal(state: JamOperasionalUiState, viewModel: JamOperasionalViewModel) {
    val colors = FavrTheme.colors
    val toast = LocalToast.current
    val hariIni = remember { (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1 }
    val jumlahBuka = state.jadwal.count { it.buka }

    ScreenScrollColumn(Modifier.weight(1f)) {
        InfoBox(
            buildAnnotatedString {
                append("Di luar jam ini semua akun tetap bisa masuk dan melihat data, tapi ")
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("transaksi baru dikunci") }
                append(". Jam tutup lebih awal dari jam buka berarti toko buka sampai lewat tengah malam.")
            },
        )

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                "$jumlahBuka hari buka · ${7 - jumlahBuka} hari libur",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = colors.ink3,
                modifier = Modifier.weight(1f),
            )
            state.status?.let { StatusPill(it.keterangan, if (it.buka) PillTone.Positive else PillTone.Neutral) }
        }

        Surface(
            modifier = Modifier.fillMaxWidth().kaca(MaterialTheme.shapes.large),
            shape = MaterialTheme.shapes.large,
            color = Color.Transparent,
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 2.dp)) {
                state.jadwal.forEachIndexed { i, h ->
                    if (i > 0) HorizontalDivider(color = colors.line)
                    BarisHari(
                        h = h,
                        hariIni = h.hari == hariIni,
                        error = state.error[h.hari],
                        onBuka = { viewModel.ubahBuka(h.hari, it) },
                        onJamBuka = { viewModel.ubahJamBuka(h.hari, it) },
                        onJamTutup = { viewModel.ubahJamTutup(h.hari, it) },
                        onSalin = {
                            if (h.jamBuka == null || h.jamTutup == null) {
                                toast.tampilkan("Lengkapi jamnya dulu", JenisToast.Error)
                            } else {
                                val n = viewModel.salinKeSemua(h.hari)
                                toast.tampilkan(
                                    if (n > 0) "Jam ${h.namaHari} dipakai di $n hari lain" else "Semua hari buka sudah memakai jam ini",
                                    JenisToast.Info,
                                )
                            }
                        },
                    )
                }
            }
        }

        state.error[JadwalToko.ERROR_UMUM]?.let { PesanError(it) }
    }

    PrimaryButton(
        text = if (state.menyimpan) "Menyimpan..." else "Simpan jam operasional",
        onClick = viewModel::simpan,
        enabled = !state.menyimpan,
        leadingIcon = if (state.menyimpan) null else FavrIcons.Check,
        modifier = Modifier
            .navigationBarsPadding()
            .padding(horizontal = FavrDimens.screenPadding, vertical = 12.dp),
    )
}

/** ".hrow": nama hari, pil "Hari ini", durasi, saklar; kalau buka, dua kolom jam dan tautan salin. */
@Composable
private fun BarisHari(
    h: JadwalHari,
    hariIni: Boolean,
    error: String?,
    onBuka: (Boolean) -> Unit,
    onJamBuka: (String) -> Unit,
    onJamTutup: (String) -> Unit,
    onSalin: () -> Unit,
) {
    val colors = FavrTheme.colors
    Column(Modifier.padding(vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .toggleable(value = h.buka, role = Role.Switch, onValueChange = onBuka),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                h.namaHari,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 15.sp),
                color = if (h.buka) colors.ink else colors.ink3,
            )
            if (hariIni) StatusPill("Hari ini", PillTone.Neutral)
            Text(
                JadwalToko.durasi(h),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.5.sp),
                color = if (h.buka) colors.ink3 else colors.danger,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
            )
            Saklar(h.buka)
        }

        if (h.buka) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KolomJam(h.jamBuka, "Jam buka ${h.namaHari}", onJamBuka, Modifier.weight(1f))
                Text("sampai", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = colors.ink3)
                KolomJam(h.jamTutup, "Jam tutup ${h.namaHari}", onJamTutup, Modifier.weight(1f))
            }
            error?.let { PesanError(it) }
            Text(
                "Pakai jam ini untuk semua hari buka",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.5.sp),
                color = colors.ink2,
                modifier = Modifier.clickable(role = Role.Button, onClick = onSalin),
            )
        }
    }
}

/** Kotak jam abu-abu (".hr-times input"). Diketuk membuka jam 24 jam. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KolomJam(jam: String?, label: String, onPilih: (String) -> Unit, modifier: Modifier = Modifier) {
    val colors = FavrTheme.colors
    var buka by remember { mutableStateOf(false) }

    Surface(
        onClick = { buka = true },
        modifier = modifier.height(46.dp),
        shape = MaterialTheme.shapes.medium,
        color = colors.paper,
    ) {
        Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                JadwalToko.tampil(jam),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 15.sp),
                color = colors.ink,
            )
        }
    }

    if (buka) {
        val awal = jam?.let(JadwalToko::menit) ?: 0
        val pilihan = rememberTimePickerState(initialHour = awal / 60, initialMinute = awal % 60, is24Hour = true)
        AlertDialog(
            onDismissRequest = { buka = false },
            title = { Text(label) },
            text = { TimePicker(pilihan) },
            confirmButton = {
                TextButton(onClick = {
                    buka = false
                    onPilih("%02d:%02d".format(pilihan.hour, pilihan.minute))
                }) { Text("Pilih") }
            },
            dismissButton = { TextButton(onClick = { buka = false }) { Text("Batal") } },
        )
    }
}

@Composable
private fun PesanError(pesan: String) {
    val colors = FavrTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(FavrIcons.Alert, contentDescription = null, tint = colors.danger, modifier = Modifier.size(14.dp))
        Text(pesan, style = MaterialTheme.typography.bodySmall, color = colors.danger)
    }
}

@Composable
private fun ColumnScope.KerangkaMemuat() {
    val warna = rememberSkeletonColor()
    ScreenScrollColumn(Modifier.weight(1f)) {
        SkeletonBlock(warna, Modifier.fillMaxWidth().height(70.dp))
        SkeletonBlock(warna, Modifier.width(180.dp).height(16.dp))
        repeat(7) { SkeletonBlock(warna, Modifier.fillMaxWidth().height(64.dp)) }
    }
}
