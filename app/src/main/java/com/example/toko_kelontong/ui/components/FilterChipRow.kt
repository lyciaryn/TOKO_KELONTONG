package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme

data class FilterOption(
    val id: Int?,
    val label: String,
    val count: Int,
)

@Composable
fun FilterChipRow(
    options: List<FilterOption>,
    selectedId: Int?,
    onSelect: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = LarisDimens.screenPadding),
        horizontalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
    ) {
        items(options, key = { it.id ?: 0 }) { option ->
            CountChip(option, selected = option.id == selectedId, onClick = { onSelect(option.id) })
        }
    }
}

@Composable
private fun CountChip(option: FilterOption, selected: Boolean, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.height(36.dp),
        shape = MaterialTheme.shapes.small,
        color = if (selected) colors.ink else colors.card,
        contentColor = if (selected) colors.paper else colors.ink2,
        border = if (selected) null else BorderStroke(1.5.dp, colors.line),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(option.label, style = MaterialTheme.typography.labelMedium)
            Text(
                option.count.toString(),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.alpha(0.5f),
            )
        }
    }
}
