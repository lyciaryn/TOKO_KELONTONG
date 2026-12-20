# FAVR MaU Beli!

Kasir dan stok untuk toko kelontong UMKM. Aplikasi Android untuk mendigitalkan operasional toko kelontong: mencatat produk, stok, dan penjualan secara terpusat melalui REST API, menggantikan pencatatan manual di Excel.

Tugas Besar Pengembangan Aplikasi Bergerak (PAB) 2026.

> Status: **Dalam pengerjaan.** Kerangka tampilan, autentikasi, serta daftar produk dan kategori (baca) sudah ada (lihat [Progres](#progres)).

## Fitur (sesuai PRD)

| Kelompok | Fitur | Prioritas |
|---|---|---|
| Akun | Registrasi, login, logout (token), peran Pemilik dan Kasir, profil | Wajib |
| Produk | CRUD, unggah gambar, pencarian, validasi input | Wajib |
| Kategori | CRUD kategori, filter produk per kategori | Wajib |
| Transaksi | Keranjang kasir, total otomatis, stok berkurang otomatis, riwayat dan detail | Wajib |
| Umum | Indikator loading dan pesan error di setiap layar | Wajib |
| Pemilik | Kelola akun kasir, dashboard, laporan per periode | Tinggi |
| Excel | Impor produk dari Excel/CSV, ekspor laporan | Tinggi |
| Inovasi | Pilih 1-2: scan barcode, kasbon, grafik penjualan, peringatan stok | Opsional |

## Teknologi

- **Bahasa:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Arsitektur:** MVVM (ViewModel, StateFlow, Repository)
- **Jaringan:** Retrofit + OkHttp (interceptor token) + Gson
- **Gambar:** Coil 3
- **Penyimpanan token:** DataStore Preferences
- **Navigasi:** Navigation Compose
- **Pagination:** Paging 3
- **Asynchronous:** Kotlin Coroutines / Flow
- **Backend:** bebas (Laravel atau Express) + MySQL, dengan JWT atau Sanctum

Versi pustaka ada di [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

## Prasyarat

- Android Studio versi terbaru yang mendukung AGP 9.5
- Android SDK Platform **37** (`compileSdk` 37)
- JDK 11 atau lebih baru (bawaan Android Studio sudah cukup)
- Backend REST API berjalan di laptop (lihat [Menjalankan](#menjalankan))

## Menjalankan

1. Buka folder proyek di Android Studio, lalu tunggu Gradle sync selesai.
2. Jalankan backend lokal Anda, misalnya di port `8000`.
3. Atur alamat server di [`app/build.gradle.kts`](app/build.gradle.kts):

   ```kotlin
   buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8000/api/\"")
   ```

   | Perangkat | Alamat |
   |---|---|
   | Emulator Android | `http://10.0.2.2:PORT/api/` |
   | HP fisik | `http://<IP-laptop>:PORT/api/` (satu jaringan Wi-Fi) |

   Alamat harus diakhiri `/`.

4. Untuk HP fisik, daftarkan IP laptop di [`network_security_config.xml`](app/src/main/res/xml/network_security_config.xml), karena HTTP biasa hanya diizinkan untuk alamat yang terdaftar:

   ```xml
   <domain includeSubdomains="false">192.168.1.10</domain>
   ```

5. Jalankan konfigurasi `app` pada emulator atau HP.

Build lewat terminal:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
```

## Tes Scan Barcode di Emulator

Scan memakai Google Code Scanner, jadi emulator harus memakai system image **Google Play** dan kamera belakang **Virtual Scene** (bawaan AVD). Saat pertama kali dipakai perlu internet untuk mengunduh modul pemindai.

Barcode EAN-13 untuk uji coba tersimpan di [`tools/barcode`](tools/barcode):

| Nomor | Kode |
|---|---|
| 2 | `5901234123457` |
| 3 | `5901234123464` |
| 4 | `5901234123471` |
| 5 | `5901234123488` |
| 6 | `5901234123495` |

Setelah emulator menyala, klik dua kali [`tools/barcode/pasang-barcode.bat`](tools/barcode/pasang-barcode.bat) dari File Explorer, lalu ketik nomor barcode (2-6). Jendelanya bisa dibiarkan terbuka untuk berganti barcode.

Bisa juga dari terminal Android Studio (folder proyek):

```powershell
.\tools\barcode\pasang-barcode.bat -Nomor 2
```

Skrip memasang barcode sebagai poster di virtual scene lalu menjalankan kamera ke depan poster. Tunggu beberapa detik, kemudian tekan **Scan** di aplikasi.

Tanpa skrip (mis. macOS/Linux): pasang gambar lewat **Extended controls > Camera > Virtual scene images > Wall**, lalu **Virtual sensors > Record and Playback > Walk to image room**.

Agar produk bisa ditemukan di Kasir, simpan dulu barcodenya pada sebuah produk lewat form tambah/ubah produk.

## Struktur Proyek

```
app/src/main/java/com/example/toko_kelontong/
├── AppContainer.kt          # DI manual: OkHttp, Retrofit, repository
├── data/
│   ├── api/                 # Satu interface per fitur (AuthApi, CatalogApi, ...)
│   ├── local/               # SessionManager (DataStore)
│   ├── model/               # Satu file per fitur
│   └── repository/          # Satu repository per fitur, ApiResult
└── ui/
    ├── TokoApp.kt           # NavHost, hanya merangkai graph tiap fitur
    ├── theme/               # Warna, tipografi, bentuk, bayangan
    ├── components/          # Partial layout dan komponen bersama
    ├── navigation/          # Routes, MainTabs, tabScreen, detailScreen, transisi
    ├── common/              # UiState, appViewModel, formatter, validator
    ├── auth/                # Login dan Register
    ├── home/                # Menu Beranda
    ├── catalog/             # Menu Produk dan Kategori
    ├── cashier/             # Menu Kasir
    ├── history/             # Menu Riwayat
    └── account/             # Menu Akun
```

### Pola MVVM

```
Screen (Compose) ──► ViewModel ──► Repository ──► Api (Retrofit)
        ▲                │
        └── UiState ◄────┘   (Loading / Success / Empty / Error)
```

Contoh lengkap ada di `ui/catalog/`.

## Panduan Mengembangkan Fitur

Setiap menu bekerja di foldernya sendiri: `ui/<fitur>/<Fitur>Screen.kt` dan `<Fitur>Navigation.kt`. `TokoApp.kt` hanya berubah saat ada graph fitur baru.

### Kerangka layar

```kotlin
@Composable
fun HistoryScreen() {
    ScreenLayout(title = "Riwayat", subtitle = "Hari ini") {
        LazyColumn(
            contentPadding = screenContentPadding(),
            verticalArrangement = Arrangement.spacedBy(FavrDimens.itemSpacing),
        ) {
        }
    }
}
```

`screenContentPadding()` sudah memperhitungkan navbar dan area gestur. Untuk layar yang bukan daftar, pakai `ScreenScrollColumn`.

### Navigasi

| Fungsi | Dipakai untuk | Perilaku |
|---|---|---|
| `tabScreen(route, navController)` | Menu utama di navbar | Berpindah tanpa animasi, navbar otomatis |
| `detailScreen(route, arguments)` | Layar yang dibuka dari menu | Slide dari kanan, tanpa navbar |

```kotlin
fun NavGraphBuilder.historyGraph(navController: NavHostController) {
    tabScreen(Routes.HISTORY, navController) {
        HistoryScreen()
    }
    detailScreen(Routes.HISTORY_DETAIL) {
        HistoryDetailScreen(onBack = { navController.popBackStack() })
    }
}
```

Nama route didaftarkan di `ui/navigation/Routes.kt`. Pada layar detail, isi `onBack` di `ScreenLayout` agar tombol kembali tampil. ViewModel dibuat dengan `appViewModel { ... }`.

### Komponen bersama

| Komponen | Kegunaan |
|---|---|
| `ScreenLayout`, `ScreenScrollColumn`, `screenContentPadding` | Kerangka layar |
| `SquareIconButton`, `PrimaryButton`, `GhostButton`, `DangerButton` | Tombol |
| `SearchField`, `FilterChipRow` | Pencarian dan filter |
| `ListCard`, `Thumbnail`, `StatusPill` | Isi daftar |
| `SkeletonList`, `SkeletonChipRow`, `SkeletonBlock` | Keadaan memuat |
| `SegmentedControl` | Pilihan beberapa opsi |
| `FieldFrame`, `FavrTextField`, `FavrSelectField`, `FavrDateField`, `ImageUploader` | Kolom form dengan label, hint, dan pesan error seragam |
| `FavrSheet`, `Banner`, `LocalToast` | Lembar bawah, pita pesan, dan toast |
| `EmptyState`, `ErrorState`, `ComingSoonScreen` | Keadaan kosong, gagal, belum tersedia |

### Gaya

- Warna diambil dari `FavrTheme.colors` atau `MaterialTheme.colorScheme`, bukan nilai hex langsung.
- Teks memakai `MaterialTheme.typography`, sudut memakai `MaterialTheme.shapes`.
- Jarak memakai `FavrDimens`, bayangan memakai `Modifier.softShadow(shape)`.
- Ikon memakai Material Icons varian `Outlined`.
- `AuthTheme` khusus untuk layar login dan register.
- Mode terang atau gelap dipilih di menu Akun. Untuk memeriksanya di kode, pakai `LocalDarkTheme`, bukan `isSystemInDarkTheme()`.

## Kontrak API

Backend: Laravel + Sanctum ([toko-kelontong-api](https://github.com/lyciaryn/toko-kelontong-api)). Dokumentasi Swagger tersedia di `http://localhost:8000/api/documentation` saat server berjalan.

Interface Retrofit ada di [`data/api/`](app/src/main/java/com/example/toko_kelontong/data/api). `ReportApi` dan `GET /transactions` di `TransactionApi` masih berupa rancangan, jadi cocokkan dengan route backend sebelum dipakai.

## Progres

- [x] Setup proyek: Compose, Retrofit, DataStore, Coil, navigasi
- [x] Lapisan data: API, interceptor token, repository, penanganan error
- [x] Login, Register, logout, auto-logout saat 401
- [x] Kerangka tampilan: tema, komponen bersama, navbar, transisi layar
- [x] Daftar produk: pencarian, filter kategori, pagination
- [x] Daftar kategori
- [x] Tambah, ubah, dan hapus produk serta kategori (unggah gambar, khusus pemilik)
- [x] Layar Kategori & data dengan tab Kategori, Impor, dan Ekspor
- [x] Kelola satuan (tambah, ubah, hapus) dan tautan kelola kategori/satuan di form produk
- [x] Layar kasir/keranjang dan transaksi
- [x] Riwayat dan detail transaksi
- [x] Dashboard dan laporan
- [x] Kelola akun kasir
- [x] Impor/ekspor Excel/CSV
- [x] Fitur inovasi (pilih 1-2)
- [x] Pembatasan menu berdasarkan peran

## Catatan Keamanan

- Token disimpan di DataStore tanpa enkripsi. Cukup untuk tugas, bukan untuk produksi.
- HTTP biasa hanya diizinkan ke alamat development yang terdaftar di `network_security_config.xml`. Jangan memakainya untuk server produksi.
- Validasi di aplikasi hanya membantu pengguna. Validasi sebenarnya tetap harus ada di server.

## Etika dan Atribusi

Penggunaan AI dan pustaka pihak ketiga wajib dicantumkan di laporan dan dipahami saat tanya jawab. Pustaka yang dipakai tercantum di bagian [Teknologi](#teknologi).
