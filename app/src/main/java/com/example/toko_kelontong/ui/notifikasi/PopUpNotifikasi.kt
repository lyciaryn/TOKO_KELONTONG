package com.example.toko_kelontong.ui.notifikasi

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.toko_kelontong.data.model.Notifikasi
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.NotifikasiRepository
import com.example.toko_kelontong.ui.theme.Elevation
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow
import kotlinx.coroutines.delay

/** Jeda antar-pemeriksaan notifikasi baru selama aplikasi terbuka. */
private const val JEDA_PERIKSA_MS = 15_000L

/** Lama pop-up tampil sebelum hilang sendiri, sama dengan prototype. */
private const val LAMA_TAMPIL_MS = 6_000L

/** Logika kecil pop-up, dipisah supaya bisa diuji tanpa emulator (PopUpNotifikasiTest). */
object PopUpNotifikasi {
    const val MAKS_TAMPIL = 3

    /**
     * Dari daftar notifikasi belum dibaca, ambil yang lebih baru dari [batas] (id terbesar yang sudah
     * pernah dilihat). Pemeriksaan pertama ([batas] null) hanya mencatat batas, tanpa pop-up,
     * supaya notifikasi lama tidak bermunculan sekaligus saat aplikasi dibuka.
     */
    fun yangBaru(daftar: List<Notifikasi>, batas: Int?): Pair<List<Notifikasi>, Int> {
        val tertinggi = daftar.maxOfOrNull { it.idNotifikasi } ?: 0
        // Belum ada notifikasi belum dibaca saat pertama diperiksa: batasnya 0, jadi yang berikutnya tetap muncul.
        val batasBaru = maxOf(batas ?: 0, tertinggi)
        if (batas == null) return emptyList<Notifikasi>() to batasBaru
        val baru = daftar.filter { it.idNotifikasi > batas && !it.dibaca }
            .sortedBy { it.idNotifikasi }
            .takeLast(MAKS_TAMPIL)
        return baru to batasBaru
    }
}

/**
 * Pop-up notifikasi di bagian atas layar (".hu" di prototype). Selama aplikasi di depan dan pengguna
 * masuk, server diperiksa berkala; notifikasi baru muncul sebentar lalu hilang. Ketuk untuk membuka
 * layar yang berhubungan (notifikasinya sekalian ditandai dibaca).
 */
@Composable
fun PopUpNotifikasiHost(
    repository: NotifikasiRepository,
    /** Berganti setiap kali akun berganti (mis. email), supaya batas dihitung ulang. */
    akun: String?,
    onBuka: (Notifikasi) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tampil = remember { mutableStateListOf<Notifikasi>() }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(akun) {
        tampil.clear()
        if (akun == null) return@LaunchedEffect
        var batas: Int? = null
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                val hasil = repository.daftar(halaman = 1, hanyaBelumDibaca = true)
                if (hasil is ApiResult.Success) {
                    val (baru, batasBaru) = PopUpNotifikasi.yangBaru(hasil.data?.data.orEmpty(), batas)
                    batas = batasBaru
                    baru.forEach { tampil.add(0, it) }
                    while (tampil.size > PopUpNotifikasi.MAKS_TAMPIL) tampil.removeAt(tampil.lastIndex)
                }
                delay(JEDA_PERIKSA_MS)
            }
        }
    }

    Column(
        modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        tampil.forEach { n ->
            key(n.idNotifikasi) {
                KartuPopUp(
                    n,
                    onBuka = {
                        tampil.remove(n)
                        onBuka(n)
                    },
                    onHilang = { tampil.remove(n) },
                )
            }
        }
    }
}

@Composable
private fun KartuPopUp(n: Notifikasi, onBuka: () -> Unit, onHilang: () -> Unit) {
    val colors = LarisTheme.colors
    val gaya = gayaTipe(n.tipe)
    val muncul = remember { MutableTransitionState(false).apply { targetState = true } }

    LaunchedEffect(n.idNotifikasi) {
        delay(LAMA_TAMPIL_MS)
        muncul.targetState = false
        delay(300)
        onHilang()
    }

    AnimatedVisibility(visibleState = muncul, enter = slideInVertically { -it } + fadeIn(), exit = fadeOut()) {
        Surface(
            onClick = onBuka,
            modifier = Modifier
                .fillMaxWidth()
                .softShadow(MaterialTheme.shapes.large, Elevation.Floating),
            shape = MaterialTheme.shapes.large,
            color = colors.card,
            contentColor = colors.ink,
        ) {
            Row(
                Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Surface(Modifier.size(40.dp), shape = MaterialTheme.shapes.medium, color = gaya.latar, contentColor = gaya.isi) {
                    Box(contentAlignment = Alignment.Center) { Icon(gaya.ikon, null, Modifier.size(20.dp)) }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Outlined.Storefront, null, Modifier.size(12.dp), tint = colors.ink3)
                        Text("Laris · ${gaya.label} · sekarang", style = MaterialTheme.typography.labelSmall, color = colors.ink3)
                    }
                    Text(n.judul, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(n.pesan, style = MaterialTheme.typography.bodySmall, color = colors.ink2, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
