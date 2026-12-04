package com.example.toko_kelontong.ui.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.common.isoToMillis
import com.example.toko_kelontong.ui.theme.LarisTheme
import java.util.concurrent.TimeUnit

private const val EXPIRY_VISIBLE_DAYS = 14
private const val EXPIRY_URGENT_DAYS = 7

data class ExpiryStatus(val label: String, val urgent: Boolean)

fun expiryStatus(expiry: String?, today: String): ExpiryStatus? {
    val expiryMillis = expiry?.let(::isoToMillis) ?: return null
    val todayMillis = isoToMillis(today) ?: return null
    val days = TimeUnit.MILLISECONDS.toDays(expiryMillis - todayMillis).toInt()
    if (days > EXPIRY_VISIBLE_DAYS) return null
    val label = when {
        days < 0 -> "Kedaluwarsa"
        days == 0 -> "Exp hari ini"
        else -> "Exp $days hari"
    }
    return ExpiryStatus(label, urgent = days <= EXPIRY_URGENT_DAYS)
}

@Composable
fun ExpiryTag(status: ExpiryStatus, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    Text(
        status.label,
        modifier = modifier
            .background(if (status.urgent) colors.dangerSoft else colors.accent, RoundedCornerShape(5.dp))
            .padding(horizontal = 5.dp),
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold),
        color = if (status.urgent) colors.danger else colors.onLime,
        maxLines = 1,
        softWrap = false,
    )
}
