package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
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
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme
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
            .padding(horizontal = LarisDimens.screenPadding, vertical = LarisDimens.sectionSpacing),
        horizontalArrangement = Arrangement.spacedBy(LarisDimens.sectionSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            SquareIconButton(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, "Kembali", onBack)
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
                    color = LarisTheme.colors.ink2,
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
) {
    val colors = LarisTheme.colors
    Surface(
        onClick = onClick,
        modifier = modifier
            .size(44.dp)
            .softShadow(MaterialTheme.shapes.medium),
        shape = MaterialTheme.shapes.medium,
        color = if (primary) colors.primary else colors.card,
        contentColor = if (primary) colors.primaryIcon else colors.ink,
    ) {
        Icon(icon, contentDescription, modifier = Modifier.padding(12.dp))
    }
}
