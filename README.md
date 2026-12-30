# PS2App — PlayStation XMB-Style PS2 Game Launcher (`v0.3.0`)

Aplikasi Android native menggunakan **Kotlin + Jetpack Compose (Material 3 Dark Custom Theme)** dengan antarmuka **PlayStation 3 XMB (XrossMediaBar)** dan 3 menu utama (**Home**, **Games**, **Setting**) untuk menjalankan game PS2 (`.iso`, `.chd`, `.gz`, `.cso`) langsung ke **AetherSX2** (`xyz.aethersx2.android`) atau **NetherSX2** (`xyz.nethersx2.android`).

## Fitur Utama (`v0.3.0`)
- **Direct Boot Emulator (`EmulatorLauncher.kt`):**
  - Meluncurkan game langsung ke `EmulationActivity` memakai `Intent.ACTION_MAIN`, extra `bootPath`, `ClipData` + `grantUriPermission`, dan flags `FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION`.
  - Menyimpan timestamp *last played* ke `SharedPreferences` setiap kali game dimainkan.
- **Pemindaian Folder Asli SAF (`GameLibraryRepository.kt`):**
  - Menyimpan URI & izin akses folder secara persisten (`takePersistableUriPermission`).
  - Memindai `.iso`, `.chd`, `.gz` (termasuk `.iso.gz`), dan `.cso`, membersihkan nama game dari ekstensi/region/serial, mencocokkan cover art lokal bila tersedia, serta menyembunyikan game Demo otomatis saat game asli ditemukan.
- **Tab Home:** Kartu *Continue / Recently Played* dengan waktu main terakhir, ringkasan jumlah game + status emulator, dan *Quick Shortcuts*.
- **Tab Games:** Daftar game dengan cover art / ikon cakram PS2 dinamis, sortir (*Abjad A-Z*, *Terakhir Dimainkan*, *Ukuran File*), dan dialog detail URI / ukuran lengkap / Rescan Folder lewat tombol **`△ / Y`**.
- **Tab Setting:** Pilihan & rescan folder SAF, pilih target AetherSX2 / NetherSX2 / Auto, preset warna gelombang XMB (*Classic Blue*, *PS3 Gold/Brown*, *Midnight Black*, *Dynamic Game Tint*), serta toggle efek suara navigasi stik (**SFX**).

## Kontrol Gamepad
- **D-Pad / Analog Stick Kiri / Kanan**: Pindah menu (`Home` ↔ `Games` ↔ `Setting`)
- **D-Pad / Analog Stick Atas / Bawah**: Geser fokus daftar / elemen di tab aktif
- **X / A / Enter**: Pilih / Play game (Direct Boot)
- **O / B / Esc**: Kembali / Tutup dialog detail
- **△ / Y**: Buka dialog Info Game / Rescan Folder
- **□ / X**: Pintasan pilih Folder ROM (SAF)
- **Start**: Langsung ke tab `Setting`
