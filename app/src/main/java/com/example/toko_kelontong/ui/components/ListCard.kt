package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow

@Composable
fun ListCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val cardModifier = modifier
        .fillMaxWidth()
        .softShadow(MaterialTheme.shapes.large)
    val body: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(LarisDimens.sectionSpacing),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = cardModifier,
            shape = MaterialTheme.shapes.large,
            color = LarisTheme.colors.card,
            content = body,
        )
    } else {
        Surface(
            modifier = cardModifier,
            shape = MaterialTheme.shapes.large,
            color = LarisTheme.colors.card,
            content = body,
        )
    }
}
