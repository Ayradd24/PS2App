# PS2App — PlayStation-Style PS2 Game Launcher (MVP)

Kerangka aplikasi Android native menggunakan **Kotlin + Jetpack Compose (Material 3 Dark Custom Theme)** bergaya konsol PlayStation untuk meluncurkan game PS2 (`.iso` / `.chd`) ke **AetherSX2** (`xyz.aethersx2.android`) atau **NetherSX2** (`xyz.nethersx2.android`).

## Struktur Project
- `app/src/main/java/com/ps2app/launcher/MainActivity.kt`: Entry point layar Landscape immersive + penerus input Analog Stick (`dispatchGenericMotionEvent`).
- `data/model/`: Model `Ps2Game`, `EmulatorTarget`, dan `LauncherUiState`.
- `data/repository/GameLibraryRepository.kt`: Penyedia 5 game PS2 dummy awal + scanner folder Storage Access Framework (`DocumentFile.fromTreeUri`) untuk `.iso` dan `.chd`.
- `ui/screens/LauncherScreen.kt`: Layar utama launcher dengan manajemen fokus D-Pad/Gamepad, auto-scroll carousel, integrasi `OpenDocumentTree`, dan feedback Snackbar/Toast.
- `ui/components/`: Komponen modular (`DynamicConsoleBackground`, `GameCarouselCard`, `FocusedGameDetailPanel`, `TopHudBar`, `ControllerHintsBar`, `SettingsOverlay`).
- `util/EmulatorLauncher.kt`: Pengecekan instalasi AetherSX2/NetherSX2 & peluncuran Android Intent (`ACTION_MAIN` ke `EmulationActivity` + `bootPath` + fallback `ACTION_VIEW`).
- `util/GamepadInputHandler.kt`: Penangan input D-Pad digital, HAT axis, Analog Stick kiri (dengan deadzone & repeat rate), serta tombol A/B/X/Y/L1/R1.

## Kontrol Gamepad
- **D-Pad / Analog Stick Kiri**: Navigasi kartu & tombol UI (Kiri / Kanan / Atas / Bawah)
- **A / Cross (✕) / Enter**: Play game / pilih menu
- **B / Circle (◯) / Esc**: Kembali / tutup Settings
- **L1 / R1**: Lompat cepat antar kartu
- **X / Square (□)**: Pilih folder ROM (SAF)
- **Start / Y / Triangle (△)**: Buka Settings

## Catatan Build
Buka folder `PS2App` di **Android Studio** agar Gradle wrapper & Android SDK tersinkronisasi otomatis.
