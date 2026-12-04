package com.example.toko_kelontong.ui.kasir

import android.content.ClipData
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.data.model.Kasir
import com.example.toko_kelontong.ui.components.Banner
import com.example.toko_kelontong.ui.components.DangerButton
import com.example.toko_kelontong.ui.components.GhostButton
import com.example.toko_kelontong.ui.components.InitialAvatar
import com.example.toko_kelontong.ui.components.KeyValueBoxes
import com.example.toko_kelontong.ui.components.LarisSheet
import com.example.toko_kelontong.ui.components.LarisTextField
import com.example.toko_kelontong.ui.components.LimeNote
import com.example.toko_kelontong.ui.components.LocalToast
import com.example.toko_kelontong.ui.components.MenuGroup
import com.example.toko_kelontong.ui.components.MenuRow
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.SheetActions
import com.example.toko_kelontong.ui.components.SheetHeading
import com.example.toko_kelontong.ui.components.SheetIcon
import com.example.toko_kelontong.ui.components.SheetIconTone
import com.example.toko_kelontong.ui.components.SheetTitle
import com.example.toko_kelontong.ui.theme.LarisTheme
import kotlinx.coroutines.launch

/** Menampilkan lembar bawah yang sesuai dengan jenis [lembar]. */
@Composable
fun LembarKasirView(
    lembar: LembarKasir,
    memproses: Boolean,
    errorUmum: String?,
    onTutup: () -> Unit,
    onUbah: (Kasir) -> Unit,
    onUbahStatus: (Kasir) -> Unit,
    onResetPassword: (Kasir) -> Unit,
    onHapus: (Kasir) -> Unit,
    onKonfirmasiHapus: (Kasir) -> Unit,
    onIsiUbah: (nama: String, noHp: String) -> Unit,
    onSimpanUbah: () -> Unit,
) {
    LarisSheet(onDismiss = onTutup) {
        when (lembar) {
            is LembarKasir.Detail -> IsiDetail(lembar.kasir, memproses, onUbah, onUbahStatus, onResetPassword, onHapus)
            is LembarKasir.Ubah -> IsiUbah(lembar, memproses, errorUmum, onIsiUbah, onSimpanUbah)
            is LembarKasir.PasswordBaru -> IsiPasswordBaru(lembar, onTutup)
            is LembarKasir.Hapus -> {
                SheetIcon(Icons.Outlined.Delete)
                SheetHeading(
                    "Hapus akun ${namaDepan(lembar.kasir)}?",
                    "Akun belum punya transaksi dan akan dihapus permanen.",
                )
                SheetActions {
                    GhostButton("Batal", onTutup, Modifier.weight(1f), enabled = !memproses)
                    DangerButton(
                        if (memproses) "Menghapus..." else "Hapus", { onKonfirmasiHapus(lembar.kasir) },
                        Modifier.weight(1f), enabled = !memproses,
                    )
                }
            }
            is LembarKasir.TidakBisaDihapus -> {
                val kasir = lembar.kasir
                SheetIcon(Icons.Outlined.ReportProblem, SheetIconTone.Lime)
                SheetHeading(
                    "Akun tidak bisa dihapus",
                    "${namaDepan(kasir)} sudah mencatat ${kasir.totalTransaksi.takeIf { it > 0 } ?: "beberapa"} transaksi. " +
                        "Riwayat harus tetap utuh, jadi nonaktifkan saja akunnya.",
                )
                SheetActions {
                    GhostButton("Tutup", onTutup, Modifier.weight(1f))
                    PrimaryButton(
                        if (kasir.isAktif) "Nonaktifkan" else "Aktifkan", { onUbahStatus(kasir) },
                        Modifier.weight(1f), enabled = !memproses,
                    )
                }
            }
        }
    }
}

@Composable
private fun IsiDetail(
    kasir: Kasir,
    memproses: Boolean,
    onUbah: (Kasir) -> Unit,
    onUbahStatus: (Kasir) -> Unit,
    onResetPassword: (Kasir) -> Unit,
    onHapus: (Kasir) -> Unit,
) {
    val colors = LarisTheme.colors
    val terkunci = kasir.isTerkunci()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        InitialAvatar(nama = kasir.nama, toneKey = kasir.idPengguna, size = 72.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(kasir.nama, style = MaterialTheme.typography.titleLarge, color = colors.ink)
            Text(kasir.email, style = MaterialTheme.typography.bodySmall, color = colors.ink2)
        }
    }
    KeyValueBoxes(
        "Status" to when {
            !kasir.isAktif -> "Nonaktif"
            terkunci -> "Terkunci s/d ${kasir.jamBukaKunci}"
            else -> "Aktif"
        },
        "Total transaksi" to kasir.totalTransaksi.toString(),
    )
    when {
        terkunci -> LimeNote(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = colors.onAccent)) {
                    append("Terkunci karena terlalu sering salah password.")
                }
                append(" Reset password untuk membukanya sekarang.")
            },
            icon = Icons.Outlined.Lock,
        )
        kasir.gagalLogin > 0 -> Text(
            "${kasir.gagalLogin} kali salah password sejak terakhir berhasil masuk.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.ink3,
        )
    }
    MenuGroup {
        MenuRow(
            icon = if (kasir.isAktif) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
            title = if (kasir.isAktif) "Nonaktifkan akun" else "Aktifkan akun",
            subtitle = if (kasir.isAktif) "Kasir tidak bisa masuk sampai diaktifkan lagi" else "Kasir bisa masuk kembali",
            onClick = { if (!memproses) onUbahStatus(kasir) },
        )
        MenuRow(
            Icons.Outlined.Key, if (memproses) "Membuat password..." else "Reset password",
            "Buat password sementara baru", { if (!memproses) onResetPassword(kasir) }, showDivider = true,
        )
        MenuRow(Icons.Outlined.Edit, "Ubah data", "Nama dan nomor HP", { onUbah(kasir) }, showDivider = true)
        MenuRow(
            Icons.Outlined.Delete, "Hapus akun",
            if (kasir.totalTransaksi > 0) "Hanya untuk kasir tanpa transaksi" else "Hapus permanen",
            { onHapus(kasir) }, showDivider = true,
        )
    }
}

@Composable
private fun IsiUbah(
    lembar: LembarKasir.Ubah,
    memproses: Boolean,
    errorUmum: String?,
    onIsi: (nama: String, noHp: String) -> Unit,
    onSimpan: () -> Unit,
) {
    SheetTitle("Ubah data kasir")
    errorUmum?.let { Banner(it, isError = true) }
    LarisTextField("Nama kasir", lembar.nama, { onIsi(it, lembar.noHp) }, error = lembar.namaError)
    LarisTextField(
        "Nomor HP", lembar.noHp, { onIsi(lembar.nama, it) }, placeholder = "08xxxxxxxxxx",
        error = lembar.noHpError, keyboardType = KeyboardType.Phone,
    )
    PrimaryButton(if (memproses) "Menyimpan..." else "Simpan", onSimpan, enabled = !memproses)
}

/** Password sementara dalam kotak huruf sama lebar, dengan tombol Salin. */
@Composable
private fun IsiPasswordBaru(lembar: LembarKasir.PasswordBaru, onSelesai: () -> Unit) {
    val colors = LarisTheme.colors
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val toast = LocalToast.current
    SheetIcon(Icons.Outlined.Key, SheetIconTone.Lime)
    SheetHeading(
        "Password baru ${namaDepan(lembar.kasir)}",
        "Berikan password ini ke kasir. Password lama tidak berlaku lagi.",
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colors.card,
        border = BorderStroke(1.5.dp, colors.line),
    ) {
        Row(
            Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                lembar.password,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = FontFamily.Monospace, fontSize = 17.sp, letterSpacing = 0.7.sp,
                ),
                color = colors.ink,
            )
            TextButton(onClick = {
                scope.launch {
                    clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("password", lembar.password)))
                    toast.tampilkan("Password disalin")
                }
            }) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp), tint = colors.ink)
                Text(" Salin", style = MaterialTheme.typography.labelMedium, color = colors.ink)
            }
        }
    }
    PrimaryButton("Selesai", onSelesai)
}

private fun namaDepan(kasir: Kasir) = kasir.nama.trim().substringBefore(' ')
