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
import androidx.compose.material.icons.outlined.Check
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
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.LocalDarkTheme
import com.example.toko_kelontong.ui.theme.softShadow

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onSuccess: (Pengguna?) -> Unit,
    onBackToLogin: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var nama by rememberSaveable { mutableStateOf("") }
    var namaToko by rememberSaveable { mutableStateOf("") }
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
            LarisTextField("Nama toko", namaToko, { namaToko = it }, placeholder = "mis. Toko Berkah Sari", error = state.namaTokoError)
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
                onClick = { viewModel.register(nama, namaToko, email, password, konfirmasi, setuju) },
                enabled = !state.isLoading,
            )
            TautanBawah("Sudah punya akun? ", "Masuk", onBackToLogin)
        }
    }
}

// ---------- Bagian-bagian kecil layar auth ----------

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
                        Icon(LarisIcons.Check, contentDescription = null, modifier = Modifier.size(15.dp))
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
                Icon(LarisIcons.Alert, contentDescription = null, tint = colors.danger, modifier = Modifier.size(14.dp))
                Text(it, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = colors.danger)
            }
        }
    }
}
