package com.example.toko_kelontong.ui.common

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * true bila pengguna mematikan animasi di pengaturan sistem
 * (Aksesibilitas > Hapus animasi, atau skala durasi animator = 0).
 * Animasi hiasan (miring, pegas, terbang) dilewati supaya layar langsung ke keadaan akhir.
 */
@Composable
fun rememberKurangiGerak(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}
