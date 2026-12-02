package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.Elevation
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow

@Composable
fun BoxScope.AddFab(contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    val shape = RoundedCornerShape(19.dp)
    Surface(
        onClick = onClick,
        modifier = modifier
            .align(Alignment.BottomEnd)
            .padding(end = LarisDimens.screenPadding, bottom = LocalScreenBottomInset.current - FAB_LIFT_OFFSET)
            .size(54.dp)
            .softShadow(shape, Elevation.Floating),
        shape = shape,
        color = colors.primary,
        contentColor = colors.primaryIcon,
    ) {
        Icon(Icons.Outlined.Add, contentDescription, modifier = Modifier.padding(15.dp))
    }
}

private val FAB_LIFT_OFFSET = 12.dp
