# PS2App — PlayStation XMB-Style PS2 Game Launcher

Aplikasi Android native menggunakan **Kotlin + Jetpack Compose (Material 3 Dark Custom Theme)** dengan antarmuka bergaya **PlayStation 3 XMB (XrossMediaBar)** dan menu **Home**, **Games**, serta **Setting** untuk meluncurkan game PS2 (`.iso` / `.chd`) ke **AetherSX2** (`xyz.aethersx2.android`) atau **NetherSX2** (`xyz.nethersx2.android`).

## Struktur Project
- `app/src/main/java/com/ps2app/launcher/MainActivity.kt`: Entry point layar Landscape immersive + penerus input Analog Stick (`dispatchGenericMotionEvent`).
- `data/model/`: Model `Ps2Game`, `EmulatorTarget`, `XmbCategory`, `XmbBackgroundTheme`, `XmbListItem`, dan `LauncherUiState`.
- `data/repository/GameLibraryRepository.kt`: Penyedia 5 game PS2 dummy awal + scanner folder Storage Access Framework (`DocumentFile.fromTreeUri`) untuk `.iso` dan `.chd`.
- `ui/screens/LauncherScreen.kt`: Layar XMB utama dengan 3 menu (`Home`, `Games`, `Setting`), navigasi 2-sumbu (horizontal kategori + vertikal daftar), `OpenDocumentTree`, serta Toast/Snackbar peringatan.
- `ui/components/`: Komponen XMB (`XmbBackground`, `XmbTopStatusBar`, `XmbCategoryBar`, `XmbAboveBarItem`, `XmbBelowColumn`, `ControllerHintsBar`).
- `util/EmulatorLauncher.kt`: Pengecekan instalasi AetherSX2/NetherSX2 & peluncuran Android Intent (`ACTION_MAIN` ke `EmulationActivity` + `bootPath` + fallback `ACTION_VIEW`).
- `util/GamepadInputHandler.kt`: Penangan input D-Pad digital, HAT axis, Analog Stick kiri (deadzone & repeat throttling), serta tombol A/B/X/Y/L1/R1.

## Kontrol Gamepad
- **D-Pad / Analog Stick Kiri / Kanan**: Berpindah antar menu (`Home` ↔ `Games` ↔ `Setting`)
- **D-Pad / Analog Stick Atas / Bawah**: Menggeser fokus vertikal di atas & bawah crossbar XMB
- **A / Cross (✕) / Enter**: Play game / pilih opsi yang sedang disorot
- **B / Circle (◯) / Esc**: Kembali ke menu `Games`
- **L1 / R1**: Lompat cepat 3 item pada daftar vertikal
- **X / Square (□)**: Pilih folder ISO/CHD (Storage Access Framework)
- **Start / Y / Triangle (△)**: Langsung menuju menu `Setting`
