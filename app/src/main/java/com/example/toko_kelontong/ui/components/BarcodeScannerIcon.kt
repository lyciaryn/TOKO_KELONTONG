package com.example.toko_kelontong.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

val BarcodeScannerIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "BarcodeScanner",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).addPath(
        pathData = addPathNodes(
            "M1,21V16H3v3H6v2H1Zm17,0V19h3V16h2v5H18ZM4,18V6H6V18H4Zm3,0V6H8V18H7Z" +
                "m3,0V6h2V18H10Zm3,0V6h3V18H13Zm4,0V6h1V18H17Zm2,0V6h1V18H19Z" +
                "M1,8V3H6V5H3V8H1ZM21,8V5H18V3h5V8H21Z",
        ),
        fill = SolidColor(Color.Black),
    ).build()
}
