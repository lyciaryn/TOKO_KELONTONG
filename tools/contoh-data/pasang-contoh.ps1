$sdk = @($env:ANDROID_HOME, $env:ANDROID_SDK_ROOT, "$env:LOCALAPPDATA\Android\Sdk") |
    Where-Object { $_ -and (Test-Path "$_\platform-tools\adb.exe") } |
    Select-Object -First 1
if (-not $sdk) {
    Write-Error "Android SDK tidak ditemukan. Atur variabel ANDROID_HOME."
    exit 1
}

$adb = "$sdk\platform-tools\adb.exe"
$emulator = & $adb devices | Select-String "^(emulator-\d+)\s+device" | Select-Object -First 1
if (-not $emulator) {
    Write-Error "Jalankan emulator dulu, lalu ulangi perintah ini."
    exit 1
}
$serial = $emulator.Matches[0].Groups[1].Value

function Copy-KeEmulator([string]$Sumber, [string]$Tujuan) {
    & $adb -s $serial push $Sumber $Tujuan | Out-Null
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Gagal menyalin $Sumber"
        exit 1
    }
    & $adb -s $serial shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d "file://$Tujuan" | Out-Null
}

& $adb -s $serial shell mkdir -p /sdcard/Pictures/Laris
Get-ChildItem "$PSScriptRoot\foto" -File | ForEach-Object {
    Copy-KeEmulator $_.FullName "/sdcard/Pictures/Laris/$($_.Name)"
}

$selisihHari = @{ "Roti Sobek Keju" = 5; "Yogurt Stroberi 80 ml" = 10; "Sosis Sapi 375 g" = 30 }
$baris = Import-Csv "$PSScriptRoot\produk_baru.csv"
$baris | Where-Object { $selisihHari.ContainsKey($_.nama) } | ForEach-Object {
    $_.tgl_kedaluwarsa = (Get-Date).AddDays($selisihHari[$_.nama]).ToString("yyyy-MM-dd")
}
$sementara = Join-Path $env:TEMP "produk_baru.csv"
$baris | Export-Csv $sementara -NoTypeInformation -Encoding UTF8

Copy-KeEmulator $sementara "/sdcard/Download/produk_baru.csv"
Copy-KeEmulator "$PSScriptRoot\produk_baru.xlsx" "/sdcard/Download/produk_baru.xlsx"
Copy-KeEmulator "$PSScriptRoot\produk_salah.csv" "/sdcard/Download/produk_salah.csv"
Remove-Item $sementara

Write-Host "Foto ada di Pictures/Laris, file impor ada di Download ($serial)."
