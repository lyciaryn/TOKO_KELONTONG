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

/**
 * [foto] = gambar asli yang sudah dibuka (null kalau gambarnya sendiri tidak bisa dibuka).
 * Disimpan supaya pemilik bisa mengatur potongan secara manual.
 */
sealed interface HasilBacaGambar {
    val foto: Bitmap?

    /** [gambar] = potongan kotak kode QR saja (PNG), siap diunggah dan ditampilkan di kasir. */
    data class Terbaca(val gambar: PickedImage, val payload: String, override val foto: Bitmap?, val manual: Boolean = false) : HasilBacaGambar
    data class Gagal(val alasan: String, override val foto: Bitmap? = null, val manual: Boolean = false) : HasilBacaGambar
}

/** Kotak potong persegi dalam piksel gambar asli. */
data class KotakPotong(val x: Float, val y: Float, val sisi: Float) {
    companion object {
        /** Kotak awal: 60% sisi terpendek, di tengah gambar (seperti prototype). */
        fun tengah(lebar: Int, tinggi: Int): KotakPotong {
            val sisi = min(lebar, tinggi) * 0.6f
            return KotakPotong((lebar - sisi) / 2, (tinggi - sisi) / 2, sisi)
        }
    }

    /** Geser sejauh [dx],[dy] tanpa keluar dari gambar. */
    fun geser(dx: Float, dy: Float, lebar: Int, tinggi: Int) =
        copy(x = (x + dx).coerceIn(0f, lebar - sisi), y = (y + dy).coerceIn(0f, tinggi - sisi))

    /** Perbesar/perkecil dari sudut kanan bawah; minimal 40 px dan tidak melewati tepi gambar. */
    fun ubahUkuran(delta: Float, lebar: Int, tinggi: Int) =
        copy(sisi = (sisi + delta).coerceIn(min(40f, min(lebar - x, tinggi - y)), min(lebar - x, tinggi - y)))
}

/**
 * Baca kode QR dari foto atau poster QRIS yang dipilih dari galeri, lalu potong bagian QR-nya.
 * Poster dari bank biasanya penuh logo dan tulisan; yang perlu tampil di kasir cukup kodenya.
 *
 * Memakai ML Kit (lewat Play services). Library Code Scanner yang dipakai untuk scan barcode
 * produk hanya bisa lewat kamera, tidak bisa membaca gambar yang sudah ada.
 */
suspend fun bacaQrisDariGambar(context: Context, uri: Uri): HasilBacaGambar {
    val foto = withContext(Dispatchers.IO) { runCatching { muatFoto(context, uri) }.getOrNull() }
        ?: return HasilBacaGambar.Gagal("Gambar tidak dapat dibuka. Pilih foto JPG atau PNG.")

    val kode = try {
        cariKodeQr(foto)
    } catch (e: MlKitException) {
        return HasilBacaGambar.Gagal(pesanMlKit(e), foto)
    } ?: return HasilBacaGambar.Gagal("Kode QR tidak terdeteksi otomatis. Gambar mungkin buram atau terpotong. Atur potongan secara manual.", foto)

    val payload = kode.rawValue
        ?: return HasilBacaGambar.Gagal("Kode QR tidak terbaca. Coba foto yang lebih jelas atau atur potongan manual.", foto)
    val kotak = kode.boundingBox
        ?: return HasilBacaGambar.Gagal("Posisi kode QR tidak terbaca. Atur potongan secara manual.", foto)

    val png = withContext(Dispatchers.Default) { potongPersegi(foto, kotak.left, kotak.top, kotak.right, kotak.bottom) }
    return HasilBacaGambar.Terbaca(PickedImage(png, "image/png", "qris.png"), payload, foto)
}

/**
 * "Atur potongan manual": potong [kotak] dari [foto] apa adanya, lalu baca lagi kode QR di potongan itu.
 * Potongan kecil diperbesar dulu supaya modul QR-nya cukup besar untuk dibaca.
 */
suspend fun bacaQrisDariPotongan(foto: Bitmap, kotak: KotakPotong): HasilBacaGambar {
    val sisi = kotak.sisi.toInt().coerceAtLeast(1)
    val x = kotak.x.toInt().coerceIn(0, foto.width - sisi)
    val y = kotak.y.toInt().coerceIn(0, foto.height - sisi)
    val potongan = withContext(Dispatchers.Default) {
        val p = Bitmap.createBitmap(foto, x, y, sisi, sisi)
        if (sisi < 800) Bitmap.createScaledBitmap(p, 800, 800, true) else p
    }
    val kode = try {
        cariKodeQr(potongan)
    } catch (e: MlKitException) {
        return HasilBacaGambar.Gagal(pesanMlKit(e), foto, manual = true)
    }
    val payload = kode?.rawValue
        ?: return HasilBacaGambar.Gagal(
            "Hasil potongan belum bisa dibaca sebagai QR. Coba perbesar kotak sampai seluruh kode masuk.",
            foto,
            manual = true,
        )
    val png = withContext(Dispatchers.Default) { keDalamPng(if (potongan.width > 800) Bitmap.createScaledBitmap(potongan, 800, 800, true) else potongan) }
    return HasilBacaGambar.Terbaca(PickedImage(png, "image/png", "qris.png"), payload, foto, manual = true)
}

private fun pesanMlKit(e: MlKitException) =
    if (e.errorCode == MlKitException.UNAVAILABLE) {
        "Pembaca QR sedang disiapkan oleh Google Play. Tunggu sebentar lalu coba lagi."
    } else {
        "Gagal membaca gambar: ${e.message}"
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
    return keDalamPng(potongan)
}

private fun keDalamPng(potongan: Bitmap): ByteArray =
    ByteArrayOutputStream().use { keluar ->
        potongan.compress(Bitmap.CompressFormat.PNG, 100, keluar)
        keluar.toByteArray()
    }
