package com.example.toko_kelontong.ui.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.data.model.ProfilToko
import com.example.toko_kelontong.ui.components.DangerButton
import com.example.toko_kelontong.ui.components.GhostButton
import com.example.toko_kelontong.ui.components.InitialAvatar
import com.example.toko_kelontong.ui.components.LarisSheet
import com.example.toko_kelontong.ui.components.MenuGroup
import com.example.toko_kelontong.ui.components.MenuRow
import com.example.toko_kelontong.ui.components.PillTone
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.ScreenScrollColumn
import com.example.toko_kelontong.ui.components.SheetActions
import com.example.toko_kelontong.ui.components.SheetHeading
import com.example.toko_kelontong.ui.components.SheetIcon
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.components.StatusPill
import com.example.toko_kelontong.ui.theme.LarisTheme

/**
 * Layar Akun sesuai prototype: profil, kartu status toko, lalu menu Pengaturan dan Notifikasi.
 * Ubah profil, ganti password, kelola kasir, dan tema ada di layar Pengaturan.
 */
@Composable
fun AccountScreen(
    session: Session,
    state: AkunUiState,
    onOpenPengaturan: () -> Unit,
    onOpenNotifikasi: () -> Unit,
    onOpenProfilToko: () -> Unit,
    onLogout: () -> Unit,
) {
    var tanyaKeluar by rememberSaveable { mutableStateOf(false) }

    ScreenLayout(
        title = "Akun",
        actions = { LoncengNotifikasi(state.belumDibaca ?: 0, onOpenNotifikasi) },
    ) {
        ScreenScrollColumn {
            Profil(session)
            KartuToko(
                profil = state.profilToko,
                keterangan = state.statusToko,
                bisaDibuka = session.isPemilik,
                onClick = onOpenProfilToko,
            )
            MenuGroup {
                MenuRow(
                    icon = Icons.Outlined.Settings,
                    title = "Pengaturan",
                    subtitle = if (session.isPemilik) {
                        "Akun, toko, pembayaran, stok, kasir, notifikasi, tampilan"
                    } else {
                        "Akun, notifikasi, dan tampilan"
                    },
                    onClick = onOpenPengaturan,
                )
                MenuRow(
                    icon = Icons.Outlined.Notifications,
                    title = "Notifikasi",
                    subtitle = when (val n = state.belumDibaca) {
                        null -> "Pemberitahuan stok dan transaksi"
                        0 -> "Semua sudah dibaca"
                        else -> "$n belum dibaca"
                    },
                    onClick = onOpenNotifikasi,
                    showDivider = true,
                )
            }
            TombolKeluar(onClick = { tanyaKeluar = true })
        }
    }

    if (tanyaKeluar) {
        LembarKeluar(
            onBatal = { tanyaKeluar = false },
            onKeluar = {
                tanyaKeluar = false
                onLogout()
            },
        )
    }
}

/** Konfirmasi sebelum logout, seperti lembar "Keluar dari akun?" di prototype. */
@Composable
private fun LembarKeluar(onBatal: () -> Unit, onKeluar: () -> Unit) {
    LarisSheet(onDismiss = onBatal) {
        SheetIcon(Icons.AutoMirrored.Outlined.Logout)
        SheetHeading("Keluar dari akun?", "Token sesi di perangkat ini akan dihapus.")
        SheetActions {
            GhostButton("Batal", onBatal, Modifier.weight(1f))
            DangerButton("Keluar", onKeluar, Modifier.weight(1f))
        }
    }
}

/** Avatar besar, nama, email, dan label peran (pemilik: gelap dengan teks lime). */
@Composable
private fun Profil(session: Session) {
    val colors = LarisTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        InitialAvatar(nama = session.nama.orEmpty(), toneKey = 2, size = 72.dp)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(session.nama.orEmpty(), style = MaterialTheme.typography.headlineMedium, color = colors.ink)
            Text(session.email.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = colors.ink2)
            StatusPill(
                text = session.labelPeran,
                tone = if (session.isPemilik) PillTone.Strong else PillTone.Positive,
            )
        }
    }
}

/** ".store-card": logo, nama, alamat, dan status buka/tutup toko. Pemilik bisa mengetuknya untuk ke Profil toko. */
@Composable
private fun KartuToko(profil: ProfilToko?, keterangan: String?, bisaDibuka: Boolean, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    Surface(
        onClick = onClick,
        enabled = bisaDibuka,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.mist,
        contentColor = colors.onAccent,
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(Modifier.size(42.dp), shape = MaterialTheme.shapes.small, color = colors.card, contentColor = colors.ink) {
                Box(contentAlignment = Alignment.Center) {
                    if (profil?.logoUrl != null) {
                        AsyncImage(
                            model = profil.logoUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize(),
                        )
                    } else {
                        Icon(Icons.Outlined.Storefront, contentDescription = null)
                    }
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    profil?.namaToko?.takeIf { it.isNotBlank() } ?: "Toko",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                profil?.alamat?.takeIf { it.isNotBlank() }?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(keterangan ?: "Memuat status toko...", style = MaterialTheme.typography.bodySmall)
            }
            if (bisaDibuka) Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null)
        }
    }
}

/** Tombol lonceng di judul, dengan bulatan angka kalau ada notifikasi belum dibaca. */
@Composable
internal fun LoncengNotifikasi(jumlah: Int, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    Box {
        SquareIconButton(Icons.Outlined.Notifications, "Notifikasi", onClick)
        if (jumlah > 0) {
            Surface(
                modifier = Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-6).dp).size(22.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = colors.primary,
                contentColor = colors.primaryIcon,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(if (jumlah > 9) "9+" else "$jumlah", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun TombolKeluar(onClick: () -> Unit) =
    DangerButton("Keluar", onClick, leadingIcon = Icons.AutoMirrored.Outlined.Logout)
