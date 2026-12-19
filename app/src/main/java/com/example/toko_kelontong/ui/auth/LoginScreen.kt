package com.example.toko_kelontong.ui.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.BuildConfig
import com.example.toko_kelontong.data.model.Pengguna
import com.example.toko_kelontong.ui.components.Banner
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.splash.LocalLogoLogin
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.LocalDarkTheme
import com.example.toko_kelontong.ui.theme.softShadow
import com.example.toko_kelontong.ui.warung.TandaLaris

/**
 * Layar Masuk tema "Jumbo": bagian atas papan nama warung (tenda, bendera, logo, judul besar),
 * lalu kartu form yang mengisi sisa layar. Kartu bergetar kalau login gagal.
 */
@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onSuccess: (Pengguna?) -> Unit,
    onGoToRegister: () -> Unit,
    alasanKeluar: String? = null,
    pesanKeluar: String? = null,
    onGantiTema: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val masuk = {
        focusManager.clearFocus()
        viewModel.login(email, password)
    }

    LaunchedEffect(state.success) { if (state.success) onSuccess(state.pengguna) }

    // Getaran kartu: geser kiri-kanan makin kecil setiap kali ada pesan error baru.
    val getar = remember { Animatable(0f) }
    val density = LocalDensity.current.density
    LaunchedEffect(state.errorMessage) {
        if (state.errorMessage == null) return@LaunchedEffect
        for (dp in listOf(-12f, 10f, -7f, 5f, -2f, 0f)) getar.animateTo(dp * density, tween(55))
    }

    // Kartu minimal mengisi sisa layar di bawah hero; kalau isinya lebih panjang, layar bisa digulir.
    var tinggiHero by remember { mutableIntStateOf(0) }
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(LarisTheme.colors.paper),
    ) {
        val sisaLayar = maxHeight - with(LocalDensity.current) { tinggiHero.toDp() }
        Column(
            Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState()),
        ) {
            HeroMasuk(onGantiTema, Modifier.onSizeChanged { tinggiHero = it.height })
            KartuForm(
                Modifier
                    .heightIn(min = sisaLayar)
                    .graphicsLayer { translationX = getar.value },
            ) {
                // Error dari percobaan login paling penting, lalu alasan sesi berakhir paksa,
                // lalu pesan ramah setelah logout biasa (pita hijau).
                when {
                    state.errorMessage != null -> Banner(state.errorMessage!!, isError = true)
                    alasanKeluar != null -> Banner(alasanKeluar, isError = true)
                    pesanKeluar != null && !state.isLoading -> Banner(pesanKeluar, isError = false)
                }
                KolomKotak(
                    label = "Email",
                    value = email,
                    onValueChange = { email = it },
                    placeholder = "nama@toko.id",
                    error = state.emailError,
                    keyboardType = KeyboardType.Email,
                    onIme = { focusManager.moveFocus(FocusDirection.Down) },
                )
                KolomKotak(
                    label = "Password",
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "Minimal 8 karakter",
                    error = state.passwordError,
                    keyboardType = KeyboardType.Password,
                    isPassword = true,
                    imeAction = ImeAction.Done,
                    onIme = masuk,
                )
                TombolJumbo(
                    teks = if (state.isLoading) "Memproses..." else "Masuk",
                    onClick = masuk,
                    enabled = !state.isLoading,
                    ikon = if (state.isLoading) null else LarisIcons.ChevR,
                )
                // Tombol isi cepat hanya untuk build debug (demo/presentasi), tidak ikut ke aplikasi rilis.
                if (BuildConfig.DEBUG) {
                    AkunDemo(onPilih = { e, p -> email = e; password = p })
                }
                Spacer(Modifier.weight(1f))
                TautanBawah("Belum punya toko? ", "Daftar sekarang", onGoToRegister)
            }
        }
    }
}

@Composable
private fun HeroMasuk(onGantiTema: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth()) {
        TendaAtas()
        Column(
            Modifier.padding(start = 22.dp, end = 22.dp, top = 136.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LogoLaris(Modifier.weight(1f))
                // Matahari di tema gelap, bulan di tema terang.
                SquareIconButton(
                    icon = if (LocalDarkTheme.current) LarisIcons.Sun else LarisIcons.Moon,
                    contentDescription = "Ganti tema",
                    onClick = onGantiTema,
                )
            }
            JudulJumbo("Selamat\ndatang\nlagi.")
        }
    }
}

/**
 * Logo 48dp + "laris". Posisinya dilaporkan ke splash (tujuan logo splash terbang),
 * dan logo ini disembunyikan selama logo splash belum mendarat supaya tidak dobel.
 */
@Composable
private fun LogoLaris(modifier: Modifier = Modifier) {
    val logoLogin = LocalLogoLogin.current
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TandaLaris(
            ukuran = 48.dp,
            modifier = Modifier
                .onGloballyPositioned { logoLogin?.posisi = it.boundsInRoot() }
                .alpha(if (logoLogin?.sembunyi == true) 0f else 1f),
        )
        Text(
            "laris",
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 26.sp, fontWeight = FontWeight.Black),
            color = LarisTheme.colors.ink,
        )
    }
}

/** Kartu besar bersudut atas 34dp dengan bayangan lembut ke atas, mengisi sisa layar. */
@Composable
private fun KartuForm(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = LarisTheme.colors
    val bentuk = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)
    Column(
        modifier
            .fillMaxWidth()
            .dropShadow(
                shape = bentuk,
                shadow = Shadow(
                    radius = 28.dp,
                    offset = DpOffset(0.dp, (-6).dp),
                    color = Color.Black.copy(alpha = (0.06f * colors.shadowStrength).coerceAtMost(1f)),
                ),
            )
            .background(colors.card, bentuk)
            .navigationBarsPadding()
            .padding(start = 22.dp, end = 22.dp, top = 26.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        content()
    }
}

/** Isi cepat akun seeder supaya demo tidak perlu mengetik. Hanya tampil di build debug. */
@Composable
private fun AkunDemo(onPilih: (email: String, password: String) -> Unit) {
    val colors = LarisTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("ISI CEPAT AKUN DEMO", style = MaterialTheme.typography.labelSmall, color = colors.ink3)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KartuDemo("Pemilik", "pemilik@toko.test", Modifier.weight(1f)) { onPilih("pemilik@toko.test", "password") }
            KartuDemo("Kasir", "kasir@toko.test", Modifier.weight(1f)) { onPilih("kasir@toko.test", "password") }
        }
    }
}

@Composable
private fun KartuDemo(peran: String, email: String, modifier: Modifier, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    Surface(
        onClick = onClick,
        modifier = modifier.softShadow(MaterialTheme.shapes.medium),
        shape = MaterialTheme.shapes.medium,
        color = colors.paper,
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(Modifier.size(7.dp), shape = MaterialTheme.shapes.extraSmall, color = colors.accent) {}
                Text(peran, style = MaterialTheme.typography.titleMedium, color = colors.ink)
            }
            Text(email, style = MaterialTheme.typography.bodySmall, color = colors.ink3)
        }
    }
}
