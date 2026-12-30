package com.ps2app.launcher.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ps2app.launcher.data.model.EmulatorTarget
import com.ps2app.launcher.data.model.LauncherUiState
import com.ps2app.launcher.data.model.Ps2Game
import com.ps2app.launcher.data.model.XmbActionKind
import com.ps2app.launcher.data.model.XmbBackgroundTheme
import com.ps2app.launcher.data.model.XmbCategory
import com.ps2app.launcher.data.model.XmbListItem
import com.ps2app.launcher.data.repository.GameLibraryRepository
import com.ps2app.launcher.ui.components.ControllerHintsBar
import com.ps2app.launcher.ui.components.XmbAboveBarItem
import com.ps2app.launcher.ui.components.XmbBackground
import com.ps2app.launcher.ui.components.XmbBelowColumn
import com.ps2app.launcher.ui.components.XmbCategoryBar
import com.ps2app.launcher.ui.components.XmbTopStatusBar
import com.ps2app.launcher.ui.theme.PsBlueGlow
import com.ps2app.launcher.ui.theme.PsDeepMidnight
import com.ps2app.launcher.ui.theme.PsTextPrimary
import com.ps2app.launcher.util.EmulatorLauncher
import com.ps2app.launcher.util.GamepadAction
import com.ps2app.launcher.util.GamepadInputHandler
import com.ps2app.launcher.util.LaunchResult
import kotlinx.coroutines.launch

@Composable
fun LauncherScreen(
    gamepadHandler: GamepadInputHandler,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val repository = remember(context) { GameLibraryRepository(context.applicationContext) }
    val snackbarHostState = remember { SnackbarHostState() }
    val rootFocusRequester = remember { FocusRequester() }

    var uiState by remember {
        mutableStateOf(
            LauncherUiState(
                selectedCategory = XmbCategory.GAMES,
                games = repository.getDummyPs2Games(),
                preferredEmulator = repository.getPreferredEmulator(),
                emulatorStatus = EmulatorLauncher.getInstalledStatus(context),
                xmbTheme = repository.getXmbTheme(),
                selectedFolderUri = repository.getSavedFolderUri(),
                isUsingDummyData = true
            )
        )
    }

    val currentItems = remember(uiState) { buildCategoryItems(uiState) }
    val clampedIndex = uiState.currentCategoryIndex.coerceIn(0, (currentItems.size - 1).coerceAtLeast(0))
    val activeItem = currentItems.getOrNull(clampedIndex)
    val aboveBarItem = if (clampedIndex > 0) currentItems.getOrNull(clampedIndex - 1) else null

    val focusedGamePalette = remember(activeItem, uiState.games) {
        when (activeItem) {
            is XmbListItem.GameItem -> activeItem.game.coverPalette
            is XmbListItem.ActionItem -> activeItem.featuredGame?.coverPalette
                ?: uiState.games.firstOrNull()?.coverPalette
            null -> uiState.games.firstOrNull()?.coverPalette
        }
    }

    fun showFeedback(message: String, showToast: Boolean = false) {
        if (showToast) {
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    fun updateCategoryIndex(category: XmbCategory, newIndex: Int) {
        val updatedMap = uiState.selectedIndexByCategory.toMutableMap()
        updatedMap[category] = newIndex
        uiState = uiState.copy(selectedIndexByCategory = updatedMap)
    }

    fun loadFolderFromUri(treeUri: Uri, showEmptyWarning: Boolean) {
        coroutineScope.launch {
            uiState = uiState.copy(isScanningFolder = true)
            val result = repository.scanSafFolder(context, treeUri)
            if (result.games.isNotEmpty()) {
                val updatedMap = uiState.selectedIndexByCategory.toMutableMap()
                updatedMap[XmbCategory.GAMES] = 1
                uiState = uiState.copy(
                    selectedCategory = XmbCategory.GAMES,
                    selectedIndexByCategory = updatedMap,
                    games = result.games,
                    selectedFolderUri = treeUri.toString(),
                    selectedFolderName = result.folderName,
                    isScanningFolder = false,
                    isUsingDummyData = false
                )
                showFeedback("Memuat ${result.games.size} game PS2 dari folder ${result.folderName}.")
            } else {
                uiState = uiState.copy(
                    selectedFolderUri = treeUri.toString(),
                    selectedFolderName = result.folderName,
                    isScanningFolder = false
                )
                if (showEmptyWarning) {
                    showFeedback(
                        "Tidak ditemukan file .iso atau .chd di \"${result.folderName}\". Menampilkan game demo.",
                        showToast = true
                    )
                }
            }
        }
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { pickedUri ->
        if (pickedUri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    pickedUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Tetap lanjut scan apabila provider tidak mengizinkan persistable permission.
            }
            repository.saveFolderUri(pickedUri.toString())
            loadFolderFromUri(pickedUri, showEmptyWarning = true)
        }
    }

    LaunchedEffect(Unit) {
        runCatching { rootFocusRequester.requestFocus() }
        val savedUriString = repository.getSavedFolderUri()
        if (!savedUriString.isNullOrBlank()) {
            runCatching { Uri.parse(savedUriString) }.getOrNull()?.let { savedUri ->
                loadFolderFromUri(savedUri, showEmptyWarning = false)
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                uiState = uiState.copy(
                    emulatorStatus = EmulatorLauncher.getInstalledStatus(context)
                )
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    fun launchSelectedGame(game: Ps2Game) {
        when (val result = EmulatorLauncher.launchGame(context, game, uiState.preferredEmulator)) {
            is LaunchResult.Launched -> {
                val info = if (result.isDummyPlaceholder) {
                    "Meluncurkan \"${game.title}\" (URI placeholder) ke ${result.emulatorName}."
                } else {
                    "Menjalankan \"${game.title}\" di ${result.emulatorName}..."
                }
                showFeedback(info)
            }

            is LaunchResult.EmulatorNotInstalled -> {
                val targetName = when (result.requestedTarget) {
                    EmulatorTarget.NETHERSX2 -> "NetherSX2 (xyz.nethersx2.android)"
                    EmulatorTarget.AETHERSX2 -> "AetherSX2 (xyz.aethersx2.android)"
                    EmulatorTarget.AUTO -> "AetherSX2 atau NetherSX2"
                }
                showFeedback(
                    message = "Emulator $targetName belum terinstall di perangkat ini. Install dulu untuk menjalankan ISO/CHD.",
                    showToast = true
                )
            }

            is LaunchResult.LaunchFailed -> {
                showFeedback(result.message, showToast = true)
            }
        }
    }

    fun selectEmulatorTarget(target: EmulatorTarget) {
        repository.savePreferredEmulator(target)
        uiState = uiState.copy(preferredEmulator = target)
        showFeedback("Target emulator diset ke ${target.displayName}.")
    }

    fun activateXmbItem(item: XmbListItem) {
        when (item) {
            is XmbListItem.GameItem -> launchSelectedGame(item.game)
            is XmbListItem.ActionItem -> when (item.actionKind) {
                XmbActionKind.LAUNCH_FEATURED_GAME -> item.featuredGame?.let(::launchSelectedGame)
                XmbActionKind.PICK_ROM_FOLDER -> folderPickerLauncher.launch(null)
                XmbActionKind.RESET_DUMMY_GAMES -> {
                    repository.saveFolderUri(null)
                    val updatedMap = uiState.selectedIndexByCategory.toMutableMap()
                    updatedMap[XmbCategory.GAMES] = 1
                    uiState = uiState.copy(
                        selectedCategory = XmbCategory.GAMES,
                        selectedIndexByCategory = updatedMap,
                        games = repository.getDummyPs2Games(),
                        selectedFolderUri = null,
                        selectedFolderName = null,
                        isUsingDummyData = true
                    )
                    showFeedback("Menampilkan 5 game PS2 demo MVP.")
                }
                XmbActionKind.GO_TO_GAMES -> {
                    uiState = uiState.copy(selectedCategory = XmbCategory.GAMES)
                }
                XmbActionKind.OPEN_EMULATOR_APP -> {
                    when (val result = EmulatorLauncher.openEmulatorHome(context, uiState.preferredEmulator)) {
                        is LaunchResult.EmulatorNotInstalled -> {
                            showFeedback(
                                "AetherSX2 / NetherSX2 belum terinstall di perangkat ini.",
                                showToast = true
                            )
                        }
                        is LaunchResult.LaunchFailed -> showFeedback(result.message, showToast = true)
                        is LaunchResult.Launched -> Unit
                    }
                }
                XmbActionKind.SELECT_EMULATOR_AUTO -> selectEmulatorTarget(EmulatorTarget.AUTO)
                XmbActionKind.SELECT_EMULATOR_NETHER -> selectEmulatorTarget(EmulatorTarget.NETHERSX2)
                XmbActionKind.SELECT_EMULATOR_AETHER -> selectEmulatorTarget(EmulatorTarget.AETHERSX2)
                XmbActionKind.CYCLE_XMB_THEME -> {
                    val entries = XmbBackgroundTheme.entries
                    val nextTheme = entries[(entries.indexOf(uiState.xmbTheme) + 1) % entries.size]
                    repository.saveXmbTheme(nextTheme)
                    uiState = uiState.copy(xmbTheme = nextTheme)
                    showFeedback("Tema XMB diubah ke ${nextTheme.displayName}.")
                }
            }
        }
    }

    fun handleGamepadAction(action: GamepadAction) {
        val categories = XmbCategory.entries
        val currentCatIdx = categories.indexOf(uiState.selectedCategory).coerceAtLeast(0)
        val items = buildCategoryItems(uiState)
        val currentIdx = (uiState.selectedIndexByCategory[uiState.selectedCategory] ?: 0)
            .coerceIn(0, (items.size - 1).coerceAtLeast(0))

        when (action) {
            GamepadAction.NAVIGATE_LEFT -> {
                if (currentCatIdx > 0) {
                    uiState = uiState.copy(selectedCategory = categories[currentCatIdx - 1])
                }
            }

            GamepadAction.NAVIGATE_RIGHT -> {
                if (currentCatIdx < categories.lastIndex) {
                    uiState = uiState.copy(selectedCategory = categories[currentCatIdx + 1])
                }
            }

            GamepadAction.NAVIGATE_UP -> {
                if (currentIdx > 0) {
                    updateCategoryIndex(uiState.selectedCategory, currentIdx - 1)
                }
            }

            GamepadAction.NAVIGATE_DOWN -> {
                if (currentIdx < items.lastIndex) {
                    updateCategoryIndex(uiState.selectedCategory, currentIdx + 1)
                }
            }

            GamepadAction.JUMP_LEFT -> {
                if (items.isNotEmpty()) {
                    val target = (currentIdx - 3).coerceAtLeast(0)
                    updateCategoryIndex(uiState.selectedCategory, target)
                }
            }

            GamepadAction.JUMP_RIGHT -> {
                if (items.isNotEmpty()) {
                    val target = (currentIdx + 3).coerceAtMost(items.lastIndex)
                    updateCategoryIndex(uiState.selectedCategory, target)
                }
            }

            GamepadAction.CONFIRM -> {
                items.getOrNull(currentIdx)?.let(::activateXmbItem)
            }

            GamepadAction.BACK -> {
                if (uiState.selectedCategory != XmbCategory.GAMES) {
                    uiState = uiState.copy(selectedCategory = XmbCategory.GAMES)
                } else if (currentIdx == 0 && items.size > 1) {
                    updateCategoryIndex(XmbCategory.GAMES, 1)
                } else {
                    showFeedback("Tekan ✕ / A untuk Play atau ← / → untuk berpindah menu.")
                }
            }

            GamepadAction.OPEN_FOLDER -> {
                folderPickerLauncher.launch(null)
            }

            GamepadAction.OPEN_SETTINGS -> {
                uiState = uiState.copy(selectedCategory = XmbCategory.SETTING)
            }
        }
    }

    BackHandler(enabled = uiState.selectedCategory != XmbCategory.GAMES) {
        uiState = uiState.copy(selectedCategory = XmbCategory.GAMES)
    }

    LaunchedEffect(gamepadHandler) {
        gamepadHandler.actions.collect { action ->
            handleGamepadAction(action)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .focusRequester(rootFocusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                val mapped = gamepadHandler.mapKeyEvent(keyEvent.nativeKeyEvent) ?: return@onPreviewKeyEvent false
                handleGamepadAction(mapped)
                true
            }
    ) {
        XmbBackground(
            theme = uiState.xmbTheme,
            focusedPalette = focusedGamePalette
        )

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = PsDeepMidnight,
                        contentColor = PsTextPrimary,
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(innerPadding)
            ) {
                val isCompactHeight = maxHeight < 430.dp
                val crossbarCenterX = (maxWidth * 0.25f).coerceIn(135.dp, 260.dp)
                val categorySpacing = if (isCompactHeight) 92.dp else 124.dp

                // Status bar & jam XMB di pojok kanan atas
                XmbTopStatusBar(
                    emulatorStatus = uiState.emulatorStatus,
                    folderName = uiState.selectedFolderName,
                    isUsingDummyData = uiState.isUsingDummyData,
                    onAddFolderClick = { folderPickerLauncher.launch(null) },
                    modifier = Modifier.align(Alignment.TopEnd)
                )

                // Struktur vertikal XMB: Item di atas bar -> Horizontal Category Bar -> Spotlight & List di bawah
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    XmbAboveBarItem(
                        item = aboveBarItem,
                        iconCenterOffset = crossbarCenterX,
                        isCompactHeight = isCompactHeight,
                        onClick = {
                            if (clampedIndex > 0) {
                                updateCategoryIndex(uiState.selectedCategory, clampedIndex - 1)
                            }
                        }
                    )

                    XmbCategoryBar(
                        selectedCategory = uiState.selectedCategory,
                        crossbarCenterX = crossbarCenterX,
                        categorySpacing = categorySpacing,
                        isCompactHeight = isCompactHeight,
                        onSelectCategory = { category ->
                            uiState = uiState.copy(selectedCategory = category)
                        }
                    )

                    if (uiState.isScanningFolder) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 28.dp, vertical = 2.dp),
                            color = PsBlueGlow,
                            trackColor = Color.White.copy(alpha = 0.14f)
                        )
                    } else {
                        Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 8.dp))
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        XmbBelowColumn(
                            items = currentItems,
                            selectedIndex = clampedIndex,
                            iconCenterOffset = crossbarCenterX,
                            isCompactHeight = isCompactHeight,
                            onSelectIndex = { idx ->
                                updateCategoryIndex(uiState.selectedCategory, idx)
                            },
                            onActivateItem = ::activateXmbItem
                        )
                    }

                    ControllerHintsBar()
                }
            }
        }
    }
}

private fun buildCategoryItems(state: LauncherUiState): List<XmbListItem> {
    return when (state.selectedCategory) {
        XmbCategory.HOME -> {
            val featuredGame = state.games.firstOrNull()
            val emuSummary = when {
                state.emulatorStatus.netherInstalled && state.emulatorStatus.aetherInstalled ->
                    "NetherSX2 & AetherSX2 terdeteksi siap"
                state.emulatorStatus.netherInstalled -> "NetherSX2 (xyz.nethersx2.android) siap"
                state.emulatorStatus.aetherInstalled -> "AetherSX2 / NetherSX2 (xyz.aethersx2.android) siap"
                else -> "AetherSX2 / NetherSX2 belum terinstall di perangkat"
            }

            buildList {
                if (featuredGame != null) {
                    add(
                        XmbListItem.ActionItem(
                            id = "home_quick_play",
                            title = "Play: ${featuredGame.title}",
                            subtitle = "${featuredGame.fileSizeFormatted} • ${featuredGame.format.label} • Quick Launch",
                            actionKind = XmbActionKind.LAUNCH_FEATURED_GAME,
                            featuredGame = featuredGame
                        )
                    )
                }
                add(
                    XmbListItem.ActionItem(
                        id = "home_go_games",
                        title = "PS2 Games Library",
                        subtitle = "${state.games.size} judul tersedia di menu Games",
                        actionKind = XmbActionKind.GO_TO_GAMES
                    )
                )
                add(
                    XmbListItem.ActionItem(
                        id = "home_rom_folder",
                        title = "ROM Directory (SAF)",
                        subtitle = if (state.isUsingDummyData || state.selectedFolderName == null) {
                            "Mode Demo aktif — pilih folder berisi .iso / .chd"
                        } else {
                            "Folder aktif: ${state.selectedFolderName}"
                        },
                        actionKind = XmbActionKind.PICK_ROM_FOLDER
                    )
                )
                add(
                    XmbListItem.ActionItem(
                        id = "home_emu_status",
                        title = "Open Emulator App",
                        subtitle = emuSummary,
                        actionKind = XmbActionKind.OPEN_EMULATOR_APP
                    )
                )
            }
        }

        XmbCategory.GAMES -> {
            buildList {
                add(
                    XmbListItem.ActionItem(
                        id = "games_select_folder",
                        title = "Select ISO / CHD Folder",
                        subtitle = if (state.isUsingDummyData || state.selectedFolderName == null) {
                            "Saat ini Mode Demo (5 game) — ketuk untuk pilih folder ROM"
                        } else {
                            "Folder aktif: ${state.selectedFolderName} • ${state.games.size} ROM"
                        },
                        actionKind = XmbActionKind.PICK_ROM_FOLDER
                    )
                )
                state.games.forEach { game ->
                    add(XmbListItem.GameItem(game))
                }
            }
        }

        XmbCategory.SETTING -> {
            listOf(
                XmbListItem.ActionItem(
                    id = "set_emu_auto",
                    title = "Target Emulator: Auto",
                    subtitle = "Prioritaskan NetherSX2 lalu AetherSX2 secara otomatis",
                    actionKind = XmbActionKind.SELECT_EMULATOR_AUTO,
                    isActiveOption = state.preferredEmulator == EmulatorTarget.AUTO
                ),
                XmbListItem.ActionItem(
                    id = "set_emu_nether",
                    title = "Target Emulator: NetherSX2",
                    subtitle = "Package: xyz.nethersx2.android (${if (state.emulatorStatus.netherInstalled) "Terinstall" else "Belum ada"})",
                    actionKind = XmbActionKind.SELECT_EMULATOR_NETHER,
                    isActiveOption = state.preferredEmulator == EmulatorTarget.NETHERSX2
                ),
                XmbListItem.ActionItem(
                    id = "set_emu_aether",
                    title = "Target Emulator: AetherSX2",
                    subtitle = "Package: xyz.aethersx2.android (${if (state.emulatorStatus.aetherInstalled) "Terinstall" else "Belum ada"})",
                    actionKind = XmbActionKind.SELECT_EMULATOR_AETHER,
                    isActiveOption = state.preferredEmulator == EmulatorTarget.AETHERSX2
                ),
                XmbListItem.ActionItem(
                    id = "set_xmb_theme",
                    title = "Tema XMB: ${state.xmbTheme.displayName}",
                    subtitle = state.xmbTheme.description,
                    actionKind = XmbActionKind.CYCLE_XMB_THEME
                ),
                XmbListItem.ActionItem(
                    id = "set_pick_folder",
                    title = "Pilih Folder ISO / CHD (OpenDocumentTree)",
                    subtitle = if (state.selectedFolderName != null && !state.isUsingDummyData) {
                        "Folder aktif: ${state.selectedFolderName}"
                    } else {
                        "Scan file .iso & .chd dari penyimpanan perangkat"
                    },
                    actionKind = XmbActionKind.PICK_ROM_FOLDER
                ),
                XmbListItem.ActionItem(
                    id = "set_reset_dummy",
                    title = "Reset ke Demo Library (5 Game Dummy)",
                    subtitle = "Tampilkan kembali daftar game dummy MVP bawaan",
                    actionKind = XmbActionKind.RESET_DUMMY_GAMES,
                    isActiveOption = state.isUsingDummyData
                ),
                XmbListItem.ActionItem(
                    id = "set_open_emulator",
                    title = "Buka Aplikasi Emulator",
                    subtitle = "Luncurkan AetherSX2 / NetherSX2 untuk setup PS2 BIOS",
                    actionKind = XmbActionKind.OPEN_EMULATOR_APP
                )
            )
        }
    }
}
