package com.example.toko_kelontong.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.ui.components.FieldError
import com.example.toko_kelontong.ui.components.focusRing
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.LocalDarkTheme
import com.example.toko_kelontong.ui.warung.Bendera
import com.example.toko_kelontong.ui.warung.Tenda

// Bagian-bagian tema "Jumbo" yang dipakai bersama oleh layar Masuk dan Daftar.

/** Tenda warung di puncak layar (menempel di belakang status bar), dengan atau tanpa bendera. */
@Composable
fun TendaAtas(
    modifier: Modifier = Modifier,
    terisi: Float = 10f,
    denganBendera: Boolean = true,
) {
    Column(modifier.fillMaxWidth()) {
        Tenda(tinggiGaris = 58.dp, terisi = terisi)
        if (denganBendera) {
            Bendera(
                modifier = Modifier.offset(y = (-4).dp),
                tinggi = 26.dp,
                lengkungTali = 12.dp,
                sudut = { i -> if (i % 2 == 0) -3f else 3f },
            )
        }
    }
}

/**
 * Judul super besar; kata terakhirnya (atau bagian [sorot] bila diisi) diberi stabilo lime di
 * bagian bawah huruf.
 */
@Composable
fun JudulJumbo(teks: String, modifier: Modifier = Modifier, ukuran: TextUnit = 54.sp, sorot: String? = null) {
    val colors = LarisTheme.colors
    val stabilo = if (LocalDarkTheme.current) colors.onLime else colors.accent
    var tata by remember { mutableStateOf<TextLayoutResult?>(null) }
    val awalKataTerakhir = sorot?.let { teks.lastIndexOf(it).takeIf { i -> i >= 0 } }
        ?: (teks.trimEnd().lastIndexOfAny(charArrayOf(' ', '\n')) + 1)
    Text(
        teks,
        style = MaterialTheme.typography.headlineLarge.copy(
            fontSize = ukuran,
            fontWeight = FontWeight.Black,
            lineHeight = 0.98.em,
            letterSpacing = (-0.045).em,
        ),
        color = colors.ink,
        onTextLayout = { tata = it },
        modifier = modifier.drawBehind {
            tata?.let { sorot(it, awalKataTerakhir, teks.trimEnd().length, ukuran.toPx(), stabilo) }
        },
    )
}

/** Stabilo di belakang huruf [awal] sampai [akhir], per baris kalau katanya terpotong ke baris baru. */
private fun DrawScope.sorot(tata: TextLayoutResult, awal: Int, akhir: Int, ukuranHuruf: Float, warna: Color) {
    if (awal >= akhir) return
    val tepi = 4.dp.toPx()
    for (baris in tata.getLineForOffset(awal)..tata.getLineForOffset(akhir - 1)) {
        val dari = maxOf(awal, tata.getLineStart(baris))
        val sampai = minOf(akhir, tata.getLineEnd(baris, visibleEnd = true))
        if (dari >= sampai) continue
        val kiri = tata.getBoundingBox(dari).left - tepi
        val kanan = tata.getBoundingBox(sampai - 1).right + tepi
        val garisDasar = tata.getLineBaseline(baris)
        drawRoundRect(
            color = warna,
            topLeft = Offset(kiri, garisDasar - ukuranHuruf * 0.32f),
            size = Size(kanan - kiri, ukuranHuruf * 0.36f),
            cornerRadius = CornerRadius(tepi),
        )
    }
}

/**
 * Kolom isian kotak besar (layar Masuk): latar kertas tanpa garis, garis tinta 2dp + cincin lime
 * saat fokus, garis merah saat error. Password punya tombol mata.
 */
@Composable
fun KolomKotak(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    imeAction: ImeAction = ImeAction.Next,
    onIme: () -> Unit = {},
) {
    val colors = LarisTheme.colors
    var tampilkan by rememberSaveable { mutableStateOf(false) }
    var fokus by remember { mutableStateOf(false) }
    val bentuk = RoundedCornerShape(19.dp)
    val gayaTeks = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.ink)
    val garis = when {
        error != null -> Modifier.border(2.dp, colors.danger, bentuk)
        fokus -> Modifier.border(2.dp, colors.ink, bentuk)
        else -> Modifier
    }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LabelJumbo(label)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = gayaTeks,
            cursorBrush = SolidColor(colors.ink),
            visualTransformation = if (isPassword && !tampilkan) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = KeyboardActions(onAny = { onIme() }),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .onFocusChanged { fokus = it.isFocused }
                .focusRing(fokus, if (error != null) colors.dangerSoft else colors.accent, cornerRadius = 19.dp)
                .background(colors.paper, bentuk)
                .then(garis),
            decorationBox = { isian ->
                Row(Modifier.padding(start = 18.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(placeholder, style = gayaTeks.copy(fontWeight = FontWeight.SemiBold), color = colors.ink3)
                        }
                        isian()
                    }
                    if (isPassword) TombolMata(tampilkan) { tampilkan = !tampilkan }
                }
            },
        )
        error?.let { FieldError(it) }
    }
}

@Composable
fun LabelJumbo(teks: String) {
    Text(
        teks,
        style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold),
        color = LarisTheme.colors.ink2,
    )
}

@Composable
fun TombolMata(tampil: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            if (tampil) LarisIcons.EyeOff else LarisIcons.Eye,
            contentDescription = if (tampil) "Sembunyikan password" else "Tampilkan password",
            tint = LarisTheme.colors.ink3,
        )
    }
}

/** Tombol utama besar 64dp dengan ikon lime di kanan teks. */
@Composable
fun TombolJumbo(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    ikon: ImageVector? = LarisIcons.ChevR,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(21.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp),
    ) {
        Text(teks, style = MaterialTheme.typography.labelLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.Black))
        if (ikon != null) {
            Icon(ikon, contentDescription = null, tint = LarisTheme.colors.primaryIcon, modifier = Modifier.padding(start = 8.dp).size(22.dp))
        }
    }
}

/** "Belum punya toko? Daftar sekarang": tautan tebal dengan garis bawah lime. */
@Composable
fun TautanBawah(teks: String, tautan: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    val gaya = MaterialTheme.typography.bodyLarge
    Row(
        modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(teks, style = gaya, color = colors.ink2)
        Text(
            tautan,
            style = gaya.copy(fontWeight = FontWeight.ExtraBold),
            color = colors.ink,
            modifier = Modifier.drawBehind {
                val tebal = 4.dp.toPx()
                drawRect(colors.accent, Offset(0f, size.height - tebal), Size(size.width, tebal))
            },
        )
    }
}
