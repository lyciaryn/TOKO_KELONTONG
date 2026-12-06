package com.example.toko_kelontong.ui.toko

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import com.example.toko_kelontong.data.model.PickedImage
import com.google.mlkit.common.MlKitException
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.max
import kotlin.math.min

sealed interface HasilBacaGambar {
    /** [gambar] = potongan kotak kode QR saja (PNG), siap diunggah dan ditampilkan di kasir. */
    data class Terbaca(val gambar: PickedImage, val payload: String) : HasilBacaGambar
    data class Gagal(val alasan: String) : HasilBacaGambar
}

/**
 * Baca kode QR dari foto atau poster QRIS yang dipilih dari galeri, lalu potong bagian QR-nya.
 * Poster dari bank biasanya penuh logo dan tulisan; yang perlu tampil di kasir cukup kodenya.
 *
 * Memakai ML Kit (lewat Play services). Library Code Scanner yang dipakai untuk scan barcode
 * produk hanya bisa lewat kamera, tidak bisa membaca gambar yang sudah ada.
 */
suspend fun bacaQrisDariGambar(context: Context, uri: Uri): HasilBacaGambar {
    val foto = withContext(Dispatchers.IO) { muatFoto(context, uri) }
        ?: return HasilBacaGambar.Gagal("Gambar tidak dapat dibuka. Pilih foto JPG atau PNG.")

    val kode = try {
        cariKodeQr(foto)
    } catch (e: MlKitException) {
        return HasilBacaGambar.Gagal(
            if (e.errorCode == MlKitException.UNAVAILABLE) {
                "Pembaca QR sedang disiapkan oleh Google Play. Tunggu sebentar lalu coba lagi."
            } else {
                "Gagal membaca gambar: ${e.message}"
            },
        )
    } ?: return HasilBacaGambar.Gagal("Kode QR tidak ditemukan. Pakai foto yang lebih jelas dan tidak terpotong.")

    val payload = kode.rawValue
        ?: return HasilBacaGambar.Gagal("Kode QR tidak terbaca. Coba foto yang lebih jelas.")
    val kotak = kode.boundingBox
        ?: return HasilBacaGambar.Gagal("Posisi kode QR tidak terbaca. Coba foto yang lebih jelas.")

    val png = withContext(Dispatchers.Default) { potongPersegi(foto, kotak.left, kotak.top, kotak.right, kotak.bottom) }
    return HasilBacaGambar.Terbaca(PickedImage(png, "image/png", "qris.png"), payload)
}

/** Kalau di gambar ada beberapa QR, utamakan yang isinya QR pembayaran (diawali 000201). */
private suspend fun cariKodeQr(foto: Bitmap): Barcode? {
    val pembaca = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build(),
    )
    return try {
        val hasil = suspendCancellableCoroutine { lanjut ->
            pembaca.process(InputImage.fromBitmap(foto, 0))
                .addOnSuccessListener { lanjut.resume(it) }
                .addOnFailureListener { lanjut.resumeWithException(it) }
        }
        hasil.firstOrNull { it.rawValue?.startsWith("000201") == true } ?: hasil.firstOrNull()
    } finally {
        pembaca.close()
    }
}

/** Buka foto dengan ukuran sisi terpanjang sekitar 2000 px (foto kamera bisa 4000+ px) dan tegakkan sesuai EXIF. */
private fun muatFoto(context: Context, uri: Uri): Bitmap? {
    val resolver = context.contentResolver
    val ukuran = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    // Dengan inJustDecodeBounds, decodeStream selalu mengembalikan null; yang diisi hanya outWidth/outHeight.
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, ukuran) }
    if (ukuran.outWidth <= 0 || ukuran.outHeight <= 0) return null

    var skala = 1
    while (max(ukuran.outWidth, ukuran.outHeight) / (skala * 2) >= 2000) skala *= 2
    val foto = resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = skala })
    } ?: return null

    val putar = resolver.openInputStream(uri)?.use {
        when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
    } ?: 0f
    if (putar == 0f) return foto
    return Bitmap.createBitmap(foto, 0, 0, foto.width, foto.height, Matrix().apply { postRotate(putar) }, true)
}

/** Potong kotak QR plus sedikit ruang kosong (quiet zone) supaya tetap mudah di-scan pembeli. */
private fun potongPersegi(foto: Bitmap, kiri: Int, atas: Int, kanan: Int, bawah: Int): ByteArray {
    val sisi = max(kanan - kiri, bawah - atas)
    val jarak = (sisi * 0.08f).toInt()
    val ukuran = min(sisi + jarak * 2, min(foto.width, foto.height))
    val x = (kiri - jarak).coerceIn(0, foto.width - ukuran)
    val y = (atas - jarak).coerceIn(0, foto.height - ukuran)

    var potongan = Bitmap.createBitmap(foto, x, y, ukuran, ukuran)
    if (ukuran > 800) potongan = Bitmap.createScaledBitmap(potongan, 800, 800, true)

    return ByteArrayOutputStream().use { keluar ->
        potongan.compress(Bitmap.CompressFormat.PNG, 100, keluar)
        keluar.toByteArray()
    }
}
