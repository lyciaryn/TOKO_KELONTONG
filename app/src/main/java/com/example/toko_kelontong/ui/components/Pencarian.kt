package com.example.toko_kelontong.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.ui.common.rememberKurangiGerak
import com.example.toko_kelontong.ui.theme.FavrIcons
import com.example.toko_kelontong.ui.theme.FavrTheme

/*
 * Pencarian buka-tutup yang tidak mengganggu elemen lain.
 *
 * Polanya dua bagian yang berbagi satu [StatusCari]:
 * - [TombolCari]: tombol ikon 44dp yang tetap di tempatnya (kaca saat tertutup, hitam saat terbuka).
 * - [BarisCari]: kolom cari di baris sendiri, di bawah kontrol yang sudah ada. Saat muncul,
 *   isi di bawahnya bergeser turun; judul, chip, filter, dan pilihan rentang tetap terlihat
 *   dan tetap bisa dipakai sambil mencari.
 *
 * Kolomnya tanpa bingkai: tidak ada kotak atau bayangan, hanya garis tipis di bawah
 * yang menebal saat sedang mengetik.
 */

/** Status buka-tutup pencarian. Dibuat lewat [rememberStatusCari]. */
@Stable
class StatusCari internal constructor(awalTerbuka: Boolean) {
    var terbuka by mutableStateOf(awalTerbuka)
        internal set

    /** true bila baru dibuka lewat tombol, supaya kolom langsung difokus (keyboard muncul). */
    internal var mintaFokus by mutableStateOf(false)
    internal val fokus = FocusRequester()

    fun buka() {
        terbuka = true
        mintaFokus = true
    }

    fun tutup() {
        terbuka = false
        mintaFokus = false
    }
}

/** Kalau pencarian sudah berisi (mis. dari hasil scan atau kembali dari layar lain), kolom ikut terbuka. */
@Composable
fun rememberStatusCari(teks: String): StatusCari {
    val status = remember { StatusCari(teks.isNotEmpty()) }
    LaunchedEffect(teks.isNotEmpty()) { if (teks.isNotEmpty()) status.terbuka = true }
    return status
}

/**
 * Tombol pembuka pencarian. Ketuk sekali membuka dan memfokus kolom;
 * ketuk lagi menutup sekaligus menghapus isi pencarian.
 */
@Composable
fun TombolCari(
    status: StatusCari,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Cari",
) {
    val focusManager = LocalFocusManager.current
    SquareIconButton(
        icon = FavrIcons.Search,
        contentDescription = if (status.terbuka) "Tutup pencarian" else label,
        onClick = {
            if (status.terbuka) {
                onHapus()
                focusManager.clearFocus()
                status.tutup()
            } else {
                status.buka()
            }
        },
        primary = status.terbuka,
        modifier = modifier,
    )
}

/**
 * Kolom cari di baris sendiri. [jarak] adalah ruang di atas kolom; ikut menyusut saat
 * kolom tertutup, jadi tidak ada celah kosong yang tertinggal.
 *
 * @param jumlahHasil bila diisi dan sedang mencari, tampil "N hasil" di kanan.
 * @param onSearch dipanggil saat tombol cari di keyboard ditekan (mis. kasir setelah mengetik barcode).
 */
@Composable
fun BarisCari(
    status: StatusCari,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    jarak: PaddingValues = PaddingValues(0.dp),
    jumlahHasil: Int? = null,
    onSearch: (() -> Unit)? = null,
) {
    val colors = FavrTheme.colors
    val kurangiGerak = rememberKurangiGerak()
    val focusManager = LocalFocusManager.current
    val interaksi = remember { MutableInteractionSource() }
    val difokus by interaksi.collectIsFocusedAsState()

    fun tutup() {
        onValueChange("")
        focusManager.clearFocus()
        status.tutup()
    }

    AnimatedVisibility(
        visible = status.terbuka,
        modifier = modifier,
        enter = if (kurangiGerak) EnterTransition.None else {
            expandVertically(tween(400, easing = FavrEase), expandFrom = Alignment.Top) +
                fadeIn(tween(200, delayMillis = 80)) +
                slideInVertically(tween(350, easing = FavrEase)) { -it / 6 }
        },
        exit = if (kurangiGerak) ExitTransition.None else {
            shrinkVertically(tween(300, easing = FavrEase), shrinkTowards = Alignment.Top) + fadeOut(tween(150))
        },
    ) {
        LaunchedEffect(status.mintaFokus) {
            if (status.mintaFokus) {
                runCatching { status.fokus.requestFocus() }
                status.mintaFokus = false
            }
        }
        val garis = if (difokus) colors.ink else colors.line
        val tebal = if (difokus) 2.dp else 1.5.dp
        Row(
            Modifier
                .padding(jarak)
                .fillMaxWidth()
                .height(44.dp)
                // Satu-satunya "bingkai": garis di tepi bawah.
                .drawBehind {
                    val t = tebal.toPx()
                    drawLine(garis, Offset(0f, size.height - t / 2), Offset(size.width, size.height - t / 2), t)
                }
                .padding(start = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(placeholder, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp), color = colors.ink3, maxLines = 1)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = colors.ink),
                    cursorBrush = SolidColor(colors.ink),
                    interactionSource = interaksi,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        focusManager.clearFocus()
                        onSearch?.invoke()
                    }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(status.fokus)
                        .semantics { contentDescription = placeholder }
                        // Tombol Esc (keyboard fisik) menutup pencarian.
                        .onPreviewKeyEvent { if (it.key == Key.Escape) { tutup(); true } else false },
                )
            }
            if (jumlahHasil != null && value.isNotBlank()) {
                Text(
                    buildAnnotatedString {
                        append(jumlahHasil.toString())
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(" hasil") }
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold),
                    color = colors.ink3,
                )
            }
            Box(
                Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClickLabel = "Tutup pencarian") { tutup() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(FavrIcons.X, contentDescription = "Tutup pencarian", tint = colors.ink3, modifier = Modifier.size(16.dp))
            }
        }
    }
}
