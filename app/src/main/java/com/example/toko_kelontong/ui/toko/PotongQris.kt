package com.example.toko_kelontong.ui.toko

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.LarisTheme
import kotlin.math.max

/**
 * Pemotong manual ("cropper" di prototype): gambar asli dengan kotak persegi di atasnya.
 * Geser kotak untuk memindahkan, tarik sudut kanan bawah untuk mengubah ukuran.
 * [kotak] memakai piksel gambar asli, jadi gerakan jari dibagi skala tampilan dulu.
 */
@Composable
fun PotongQris(foto: Bitmap, kotak: KotakPotong, onUbah: (KotakPotong) -> Unit) {
    val lime = LarisTheme.colors.accent
    val gambar = remember(foto) { foto.asImageBitmap() }
    val kotakTerbaru by rememberUpdatedState(kotak)
    val onUbahTerbaru by rememberUpdatedState(onUbah)

    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(foto.width.toFloat() / foto.height)
            .clip(MaterialTheme.shapes.large),
    ) {
        Image(gambar, contentDescription = "Gambar asli QRIS", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(foto) {
                    val skala = size.width.toFloat() / foto.width
                    val pegangan = 36.dp.toPx()
                    var ubahUkuran = false
                    detectDragGestures(
                        onDragStart = { mulai ->
                            val k = kotakTerbaru
                            val sudut = Offset((k.x + k.sisi) * skala, (k.y + k.sisi) * skala)
                            ubahUkuran = (mulai - sudut).getDistance() <= pegangan
                        },
                    ) { perubahan, geser ->
                        perubahan.consume()
                        val k = kotakTerbaru
                        onUbahTerbaru(
                            if (ubahUkuran) k.ubahUkuran(max(geser.x, geser.y) / skala, foto.width, foto.height)
                            else k.geser(geser.x / skala, geser.y / skala, foto.width, foto.height),
                        )
                    }
                },
        ) {
            val skala = size.width / foto.width
            val kiri = kotak.x * skala
            val atas = kotak.y * skala
            val sisi = kotak.sisi * skala
            // Gelapkan bagian di luar kotak.
            clipRect(kiri, atas, kiri + sisi, atas + sisi, clipOp = ClipOp.Difference) {
                drawRect(Color.Black.copy(alpha = 0.45f))
            }
            drawRect(lime, Offset(kiri, atas), Size(sisi, sisi), style = Stroke(3.dp.toPx()))
            drawCircle(lime, 9.dp.toPx(), Offset(kiri + sisi, atas + sisi))
        }
    }
}
