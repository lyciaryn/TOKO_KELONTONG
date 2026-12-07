package com.example.toko_kelontong.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.Elevation
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow
import kotlinx.coroutines.delay

enum class JenisToast { Sukses, Error, Info }

/** Tombol kecil di kanan toast, mis. "Urungkan" setelah produk dihapus dari keranjang. */
data class AksiToast(val label: String, val onClick: () -> Unit)

data class PesanToast(val id: Long, val teks: String, val jenis: JenisToast, val aksi: AksiToast? = null)

/**
 * Pesan singkat yang muncul sebentar di atas layar (".toast" di prototype),
 * mis. "Profil diperbarui". Paling banyak 2 pesan tampil bersamaan.
 */
class ToastState {
    val daftar = mutableStateListOf<PesanToast>()
    private var urutan = 0L

    fun tampilkan(teks: String, jenis: JenisToast = JenisToast.Sukses, aksi: AksiToast? = null) {
        daftar.add(PesanToast(urutan++, teks, jenis, aksi))
        while (daftar.size > 2) daftar.removeAt(0)
    }

    fun hapus(id: Long) {
        daftar.removeAll { it.id == id }
    }
}

/** Dipakai layar mana pun: `val toast = LocalToast.current; toast.tampilkan("...")`. */
val LocalToast = staticCompositionLocalOf { ToastState() }

/** Ditaruh sekali di atas semua layar (lihat TokoApp). */
@Composable
fun ToastHost(state: ToastState, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        state.daftar.forEach { pesan ->
            androidx.compose.runtime.key(pesan.id) {
                KartuToast(pesan, onTutup = { state.hapus(pesan.id) })
            }
        }
    }
}

@Composable
private fun KartuToast(pesan: PesanToast, onTutup: () -> Unit) {
    val colors = LarisTheme.colors
    val muncul = remember { MutableTransitionState(false).apply { targetState = true } }

    LaunchedEffect(pesan.id) {
        // Toast dengan tombol diberi waktu lebih lama supaya sempat diketuk.
        delay(if (pesan.jenis == JenisToast.Error) 3800 else if (pesan.aksi != null) 4200 else 2600)
        muncul.targetState = false
        delay(300)
        onTutup()
    }

    AnimatedVisibility(
        visibleState = muncul,
        enter = slideInVertically { -it } + fadeIn(),
        exit = fadeOut(),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .softShadow(MaterialTheme.shapes.large, Elevation.Floating)
                .clickable(onClick = onTutup),
            shape = MaterialTheme.shapes.large,
            color = colors.ink,
            contentColor = colors.paper,
        ) {
            Row(
                Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val (ikon, latar, warnaIkon) = when (pesan.jenis) {
                    JenisToast.Sukses -> Triple(Icons.Outlined.Check, colors.sage, colors.onAccent)
                    JenisToast.Error -> Triple(Icons.Outlined.ErrorOutline, colors.dangerSoft, colors.danger)
                    JenisToast.Info -> Triple(Icons.Outlined.Info, colors.accent, colors.onAccent)
                }
                Surface(Modifier.size(28.dp), shape = MaterialTheme.shapes.small, color = latar, contentColor = warnaIkon) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(ikon, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
                Text(
                    pesan.teks,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
                    modifier = Modifier.weight(1f),
                )
                pesan.aksi?.let { aksi ->
                    TextButton(onClick = {
                        aksi.onClick()
                        onTutup()
                    }) { Text(aksi.label, color = colors.accent) }
                }
            }
        }
    }
}
