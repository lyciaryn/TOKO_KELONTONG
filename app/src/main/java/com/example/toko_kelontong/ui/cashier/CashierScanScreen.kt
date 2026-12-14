package com.example.toko_kelontong.ui.cashier

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FlashlightOff
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.ui.components.GhostButton
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme
import kotlinx.coroutines.delay

private const val FEEDBACK_VISIBLE_MS = 2500L
private const val DETECTION_HOLD_MS = 700L

/**
 * Pemindai barcode yang tetap terbuka: kasir mengarahkan kamera sampai bingkai berwarna lime
 * dan kode barang tampil, mencocokkannya dengan barangnya, lalu menekan "Scan barcode ini".
 * Setiap tekanan memasukkan satu barang ke keranjang tanpa menutup kamera. Tekan kembali untuk
 * menutup, atau "Lanjut" di bar keranjang untuk ke layar keranjang.
 */
@Composable
fun CashierScanScreen(
    viewModel: CashierViewModel,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var hasPermission by remember { mutableStateOf(context.hasCameraPermission()) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasPermission = it
    }
    // Kembali dari layar Pengaturan: periksa lagi izinnya.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { hasPermission = context.hasCameraPermission() }

    LaunchedEffect(Unit) {
        viewModel.onScannerOpened()
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        if (hasPermission) {
            ScannerContent(viewModel, state, onBack, onNext)
        } else {
            PermissionNeeded(
                onRequest = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                onOpenSettings = {
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)),
                    )
                },
                onBack = onBack,
            )
        }
    }
}

@Composable
private fun BoxScope.ScannerContent(
    viewModel: CashierViewModel,
    state: CashierUiState,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    var torchOn by remember { mutableStateOf(false) }
    var hasTorch by remember { mutableStateOf(false) }

    // Barcode yang sedang terlihat di kamera. Kamera membaca terus, tetapi barang baru masuk
    // keranjang setelah kasir menekan tombol. Dianggap hilang bila 0,7 detik tidak terbaca lagi.
    var detected by remember { mutableStateOf<String?>(null) }
    var detectionTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(detectionTick) {
        if (detectionTick > 0) {
            delay(DETECTION_HOLD_MS)
            detected = null
        }
    }
    val feedback = state.scanFeedback
    val hasCart = state.cart.items.isNotEmpty()

    // Bunyi dan getar tiap scan: bip untuk berhasil, getar untuk gagal; pesan hilang sendiri.
    val haptic = LocalHapticFeedback.current
    val tone = remember { runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 80) }.getOrNull() }
    DisposableEffect(tone) { onDispose { tone?.release() } }
    LaunchedEffect(feedback?.id) {
        val current = feedback ?: return@LaunchedEffect
        if (current.isError) {
            haptic.performHapticFeedback(HapticFeedbackType.Reject)
        } else {
            tone?.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
        }
        delay(FEEDBACK_VISIBLE_MS)
        viewModel.clearScanFeedback(current.id)
    }

    BarcodeCameraView(
        onBarcode = {
            detected = it
            detectionTick++
        },
        torchOn = torchOn,
        onTorchSupport = { hasTorch = it },
        modifier = Modifier.fillMaxSize(),
    )
    ScanFrameOverlay(locked = detected != null)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = LarisDimens.screenPadding, vertical = LarisDimens.sectionSpacing),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LarisDimens.sectionSpacing),
    ) {
        SquareIconButton(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, "Tutup pemindai", onBack)
        Column(Modifier.weight(1f)) {
            Text("Scan barang", style = MaterialTheme.typography.titleLarge, color = Color.White)
            Text(
                if (state.storeOpen) "Kamera tetap terbuka, scan terus" else "Toko tutup",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.75f),
            )
        }
        if (hasTorch) {
            SquareIconButton(
                if (torchOn) Icons.Outlined.FlashlightOn else Icons.Outlined.FlashlightOff,
                if (torchOn) "Matikan senter" else "Nyalakan senter",
                { torchOn = !torchOn },
            )
        }
    }

    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(horizontal = LarisDimens.screenPadding, vertical = LarisDimens.sectionSpacing),
        verticalArrangement = Arrangement.spacedBy(LarisDimens.sectionSpacing),
    ) {
        when {
            feedback != null -> FeedbackPill(feedback, Modifier.align(Alignment.CenterHorizontally))
            detected != null -> DetectedChip(detected.orEmpty(), Modifier.align(Alignment.CenterHorizontally))
        }
        if (hasCart) {
            CartBar(
                itemCount = state.cart.jumlahItem,
                productCount = state.cart.jumlahProduk,
                total = state.cart.total,
                onNext = onNext,
            )
        }
        PrimaryButton(
            text = if (detected != null) "Scan barcode ini" else "Arahkan ke barcode",
            onClick = { detected?.let(viewModel::onScanConfirmed) },
            enabled = detected != null && !state.cartBusy,
            leadingIcon = Icons.Outlined.QrCodeScanner,
        )
    }
}

@Composable
private fun FeedbackPill(feedback: ScanFeedback, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = if (feedback.isError) colors.dangerSoft else colors.sage,
        contentColor = if (feedback.isError) colors.danger else colors.onSage,
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                if (feedback.isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircleOutline,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Text(feedback.text, style = MaterialTheme.typography.labelMedium)
        }
    }
}

/** Menampilkan isi barcode yang sedang terbaca, agar kasir bisa mencocokkan dengan barangnya. */
@Composable
private fun DetectedChip(code: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = LarisTheme.colors.card,
        contentColor = LarisTheme.colors.ink,
    ) {
        Text(
            "Terbaca: $code",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}

/** Latar gelap dengan jendela bening di tengah sebagai petunjuk arah barcode. */
@Composable
private fun ScanFrameOverlay(locked: Boolean) {
    // Bingkai berwarna lime saat barcode terbaca, putih redup saat belum.
    val frameColor = if (locked) LarisTheme.colors.accent else Color.White.copy(alpha = 0.6f)
    Canvas(
        Modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
    ) {
        drawRect(Color.Black.copy(alpha = 0.5f))
        val width = size.width * 0.82f
        val height = width * 0.55f
        val topLeft = Offset((size.width - width) / 2f, size.height * 0.30f)
        val radius = CornerRadius(20.dp.toPx())
        drawRoundRect(Color.Transparent, topLeft, Size(width, height), radius, blendMode = BlendMode.Clear)
        drawRoundRect(frameColor, topLeft, Size(width, height), radius, style = Stroke(width = 3.dp.toPx()))
    }
}

@Composable
private fun PermissionNeeded(onRequest: () -> Unit, onOpenSettings: () -> Unit, onBack: () -> Unit) {
    val colors = LarisTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paper)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(LarisDimens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(LarisDimens.sectionSpacing, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(Icons.Outlined.PhotoCamera, null, Modifier.size(48.dp), tint = colors.ink2)
        Text("Izin kamera diperlukan", style = MaterialTheme.typography.titleLarge, color = colors.ink)
        Text(
            "Kamera dipakai hanya untuk membaca barcode barang. Anda juga bisa mengetik barcode di kolom cari.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.ink2,
            textAlign = TextAlign.Center,
        )
        PrimaryButton("Izinkan kamera", onRequest)
        GhostButton("Buka pengaturan", onOpenSettings)
        GhostButton("Kembali", onBack, modifier = Modifier.alpha(0.9f))
    }
}

private fun android.content.Context.hasCameraPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
