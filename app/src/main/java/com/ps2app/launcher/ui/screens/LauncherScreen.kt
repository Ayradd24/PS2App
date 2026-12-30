package com.ps2app.launcher.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ps2app.launcher.data.model.EmulatorTarget
import com.ps2app.launcher.data.model.GameSortOrder
import com.ps2app.launcher.data.model.LauncherUiState
import com.ps2app.launcher.data.model.Ps2Game
import com.ps2app.launcher.data.model.XmbActionKind
import com.ps2app.launcher.data.model.XmbBackgroundTheme
import com.ps2app.launcher.data.model.XmbCategory
import com.ps2app.launcher.data.model.XmbListItem
import com.ps2app.launcher.data.repository.GameLibraryRepository
import com.ps2app.launcher.ui.components.ControllerHintsBar
import com.ps2app.launcher.ui.components.GameDetailOverlay
import com.ps2app.launcher.ui.components.XmbAboveBarItem
import com.ps2app.launcher.ui.components.XmbBackground
import com.ps2app.launcher.ui.components.XmbBelowColumn
import com.ps2app.launcher.ui.components.XmbCategoryBar
import com.ps2app.launcher.ui.components.XmbHomeDashboard
import com.ps2app.launcher.ui.components.XmbTopStatusBar
import com.ps2app.launcher.ui.theme.PsBlueGlow
import com.ps2app.launcher.ui.theme.PsBluePrimary
import com.ps2app.launcher.ui.theme.PsCyanAccent
import com.ps2app.launcher.ui.theme.PsDeepMidnight
import com.ps2app.launcher.ui.theme.PsTextPrimary
import com.ps2app.launcher.ui.theme.PsTextSecondary
import com.ps2app.launcher.util.EmulatorLauncher
import com.ps2app.launcher.util.FileFormatUtils
import com.ps2app.launcher.util.GamepadAction
import com.ps2app.launcher.util.GamepadInputHandler
import com.ps2app.launcher.util.LaunchResult
import com.ps2app.launcher.util.SoundEffectHelper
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
    val sfxHelper = remember { SoundEffectHelper() }

    var uiState by remember {
        val initialSort = repository.getSortOrder()
        val initialSfx = repository.isSfxEnabled()
        sfxHelper.isEnabled = initialSfx
        mutableStateOf(
            LauncherUiState(
                selectedCategory = XmbCategory.GAMES,
                games = repository.sortGames(repository.getDummyPs2Games(), initialSort),
                preferredEmulator = repository.getPreferredEmulator(),
                emulatorStatus = EmulatorLauncher.getInstalledStatus(context),
                xmbTheme = repository.getXmbTheme(),
                sortOrder = initialSort,
                sfxEnabled = initialSfx,
                selectedFolderUri = repository.getSavedFolderUri(),
                isUsingDummyData = true
            )
        )
    }

    var detailActionIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(uiState.sfxEnabled) {
        sfxHelper.isEnabled = uiState.sfxEnabled
    }

    val currentItems = remember(uiState) { buildCategoryItems(uiState, repository) }
    val clampedIndex = uiState.currentCategoryIndex.coerceIn(0, (currentItems.size - 1).coerceAtLeast(0))
    val activeItem = currentItems.getOrNull(clampedIndex)
    val aboveBarItem = if (uiState.selectedCategory != XmbCategory.HOME && clampedIndex > 0) {
        currentItems.getOrNull(clampedIndex - 1)
    } else {
        null
    }

    val continueGame = remember(uiState.games) {
        repository.findMostRecentlyPlayed(uiState.games) ?: uiState.games.firstOrNull()
    }
    val hasPlayedBefore = remember(continueGame) {
        (continueGame?.lastPlayedTimestamp ?: 0L) > 0L
    }

    val focusedGamePalette = remember(uiState.selectedCategory, activeItem, continueGame, uiState.games) {
        when {
            uiState.selectedCategory == XmbCategory.HOME -> continueGame?.coverPalette
            activeItem is XmbListItem.GameItem -> activeItem.game.coverPalette
            activeItem is XmbListItem.ActionItem -> activeItem.featuredGame?.coverPalette
                ?: uiState.games.firstOrNull()?.coverPalette
            else -> uiState.games.firstOrNull()?.coverPalette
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

    fun loadFolderFromUri(treeUri: Uri, showEmptyWarning: Boolean, stayOnCurrentTab: Boolean = false) {
        coroutineScope.launch {
            uiState = uiState.copy(isScanningFolder = true)
            val result = repository.scanSafFolder(context, treeUri)
            if (!result.permissionValid) {
                uiState = uiState.copy(isScanningFolder = false)
                if (showEmptyWarning) {
                    showFeedback(
                        "Izin akses folder sudah kedaluwarsa. Silakan pilih ulang folder ROM via Add Folder.",
                        showToast = true
                    )
                }
                return@launch
            }

            if (result.games.isNotEmpty()) {
                val sortedRealGames = repository.sortGames(result.games, uiState.sortOrder)
                val updatedMap = uiState.selectedIndexByCategory.toMutableMap()
                updatedMap[XmbCategory.GAMES] = GAMES_LIST_START_INDEX
                uiState = uiState.copy(
                    selectedCategory = if (stayOnCurrentTab) uiState.selectedCategory else XmbCategory.GAMES,
                    selectedIndexByCategory = updatedMap,
                    games = sortedRealGames,
                    selectedFolderUri = treeUri.toString(),
                    selectedFolderName = result.folderName,
                    isScanningFolder = false,
                    isUsingDummyData = false,
                    detailDialogGame = null
                )
                showFeedback("Memuat ${sortedRealGames.size} game PS2 dari folder \"${result.folderName}\".")
            } else {
                uiState = uiState.copy(
                    selectedFolderUri = treeUri.toString(),
                    selectedFolderName = result.folderName,
                    isScanningFolder = false
                )
                if (showEmptyWarning) {
                    showFeedback(
                        "Tidak ditemukan file .iso, .chd, .gz, atau .cso di \"${result.folderName}\".",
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

    fun rescanSavedFolder() {
        val savedUriString = uiState.selectedFolderUri ?: repository.getSavedFolderUri()
        if (savedUriString.isNullOrBlank()) {
            showFeedback("Belum ada folder ROM tersimpan. Silakan pilih folder lewat SAF.", showToast = true)
            folderPickerLauncher.launch(null)
            return
        }
        val uri = runCatching { Uri.parse(savedUriString) }.getOrNull()
        if (uri == null) {
            folderPickerLauncher.launch(null)
            return
        }
        loadFolderFromUri(uri, showEmptyWarning = true, stayOnCurrentTab = true)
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
        val now = System.currentTimeMillis()
        repository.recordLastPlayed(game.id, now)
        val updatedGames = uiState.games.map { item ->
            if (item.id == game.id) item.copy(lastPlayedTimestamp = now) else item
        }
        val resortedGames = repository.sortGames(updatedGames, uiState.sortOrder)
        val refreshedGame = resortedGames.firstOrNull { it.id == game.id } ?: game.copy(lastPlayedTimestamp = now)

        uiState = uiState.copy(
            games = resortedGames,
            detailDialogGame = if (uiState.detailDialogGame?.id == game.id) refreshedGame else uiState.detailDialogGame
        )

        when (val result = EmulatorLauncher.launchGame(context, refreshedGame, uiState.preferredEmulator)) {
            is LaunchResult.Launched -> {
                val info = if (result.isDummyPlaceholder) {
                    "Meluncurkan \"${game.title}\" (URI demo) ke ${result.emulatorName}."
                } else {
                    "Direct boot \"${game.title}\" ke ${result.emulatorName}..."
                }
                showFeedback(info)
            }

            is LaunchResult.EmulatorNotInstalled -> {
                val targetName = when (result.requestedTarget) {
                    EmulatorTarget.NETHERSX2 -> "NetherSX2 (xyz.nethersx2.android)"
                    EmulatorTarget.AETHERSX2 -> "AetherSX2 (xyz.aethersx2.android)"
                    EmulatorTarget.AUTO -> "AetherSX2 atau NetherSX2"
                }
                val hint = if (result.requestedTarget == EmulatorTarget.NETHERSX2 &&
                    uiState.emulatorStatus.aetherInstalled
                ) {
                    " Jika NetherSX2 Anda memakai package xyz.aethersx2.android, pilih AetherSX2/Auto di Setting."
                } else {
                    ""
                }
                showFeedback(
                    message = "Emulator $targetName belum terinstall di perangkat ini.$hint",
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

    fun changeSortOrder(newOrder: GameSortOrder) {
        repository.saveSortOrder(newOrder)
        val sorted = repository.sortGames(uiState.games, newOrder)
        val updatedMap = uiState.selectedIndexByCategory.toMutableMap()
        if (sorted.isNotEmpty() && (updatedMap[XmbCategory.GAMES] ?: 0) >= GAMES_LIST_START_INDEX) {
            updatedMap[XmbCategory.GAMES] = GAMES_LIST_START_INDEX
        }
        uiState = uiState.copy(
            sortOrder = newOrder,
            games = sorted,
            selectedIndexByCategory = updatedMap
        )
        showFeedback("Daftar diurutkan berdasarkan ${newOrder.label}.")
    }

    fun activateXmbItem(item: XmbListItem) {
        sfxHelper.playConfirm()
        when (item) {
            is XmbListItem.GameItem -> launchSelectedGame(item.game)
            is XmbListItem.ActionItem -> when (item.actionKind) {
                XmbActionKind.LAUNCH_FEATURED_GAME -> item.featuredGame?.let(::launchSelectedGame)
                XmbActionKind.PICK_ROM_FOLDER -> folderPickerLauncher.launch(null)
                XmbActionKind.RESCAN_FOLDER -> rescanSavedFolder()
                XmbActionKind.RESET_DUMMY_GAMES -> {
                    repository.saveFolderUri(null)
                    val sortedDummy = repository.sortGames(repository.getDummyPs2Games(), uiState.sortOrder)
                    val updatedMap = uiState.selectedIndexByCategory.toMutableMap()
                    updatedMap[XmbCategory.GAMES] = GAMES_LIST_START_INDEX
                    uiState = uiState.copy(
                        selectedCategory = XmbCategory.GAMES,
                        selectedIndexByCategory = updatedMap,
                        games = sortedDummy,
                        selectedFolderUri = null,
                        selectedFolderName = null,
                        isUsingDummyData = true
                    )
                    showFeedback("Menampilkan 5 game PS2 demo bawaan.")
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
                    showFeedback("Tema gelombang XMB: ${nextTheme.displayName}.")
                }
                XmbActionKind.CYCLE_SORT_ORDER -> {
                    val orders = GameSortOrder.entries
                    val nextOrder = orders[(orders.indexOf(uiState.sortOrder) + 1) % orders.size]
                    changeSortOrder(nextOrder)
                }
                XmbActionKind.TOGGLE_SFX -> {
                    val nextEnabled = !uiState.sfxEnabled
                    repository.saveSfxEnabled(nextEnabled)
                    sfxHelper.isEnabled = nextEnabled
                    uiState = uiState.copy(sfxEnabled = nextEnabled)
                    if (nextEnabled) sfxHelper.playConfirm()
                    showFeedback("Efek suara navigasi stik (SFX): ${if (nextEnabled) "Aktif" else "Nonaktif"}.")
                }
            }
        }
    }

    fun openDetailForCurrentFocus() {
        val targetGame: Ps2Game? = when {
            uiState.selectedCategory == XmbCategory.GAMES && activeItem is XmbListItem.GameItem -> activeItem.game
            uiState.selectedCategory == XmbCategory.HOME && clampedIndex == 0 -> continueGame
            else -> null
        }

        if (targetGame != null) {
            sfxHelper.playConfirm()
            detailActionIndex = 0
            uiState = uiState.copy(detailDialogGame = targetGame)
        } else {
            sfxHelper.playConfirm()
            rescanSavedFolder()
        }
    }

    fun handleDetailOverlayAction(action: GamepadAction) {
        val detailGame = uiState.detailDialogGame ?: return
        when (action) {
            GamepadAction.NAVIGATE_LEFT,
            GamepadAction.NAVIGATE_UP -> {
                sfxHelper.playMove()
                detailActionIndex = if (detailActionIndex > 0) detailActionIndex - 1 else 2
            }
            GamepadAction.NAVIGATE_RIGHT,
            GamepadAction.NAVIGATE_DOWN -> {
                sfxHelper.playMove()
                detailActionIndex = (detailActionIndex + 1) % 3
            }
            GamepadAction.CONFIRM -> {
                sfxHelper.playConfirm()
                when (detailActionIndex) {
                    0 -> launchSelectedGame(detailGame)
                    1 -> rescanSavedFolder()
                    else -> uiState = uiState.copy(detailDialogGame = null)
                }
            }
            GamepadAction.BACK,
            GamepadAction.INFO_OR_REFRESH -> {
                sfxHelper.playBack()
                uiState = uiState.copy(detailDialogGame = null)
            }
            else -> Unit
        }
    }

    fun handleGamepadAction(action: GamepadAction) {
        if (uiState.detailDialogGame != null) {
            handleDetailOverlayAction(action)
            return
        }

        val categories = XmbCategory.entries
        val currentCatIdx = categories.indexOf(uiState.selectedCategory).coerceAtLeast(0)

        if (uiState.selectedCategory == XmbCategory.HOME) {
            val homeIdx = (uiState.selectedIndexByCategory[XmbCategory.HOME] ?: 0).coerceIn(0, 3)
            when (action) {
                GamepadAction.NAVIGATE_LEFT -> {
                    if (homeIdx in 2..3) {
                        sfxHelper.playMove()
                        updateCategoryIndex(XmbCategory.HOME, homeIdx - 1)
                    }
                }
                GamepadAction.NAVIGATE_RIGHT -> {
                    sfxHelper.playMove()
                    if (homeIdx in 1..2) {
                        updateCategoryIndex(XmbCategory.HOME, homeIdx + 1)
                    } else {
                        uiState = uiState.copy(selectedCategory = XmbCategory.GAMES)
                    }
                }
                GamepadAction.NAVIGATE_UP -> {
                    if (homeIdx > 0) {
                        sfxHelper.playMove()
                        updateCategoryIndex(XmbCategory.HOME, 0)
                    }
                }
                GamepadAction.NAVIGATE_DOWN -> {
                    if (homeIdx == 0) {
                        sfxHelper.playMove()
                        updateCategoryIndex(XmbCategory.HOME, 1)
                    }
                }
                GamepadAction.JUMP_LEFT -> {
                    sfxHelper.playMove()
                    updateCategoryIndex(XmbCategory.HOME, 0)
                }
                GamepadAction.JUMP_RIGHT -> {
                    sfxHelper.playMove()
                    updateCategoryIndex(XmbCategory.HOME, 3)
                }
                GamepadAction.CONFIRM -> {
                    sfxHelper.playConfirm()
                    when (homeIdx) {
                        0 -> continueGame?.let(::launchSelectedGame)
                        1 -> uiState = uiState.copy(selectedCategory = XmbCategory.GAMES)
                        2 -> folderPickerLauncher.launch(null)
                        3 -> rescanSavedFolder()
                    }
                }
                GamepadAction.BACK -> {
                    sfxHelper.playBack()
                    uiState = uiState.copy(selectedCategory = XmbCategory.GAMES)
                }
                GamepadAction.INFO_OR_REFRESH -> openDetailForCurrentFocus()
                GamepadAction.OPEN_FOLDER -> {
                    sfxHelper.playConfirm()
                    folderPickerLauncher.launch(null)
                }
                GamepadAction.OPEN_SETTINGS -> {
                    sfxHelper.playMove()
                    uiState = uiState.copy(selectedCategory = XmbCategory.SETTING)
                }
            }
            return
        }

        val items = buildCategoryItems(uiState, repository)
        val currentIdx = (uiState.selectedIndexByCategory[uiState.selectedCategory] ?: 0)
            .coerceIn(0, (items.size - 1).coerceAtLeast(0))

        when (action) {
            GamepadAction.NAVIGATE_LEFT -> {
                if (currentCatIdx > 0) {
                    sfxHelper.playMove()
                    uiState = uiState.copy(selectedCategory = categories[currentCatIdx - 1])
                }
            }

            GamepadAction.NAVIGATE_RIGHT -> {
                if (currentCatIdx < categories.lastIndex) {
                    sfxHelper.playMove()
                    uiState = uiState.copy(selectedCategory = categories[currentCatIdx + 1])
                }
            }

            GamepadAction.NAVIGATE_UP -> {
                if (currentIdx > 0) {
                    sfxHelper.playMove()
                    updateCategoryIndex(uiState.selectedCategory, currentIdx - 1)
                }
            }

            GamepadAction.NAVIGATE_DOWN -> {
                if (currentIdx < items.lastIndex) {
                    sfxHelper.playMove()
                    updateCategoryIndex(uiState.selectedCategory, currentIdx + 1)
                }
            }

            GamepadAction.JUMP_LEFT -> {
                if (items.isNotEmpty()) {
                    sfxHelper.playMove()
                    val target = (currentIdx - 3).coerceAtLeast(0)
                    updateCategoryIndex(uiState.selectedCategory, target)
                }
            }

            GamepadAction.JUMP_RIGHT -> {
                if (items.isNotEmpty()) {
                    sfxHelper.playMove()
                    val target = (currentIdx + 3).coerceAtMost(items.lastIndex)
                    updateCategoryIndex(uiState.selectedCategory, target)
                }
            }

            GamepadAction.CONFIRM -> {
                items.getOrNull(currentIdx)?.let(::activateXmbItem)
            }

            GamepadAction.BACK -> {
                sfxHelper.playBack()
                if (uiState.selectedCategory != XmbCategory.GAMES) {
                    uiState = uiState.copy(selectedCategory = XmbCategory.GAMES)
                } else if (currentIdx < GAMES_LIST_START_INDEX && items.size > GAMES_LIST_START_INDEX) {
                    updateCategoryIndex(XmbCategory.GAMES, GAMES_LIST_START_INDEX)
                } else {
                    showFeedback("Tekan ✕ / A untuk Play atau ← / → untuk berpindah tab.")
                }
            }

            GamepadAction.INFO_OR_REFRESH -> {
                openDetailForCurrentFocus()
            }

            GamepadAction.OPEN_FOLDER -> {
                sfxHelper.playConfirm()
                folderPickerLauncher.launch(null)
            }

            GamepadAction.OPEN_SETTINGS -> {
                sfxHelper.playMove()
                uiState = uiState.copy(selectedCategory = XmbCategory.SETTING)
            }
        }
    }

    BackHandler(enabled = uiState.detailDialogGame != null || uiState.selectedCategory != XmbCategory.GAMES) {
        sfxHelper.playBack()
        if (uiState.detailDialogGame != null) {
            uiState = uiState.copy(detailDialogGame = null)
        } else {
            uiState = uiState.copy(selectedCategory = XmbCategory.GAMES)
        }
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

                XmbTopStatusBar(
                    emulatorStatus = uiState.emulatorStatus,
                    folderName = uiState.selectedFolderName,
                    isUsingDummyData = uiState.isUsingDummyData,
                    onAddFolderClick = {
                        sfxHelper.playConfirm()
                        folderPickerLauncher.launch(null)
                    },
                    modifier = Modifier.align(Alignment.TopEnd)
                )

                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    XmbAboveBarItem(
                        item = aboveBarItem,
                        iconCenterOffset = crossbarCenterX,
                        isCompactHeight = isCompactHeight,
                        onClick = {
                            if (clampedIndex > 0) {
                                sfxHelper.playMove()
                                updateCategoryIndex(uiState.selectedCategory, clampedIndex - 1)
                            }
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            XmbCategoryBar(
                                selectedCategory = uiState.selectedCategory,
                                crossbarCenterX = crossbarCenterX,
                                categorySpacing = categorySpacing,
                                isCompactHeight = isCompactHeight,
                                onSelectCategory = { category ->
                                    sfxHelper.playMove()
                                    uiState = uiState.copy(selectedCategory = category)
                                }
                            )
                        }

                        if (uiState.selectedCategory == XmbCategory.GAMES) {
                            SortQuickStrip(
                                currentSort = uiState.sortOrder,
                                onSelectSort = { order ->
                                    sfxHelper.playConfirm()
                                    changeSortOrder(order)
                                },
                                modifier = Modifier.padding(end = 28.dp)
                            )
                        }
                    }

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
                        if (uiState.selectedCategory == XmbCategory.HOME) {
                            val homeIndex = (uiState.selectedIndexByCategory[XmbCategory.HOME] ?: 0)
                                .coerceIn(0, 3)
                            XmbHomeDashboard(
                                continueGame = continueGame,
                                hasPlayedBefore = hasPlayedBefore,
                                gameCount = uiState.games.size,
                                isUsingDummyData = uiState.isUsingDummyData,
                                folderName = uiState.selectedFolderName,
                                emulatorStatus = uiState.emulatorStatus,
                                preferredEmulator = uiState.preferredEmulator,
                                selectedHomeIndex = homeIndex,
                                startPadding = crossbarCenterX,
                                isCompactHeight = isCompactHeight,
                                onSelectHomeIndex = { idx ->
                                    updateCategoryIndex(XmbCategory.HOME, idx)
                                },
                                onPlayContinue = { game ->
                                    sfxHelper.playConfirm()
                                    launchSelectedGame(game)
                                },
                                onGoToGames = {
                                    sfxHelper.playConfirm()
                                    uiState = uiState.copy(selectedCategory = XmbCategory.GAMES)
                                },
                                onPickFolder = {
                                    sfxHelper.playConfirm()
                                    folderPickerLauncher.launch(null)
                                },
                                onRescanFolder = {
                                    sfxHelper.playConfirm()
                                    rescanSavedFolder()
                                }
                            )
                        } else {
                            XmbBelowColumn(
                                items = currentItems,
                                selectedIndex = clampedIndex,
                                iconCenterOffset = crossbarCenterX,
                                isCompactHeight = isCompactHeight,
                                onSelectIndex = { idx ->
                                    sfxHelper.playMove()
                                    updateCategoryIndex(uiState.selectedCategory, idx)
                                },
                                onActivateItem = ::activateXmbItem,
                                onShowGameInfo = { gameItem ->
                                    sfxHelper.playConfirm()
                                    detailActionIndex = 0
                                    uiState = uiState.copy(detailDialogGame = gameItem.game)
                                }
                            )
                        }
                    }

                    ControllerHintsBar()
                }
            }
        }

        AnimatedVisibility(
            visible = uiState.detailDialogGame != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            uiState.detailDialogGame?.let { detailGame ->
                GameDetailOverlay(
                    game = detailGame,
                    focusedActionIndex = detailActionIndex,
                    onSelectActionIndex = { idx -> detailActionIndex = idx },
                    onPlay = { game ->
                        sfxHelper.playConfirm()
                        launchSelectedGame(game)
                    },
                    onRescanFolder = {
                        sfxHelper.playConfirm()
                        rescanSavedFolder()
                    },
                    onDismiss = {
                        sfxHelper.playBack()
                        uiState = uiState.copy(detailDialogGame = null)
                    }
                )
            }
        }
    }
}

@Composable
private fun SortQuickStrip(
    currentSort: GameSortOrder,
    onSelectSort: (GameSortOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GameSortOrder.entries.forEach { order ->
            val isSelected = order == currentSort
            val interaction = remember(order) { MutableInteractionSource() }
            Surface(
                color = if (isSelected) PsBluePrimary.copy(alpha = 0.42f) else Color.Black.copy(alpha = 0.30f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    width = if (isSelected) 1.3.dp else 0.8.dp,
                    color = if (isSelected) PsCyanAccent else Color.White.copy(alpha = 0.18f)
                ),
                modifier = Modifier.clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = { onSelectSort(order) }
                )
            ) {
                Text(
                    text = order.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isSelected) PsCyanAccent else PsTextSecondary,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
        }
    }
}

private const val GAMES_LIST_START_INDEX = 2

private fun buildCategoryItems(
    state: LauncherUiState,
    repository: GameLibraryRepository
): List<XmbListItem> {
    return when (state.selectedCategory) {
        XmbCategory.HOME -> {
            val featuredGame = repository.findMostRecentlyPlayed(state.games) ?: state.games.firstOrNull()
            buildList {
                if (featuredGame != null) {
                    add(
                        XmbListItem.ActionItem(
                            id = "home_continue",
                            title = featuredGame.title,
                            subtitle = FileFormatUtils.formatLastPlayed(featuredGame.lastPlayedTimestamp)
                                ?: "${featuredGame.fileSizeFormatted} • ${featuredGame.format.label}",
                            actionKind = XmbActionKind.LAUNCH_FEATURED_GAME,
                            featuredGame = featuredGame
                        )
                    )
                }
            }
        }

        XmbCategory.GAMES -> {
            buildList {
                add(
                    XmbListItem.ActionItem(
                        id = "games_sort_order",
                        title = "Sortir Koleksi: ${state.sortOrder.label}",
                        subtitle = "Tekan ✕ / A untuk ubah (Abjad A-Z • Terakhir Dimainkan • Ukuran File)",
                        actionKind = XmbActionKind.CYCLE_SORT_ORDER
                    )
                )
                add(
                    XmbListItem.ActionItem(
                        id = "games_select_folder",
                        title = "Select ISO / CHD / CSO Folder",
                        subtitle = if (state.isUsingDummyData || state.selectedFolderName == null) {
                            "Saat ini Mode Demo (5 game) — pilih folder ROM via SAF"
                        } else {
                            "Folder aktif: ${state.selectedFolderName} • ${state.games.size} ROM"
                        },
                        actionKind = XmbActionKind.PICK_ROM_FOLDER
                    )
                )
                state.games.forEach { game ->
                    add(
                        XmbListItem.GameItem(
                            game = game,
                            lastPlayedText = FileFormatUtils.formatLastPlayed(
                                game.lastPlayedTimestamp,
                                includePrefix = false
                            )
                        )
                    )
                }
            }
        }

        XmbCategory.SETTING -> {
            listOf(
                XmbListItem.ActionItem(
                    id = "set_pick_folder",
                    title = "ROM Directory (SAF): Pilih / Ganti Folder",
                    subtitle = if (state.selectedFolderName != null && !state.isUsingDummyData) {
                        "Folder aktif: ${state.selectedFolderName} (${state.games.size} game)"
                    } else {
                        "Pilih folder berisi file .iso, .chd, .gz, atau .cso"
                    },
                    actionKind = XmbActionKind.PICK_ROM_FOLDER
                ),
                XmbListItem.ActionItem(
                    id = "set_rescan_library",
                    title = "Rescan Library",
                    subtitle = if (state.selectedFolderUri != null) {
                        "Muat ulang file ISO/CHD/GZ/CSO terbaru dari folder aktif"
                    } else {
                        "Pilih folder ROM terlebih dahulu sebelum rescan"
                    },
                    actionKind = XmbActionKind.RESCAN_FOLDER
                ),
                XmbListItem.ActionItem(
                    id = "set_emu_aether",
                    title = "Target Emulator: AetherSX2",
                    subtitle = "Package: xyz.aethersx2.android (${if (state.emulatorStatus.aetherInstalled) "Terinstall" else "Belum ada"})",
                    actionKind = XmbActionKind.SELECT_EMULATOR_AETHER,
                    isActiveOption = state.preferredEmulator == EmulatorTarget.AETHERSX2
                ),
                XmbListItem.ActionItem(
                    id = "set_emu_nether",
                    title = "Target Emulator: NetherSX2",
                    subtitle = "Package: xyz.nethersx2.android (${if (state.emulatorStatus.netherInstalled) "Terinstall" else "Belum ada"})",
                    actionKind = XmbActionKind.SELECT_EMULATOR_NETHER,
                    isActiveOption = state.preferredEmulator == EmulatorTarget.NETHERSX2
                ),
                XmbListItem.ActionItem(
                    id = "set_emu_auto",
                    title = "Target Emulator: Auto",
                    subtitle = "Otomatis pilih NetherSX2 / AetherSX2 yang terinstall",
                    actionKind = XmbActionKind.SELECT_EMULATOR_AUTO,
                    isActiveOption = state.preferredEmulator == EmulatorTarget.AUTO
                ),
                XmbListItem.ActionItem(
                    id = "set_xmb_theme",
                    title = "Tema Gelombang XMB: ${state.xmbTheme.displayName}",
                    subtitle = "Preset: Classic Blue • PS3 Gold/Brown • Midnight Black • Dynamic",
                    actionKind = XmbActionKind.CYCLE_XMB_THEME
                ),
                XmbListItem.ActionItem(
                    id = "set_sfx_toggle",
                    title = "Efek Suara Navigasi Stik (SFX): ${if (state.sfxEnabled) "ON" else "OFF"}",
                    subtitle = "Aktifkan atau matikan bunyi klik konsol saat navigasi gamepad",
                    actionKind = XmbActionKind.TOGGLE_SFX,
                    isActiveOption = state.sfxEnabled
                ),
                XmbListItem.ActionItem(
                    id = "set_open_emulator",
                    title = "Buka Aplikasi Emulator",
                    subtitle = "Luncurkan AetherSX2 / NetherSX2 untuk setup PS2 BIOS",
                    actionKind = XmbActionKind.OPEN_EMULATOR_APP
                ),
                XmbListItem.ActionItem(
                    id = "set_reset_dummy",
                    title = "Reset ke Demo Library (5 Game Dummy)",
                    subtitle = "Tampilkan kembali daftar game dummy MVP bawaan",
                    actionKind = XmbActionKind.RESET_DUMMY_GAMES,
                    isActiveOption = state.isUsingDummyData
                )
            )
        }
    }
}
