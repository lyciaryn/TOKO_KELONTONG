package com.example.toko_kelontong.ui.account

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.data.local.ThemeMode
import com.example.toko_kelontong.ui.components.ListCard
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.ScreenScrollColumn
import com.example.toko_kelontong.ui.theme.LarisTheme

@Composable
fun AccountScreen(
    session: Session,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLogout: () -> Unit,
) {
    ScreenLayout(title = "Akun") {
        ScreenScrollColumn {
            ListCard {
                Column(Modifier.padding(6.dp)) {
                    Text(session.nama.orEmpty(), style = MaterialTheme.typography.titleMedium)
                    Text(
                        listOfNotNull(session.email, session.peran).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = LarisTheme.colors.ink3,
                    )
                }
            }
            ThemeSelector(selected = themeMode, onSelect = onThemeModeChange)
            PrimaryButton(text = "Keluar", onClick = onLogout)
        }
    }
}
