package com.example.toko_kelontong.ui.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.data.local.ThemeMode
import com.example.toko_kelontong.ui.components.InitialAvatar
import com.example.toko_kelontong.ui.components.MenuGroup
import com.example.toko_kelontong.ui.components.MenuRow
import com.example.toko_kelontong.ui.components.PillTone
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.ScreenScrollColumn
import com.example.toko_kelontong.ui.components.StatusPill
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow

@Composable
fun AccountScreen(
    session: Session,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onOpenProfil: () -> Unit,
    onOpenGantiPassword: () -> Unit,
    onOpenKelolaKasir: () -> Unit,
    onLogout: () -> Unit,
) {
    ScreenLayout(title = "Akun") {
        ScreenScrollColumn {
            KartuProfil(session, onClick = onOpenProfil)

            MenuGroup {
                MenuRow(Icons.Outlined.Person, "Ubah profil", "Nama dan nomor HP", onOpenProfil)
                MenuRow(
                    Icons.Outlined.Lock, "Ganti password", "Perangkat lain akan dikeluarkan",
                    onOpenGantiPassword, showDivider = true,
                )
                // Menu khusus pemilik. Ini hanya kerapian tampilan; keamanannya dijaga API (403).
                if (session.isPemilik) {
                    MenuRow(
                        Icons.Outlined.Badge, "Kelola kasir", "Tambah, nonaktifkan, reset password",
                        onOpenKelolaKasir, showDivider = true,
                    )
                }
            }

            ThemeSelector(selected = themeMode, onSelect = onThemeModeChange)

            TombolKeluar(onLogout)
        }
    }
}

/** Kartu di atas: avatar inisial, nama, email, dan label peran. */
@Composable
private fun KartuProfil(session: Session, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    val nama = session.nama.orEmpty()
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().softShadow(MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        color = colors.card,
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            InitialAvatar(nama = nama, toneKey = 2, size = 64.dp)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(nama, style = MaterialTheme.typography.titleLarge, color = colors.ink)
                Text(session.email.orEmpty(), style = MaterialTheme.typography.bodySmall, color = colors.ink3)
                StatusPill(
                    text = session.labelPeran,
                    tone = if (session.isPemilik) PillTone.Warning else PillTone.Positive,
                )
            }
        }
    }
}

/** Tombol keluar berwarna merah muda, seperti prototype. */
@Composable
private fun TombolKeluar(onClick: () -> Unit) {
    val colors = LarisTheme.colors
    Button(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = colors.dangerSoft, contentColor = colors.danger),
        modifier = Modifier.fillMaxWidth().height(54.dp),
    ) {
        Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
        Text("Keluar")
    }
}
