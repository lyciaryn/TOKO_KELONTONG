package com.example.toko_kelontong.ui.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.BuildConfig
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.data.local.ThemeMode
import com.example.toko_kelontong.data.model.AturanToko
import com.example.toko_kelontong.ui.catalog.DataTab
import com.example.toko_kelontong.ui.components.InitialAvatar
import com.example.toko_kelontong.ui.components.LarisSheet
import com.example.toko_kelontong.ui.components.MenuGroup
import com.example.toko_kelontong.ui.components.MenuRow
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.ScreenScrollColumn
import com.example.toko_kelontong.ui.components.SwitchGroup
import com.example.toko_kelontong.ui.components.SwitchRow
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.LocalDarkTheme
import com.example.toko_kelontong.ui.theme.softShadow

/** Lembar yang sedang terbuka di layar Pengaturan. */
enum class LembarPengaturan { EditProfil, UbahPassword, Tentang }

/**
 * Satu baris saklar notifikasi. [kunci] adalah kunci preferensi_notifikasi di server;
 * satu baris bisa mewakili beberapa kunci (stok menipis + kedaluwarsa).
 */
private class BarisNotifikasi(val judul: String, val keterangan: String, val kunci: List<String>)

private val NotifikasiPemilik = listOf(
    BarisNotifikasi(
        "Stok menipis, habis & kedaluwarsa",
        "Saat stok di bawah minimum produk atau 7 hari sebelum kedaluwarsa",
        listOf("stok_menipis", "kedaluwarsa"),
    ),
    BarisNotifikasi("Transaksi besar", "Saat kasir mencatat transaksi di atas batas", listOf("transaksi_besar")),
    BarisNotifikasi("Selisih tutup kas", "Saat uang di laci tidak sama dengan catatan", listOf("tutup_kas")),
    BarisNotifikasi("Keamanan akun", "Saat ada 3 kali gagal masuk", listOf("keamanan")),
    BarisNotifikasi("Aktivitas akun kasir", "Akun dibuat, diaktifkan, atau dinonaktifkan", listOf("akun_kasir")),
    BarisNotifikasi("Hasil impor data", "Saat ada baris yang gagal diimpor", listOf("impor")),
)

private val NotifikasiKasir = listOf(
    BarisNotifikasi(
        "Stok menipis, habis & kedaluwarsa",
        "Supaya tidak menjual produk yang kosong",
        listOf("stok_menipis", "kedaluwarsa"),
    ),
    BarisNotifikasi("Perubahan harga", "Saat pemilik mengubah harga jual", listOf("perubahan_harga")),
    BarisNotifikasi("Perubahan pembayaran", "Saat QRIS toko dipasang, diganti, atau dicopot", listOf("pembayaran")),
)

/**
 * Layar Pengaturan sesuai prototype. Bagian Toko, Pembayaran, Stok & produk, Data, dan Pengguna
 * hanya untuk pemilik.
 * Edit profil, Ubah password, dan Tentang dibuka sebagai lembar bawah ([lembar]).
 */
@Composable
fun PengaturanScreen(
    session: Session,
    state: PengaturanUiState,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onBack: () -> Unit,
    onBukaLembar: (LembarPengaturan) -> Unit,
    onUbahNotifikasi: (kunci: List<String>, nyala: Boolean) -> Unit,
    onUbahAturan: (AturanToko) -> Unit,
    onOpenProfilToko: () -> Unit,
    onOpenJamOperasional: () -> Unit,
    onOpenMetodePembayaran: () -> Unit,
    onOpenKelolaKasir: () -> Unit,
    onOpenKategori: () -> Unit,
    onOpenSatuan: () -> Unit,
    onOpenData: (DataTab) -> Unit,
) {
    val pemilik = session.isPemilik
    ScreenLayout(
        title = "Pengaturan",
        subtitle = if (pemilik) "Semua pengaturan aplikasi & toko" else "Akun, notifikasi, dan tampilan",
        onBack = onBack,
    ) {
        ScreenScrollColumn {
            KartuSaya(session) { onBukaLembar(LembarPengaturan.EditProfil) }

            Bagian("Akun", "Data diri dan keamanan login.") {
                MenuGroup {
                    MenuRow(
                        Icons.Outlined.Edit, "Edit profil",
                        state.noHp?.takeIf { it.isNotBlank() } ?: "Nama dan nomor HP",
                        { onBukaLembar(LembarPengaturan.EditProfil) },
                    )
                    MenuRow(
                        Icons.Outlined.Key, "Ubah password", "Gunakan minimal 8 karakter",
                        { onBukaLembar(LembarPengaturan.UbahPassword) }, showDivider = true,
                    )
                }
            }
            if (pemilik) {
                Bagian("Toko", "Identitas toko dan jadwal buka. Di luar jadwal, transaksi baru dikunci.") {
                    MenuGroup {
                        MenuRow(Icons.Outlined.Storefront, "Profil toko", state.namaToko ?: "Nama, alamat, dan logo", onOpenProfilToko)
                        MenuRow(
                            Icons.Outlined.Schedule, "Jam operasional", state.ringkasanJam ?: "Jadwal buka per hari",
                            onOpenJamOperasional, showDivider = true,
                        )
                    }
                }
                Bagian("Pembayaran", "Metode yang bisa dipilih kasir saat checkout.") {
                    MenuGroup {
                        MenuRow(
                            Icons.Outlined.AccountBalanceWallet, "Metode pembayaran & QRIS",
                            state.ringkasanPembayaran ?: "Tunai, transfer, QRIS",
                            onOpenMetodePembayaran,
                        )
                    }
                }
                Bagian("Stok & produk", "Aturan stok dan pengelompokan produk.") {
                    val aturan = state.aturan
                    KartuPilihanAturan(
                        judul = "Stok minimum bawaan",
                        pilihan = PilihanAturan.stokMinimum,
                        terpilih = aturan?.stokMinimumDefault,
                        label = PilihanAturan::labelStok,
                        keterangan = PilihanAturan.keterangan(
                            "Hanya mengisi otomatis stok minimum di produk baru. Tiap produk punya stok minimumnya sendiri di form produk.",
                            aturan?.stokMinimumDefault, PilihanAturan.stokMinimum, PilihanAturan::labelStok,
                        ),
                        onPilih = { v -> aturan?.let { onUbahAturan(it.copy(stokMinimumDefault = v)) } },
                    )
                    MenuGroup {
                        MenuRow(Icons.Outlined.Inventory2, "Satuan", "Pcs, kg, liter, dan lainnya", onOpenSatuan)
                        MenuRow(Icons.Outlined.Sell, "Kategori produk", "Kelompokkan produk", onOpenKategori, showDivider = true)
                    }
                }
                Bagian("Data", "Pindahkan data dari dan ke Excel.") {
                    MenuGroup {
                        MenuRow(Icons.Outlined.Upload, "Impor data produk", "Dari file Excel atau CSV", { onOpenData(DataTab.Impor) })
                        MenuRow(
                            Icons.Outlined.Download, "Ekspor laporan", "Excel atau CSV",
                            { onOpenData(DataTab.Ekspor) }, showDivider = true,
                        )
                    }
                }
                Bagian("Pengguna", "Akun kasir yang bisa masuk ke aplikasi.") {
                    MenuGroup {
                        MenuRow(
                            Icons.Outlined.Group, "Kelola kasir",
                            state.ringkasanKasir ?: "Tambah, nonaktifkan, reset password",
                            onOpenKelolaKasir,
                        )
                    }
                }
            }
            Bagian("Notifikasi", "Peristiwa yang muncul sebagai alert di layar. Hanya berlaku untuk akun Anda.") {
                SwitchGroup {
                    (if (pemilik) NotifikasiPemilik else NotifikasiKasir).forEachIndexed { i, baris ->
                        SwitchRow(
                            title = baris.judul,
                            subtitle = baris.keterangan,
                            // Kunci yang belum pernah disimpan dianggap menyala (bawaan server).
                            checked = baris.kunci.all { state.preferensi[it] != false },
                            onCheckedChange = { onUbahNotifikasi(baris.kunci, it) },
                            showDivider = i > 0,
                            enabled = state.preferensi.isNotEmpty(),
                        )
                    }
                }
                if (pemilik) {
                    val aturan = state.aturan
                    KartuPilihanAturan(
                        judul = "Batas transaksi besar",
                        pilihan = PilihanAturan.batasTransaksiBesar,
                        terpilih = aturan?.batasTransaksiBesar,
                        label = PilihanAturan::labelBatas,
                        keterangan = PilihanAturan.keterangan(
                            "Transaksi di atas nominal ini memicu alert ke pemilik.",
                            aturan?.batasTransaksiBesar, PilihanAturan.batasTransaksiBesar, PilihanAturan::labelBatas,
                        ),
                        onPilih = { v -> aturan?.let { onUbahAturan(it.copy(batasTransaksiBesar = v)) } },
                    )
                }
            }
            Bagian("Tampilan", "Tema terang, gelap, atau ikuti sistem.") {
                ThemeSelector(selected = themeMode, onSelect = onThemeModeChange, withHeader = false)
            }
            Bagian("Tentang") {
                MenuGroup {
                    MenuRow(
                        Icons.Outlined.Info, "Tentang aplikasi", "Versi ${BuildConfig.VERSION_NAME} · API v1",
                        { onBukaLembar(LembarPengaturan.Tentang) },
                    )
                }
            }
        }
    }
}

/** Judul bagian bergaya prototype: label kapital kecil + keterangan, lalu isinya. */
@Composable
internal fun Bagian(judul: String, keterangan: String? = null, isi: @Composable ColumnScope.() -> Unit) {
    val colors = LarisTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.padding(start = 2.dp, end = 2.dp, top = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                judul.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 0.9.sp),
                color = colors.ink3,
            )
            keterangan?.let {
                Text(it, style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp), color = colors.ink3)
            }
        }
        isi()
    }
}

/** Kartu kabut di atas: avatar, nama, "email · peran". Membuka Edit profil. */
@Composable
private fun KartuSaya(session: Session, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.mist,
        contentColor = colors.onAccent,
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            InitialAvatar(nama = session.nama.orEmpty(), toneKey = 2)
            Column(Modifier.weight(1f)) {
                Text(session.nama.orEmpty(), style = MaterialTheme.typography.titleMedium)
                Text("${session.email.orEmpty()} · ${session.labelPeran}", style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null)
        }
    }
}

/** Lembar "Tentang aplikasi": versi dan cara aplikasi terhubung ke API. */
@Composable
fun LembarTentang(onTutup: () -> Unit) {
    val colors = LarisTheme.colors
    LarisSheet(onDismiss = onTutup) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            // Kotak "hero" prototype: hitam di tema terang, abu gelap di tema gelap, ikon lime.
            val latar = if (LocalDarkTheme.current) colors.track else colors.primary
            Surface(Modifier.size(76.dp), shape = RoundedCornerShape(22.dp), color = latar, contentColor = colors.accent) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Storefront, contentDescription = null, modifier = Modifier.size(32.dp))
                }
            }
            Column {
                Text("Laris ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleLarge, color = colors.ink)
                Text("Aplikasi kasir & stok Toko Kelontong", style = MaterialTheme.typography.bodySmall, color = colors.ink2)
            }
        }
        Surface(
            modifier = Modifier.fillMaxWidth().softShadow(MaterialTheme.shapes.extraLarge),
            shape = MaterialTheme.shapes.extraLarge,
            color = colors.card,
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                BarisInfo("Base URL API", BuildConfig.BASE_URL)
                BarisInfo("Autentikasi", "Bearer token")
                BarisInfo("Format respons", "{message, data}")
                BarisInfo("Arsitektur", "Kotlin · MVVM · Retrofit")
            }
        }
        PrimaryButton("Tutup", onTutup)
    }
}

@Composable
private fun BarisInfo(label: String, nilai: String) {
    val colors = LarisTheme.colors
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = colors.ink3, modifier = Modifier.weight(1f))
        Text(nilai, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = colors.ink)
    }
}

/** Menyimpan lembar mana yang terbuka, tahan putar layar. */
@Composable
fun rememberLembarPengaturan() = rememberSaveable { mutableStateOf<LembarPengaturan?>(null) }
