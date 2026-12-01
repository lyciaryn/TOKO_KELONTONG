package com.example.toko_kelontong.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.BuildConfig
import com.example.toko_kelontong.data.model.Pengguna
import com.example.toko_kelontong.ui.common.Validators
import com.example.toko_kelontong.ui.components.Banner
import com.example.toko_kelontong.ui.components.InfoBox
import com.example.toko_kelontong.ui.components.LarisTextField
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.ScreenScrollColumn
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.LocalDarkTheme
import com.example.toko_kelontong.ui.theme.softShadow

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

    LaunchedEffect(state.success) { if (state.success) onSuccess(state.pengguna) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(LarisDimens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LogoLaris(Modifier.weight(1f))
            // Tombol tema seperti prototype: matahari di tema gelap, bulan di tema terang.
            SquareIconButton(
                icon = if (LocalDarkTheme.current) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription = "Ganti tema",
                onClick = onGantiTema,
            )
        }
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Judul()
            Text(
                "Masuk untuk mencatat penjualan dan memantau stok toko Anda.",
                style = MaterialTheme.typography.bodyLarge,
                color = LarisTheme.colors.ink2,
            )
        }

        // Error dari percobaan login paling penting, lalu alasan sesi berakhir paksa,
        // lalu pesan ramah setelah logout biasa (pita hijau).
        when {
            state.errorMessage != null -> Banner(state.errorMessage!!, isError = true)
            alasanKeluar != null -> Banner(alasanKeluar, isError = true)
            pesanKeluar != null && !state.isLoading -> Banner(pesanKeluar, isError = false)
        }

        LarisTextField(
            label = "Email",
            value = email,
            onValueChange = { email = it },
            placeholder = "nama@toko.id",
            error = state.emailError,
            keyboardType = KeyboardType.Email,
        )
        LarisTextField(
            label = "Password",
            value = password,
            onValueChange = { password = it },
            placeholder = "Minimal 8 karakter",
            error = state.passwordError,
            keyboardType = KeyboardType.Password,
            isPassword = true,
        )
        PrimaryButton(
            text = if (state.isLoading) "Memproses..." else "Masuk",
            onClick = { viewModel.login(email, password) },
            enabled = !state.isLoading,
            trailingIcon = if (state.isLoading) null else Icons.AutoMirrored.Outlined.KeyboardArrowRight,
        )

        // Tombol isi cepat hanya untuk build debug (demo/presentasi), tidak ikut ke aplikasi rilis.
        if (BuildConfig.DEBUG) {
            AkunDemo(onPilih = { e, p -> email = e; password = p })
        }

        TautanBawah("Belum punya akun toko? ", "Daftar sekarang", onGoToRegister)
    }
}

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onSuccess: (Pengguna?) -> Unit,
    onBackToLogin: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var nama by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var konfirmasi by rememberSaveable { mutableStateOf("") }
    var setuju by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.success) { if (state.success) onSuccess(state.pengguna) }

    ScreenLayout(
        title = "Daftar akun pemilik",
        subtitle = "Buat toko baru di Laris",
        onBack = onBackToLogin,
        modifier = Modifier.safeDrawingPadding().imePadding(),
    ) {
        ScreenScrollColumn(Modifier.weight(1f)) {
            InfoBox(
                buildAnnotatedString {
                    append("Registrasi ini membuat akun ")
                    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append("Pemilik") }
                    append(". Akun kasir nanti dibuat oleh pemilik dari menu Kelola kasir.")
                }
            )
            state.errorMessage?.let { Banner(it, isError = true) }
            LarisTextField("Nama lengkap", nama, { nama = it }, placeholder = "mis. Fathin", error = state.namaError)
            LarisTextField(
                "Email", email, { email = it }, placeholder = "nama@toko.id",
                error = state.emailError, keyboardType = KeyboardType.Email,
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LarisTextField(
                    "Password", password, { password = it }, placeholder = "Minimal 8 karakter dan 1 angka",
                    error = state.passwordError, keyboardType = KeyboardType.Password, isPassword = true,
                )
                MeterKekuatan(Validators.kekuatanPassword(password))
            }
            LarisTextField(
                "Ulangi password", konfirmasi, { konfirmasi = it }, placeholder = "Ketik ulang password",
                error = state.konfirmasiError, keyboardType = KeyboardType.Password, isPassword = true,
            )
            Persetujuan(setuju, { setuju = it }, state.setujuError)
        }
        // Tombol menempel di bawah seperti ".footer" di prototype.
        Column(
            Modifier.padding(start = LarisDimens.screenPadding, end = LarisDimens.screenPadding, top = 12.dp, bottom = 10.dp),
        ) {
            PrimaryButton(
                text = if (state.isLoading) "Memproses..." else "Buat akun",
                onClick = { viewModel.register(nama, email, password, konfirmasi, setuju) },
                enabled = !state.isLoading,
            )
            TautanBawah("Sudah punya akun? ", "Masuk", onBackToLogin)
        }
    }
}

// ---------- Bagian-bagian kecil layar auth ----------

@Composable
private fun LogoLaris(modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            modifier = Modifier.size(46.dp),
            shape = MaterialTheme.shapes.medium,
            color = colors.primary,
            contentColor = colors.paper,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Storefront, contentDescription = null)
            }
        }
        Text("laris", style = MaterialTheme.typography.titleLarge, color = colors.ink)
    }
}

/** "Toko rapi, jualan laris." dengan baris kedua diberi stabilo hijau-lime. */
@Composable
private fun Judul() {
    val colors = LarisTheme.colors
    Text(
        buildAnnotatedString {
            append("Toko rapi,\n")
            withStyle(SpanStyle(background = colors.accent, color = colors.onAccent)) {
                append(" jualan laris. ")
            }
        },
        style = MaterialTheme.typography.headlineLarge.copy(lineHeight = MaterialTheme.typography.headlineLarge.fontSize * 1.35),
        color = colors.ink,
    )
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
        color = colors.card,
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

@Composable
private fun TautanBawah(teks: String, tautan: String, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = colors.ink2)) { append(teks) }
            withStyle(
                SpanStyle(color = colors.ink, fontWeight = FontWeight.ExtraBold, textDecoration = TextDecoration.Underline),
            ) { append(tautan) }
        },
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
    )
}

/** 4 batang yang terisi sesuai skor kekuatan password, plus labelnya di kanan. */
@Composable
private fun MeterKekuatan(skor: Int) {
    val colors = LarisTheme.colors
    val warna = when (skor) {
        1 -> colors.danger
        2 -> colors.accent
        3, 4 -> colors.onSage
        else -> colors.track
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(4) { i ->
            Surface(
                modifier = Modifier.weight(1f).height(5.dp),
                shape = MaterialTheme.shapes.extraSmall,
                color = if (i < skor) warna else colors.track,
            ) {}
        }
        Text(
            Validators.labelKekuatan(skor),
            style = MaterialTheme.typography.labelMedium,
            color = colors.ink3,
            modifier = Modifier.padding(start = 6.dp),
        )
    }
}

@Composable
private fun Persetujuan(setuju: Boolean, onUbah: (Boolean) -> Unit, error: String?) {
    val colors = LarisTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .toggleable(value = setuju, role = Role.Checkbox, onValueChange = onUbah),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Kotak centang 22dp bergaya prototype: putih bergaris, jadi gelap dengan centang lime.
            Surface(
                modifier = Modifier.size(22.dp),
                shape = RoundedCornerShape(7.dp),
                color = if (setuju) colors.primary else colors.card,
                contentColor = colors.primaryIcon,
                border = if (setuju) null else BorderStroke(if (error != null) 2.dp else 1.5.dp, if (error != null) colors.danger else colors.line),
            ) {
                if (setuju) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                    }
                }
            }
            Text(
                "Saya setuju data toko disimpan di server Laris untuk keperluan pencatatan.",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp, lineHeight = 19.sp),
                color = colors.ink2,
            )
        }
        error?.let {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = colors.danger, modifier = Modifier.size(14.dp))
                Text(it, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = colors.danger)
            }
        }
    }
}
