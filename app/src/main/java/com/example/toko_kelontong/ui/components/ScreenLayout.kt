package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.LarisDimens

val LocalScreenBottomInset = compositionLocalOf { 0.dp }

@Composable
fun ScreenLayout(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    isSubtitleLoading: Boolean = false,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxSize()) {
        ScreenHeader(
            title = title,
            subtitle = subtitle,
            isSubtitleLoading = isSubtitleLoading,
            onBack = onBack,
            actions = actions,
        )
        content()
    }
}

@Composable
fun screenContentPadding(top: Dp = 4.dp): PaddingValues = PaddingValues(
    start = LarisDimens.screenPadding,
    end = LarisDimens.screenPadding,
    top = top,
    bottom = LocalScreenBottomInset.current,
)

@Composable
fun ScreenScrollColumn(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(screenContentPadding()),
        verticalArrangement = Arrangement.spacedBy(LarisDimens.sectionSpacing),
        content = content,
    )
}
