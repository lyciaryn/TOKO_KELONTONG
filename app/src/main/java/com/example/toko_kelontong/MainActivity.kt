package com.example.toko_kelontong

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.local.ThemeMode
import com.example.toko_kelontong.ui.TokoApp
import com.example.toko_kelontong.ui.theme.TokoKelontongTheme

class MainActivity : ComponentActivity() {

    /** true setelah splash sistem benar-benar hilang; animasi LarisSplash baru dimulai sesudahnya. */
    private val splashSistemHilang = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        // Splash sistem dipasang sebelum super.onCreate dan bertahan hanya sampai
        // sesi login dan pilihan tema terbaca; sesudah itu animasi LarisSplash mengambil alih.
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as TokoApplication).container
        var sesiTerbaca = false
        splash.setKeepOnScreenCondition {
            !sesiTerbaca || container.themeManager.modeTersimpan.value == null
        }
        // Frame pertama LarisSplash sama persis dengan splash sistem, jadi splash sistem langsung dilepas.
        splash.setOnExitAnimationListener {
            it.remove()
            splashSistemHilang.value = true
        }

        setContent {
            val themeMode by container.themeManager.modeTersimpan.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode ?: ThemeMode.System) {
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
                ThemeMode.System -> isSystemInDarkTheme()
            }
            // Tenda warung (splash, Login, Daftar) berwarna terang, jadi ikon status bar dibuat gelap
            // selama tenda terlihat, juga di tema gelap.
            var tendaTerlihat by remember { mutableStateOf(false) }

            DisposableEffect(darkTheme, tendaTerlihat) {
                val statusBar = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme && !tendaTerlihat }
                val navigationBar = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme }
                enableEdgeToEdge(statusBarStyle = statusBar, navigationBarStyle = navigationBar)
                onDispose {}
            }

            TokoKelontongTheme(darkTheme = darkTheme) {
                TokoApp(
                    container = container,
                    onSesiTerbaca = { sesiTerbaca = true },
                    splashSistemHilang = { splashSistemHilang.value },
                    onTendaTerlihat = { tendaTerlihat = it },
                )
            }
        }
    }
}
