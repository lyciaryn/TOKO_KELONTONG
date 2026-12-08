package com.example.toko_kelontong.ui.cashier

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow

private val Hitam = Color(0xFF212121)
private val AbuTeks = Color(0xFF595B63)
private val AbuMuda = Color(0xFF7A7C85)
private val GarisPutus = Color(0xFFE6E6EE)

/**
 * ".qris-card" di prototype: kartu putih (selalu putih, juga di tema gelap) berisi tulisan QRIS,
 * nama QRIS di kanan atas, gambar kode, nama toko, NMID, dan nominal yang harus dibayar.
 * Dipakai di layar Bayar, QRIS layar penuh, dan saat QRIS dilihat di Pengaturan.
 */
@Composable
fun KartuQris(
    namaQris: String,
    namaToko: String,
    nmid: String,
    gambarUrl: String?,
    modifier: Modifier = Modifier,
    /** Null = tanpa baris nominal (mis. saat dilihat dari Pengaturan). */
    total: Double? = null,
    ukuranQr: Dp = 180.dp,
) {
    val bentuk = RoundedCornerShape(24.dp)
    Column(
        modifier
            .fillMaxWidth()
            .softShadow(bentuk)
            .background(Color.White, bentuk)
            .border(1.dp, LarisTheme.colors.line, bentuk)
            .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("QRIS", color = Hitam, fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
            Text(
                namaQris,
                color = AbuTeks,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(start = 12.dp),
            )
        }
        AsyncImage(
            model = gambarUrl,
            contentDescription = "Kode QRIS $namaQris",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(ukuranQr),
        )
        Text(namaToko, color = Hitam, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 4.dp), textAlign = TextAlign.Center)
        if (nmid.isNotBlank()) Text("NMID $nmid", color = AbuMuda, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
        if (total != null) {
            Canvas(Modifier.fillMaxWidth().padding(top = 8.dp).height(1.5.dp)) {
                drawLine(
                    GarisPutus, Offset(0f, size.height / 2), Offset(size.width, size.height / 2),
                    strokeWidth = size.height, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())),
                )
            }
            Text(
                formatRupiah(total),
                color = Hitam,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp, fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}
