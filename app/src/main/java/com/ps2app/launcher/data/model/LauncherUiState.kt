package com.ps2app.launcher.data.model

data class LauncherUiState(
    val selectedCategory: XmbCategory = XmbCategory.GAMES,
    val selectedIndexByCategory: Map<XmbCategory, Int> = mapOf(
        XmbCategory.HOME to 0,
        XmbCategory.GAMES to 1,
        XmbCategory.SETTING to 0
    ),
    val games: List<Ps2Game> = emptyList(),
    val preferredEmulator: EmulatorTarget = EmulatorTarget.AUTO,
    val emulatorStatus: InstalledEmulatorStatus = InstalledEmulatorStatus(),
    val xmbTheme: XmbBackgroundTheme = XmbBackgroundTheme.CLASSIC_XMB,
    val selectedFolderUri: String? = null,
    val selectedFolderName: String? = null,
    val isScanningFolder: Boolean = false,
    val isUsingDummyData: Boolean = true
) {
    val currentCategoryIndex: Int
        get() = selectedIndexByCategory[selectedCategory] ?: 0
}
