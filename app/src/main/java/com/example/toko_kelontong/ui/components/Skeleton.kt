package com.example.toko_kelontong.ui.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme

@Composable
fun SkeletonList(modifier: Modifier = Modifier, rows: Int = 6) {
    val color = rememberSkeletonColor()

    Column(
        modifier = modifier.padding(horizontal = LarisDimens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
    ) {
        repeat(rows) {
            ListCard {
                SkeletonBlock(color, Modifier.size(52.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonBlock(color, Modifier.fillMaxWidth(0.72f).height(13.dp))
                    SkeletonBlock(color, Modifier.fillMaxWidth(0.44f).height(10.dp))
                }
                SkeletonBlock(color, Modifier.width(58.dp).height(14.dp))
            }
        }
    }
}

@Composable
fun SkeletonChipRow(modifier: Modifier = Modifier) {
    val color = rememberSkeletonColor()
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState(), enabled = false)
            .padding(horizontal = LarisDimens.screenPadding),
        horizontalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
    ) {
        listOf(86.dp, 96.dp, 112.dp, 90.dp).forEach {
            SkeletonBlock(color, Modifier.size(width = it, height = 36.dp))
        }
    }
}

@Composable
fun rememberSkeletonColor(): Color {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val color by transition.animateColor(
        initialValue = LarisTheme.colors.skeletonBase,
        targetValue = LarisTheme.colors.skeletonHighlight,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "skeletonColor",
    )
    return color
}

@Composable
fun SkeletonBlock(color: Color, modifier: Modifier = Modifier) {
    Box(modifier.clip(MaterialTheme.shapes.small).background(color))
}
