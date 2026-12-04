package com.example.toko_kelontong.ui.catalog

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.ui.cashier.scanBarcode
import com.example.toko_kelontong.ui.common.digitsOnly
import com.example.toko_kelontong.ui.components.LarisSheet
import com.example.toko_kelontong.ui.components.LarisTextField
import com.example.toko_kelontong.ui.components.SheetHeading
import com.example.toko_kelontong.ui.theme.LarisTheme

@Composable
fun BarcodeScanSheet(onDismiss: () -> Unit, onDetected: (String) -> Unit) {
    val context = LocalContext.current
    var manualCode by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    fun submit(raw: String) {
        val code = raw.trim()
        if (isProductBarcode(code)) {
            onDetected(code)
        } else {
            error = "Barcode harus ${ProductForm.BARCODE_MIN} sampai ${ProductForm.BARCODE_MAX} digit angka"
        }
    }

    LarisSheet(onDismiss = onDismiss) {
        SheetHeading("Scan barcode", "Arahkan kamera ke barcode di kemasan produk.")
        Viewfinder(
            onClick = {
                error = null
                scanBarcode(
                    context = context,
                    onResult = ::submit,
                    onError = { error = "Pemindai tidak bisa dibuka. Ketik kode barcode di bawah." },
                )
            },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LarisTextField(
                label = "Atau ketik kode barcode",
                value = manualCode,
                onValueChange = {
                    manualCode = it.digitsOnly(ProductForm.BARCODE_MAX)
                    error = null
                },
                modifier = Modifier.weight(1f),
                placeholder = "8992761100…",
                error = error,
                keyboardType = KeyboardType.Number,
            )
            Button(
                onClick = { submit(manualCode) },
                modifier = Modifier
                    .padding(top = FIELD_LABEL_OFFSET)
                    .height(56.dp),
                shape = MaterialTheme.shapes.medium,
                contentPadding = PaddingValues(horizontal = 20.dp),
            ) {
                Text("Cari")
            }
        }
    }
}

fun isProductBarcode(code: String): Boolean =
    code.length in ProductForm.BARCODE_MIN..ProductForm.BARCODE_MAX && code.all { it in '0'..'9' }

@Composable
private fun Viewfinder(onClick: () -> Unit) {
    val lime = LarisTheme.colors.accent
    val laserTop by rememberInfiniteTransition(label = "laser").animateFloat(
        initialValue = 40f,
        targetValue = 166f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "laserTop",
    )

    Box(
        Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.radialGradient(listOf(ViewfinderLight, ViewfinderDark)))
            .clickable(role = Role.Button, onClickLabel = "Buka kamera", onClick = onClick),
    ) {
        SampleBarcode(Modifier.align(Alignment.Center))
        Canvas(Modifier.matchParentSize()) {
            drawCorners(lime)
            val inset = 44.dp.toPx()
            val top = laserTop.dp.toPx()
            drawRoundRect(
                color = lime.copy(alpha = 0.3f),
                topLeft = Offset(inset, top - 4.dp.toPx()),
                size = Size(size.width - inset * 2, 10.dp.toPx()),
                cornerRadius = CornerRadius(5.dp.toPx()),
            )
            drawRoundRect(
                color = lime,
                topLeft = Offset(inset, top),
                size = Size(size.width - inset * 2, 2.5.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx()),
            )
        }
        Text(
            "Ketuk untuk membuka kamera",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-10).dp)
                .background(ViewfinderDark.copy(alpha = 0.7f), RoundedCornerShape(9.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold),
            color = BarcodePaper,
        )
    }
}

private fun DrawScope.drawCorners(color: Color) {
    val side = 34.dp.toPx()
    val radius = 12.dp.toPx()
    val horizontal = 34.dp.toPx()
    val vertical = 30.dp.toPx()
    val stroke = Stroke(3.5.dp.toPx())

    listOf(
        Triple(horizontal, vertical, 1f to 1f),
        Triple(size.width - horizontal, vertical, -1f to 1f),
        Triple(horizontal, size.height - vertical, 1f to -1f),
        Triple(size.width - horizontal, size.height - vertical, -1f to -1f),
    ).forEach { (x, y, direction) ->
        val (dx, dy) = direction
        val corner = Path().apply {
            moveTo(x, y + side * dy)
            lineTo(x, y + radius * dy)
            quadraticTo(x, y, x + radius * dx, y)
            lineTo(x + side * dx, y)
        }
        drawPath(corner, color, style = stroke)
    }
}

@Composable
private fun SampleBarcode(modifier: Modifier = Modifier) {
    Column(
        modifier
            .width(190.dp)
            .rotate(-4f)
            .shadow(10.dp, RoundedCornerShape(12.dp))
            .background(BarcodePaper, RoundedCornerShape(12.dp))
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            val unit = size.width / SAMPLE_BARS.sumOf { it.digitToInt() }
            var x = 0f
            SAMPLE_BARS.forEachIndexed { index, bar ->
                val width = unit * bar.digitToInt()
                if (index % 2 == 0) drawRect(ViewfinderDark, Offset(x, 0f), Size(width, size.height))
                x += width
            }
        }
        Text(
            SAMPLE_CODE,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 2.5.sp),
            color = ViewfinderDark,
        )
    }
}

private const val SAMPLE_CODE = "8992761100173"
private const val SAMPLE_BARS = "11132112311221131211321131122131121311221311211"
private val FIELD_LABEL_OFFSET = 24.dp
private val ViewfinderLight = Color(0xFF3A3A3A)
private val ViewfinderDark = Color(0xFF212121)
private val BarcodePaper = Color(0xFFF2F2EF)
