package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow

/**
 * Lembar bawah bergaya prototype (".sheet"): sudut atas 30dp, pegangan kecil abu-abu,
 * isi berjarak 14dp. Dipakai untuk konfirmasi (Keluar, Hapus) dan form singkat (Edit profil).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LarisSheet(
    onDismiss: () -> Unit,
    /** Tombol yang tetap menempel di bawah lembar saat isinya digulir (".pf-acts"). */
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LarisTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.paper,
        contentColor = colors.ink,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 8.dp, bottom = 4.dp)
                    .size(width = 40.dp, height = 5.dp)
                    .background(colors.line, RoundedCornerShape(3.dp)),
            )
        },
    ) {
        if (footer == null) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content,
            )
        } else {
            Column(Modifier.fillMaxWidth().imePadding().navigationBarsPadding()) {
                Column(
                    Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    content = content,
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(0f to colors.paper.copy(alpha = 0f), 0.22f to colors.paper))
                        .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    content = footer,
                )
            }
        }
    }
}

@Composable
fun SheetTitle(text: String) = Text(
    text,
    style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, lineHeight = 26.sp),
    color = LarisTheme.colors.ink,
)

@Composable
fun SheetText(text: String, modifier: Modifier = Modifier) = Text(
    text,
    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
    color = LarisTheme.colors.ink2,
    modifier = modifier,
)

enum class SheetIconTone { Danger, Lime, Sage }

/** Kotak ikon besar di atas judul lembar konfirmasi (".sheet-ic"). */
@Composable
fun SheetIcon(icon: ImageVector, tone: SheetIconTone = SheetIconTone.Danger) {
    val colors = LarisTheme.colors
    val (latar, isi) = when (tone) {
        SheetIconTone.Danger -> colors.dangerSoft to colors.danger
        SheetIconTone.Lime -> colors.accent to colors.onAccent
        SheetIconTone.Sage -> colors.sage to colors.onAccent
    }
    Surface(Modifier.size(58.dp), shape = RoundedCornerShape(20.dp), color = latar, contentColor = isi) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null, modifier = Modifier.size(26.dp)) }
    }
}

/** Judul + keterangan lembar konfirmasi, dengan jarak rapat seperti prototype. */
@Composable
fun SheetHeading(title: String, text: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SheetTitle(title)
        text?.let { SheetText(it) }
    }
}

/** Dua tombol berdampingan di bawah lembar konfirmasi (".sh-acts"). */
@Composable
fun SheetActions(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}

/** Dua kotak putih kecil berisi label + angka (".kvbox"), mis. Status dan Total transaksi. */
@Composable
fun KeyValueBoxes(vararg isi: Pair<String, String>) {
    val colors = LarisTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        isi.forEach { (label, nilai) ->
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .softShadow(MaterialTheme.shapes.medium),
                shape = MaterialTheme.shapes.medium,
                color = colors.card,
            ) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                    Text(label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp), color = colors.ink3)
                    Text(
                        nilai,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.ExtraBold),
                        color = colors.ink,
                    )
                }
            }
        }
    }
}
