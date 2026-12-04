package com.example.toko_kelontong.data.model

class PickedImage(
    val bytes: ByteArray,
    val mimeType: String,
    val fileName: String,
) {
    companion object {
        const val MAX_BYTES = 2 * 1024 * 1024
        val ACCEPTED_TYPES = mapOf("image/jpeg" to "jpg", "image/png" to "png")
    }
}
