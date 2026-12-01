package com.example.toko_kelontong.ui.account

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.data.local.ThemeMode
import com.example.toko_kelontong.ui.components.SegmentOption
import com.example.toko_kelontong.ui.components.SegmentedControl
import com.example.toko_kelontong.ui.theme.LarisTheme

private val ThemeOptions = listOf(
    SegmentOption(ThemeMode.Light, "Terang", Icons.Outlined.LightMode),
    SegmentOption(ThemeMode.Dark, "Gelap", Icons.Outlined.DarkMode),
    SegmentOption(ThemeMode.System, "Sistem", Icons.Outlined.DesktopWindows),
)

@Composable
fun ThemeSelector(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
    /** false kalau judul "Tampilan" sudah ditulis oleh layar pemanggil (mis. Pengaturan). */
    withHeader: Boolean = true,
) {
    Column(modifier) {
        if (withHeader) {
            Text("Tampilan", style = MaterialTheme.typography.titleMedium)
            Text(
                "Tema terang, gelap, atau ikuti sistem.",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                color = LarisTheme.colors.ink3,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp),
            )
        }
        SegmentedControl(ThemeOptions, selected, onSelect)
    }
}
