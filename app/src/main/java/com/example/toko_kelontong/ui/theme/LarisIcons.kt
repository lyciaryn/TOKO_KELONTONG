package com.example.toko_kelontong.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Set ikon garis milik prototype Laris (objek `I` di prototype), supaya tampilan aplikasi 1:1.
 * Semua ikon 24x24, garis 1,85 dengan ujung membulat; warnanya mengikuti `tint` di Icon().
 */
object LarisIcons {
    val Home: ImageVector by lazy { ikon("home", "M3.5 10.5 12 3.5l8.5 7V19a1.5 1.5 0 0 1-1.5 1.5h-4v-6h-6v6H5A1.5 1.5 0 0 1 3.5 19z") }
    val Box: ImageVector by lazy { ikon("box", "M20.5 7.5 12 3 3.5 7.5v9L12 21l8.5-4.5zM3.5 7.5 12 12l8.5-4.5M12 12v9M7.8 5.3l8.5 4.5") }
    val Scan: ImageVector by lazy { ikon("scan", "M4 8V5.5A1.5 1.5 0 0 1 5.5 4H8M16 4h2.5A1.5 1.5 0 0 1 20 5.5V8M20 16v2.5a1.5 1.5 0 0 1-1.5 1.5H16M8 20H5.5A1.5 1.5 0 0 1 4 18.5V16M8 8.5v7M11 8.5v7M14 8.5v7M16.5 8.5v7") }
    val Receipt: ImageVector by lazy { ikon("receipt", "M6 3h12v18l-2.5-1.6L13 21l-2-1.6L8.5 21 6 19.4zM9 8h6M9 11.5h6M9 15h3.5") }
    val User: ImageVector by lazy { ikon("user", "M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM4.5 20.5a7.5 7.5 0 0 1 15 0") }
    val Search: ImageVector by lazy { ikon("search", "M11 18a7 7 0 1 0 0-14 7 7 0 0 0 0 14zM20 20l-4-4") }
    val Plus: ImageVector by lazy { ikon("plus", "M12 5v14M5 12h14") }
    val Minus: ImageVector by lazy { ikon("minus", "M5 12h14") }
    val X: ImageVector by lazy { ikon("x", "M6 6l12 12M18 6 6 18") }
    val Check: ImageVector by lazy { ikon("check", "M5 12.5l4.5 4.5L19 7.5") }
    val ChevR: ImageVector by lazy { ikon("chevR", "M9.5 6l6 6-6 6") }
    val ChevL: ImageVector by lazy { ikon("chevL", "M14.5 6l-6 6 6 6") }
    val ChevD: ImageVector by lazy { ikon("chevD", "M6 9.5l6 6 6-6") }
    val Trash: ImageVector by lazy { ikon("trash", "M4 7h16M10 11v6M14 11v6M6 7l1 12.5A1.5 1.5 0 0 0 8.5 21h7a1.5 1.5 0 0 0 1.5-1.5L18 7M9 7V4.5h6V7") }
    val Edit: ImageVector by lazy { ikon("edit", "M4 20h4L19.5 8.5a2.1 2.1 0 0 0-3-3L5 17v3zM14.5 7.5l2 2") }
    val Image: ImageVector by lazy { ikon("image", "M4 5h16v14H4zM4 16l5-5 4 4 2.5-2.5L20 17M15.5 9.5h.01") }
    val Camera: ImageVector by lazy { ikon("camera", "M4 8h3.2L9 5h6l1.8 3H20v11.5H4zM12 16.5a3.3 3.3 0 1 0 0-6.6 3.3 3.3 0 0 0 0 6.6z") }
    val Upload: ImageVector by lazy { ikon("upload", "M12 15V4M7.5 8.5 12 4l4.5 4.5M5 15v4.5h14V15") }
    val Download: ImageVector by lazy { ikon("download", "M12 4v11M7.5 10.5 12 15l4.5-4.5M5 15v4.5h14V15") }
    val Tag: ImageVector by lazy { ikon("tag", "M3.5 12.5V4.5a1 1 0 0 1 1-1h8l8 8a1.5 1.5 0 0 1 0 2.1l-6.9 6.9a1.5 1.5 0 0 1-2.1 0zM8 8h.01") }
    val Users: ImageVector by lazy { ikon("users", "M9 11a3.8 3.8 0 1 0 0-7.6A3.8 3.8 0 0 0 9 11zM2.5 20.5a6.5 6.5 0 0 1 13 0M16 3.6a3.8 3.8 0 0 1 0 7.3M21.5 20.5a6.5 6.5 0 0 0-3.8-5.9") }
    val Logout: ImageVector by lazy { ikon("logout", "M14.5 4H19a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1h-4.5M10 16.5 5.5 12 10 7.5M5.5 12H15") }
    val Alert: ImageVector by lazy { ikon("alert", "M12 9v4M12 16.5h.01M10.3 4 2.6 17.5A2 2 0 0 0 4.3 20.5h15.4a2 2 0 0 0 1.7-3L13.7 4a2 2 0 0 0-3.4 0z") }
    val WifiOff: ImageVector by lazy { ikon("wifiOff", "M3 3l18 18M8.6 16a5 5 0 0 1 6.4-.4M5.2 12.6a10 10 0 0 1 4.3-2.3M18.8 12.6a10 10 0 0 0-2-1.4M2 9a15 15 0 0 1 4.5-2.8M22 9a15 15 0 0 0-11.2-3.9M12 19.5h.01") }
    val Lock: ImageVector by lazy { ikon("lock", "M6 11h12v9.5H6zM8.5 11V7.5a3.5 3.5 0 0 1 7 0V11M12 15v2") }
    val Eye: ImageVector by lazy { ikon("eye", "M2.5 12S6 5.5 12 5.5 21.5 12 21.5 12 18 18.5 12 18.5 2.5 12 2.5 12zM12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6z") }
    val EyeOff: ImageVector by lazy { ikon("eyeOff", "M3 3l18 18M10.6 6a9 9 0 0 1 1.4-.1C18 5.9 21.5 12 21.5 12a17 17 0 0 1-2.7 3.4M6.6 6.7C3.9 8.4 2.5 12 2.5 12S6 18.5 12 18.5a9 9 0 0 0 4.3-1.1M9.9 9.9a3 3 0 0 0 4.2 4.2") }
    val Wallet: ImageVector by lazy { ikon("wallet", "M4 7.5h15a1.5 1.5 0 0 1 1.5 1.5v9A1.5 1.5 0 0 1 19 19.5H5.5A1.5 1.5 0 0 1 4 18zM4 7.5V6.5A1.5 1.5 0 0 1 5.8 5L16 3.8V7.5M16.5 13.5h.01") }
    val Card: ImageVector by lazy { ikon("card", "M3 6h18v12H3zM3 10h18M7 14.5h3") }
    val Store: ImageVector by lazy { ikon("store", "M4 10v9a1 1 0 0 0 1 1h14a1 1 0 0 0 1-1v-9M3 6.5 5 3h14l2 3.5a3.3 3.3 0 0 1-6 1.9 3.6 3.6 0 0 1-6 0 3.3 3.3 0 0 1-6-1.9zM10 20v-5h4v5") }
    val Info: ImageVector by lazy { ikon("info", "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM12 11v5M12 7.8h.01") }
    val Refresh: ImageVector by lazy { ikon("refresh", "M20 11a8 8 0 0 0-14.7-3.5M4.5 4v3.8h3.8M4 13a8 8 0 0 0 14.7 3.5M19.5 20v-3.8h-3.8") }
    val Copy: ImageVector by lazy { ikon("copy", "M9 9h11v11H9zM15 9V4H4v11h5") }
    val Share: ImageVector by lazy { ikon("share", "M12 15V3.5M7.5 8 12 3.5 16.5 8M5 13v6.5h14V13") }
    val File: ImageVector by lazy { ikon("file", "M14 3H6.5A1.5 1.5 0 0 0 5 4.5v15A1.5 1.5 0 0 0 6.5 21h11a1.5 1.5 0 0 0 1.5-1.5V8zM14 3v5h5M8.5 13h7M8.5 16.5h7") }
    val Trend: ImageVector by lazy { ikon("trend", "M3 17l6-6 4 4 8-8M15 7h6v6") }
    val Mail: ImageVector by lazy { ikon("mail", "M3.5 5.5h17v13h-17zM3.5 6l8.5 7 8.5-7") }
    val Key: ImageVector by lazy { ikon("key", "M8 16a4 4 0 1 1 3.7-5.5H21V14h-2.5v2.5h-3V14h-3.8A4 4 0 0 1 8 16zM7.5 12h.01") }
    val Spark: ImageVector by lazy { ikon("spark", "M12 3v4M12 17v4M3 12h4M17 12h4M5.6 5.6l2.8 2.8M15.6 15.6l2.8 2.8M5.6 18.4l2.8-2.8M15.6 8.4l2.8-2.8") }
    val Sack: ImageVector by lazy { ikon("sack", "M8.5 3.5h7l-1.5 3c3 1.6 5 5 5 8.5 0 3-2.2 5.5-5.5 5.5h-3C7.2 20.5 5 18 5 15c0-3.5 2-6.9 5-8.5zM9.5 13.5h5M12 11v5") }
    val Bottle: ImageVector by lazy { ikon("bottle", "M10 2.5h4V6l2.2 3.2c.2.3.3.7.3 1.1V20a1 1 0 0 1-1 1h-7a1 1 0 0 1-1-1v-9.7c0-.4.1-.8.3-1.1L10 6zM7.5 13h9M7.5 17h9") }
    val Snack: ImageVector by lazy { ikon("snack", "M6.5 3.5h11l-1 3.5 1 4-1 4.5 1 5h-11l1-5-1-4.5 1-4zM9.5 11.5c1.5-1.5 3.5-1.5 5 0") }
    val Jar: ImageVector by lazy { ikon("jar", "M8 8.5h8v11a1 1 0 0 1-1 1H9a1 1 0 0 1-1-1zM9 3.5h6v5H9zM11 12.5h.01M13 14.5h.01M11 16.5h.01M13.5 11.5h.01") }
    val Spray: ImageVector by lazy { ikon("spray", "M7.5 10.5h9v9.5a1 1 0 0 1-1 1h-7a1 1 0 0 1-1-1zM10 10.5v-4h4v4M14 6.5h2.5l1.5-2.5M10 6.5 8 4.5M7.5 15h9") }
    val Tube: ImageVector by lazy { ikon("tube", "M8.5 3h7l-1.2 13.5h-4.6zM10 16.5h4V21h-4zM9 7.5h6") }
    val Tagc: ImageVector by lazy { ikon("tagc", "M3.5 12.5V4.5a1 1 0 0 1 1-1h8l8 8a1.5 1.5 0 0 1 0 2.1l-6.9 6.9a1.5 1.5 0 0 1-2.1 0zM8 8h.01") }
    val Sun: ImageVector by lazy { ikon("sun", "M12 16a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM12 2.5v2M12 19.5v2M4.6 4.6 6 6M18 18l1.4 1.4M2.5 12h2M19.5 12h2M4.6 19.4 6 18M18 6l1.4-1.4") }
    val Moon: ImageVector by lazy { ikon("moon", "M20 14.5A8 8 0 0 1 9.5 4a8 8 0 1 0 10.5 10.5z") }
    val Bell: ImageVector by lazy { ikon("bell", "M6 9.5a6 6 0 0 1 12 0c0 5 2 6.5 2 6.5H4s2-1.5 2-6.5zM10 19.5a2 2 0 0 0 4 0") }
    val Gear: ImageVector by lazy { ikon("gear", "M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6zM19.4 13.5a7.6 7.6 0 0 0 0-3l2-1.6-2-3.4-2.4.9a7.5 7.5 0 0 0-2.6-1.5L14 2.5h-4l-.4 2.4A7.5 7.5 0 0 0 7 6.4l-2.4-.9-2 3.4 2 1.6a7.6 7.6 0 0 0 0 3l-2 1.6 2 3.4 2.4-.9a7.5 7.5 0 0 0 2.6 1.5l.4 2.4h4l.4-2.4a7.5 7.5 0 0 0 2.6-1.5l2.4.9 2-3.4z") }
    val Monitor: ImageVector by lazy { ikon("monitor", "M3.5 4.5h17v12h-17zM9 20.5h6M12 16.5v4") }
    val Calendar: ImageVector by lazy { ikon("calendar", "M4 6h16v14.5H4zM4 10h16M8.5 3.5v4M15.5 3.5v4") }
    val Checks: ImageVector by lazy { ikon("checks", "M2.5 12.5 6 16l7.5-8M11 15l1 1 8.5-8.5") }
    val Qr: ImageVector by lazy { ikon("qr", "M4 4h6v6H4zM14 4h6v6h-6zM4 14h6v6H4zM14 14h2.5v2.5H14zM17.5 17.5H20V20h-2.5zM14 19.5h1M19.5 14h.5M6.8 6.8h.4M16.8 6.8h.4M6.8 16.8h.4") }
    val Clock: ImageVector by lazy { ikon("clock", "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM12 7.5V12l3 2") }
    val Phone: ImageVector by lazy { ikon("phone", "M5 4h3.5l1.5 4-2 1.5a11 11 0 0 0 6.5 6.5l1.5-2 4 1.5V19a1.5 1.5 0 0 1-1.5 1.5A16.5 16.5 0 0 1 3.5 5.5 1.5 1.5 0 0 1 5 4z") }
    val Pin: ImageVector by lazy { ikon("pin", "M12 21s-7-6.2-7-11.5a7 7 0 0 1 14 0C19 14.8 12 21 12 21zM12 12a2.5 2.5 0 1 0 0-5 2.5 2.5 0 0 0 0 5z") }

    val Sliders: ImageVector by lazy { ikon("sliders", "M4 7h9M17 7h3M4 17h3M11 17h9M15 5v4M9 15v4") }
    val Basket: ImageVector by lazy { ikon("basket", "M4 9.5h16l-1.6 9a1.5 1.5 0 0 1-1.5 1.2H7.1a1.5 1.5 0 0 1-1.5-1.2zM8.5 9.5 11 4M15.5 9.5 13 4M9.5 13.5v3M14.5 13.5v3") }

    private fun ikon(nama: String, path: String): ImageVector =
        ImageVector.Builder(nama, 24.dp, 24.dp, 24f, 24f).addPath(
            pathData = PathParser().parsePathString(path).toNodes(),
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.85f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ).build()
}
