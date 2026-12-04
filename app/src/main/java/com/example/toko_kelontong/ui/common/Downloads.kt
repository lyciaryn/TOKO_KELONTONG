package com.example.toko_kelontong.ui.common

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File

fun Context.saveToDownloads(name: String, mimeType: String, bytes: ByteArray): String {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
        val folder = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: error("Penyimpanan tidak tersedia")
        File(folder, name).writeBytes(bytes)
        return "folder Download aplikasi"
    }
    val values = ContentValues().apply {
        put(MediaStore.Downloads.DISPLAY_NAME, name)
        put(MediaStore.Downloads.MIME_TYPE, mimeType)
    }
    val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
        ?: error("Tidak bisa membuat berkas")
    contentResolver.openOutputStream(uri)?.use { it.write(bytes) } ?: error("Tidak bisa menulis berkas")
    return "folder Download ponsel"
}

fun mimeTypeOf(extension: String): String = when (extension) {
    "csv" -> "text/csv"
    else -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
}
