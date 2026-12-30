package com.ps2app.launcher.data.model

data class LauncherUiState(
    val games: List<Ps2Game> = emptyList(),
    val selectedGameIndex: Int = 0,
    val preferredEmulator: EmulatorTarget = EmulatorTarget.AUTO,
    val emulatorStatus: InstalledEmulatorStatus = InstalledEmulatorStatus(),
    val selectedFolderUri: String? = null,
    val selectedFolderName: String? = null,
    val isScanningFolder: Boolean = false,
    val isUsingDummyData: Boolean = true,
    val isSettingsVisible: Boolean = false
) {
    val focusedGame: Ps2Game?
        get() = games.getOrNull(selectedGameIndex)
}
