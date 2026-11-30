package com.example.toko_kelontong.ui.common

import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.toko_kelontong.BuildConfig

/**
 * Android 17 (API 37) ke atas melarang aplikasi mengakses jaringan lokal (mis. 10.0.2.2,
 * laptop yang menjalankan API Laravel) tanpa izin ACCESS_LOCAL_NETWORK. Izin ini harus
 * disetujui pengguna, jadi kita tampilkan dialog izin bawaan Android saat aplikasi dibuka.
 *
 * Hanya diminta di build debug, karena server produksi nanti berada di internet, bukan di jaringan lokal.
 */
@Composable
fun MintaIzinJaringanLokal() {
    if (!BuildConfig.DEBUG || Build.VERSION.SDK_INT < API_ANDROID_17) return

    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    LaunchedEffect(Unit) {
        val sudahDiizinkan = ContextCompat.checkSelfPermission(context, IZIN_JARINGAN_LOKAL) ==
            PackageManager.PERMISSION_GRANTED
        if (!sudahDiizinkan) launcher.launch(IZIN_JARINGAN_LOKAL)
    }
}

private const val API_ANDROID_17 = 37
private const val IZIN_JARINGAN_LOKAL = "android.permission.ACCESS_LOCAL_NETWORK"
