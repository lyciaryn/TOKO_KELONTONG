package com.example.toko_kelontong.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.data.model.OmzetHarian
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.SegmentOption
import com.example.toko_kelontong.ui.components.SegmentedControl
import com.example.toko_kelontong.ui.report.CardHeader
import com.example.toko_kelontong.ui.report.ReportCard
import com.example.toko_kelontong.ui.theme.LarisTheme
import kotlin.math.max
import kotlin.math.min

private val rangeOptions = listOf(SegmentOption(7, "7 hari"), SegmentOption(30, "30 hari"))

/**
 * Kartu "Grafik penjualan". Server selalu mengirim 30 hari; pilihan "7 hari" cukup
 * mengambil 7 elemen terakhir, jadi berganti rentang tidak perlu memanggil API lagi.
 */
@Composable
fun SalesChartCard(days: List<OmzetHarian>) {
    var range by rememberSaveable { mutableIntStateOf(7) }
    // Batang yang sedang diketuk. Di-reset setiap kali rentang berganti.
    var selected by rememberSaveable(range) { mutableStateOf<Int?>(null) }
    val shown = days.takeLast(range)

    val info = selected?.let { shown.getOrNull(it) }
        ?.let { "${HomeMath.barDay(it.tanggal)} · ${formatRupiah(it.omzet)} · ${it.jumlahTransaksi} transaksi" }
        ?: run {
            val total = shown.sumOf { it.omzet }
            "$range hari terakhir · ${formatRupiah(total)} · rata-rata ${formatRupiah(total / range)}/hari"
        }

    ReportCard {
        CardHeader(title = "Grafik penjualan", subtitle = info) {
            SegmentedControl(rangeOptions, range, { range = it }, compact = true)
        }
        BarChart(shown, selected, onSelect = { selected = if (selected == it) null else it })
    }
}

/** Grafik batang digambar sendiri dengan Canvas. Ukurannya mengikuti SVG prototype (296 x 172). */
@Composable
private fun BarChart(days: List<OmzetHarian>, selected: Int?, onSelect: (Int) -> Unit) {
    val colors = LarisTheme.colors
    val measurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.5.sp,
        fontWeight = FontWeight.Bold,
        color = colors.ink3,
    )
    val ceiling = HomeMath.niceMax(days.maxOfOrNull { it.omzet } ?: 0.0)
    val hasSales = days.any { it.omzet > 0 }
    val currentOnSelect by rememberUpdatedState(onSelect)

    // Batang "tumbuh" dari bawah setiap kali datanya berubah.
    val grow = remember(days) { Animatable(0f) }
    LaunchedEffect(days) { grow.animateTo(1f, tween(700)) }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(296f / 172f)
            .semantics { contentDescription = "Grafik omzet ${days.size} hari terakhir" }
            .pointerInput(days) {
                detectTapGestures { tap ->
                    val left = 36.dp.toPx()
                    val slot = (size.width - left - 2.dp.toPx()) / days.size
                    val index = ((tap.x - left) / slot).toInt()
                    if (tap.x >= left && index in days.indices) currentOnSelect(index)
                }
            },
    ) {
        val left = 36.dp.toPx()
        val top = 8.dp.toPx()
        val bottom = 24.dp.toPx()
        val innerWidth = size.width - left - 2.dp.toPx()
        val innerHeight = size.height - top - bottom

        // Garis bantu putus-putus di 0, 25, 50, 75, 100%. Label hanya di 0, 50, dan 100%.
        listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { fraction ->
            val y = top + innerHeight * (1 - fraction)
            drawLine(
                color = colors.line,
                start = Offset(left, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 4.dp.toPx())),
            )
            val label = when (fraction) {
                0f -> "0"
                // Kalau semua hari nol, sumbu hanya diberi label "0".
                0.5f, 1f -> if (hasSales) HomeMath.shortRupiah(ceiling * fraction) else null
                else -> null
            }
            if (label != null) {
                val text = measurer.measure(label, labelStyle)
                drawText(text, topLeft = Offset(left - 8.dp.toPx() - text.size.width, y - text.size.height / 2f))
            }
        }

        val slot = innerWidth / days.size
        val barWidth = min(24.dp.toPx(), slot * 0.64f)
        days.forEachIndexed { index, day ->
            val isToday = index == days.lastIndex
            val height = max(2.dp.toPx(), innerHeight * (day.omzet / ceiling).toFloat()) * grow.value
            val x = left + slot * index + (slot - barWidth) / 2
            drawRoundRect(
                color = when {
                    index == selected -> colors.onMist
                    isToday -> colors.ink
                    else -> colors.mist
                },
                topLeft = Offset(x, top + innerHeight - height),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(min(7.dp.toPx(), barWidth / 2.4f)),
            )
            val label = HomeMath.barLabel(day.tanggal, index, days.size)
            if (label.isNotEmpty()) {
                val text = measurer.measure(label, if (isToday) labelStyle.copy(color = colors.ink) else labelStyle)
                drawText(
                    text,
                    topLeft = Offset(x + barWidth / 2 - text.size.width / 2f, size.height - text.size.height - 2.dp.toPx()),
                )
            }
        }
    }
}
