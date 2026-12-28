package com.example.toko_kelontong.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val Ink = Color(0xFF212121)
private val Paper = Color(0xFFF6F5FA)
private val Mist = Color(0xFFD8DFE9)
private val Sage = Color(0xFFCFDECA)
private val Lime = Color(0xFFEFF0A3)

@Immutable
data class FavrColors(
    val paper: Color,
    val card: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val line: Color,
    val track: Color,
    val primary: Color,
    val primaryIcon: Color,
    val danger: Color,
    val dangerSoft: Color,
    val skeletonBase: Color,
    val skeletonHighlight: Color,
    val shadowStrength: Float,
    val accent: Color = Lime,
    val onAccent: Color = Ink,
    val sage: Color = Sage,
    val onSage: Color = Color(0xFF46623F),
    val mist: Color = Mist,
    val onLime: Color = Color(0xFF5E5C10),
    val onMist: Color = Color(0xFF3E4A5E),
    val dropBorder: Color = Color(0xFFCDD0DA),
    val dropFill: Color = Color.White.copy(alpha = 0.55f),
    /** Pil penanda opsi terpilih di kontrol segmen (".seg::before"). */
    val segmentOn: Color = Color.White,
    /** Bulatan saklar saat mati dan saat menyala. */
    val knobOff: Color = Color.White,
    val knobOn: Color = Lime,
    /** Kartu gelap ".hero-card" (omzet, total tutup kas). */
    val hero: Color = Ink,
    /**
     * Kartu 3D (".p3d"): gradasi atas-bawah, kilau tepi atas, pijakan, bayangan, dan pantulan cahaya.
     * Badannya kaca (tembus pandang), jadi cahaya latar terlihat samar di baliknya.
     */
    val kartuAtas: Color = Color.White.copy(alpha = 0.72f),
    val kartuBawah: Color = Color.White.copy(alpha = 0.46f),
    val kartuPijakan: Color = Color(0xFFD0D3DE).copy(alpha = 0.9f),
    val kartuKilau: Color = Color.White.copy(alpha = 0.95f),
    val kartuBayangan: Color = Ink.copy(alpha = 0.24f),
    val kartuPantulan: Color = Color.White.copy(alpha = 0.55f),
    /**
     * Permukaan kaca untuk kartu, baris, dan tombol ikon: gradasi putih tembus dari atas ke bawah,
     * garis cahaya 1dp di tepi atas, dan garis tepi tipis. Tanpa blur, karena yang ada di baliknya
     * hanya latar bercahaya yang sudah halus.
     */
    val kacaAtas: Color = Color.White.copy(alpha = 0.62f),
    val kacaBawah: Color = Color.White.copy(alpha = 0.34f),
    val kacaKilau: Color = Color.White,
    val kacaTepi: Color = Color.White.copy(alpha = 0.55f),
    /** Tepi cahaya untuk permukaan berwarna padat (ubin, catatan, tombol lime). */
    val kacaKilauWarna: Color = Color.White.copy(alpha = 0.55f),
    /** Tiga cahaya lembut di latar layar: lime kanan atas, sage kiri tengah, mist kanan bawah. */
    val cahaya1: Color = Color(0xFFE8EA8C).copy(alpha = 0.95f),
    val cahaya2: Color = Color(0xFFBED4B8).copy(alpha = 0.9f),
    val cahaya3: Color = Color(0xFFC8D2E4),
    /** Lapisan kaca navigation bar (".tabbar"). */
    val kaca: Color = Color.White.copy(alpha = 0.9f),
    val kaca2: Color = Color.White.copy(alpha = 0.95f),
    val tones: List<Color> = listOf(
        Sage,
        Mist,
        Lime,
        Color(0xFFE3EBDF),
        Color(0xFFE7EBF2),
        Color(0xFFF5F6D0),
    ),
)

val LightFavrColors = FavrColors(
    // Teks redup >= 4.5:1 di atas kartu dan latar, garis tepi kolom isian tetap kelihatan.
    paper = Paper,
    card = Color.White,
    ink = Ink,
    ink2 = Color(0xFF4A4C54),
    ink3 = Color(0xFF6B6D77),
    line = Color(0xFFD2D3DC),
    track = Color(0xFFE4E5EC),
    primary = Ink,
    primaryIcon = Lime,
    danger = Color(0xFFAA3F35),
    dangerSoft = Color(0xFFF7E3E0),
    skeletonBase = Color(0xFFE3E3EB),
    skeletonHighlight = Color(0xFFEFEFF4),
    shadowStrength = 1f,
)

val DarkFavrColors = FavrColors(
    // Mode gelap: latar lebih pekat dan kartu lebih terang supaya lapisan terbaca,
    // teks redup >= 4.5:1 di atas kartu, garis tepi kolom isian tetap kelihatan.
    paper = Color(0xFF121214),
    card = Color(0xFF25252A),
    ink = Paper,
    ink2 = Color(0xFFC2C4CC),
    ink3 = Color(0xFF9597A1),
    line = Color(0xFF45454E),
    track = Color(0xFF2E2E34),
    primary = Paper,
    primaryIcon = Ink,
    danger = Color(0xFFEE958B),
    dangerSoft = Color(0xFF3A2624),
    skeletonBase = Color(0xFF222226),
    skeletonHighlight = Color(0xFF2E2E34),
    shadowStrength = 3f,
    dropBorder = Color(0xFF4A4A53),
    dropFill = Color(0xFF25252A).copy(alpha = 0.6f),
    segmentOn = Color(0xFF4A4A53),
    knobOff = Color(0xFF8D8F99),
    knobOn = Ink,
    hero = Color(0xFF2C2C32),
    kartuAtas = Color(0xFF3E3E46).copy(alpha = 0.6f),
    kartuBawah = Color(0xFF28282E).copy(alpha = 0.48f),
    kartuPijakan = Color(0xFF0B0B0D),
    kartuKilau = Color.White.copy(alpha = 0.07f),
    kartuBayangan = Color.Black.copy(alpha = 0.75f),
    kartuPantulan = Color.White.copy(alpha = 0.07f),
    kacaAtas = Color(0xFF42424C).copy(alpha = 0.55f),
    kacaBawah = Color(0xFF28282E).copy(alpha = 0.4f),
    kacaKilau = Color.White.copy(alpha = 0.14f),
    kacaTepi = Color.White.copy(alpha = 0.08f),
    kacaKilauWarna = Color.White.copy(alpha = 0.22f),
    cahaya1 = Color(0xFFEFF0A3).copy(alpha = 0.15f),
    cahaya2 = Color(0xFFCFDECA).copy(alpha = 0.13f),
    cahaya3 = Color(0xFF8CA0C8).copy(alpha = 0.18f),
    kaca = Color(0xFF25252A).copy(alpha = 0.9f),
    kaca2 = Color(0xFF2C2C32).copy(alpha = 0.96f),
)

val LocalFavrColors = staticCompositionLocalOf { LightFavrColors }
