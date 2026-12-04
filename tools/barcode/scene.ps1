param(
    [ValidateRange(2, 6)]
    [int]$Nomor
)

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

function Send-Emulator {
    $reply = & $adb -s $serial emu @args
    if ($reply -match "^KO") {
        Write-Error "Perintah emulator gagal: $reply"
        exit 1
    }
}

function Start-Macro([string]$Nama) {
    & $adb -s $serial emu automation stop-play | Out-Null
    Send-Emulator automation play "$sdk\emulator\resources\macros\$Nama"
}

function Set-Barcode([int]$Pilihan) {
    Send-Emulator virtualscene-image wall "$PSScriptRoot\barcode-$Pilihan.png"
    Start-Macro "Reset_position"
    Start-Sleep -Seconds 1
    Start-Macro "Walk_to_image_room"
    Write-Host "barcode-$Pilihan terpasang di $serial. Tunggu kamera selesai berjalan, lalu tekan Scan di aplikasi."
}

if ($Nomor) {
    Set-Barcode $Nomor
    exit 0
}

while ($true) {
    $pilihan = Read-Host "Nomor barcode (2-6), Enter untuk keluar"
    if (-not $pilihan) { break }
    if ($pilihan -match "^[2-6]$") { Set-Barcode ([int]$pilihan) }
    else { Write-Host "Masukkan angka 2 sampai 6." }
}
