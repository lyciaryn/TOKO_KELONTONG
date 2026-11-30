package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.Elevation
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow

private val BarHeight = 70.dp
private val BarBottomMargin = 10.dp
private val BarClearance = 32.dp
private val PrimaryButtonSize = 54.dp
private val PrimaryButtonLift = 24.dp
private val IconSlotWidth = 46.dp
private val IconSlotHeight = 30.dp

data class BottomBarItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val isPrimary: Boolean = false,
)

@Composable
fun bottomBarInset(): Dp =
    BarHeight + BarBottomMargin + BarClearance +
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

@Composable
fun LarisBottomBar(
    items: List<BottomBarItem>,
    selectedRoute: String,
    onSelect: (BottomBarItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = MaterialTheme.shapes.extraLarge
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 12.dp, end = 12.dp, bottom = BarBottomMargin)
            .height(BarHeight)
            .softShadow(shape, Elevation.Floating)
            .background(LarisTheme.colors.card, shape)
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            BottomBarTab(
                item = item,
                selected = item.route == selectedRoute,
                onClick = { onSelect(item) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BottomBarTab(
    item: BottomBarItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LarisTheme.colors
    Column(
        modifier = modifier.selectable(
            selected = selected,
            onClick = onClick,
            role = Role.Tab,
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
        ),
        verticalArrangement = Arrangement.spacedBy(3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(IconSlotWidth, IconSlotHeight), contentAlignment = Alignment.Center) {
            if (item.isPrimary) {
                PrimaryTabIcon(item.icon, selected)
            } else {
                TabIcon(item.icon, selected)
            }
        }
        Text(
            item.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) colors.ink else colors.ink3,
        )
    }
}

@Composable
private fun TabIcon(icon: ImageVector, selected: Boolean) {
    val colors = LarisTheme.colors
    Box(
        modifier = Modifier
            .width(IconSlotWidth)
            .height(IconSlotHeight)
            .clip(MaterialTheme.shapes.small)
            .background(if (selected) colors.accent else Color.Transparent),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, Modifier.size(23.dp), tint = if (selected) colors.onAccent else colors.ink3)
    }
}

@Composable
private fun PrimaryTabIcon(icon: ImageVector, selected: Boolean) {
    val colors = LarisTheme.colors
    val shape = MaterialTheme.shapes.large
    Box(
        modifier = Modifier
            .offset(y = -(PrimaryButtonSize - IconSlotHeight + PrimaryButtonLift) / 2)
            .requiredSize(PrimaryButtonSize)
            .softShadow(shape, Elevation.Primary)
            .background(colors.primary, shape)
            .border(
                width = 4.dp,
                color = if (selected) colors.accent else Color.Transparent,
                shape = shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, Modifier.size(26.dp), tint = colors.primaryIcon)
    }
}
