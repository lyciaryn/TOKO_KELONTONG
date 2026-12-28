package com.example.toko_kelontong.ui.common

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.toko_kelontong.data.model.PickedImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream

sealed interface ImagePickResult {
    data class Picked(val image: PickedImage) : ImagePickResult
    data class Rejected(val reason: String) : ImagePickResult
}

@Composable
fun rememberImagePicker(onResult: (ImagePickResult) -> Unit): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                // Foto bisa sudah dihapus atau belum terunduh dari cloud; membukanya melempar exception.
                val hasil = withContext(Dispatchers.IO) { runCatching { context.readImage(uri) } }
                onResult(hasil.getOrDefault(ImagePickResult.Rejected("Foto tidak dapat dibaca")))
            }
        }
    }
    return { launcher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }
}

private fun Context.readImage(uri: Uri): ImagePickResult {
    val mimeType = contentResolver.getType(uri)
    val extension = PickedImage.ACCEPTED_TYPES[mimeType]
        ?: return ImagePickResult.Rejected("Foto harus berformat JPG atau PNG")
    val bytes = contentResolver.openInputStream(uri)?.use { it.readUpTo(PickedImage.MAX_BYTES + 1) }
        ?: return ImagePickResult.Rejected("Foto tidak dapat dibaca")
    if (bytes.size > PickedImage.MAX_BYTES) {
        return ImagePickResult.Rejected("Ukuran foto lebih dari 2 MB, batasnya 2 MB")
    }
    return ImagePickResult.Picked(PickedImage(bytes, mimeType.orEmpty(), "foto.$extension"))
}

private fun InputStream.readUpTo(limit: Int): ByteArray {
    val buffer = ByteArray(limit)
    var total = 0
    while (total < limit) {
        val read = read(buffer, total, limit - total)
        if (read < 0) break
        total += read
    }
    return buffer.copyOf(total)
}
