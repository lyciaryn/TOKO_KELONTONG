package com.example.toko_kelontong.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.Pengguna
import com.example.toko_kelontong.ui.common.Validators
import com.example.toko_kelontong.ui.components.Banner
import com.example.toko_kelontong.ui.components.FieldError
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.LocalDarkTheme
import com.example.toko_kelontong.ui.warung.Barang
import com.example.toko_kelontong.ui.warung.Rak
import com.example.toko_kelontong.ui.warung.TandaLaris
import com.example.toko_kelontong.ui.warung.fase
import kotlin.math.roundToInt

private const val JUMLAH_LANGKAH = 4

/**
 * Layar Daftar tema "Jumbo": satu pertanyaan besar per layar dalam 4 langkah
 * (nama toko, nama, email, password). Garis tenda di atas terisi warna sesuai langkah.
 * Validasi dan panggilan API tetap lewat [AuthViewModel]; layar ini hanya memecah form-nya.
 */
@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onSuccess: (Pengguna?) -> Unit,
    onBackToLogin: () -> Unit,
    onGantiTema: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var langkah by rememberSaveable { mutableIntStateOf(1) }
    var namaToko by rememberSaveable { mutableStateOf("") }
    var nama by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var konfirmasi by rememberSaveable { mutableStateOf("") }
    var setuju by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    // Error dari server (mis. email sudah dipakai) membawa kembali ke langkah kolom itu.
    LaunchedEffect(state) {
        val langkahError = langkahBerError(state)
        if (langkahError != null && langkahError < langkah) langkah = langkahError
    }

    if (state.success) {
        SuksesDaftar(namaToko.trim(), email.trim(), onMasuk = { onSuccess(state.pengguna) })
        return
    }

    BackHandler(enabled = langkah > 1) { langkah-- }
    val mundur: () -> Unit = { if (langkah > 1) langkah-- else onBackToLogin() }
    val lanjut: () -> Unit = {
        if (langkah < JUMLAH_LANGKAH) {
            if (viewModel.cekLangkah(langkah, namaToko, nama, email)) langkah++
        } else {
            focusManager.clearFocus()
            viewModel.register(nama, namaToko, email, password, konfirmasi, setuju)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(LarisTheme.colors.paper)
            .imePadding(),
    ) {
        KepalaLangkah(langkah, onKembali = mundur, onGantiTema = onGantiTema)

        // Langkah berikutnya masuk dari kanan, langkah sebelumnya dari kiri.
        AnimatedContent(
            targetState = langkah,
            transitionSpec = {
                val maju = targetState > initialState
                (slideInHorizontally { if (maju) it else -it } + fadeIn()) togetherWith
                    (slideOutHorizontally { if (maju) -it else it } + fadeOut())
            },
            label = "langkah daftar",
            modifier = Modifier.weight(1f),
        ) { n ->
            val fokusPertama = remember { FocusRequester() }
            LaunchedEffect(Unit) { fokusPertama.requestFocus() }
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(26.dp),
            ) {
                JudulJumbo(PERTANYAAN[n - 1])
                pesanUmum(state)?.let { Banner(it, isError = true) }
                when (n) {
                    1 -> KolomGaris(
                        "Nama toko", namaToko, { namaToko = it },
                        placeholder = "Toko Berkah Sari",
                        hint = "Nama ini muncul di struk dan laporan.",
                        error = state.namaTokoError,
                        onIme = lanjut,
                        focusRequester = fokusPertama,
                    )
                    2 -> KolomGaris(
                        "Nama lengkap", nama, { nama = it },
                        placeholder = "Sari Rahmawati",
                        hint = "Kamu terdaftar sebagai Pemilik. Akun kasir dibuat nanti dari menu Kelola kasir.",
                        error = state.namaError,
                        onIme = lanjut,
                        focusRequester = fokusPertama,
                    )
                    3 -> KolomGaris(
                        "Email", email, { email = it },
                        placeholder = "nama@toko.id",
                        hint = "Dipakai untuk masuk ke Laris.",
                        error = state.emailError,
                        keyboardType = KeyboardType.Email,
                        onIme = lanjut,
                        focusRequester = fokusPertama,
                    )
                    else -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            KolomGaris(
                                "Password", password, { password = it },
                                placeholder = "Minimal 8 karakter",
                                error = state.passwordError,
                                keyboardType = KeyboardType.Password,
                                isPassword = true,
                                onIme = { focusManager.moveFocus(FocusDirection.Down) },
                                focusRequester = fokusPertama,
                            )
                            MeterKekuatan(Validators.kekuatanPassword(password))
                        }
                        KolomGaris(
                            "Ulangi password", konfirmasi, { konfirmasi = it },
                            placeholder = "Ketik ulang password",
                            error = state.konfirmasiError,
                            keyboardType = KeyboardType.Password,
                            isPassword = true,
                            imeAction = ImeAction.Done,
                            onIme = lanjut,
                        )
                        Persetujuan(setuju, { setuju = it }, state.setujuError)
                    }
                }
            }
        }

        Column(
            Modifier
                .navigationBarsPadding()
                .padding(start = 22.dp, end = 22.dp, top = 12.dp, bottom = 10.dp),
        ) {
            val terakhir = langkah == JUMLAH_LANGKAH
            TombolJumbo(
                teks = when {
                    state.isLoading -> "Memproses..."
                    terakhir -> "Buka toko"
                    else -> "Lanjut"
                },
                onClick = lanjut,
                enabled = !state.isLoading,
                ikon = when {
                    state.isLoading -> null
                    terakhir -> LarisIcons.Check
                    else -> LarisIcons.ChevR
                },
            )
            TautanBawah("Sudah punya akun? ", "Masuk", onBackToLogin)
        }
    }
}

private val PERTANYAAN = listOf("Apa nama tokomu?", "Siapa namamu?", "Email untuk masuk?", "Buat password.")

/** Langkah pertama yang kolomnya error, atau null kalau tidak ada error kolom. */
private fun langkahBerError(state: AuthUiState): Int? = when {
    state.namaTokoError != null -> 1
    state.namaError != null -> 2
    state.emailError != null -> 3
    state.passwordError != null || state.konfirmasiError != null || state.setujuError != null -> 4
    else -> null
}

/** Pesan error umum (mis. server tidak terjangkau) hanya ditampilkan kalau bukan error kolom. */
private fun pesanUmum(state: AuthUiState): String? =
    state.errorMessage?.takeIf { langkahBerError(state) == null }

/** Tenda penanda langkah, lalu baris tombol kembali, "Langkah N dari 4", dan tombol tema. */
@Composable
private fun KepalaLangkah(langkah: Int, onKembali: () -> Unit, onGantiTema: () -> Unit) {
    val terisi by animateFloatAsState((langkah * 2.5f).roundToInt().toFloat(), label = "garis tenda")
    Box(Modifier.fillMaxWidth()) {
        TendaAtas(terisi = terisi, denganBendera = false)
        Row(
            Modifier.padding(start = 22.dp, end = 22.dp, top = 96.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SquareIconButton(icon = LarisIcons.ChevL, contentDescription = "Kembali", onClick = onKembali)
            Text(
                "Langkah $langkah dari $JUMLAH_LANGKAH",
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold),
                color = LarisTheme.colors.ink3,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp),
            )
            SquareIconButton(
                icon = if (LocalDarkTheme.current) LarisIcons.Sun else LarisIcons.Moon,
                contentDescription = "Ganti tema",
                onClick = onGantiTema,
            )
        }
    }
}

/**
 * Kolom isian bergaris bawah dengan teks besar (28sp, password 24sp): garis tinta 3dp,
 * garis lime tambahan di bawahnya saat fokus, garis merah saat error.
 */
@Composable
private fun KolomGaris(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String? = null,
    hint: String? = null,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    imeAction: ImeAction = ImeAction.Next,
    onIme: () -> Unit = {},
    /** Dipakai untuk memfokuskan kolom pertama setiap langkah (keyboard langsung muncul). */
    focusRequester: FocusRequester? = null,
) {
    val colors = LarisTheme.colors
    var tampilkan by rememberSaveable { mutableStateOf(false) }
    var fokus by remember { mutableStateOf(false) }
    val gayaTeks = MaterialTheme.typography.headlineLarge.copy(
        fontSize = if (isPassword) 24.sp else 28.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.02).em,
        color = colors.ink,
    )

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LabelJumbo(label)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = gayaTeks,
            cursorBrush = SolidColor(colors.ink),
            visualTransformation = if (isPassword && !tampilkan) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = KeyboardActions(onAny = { onIme() }),
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .onFocusChanged { fokus = it.isFocused }
                .drawBehind {
                    val tebal = 3.dp.toPx()
                    val warnaGaris = if (error != null) colors.danger else colors.ink
                    drawRect(warnaGaris, Offset(0f, size.height - tebal), Size(size.width, tebal))
                    if (fokus && error == null) {
                        drawRect(colors.accent, Offset(0f, size.height), Size(size.width, 4.dp.toPx()))
                    }
                },
            decorationBox = { isian ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(placeholder, style = gayaTeks.copy(color = colors.ink3.copy(alpha = 0.6f)), maxLines = 1)
                        }
                        isian()
                    }
                    if (isPassword) TombolMata(tampilkan) { tampilkan = !tampilkan }
                }
            },
        )
        when {
            error != null -> FieldError(error, Modifier.padding(top = 4.dp))
            hint != null -> Text(
                hint,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.ink3,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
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
            // Kotak centang 22dp: putih bergaris, jadi gelap dengan centang lime saat dicentang.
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
        error?.let { FieldError(it) }
    }
}

/**
 * Layar setelah daftar berhasil: tenda dan bendera penuh, "<nama toko> sudah buka!",
 * dan satu rak yang barangnya meloncat masuk.
 */
@Composable
private fun SuksesDaftar(namaToko: String, email: String, onMasuk: () -> Unit) {
    val colors = LarisTheme.colors
    val waktu = remember { Animatable(0f) }
    LaunchedEffect(Unit) { waktu.animateTo(1600f, tween(1600, easing = LinearEasing)) }
    val t = waktu.value
    // Akun sudah tersimpan, jadi tombol kembali juga langsung masuk.
    BackHandler(onBack = onMasuk)

    Column(
        Modifier
            .fillMaxSize()
            .background(colors.paper),
    ) {
        TendaAtas()
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            TandaLaris(
                ukuran = 72.dp,
                modifier = Modifier.graphicsLayer {
                    val p = fase(t, 0, 500, EaseOutBack)
                    scaleX = p
                    scaleY = p
                },
            )
            JudulJumbo("$namaToko\nsudah buka!", ukuran = 48.sp)
            Text(
                buildAnnotatedString {
                    append("Akun pemilik untuk ")
                    withStyle(SpanStyle(color = colors.ink, fontWeight = FontWeight.ExtraBold)) { append(email) }
                    append(" sudah dibuat. Masuk untuk mulai mencatat penjualan.")
                },
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 24.sp),
                color = colors.ink2,
            )
            Rak(
                barang = listOf(Barang.MiInstan, Barang.Botol, Barang.Kaleng, Barang.Telur),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                papan = fase(t, 300, 700, EaseOutCubic),
                muncul = { i -> fase(t, 600 + 80 * i, 1050 + 80 * i, EaseOutBack) },
            )
        }
        Column(
            Modifier
                .navigationBarsPadding()
                .padding(start = 22.dp, end = 22.dp, top = 12.dp, bottom = 16.dp),
        ) {
            TombolJumbo("Masuk sekarang", onClick = onMasuk)
        }
    }
}
