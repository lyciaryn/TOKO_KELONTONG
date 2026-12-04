package com.example.toko_kelontong.ui.cashier

import android.content.Context
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

/**
 * Membuka pemindai barcode bawaan Google (Google Code Scanner / ML Kit).
 * Tidak memerlukan izin kamera karena kameranya dibuka oleh Google Play Services,
 * bukan oleh aplikasi ini. Konsekuensinya HP harus punya Google Play Services.
 *
 * @param onResult dipanggil dengan isi barcode yang terbaca.
 * @param onError dipanggil dengan pesan siap tampil bila pemindai tidak bisa dipakai.
 *                Dibatalkan oleh pengguna (tombol kembali) bukan error.
 */
fun scanBarcode(
    context: Context,
    onResult: (String) -> Unit,
    onError: (String) -> Unit,
) {
    val options = GmsBarcodeScannerOptions.Builder()
        // Format yang umum untuk barang kelontong (EAN-13 paling sering).
        .setBarcodeFormats(
            Barcode.FORMAT_EAN_13,
            Barcode.FORMAT_EAN_8,
            Barcode.FORMAT_UPC_A,
            Barcode.FORMAT_UPC_E,
            Barcode.FORMAT_CODE_128,
        )
        .enableAutoZoom()
        .build()

    GmsBarcodeScanning.getClient(context, options)
        .startScan()
        .addOnSuccessListener { barcode ->
            barcode.rawValue?.let(onResult)
                ?: onError("Barcode terbaca tetapi isinya kosong.")
        }
        .addOnFailureListener {
            onError("Pemindai tidak bisa dibuka. Ketik barcode di kolom cari lalu tekan cari.")
        }
    // Pengguna menutup pemindai tanpa memindai: tidak ada yang perlu dilakukan.
}
