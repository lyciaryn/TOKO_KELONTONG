package com.example.toko_kelontong.ui.components

import androidx.compose.ui.graphics.Color
import com.example.toko_kelontong.ui.theme.kaca
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.FavrDimens
import com.example.toko_kelontong.ui.theme.FavrIcons
import com.example.toko_kelontong.ui.theme.FavrTheme
import com.example.toko_kelontong.ui.theme.softShadow

@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    isSubtitleLoading: Boolean = false,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
) {
    val isRoot = onBack == null
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = FavrDimens.screenPadding, vertical = FavrDimens.sectionSpacing),
        horizontalArrangement = Arrangement.spacedBy(FavrDimens.sectionSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            SquareIconButton(FavrIcons.ChevL, "Kembali", onBack)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = title,
                style = if (isRoot) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            when {
                subtitle != null -> Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                    color = FavrTheme.colors.ink2,
                )
                isSubtitleLoading -> SkeletonBlock(
                    color = rememberSkeletonColor(),
                    modifier = Modifier.size(width = 140.dp, height = 16.dp),
                )
            }
        }
        actions()
    }
}

@Composable
fun SquareIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    /** true = tombol aksi utama (kotak gelap, ikon lime), seperti tombol + di prototype. */
    primary: Boolean = false,
    danger: Boolean = false,
    flat: Boolean = false,
    size: Dp = 44.dp,
) {
    val colors = FavrTheme.colors
    Surface(
        onClick = onClick,
        modifier = modifier
            .size(size)
            .then(
                when {
                    flat -> Modifier
                    // Tombol ikon biasa jadi kaca; tombol utama dan tombol bahaya tetap padat.
                    !primary && !danger -> Modifier.kaca(MaterialTheme.shapes.medium)
                    else -> Modifier.softShadow(MaterialTheme.shapes.medium)
                },
            ),
        shape = MaterialTheme.shapes.medium,
        color = when {
            primary -> colors.primary
            danger -> colors.dangerSoft
            flat -> colors.paper
            else -> Color.Transparent
        },
        contentColor = when {
            primary -> colors.primaryIcon
            danger -> colors.danger
            else -> colors.ink
        },
    ) {
        Icon(icon, contentDescription, modifier = Modifier.padding((size - SQUARE_ICON_SIZE) / 2))
    }
}

private val SQUARE_ICON_SIZE = 20.dp
