package com.example.toko_kelontong.ui.cashier

import android.util.Log
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

private const val TAG = "BarcodeCameraView"

/**
 * Pratinjau kamera belakang yang terus membaca barcode (CameraX + ML Kit, model ikut di APK).
 * Kamera tetap menyala selama composable ini tampil dan dilepas otomatis saat layar ditutup.
 *
 * @param onBarcode dipanggil di main thread setiap kali ada barcode terbaca (terus-menerus selama
 *   barcode terlihat). Pemanggil hanya memakainya sebagai "barcode yang sedang terlihat";
 *   barang masuk keranjang saat kasir menekan tombol.
 * @param torchOn nyala/matinya senter.
 * @param onTorchSupport memberi tahu apakah perangkat punya senter.
 */
@Composable
fun BarcodeCameraView(
    onBarcode: (String) -> Unit,
    torchOn: Boolean,
    onTorchSupport: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnBarcode by rememberUpdatedState(onBarcode)
    val currentOnTorchSupport by rememberUpdatedState(onTorchSupport)
    var camera by remember { mutableStateOf<Camera?>(null) }
    val previewView = remember {
        PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
    }

    DisposableEffect(lifecycleOwner) {
        val analysisExecutor = Executors.newSingleThreadExecutor()
        val scanner = BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                // Format umum barang kelontong (EAN-13 paling sering).
                .setBarcodeFormats(
                    Barcode.FORMAT_EAN_13,
                    Barcode.FORMAT_EAN_8,
                    Barcode.FORMAT_UPC_A,
                    Barcode.FORMAT_UPC_E,
                    Barcode.FORMAT_CODE_128,
                )
                .build(),
        )
        val providerFuture = ProcessCameraProvider.getInstance(context)
        var provider: ProcessCameraProvider? = null

        providerFuture.addListener(
            {
                try {
                    val cameraProvider = providerFuture.get().also { provider = it }
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val analysis = ImageAnalysis.Builder()
                        // Frame yang menumpuk dibuang: hanya frame terbaru yang dianalisis.
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also { it.setAnalyzer(analysisExecutor) { proxy -> analyze(proxy, scanner) { code -> currentOnBarcode(code) } } }

                    cameraProvider.unbindAll()
                    val bound = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        analysis,
                    )
                    camera = bound
                    currentOnTorchSupport(bound.cameraInfo.hasFlashUnit())
                } catch (e: Exception) {
                    // Mis. perangkat tanpa kamera belakang atau kamera sedang dipakai aplikasi lain.
                    Log.e(TAG, "Kamera tidak bisa dibuka", e)
                }
            },
            ContextCompat.getMainExecutor(context),
        )

        onDispose {
            camera = null
            provider?.unbindAll()
            scanner.close()
            analysisExecutor.shutdown()
        }
    }

    LaunchedEffect(torchOn, camera) {
        camera?.cameraControl?.enableTorch(torchOn)
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}

@OptIn(ExperimentalGetImage::class)
private fun analyze(proxy: ImageProxy, scanner: BarcodeScanner, onFound: (String) -> Unit) {
    val media = proxy.image
    if (media == null) {
        proxy.close()
        return
    }
    val input = InputImage.fromMediaImage(media, proxy.imageInfo.rotationDegrees)
    scanner.process(input)
        .addOnSuccessListener { barcodes ->
            barcodes.firstNotNullOfOrNull { b -> b.rawValue?.let { samakanBarcode(b.format, it) } }?.let(onFound)
        }
        // Frame wajib ditutup, kalau tidak kamera berhenti mengirim frame baru.
        .addOnCompleteListener { proxy.close() }
}

/**
 * EAN-13 yang diawali 0 dibaca ML Kit sebagai UPC-A 12 digit (0 di depan hilang).
 * Barcode produk disimpan 13 digit, jadi tambahkan lagi 0-nya supaya bisa dicari.
 */
internal fun samakanBarcode(format: Int, nilai: String): String =
    if (format == Barcode.FORMAT_UPC_A && nilai.length == 12 && nilai.all { it.isDigit() }) "0$nilai" else nilai
