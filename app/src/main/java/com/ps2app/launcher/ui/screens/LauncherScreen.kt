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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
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
import com.ps2app.launcher.data.repository.GameLibraryRepository
import com.ps2app.launcher.ui.components.ControllerHintsBar
import com.ps2app.launcher.ui.components.DynamicConsoleBackground
import com.ps2app.launcher.ui.components.FocusedGameDetailPanel
import com.ps2app.launcher.ui.components.GameCarouselCard
import com.ps2app.launcher.ui.components.SettingsOverlay
import com.ps2app.launcher.ui.components.TopHudBar
import com.ps2app.launcher.ui.theme.PsBlueGlow
import com.ps2app.launcher.ui.theme.PsDeepMidnight
import com.ps2app.launcher.ui.theme.PsTextPrimary
import com.ps2app.launcher.util.EmulatorLauncher
import com.ps2app.launcher.util.GamepadAction
import com.ps2app.launcher.util.GamepadInputHandler
import com.ps2app.launcher.util.LaunchResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private enum class FocusZone {
    CAROUSEL,
    PLAY_BUTTON,
    TOP_ADD_FOLDER,
    TOP_SETTINGS
}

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

    var uiState by remember {
        mutableStateOf(
            LauncherUiState(
                games = repository.getDummyPs2Games(),
                selectedGameIndex = 0,
                preferredEmulator = repository.getPreferredEmulator(),
                emulatorStatus = EmulatorLauncher.getInstalledStatus(context),
                selectedFolderUri = repository.getSavedFolderUri(),
                isUsingDummyData = true
            )
        )
    }

    var focusedZone by remember { mutableStateOf(FocusZone.CAROUSEL) }
    val lazyListState = rememberLazyListState()

    val addFolderFocusRequester = remember { FocusRequester() }
    val settingsFocusRequester = remember { FocusRequester() }
    val playButtonFocusRequester = remember { FocusRequester() }
    val cardFocusRequesters = remember(uiState.games.size) {
        List(uiState.games.size) { FocusRequester() }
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

    fun loadFolderFromUri(treeUri: Uri, showEmptyWarning: Boolean) {
        coroutineScope.launch {
            uiState = uiState.copy(isScanningFolder = true)
            val result = repository.scanSafFolder(context, treeUri)
            if (result.games.isNotEmpty()) {
                uiState = uiState.copy(
                    games = result.games,
                    selectedGameIndex = 0,
                    selectedFolderUri = treeUri.toString(),
                    selectedFolderName = result.folderName,
                    isScanningFolder = false,
                    isUsingDummyData = false,
                    isSettingsVisible = false
                )
                focusedZone = FocusZone.CAROUSEL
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

    // Pemilih Folder ISO menggunakan Storage Access Framework (SAF)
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
                // Beberapa document provider tidak mendukung persistable permission; tetap lanjut scan.
            }
            repository.saveFolderUri(pickedUri.toString())
            loadFolderFromUri(pickedUri, showEmptyWarning = true)
        }
    }

    // Muat ulang folder tersimpan saat startup (jika sebelumnya sudah dipilih) & refresh status emulator onResume
    LaunchedEffect(Unit) {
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

    fun handleLauncherAction(action: GamepadAction) {
        val gameCount = uiState.games.size
        when (action) {
            GamepadAction.NAVIGATE_LEFT -> {
                when (focusedZone) {
                    FocusZone.CAROUSEL, FocusZone.PLAY_BUTTON -> {
                        if (gameCount > 0 && uiState.selectedGameIndex > 0) {
                            uiState = uiState.copy(selectedGameIndex = uiState.selectedGameIndex - 1)
                        }
                    }
                    FocusZone.TOP_SETTINGS -> focusedZone = FocusZone.TOP_ADD_FOLDER
                    FocusZone.TOP_ADD_FOLDER -> Unit
                }
            }

            GamepadAction.NAVIGATE_RIGHT -> {
                when (focusedZone) {
                    FocusZone.CAROUSEL, FocusZone.PLAY_BUTTON -> {
                        if (gameCount > 0 && uiState.selectedGameIndex < gameCount - 1) {
                            uiState = uiState.copy(selectedGameIndex = uiState.selectedGameIndex + 1)
                        }
                    }
                    FocusZone.TOP_ADD_FOLDER -> focusedZone = FocusZone.TOP_SETTINGS
                    FocusZone.TOP_SETTINGS -> Unit
                }
            }

            GamepadAction.NAVIGATE_UP -> {
                focusedZone = when (focusedZone) {
                    FocusZone.PLAY_BUTTON -> FocusZone.CAROUSEL
                    FocusZone.CAROUSEL -> FocusZone.TOP_ADD_FOLDER
                    FocusZone.TOP_ADD_FOLDER, FocusZone.TOP_SETTINGS -> focusedZone
                }
            }

            GamepadAction.NAVIGATE_DOWN -> {
                focusedZone = when (focusedZone) {
                    FocusZone.TOP_ADD_FOLDER, FocusZone.TOP_SETTINGS -> FocusZone.CAROUSEL
                    FocusZone.CAROUSEL -> FocusZone.PLAY_BUTTON
                    FocusZone.PLAY_BUTTON -> FocusZone.PLAY_BUTTON
                }
            }

            GamepadAction.JUMP_LEFT -> {
                if (gameCount > 0) {
                    val target = (uiState.selectedGameIndex - 2).coerceAtLeast(0)
                    uiState = uiState.copy(selectedGameIndex = target)
                    focusedZone = FocusZone.CAROUSEL
                }
            }

            GamepadAction.JUMP_RIGHT -> {
                if (gameCount > 0) {
                    val target = (uiState.selectedGameIndex + 2).coerceAtMost(gameCount - 1)
                    uiState = uiState.copy(selectedGameIndex = target)
                    focusedZone = FocusZone.CAROUSEL
                }
            }

            GamepadAction.CONFIRM -> {
                when (focusedZone) {
                    FocusZone.CAROUSEL, FocusZone.PLAY_BUTTON -> {
                        uiState.focusedGame?.let(::launchSelectedGame)
                    }
                    FocusZone.TOP_ADD_FOLDER -> folderPickerLauncher.launch(null)
                    FocusZone.TOP_SETTINGS -> uiState = uiState.copy(isSettingsVisible = true)
                }
            }

            GamepadAction.BACK -> {
                if (focusedZone != FocusZone.CAROUSEL) {
                    focusedZone = FocusZone.CAROUSEL
                } else {
                    showFeedback("Tekan tombol Play (A / ✕) untuk menjalankan game.")
                }
            }

            GamepadAction.OPEN_FOLDER -> {
                folderPickerLauncher.launch(null)
            }

            GamepadAction.OPEN_SETTINGS -> {
                uiState = uiState.copy(isSettingsVisible = true)
            }
        }
    }

    // Tangkap input Analog Stick / HAT axis dari MainActivity saat Settings tidak terbuka
    LaunchedEffect(gamepadHandler) {
        gamepadHandler.actions.collect { action ->
            if (!uiState.isSettingsVisible) {
                handleLauncherAction(action)
            }
        }
    }

    // Auto-scroll horizontal carousel agar kartu yang dipilih selalu berada di tengah viewport
    LaunchedEffect(uiState.selectedGameIndex, uiState.games.size) {
        if (uiState.games.isEmpty()) return@LaunchedEffect
        val targetIndex = uiState.selectedGameIndex.coerceIn(0, uiState.games.lastIndex)
        lazyListState.animateScrollToItem(index = targetIndex, scrollOffset = 0)
    }

    BackHandler(enabled = uiState.isSettingsVisible) {
        uiState = uiState.copy(isSettingsVisible = false)
    }

    // Sinkronkan FocusRequester Compose ke elemen yang sedang aktif
    LaunchedEffect(uiState.selectedGameIndex, focusedZone, uiState.isSettingsVisible, uiState.games.size) {
        if (uiState.isSettingsVisible || uiState.games.isEmpty()) return@LaunchedEffect
        when (focusedZone) {
            FocusZone.CAROUSEL -> {
                val targetIndex = uiState.selectedGameIndex.coerceIn(0, uiState.games.lastIndex)
                snapshotFlow {
                    lazyListState.layoutInfo.visibleItemsInfo.any { it.index == targetIndex }
                }.first { it }
                runCatching { cardFocusRequesters.getOrNull(targetIndex)?.requestFocus() }
            }
            FocusZone.PLAY_BUTTON -> runCatching { playButtonFocusRequester.requestFocus() }
            FocusZone.TOP_ADD_FOLDER -> runCatching { addFolderFocusRequester.requestFocus() }
            FocusZone.TOP_SETTINGS -> runCatching { settingsFocusRequester.requestFocus() }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onPreviewKeyEvent { keyEvent ->
                if (uiState.isSettingsVisible) return@onPreviewKeyEvent false
                val mapped = gamepadHandler.mapKeyEvent(keyEvent.nativeKeyEvent) ?: return@onPreviewKeyEvent false
                handleLauncherAction(mapped)
                true
            }
    ) {
        DynamicConsoleBackground(palette = uiState.focusedGame?.coverPalette)

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = PsDeepMidnight,
                        contentColor = PsTextPrimary,
                        shape = RoundedCornerShape(12.dp)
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
                val cardWidth = if (isCompactHeight) 156.dp else 196.dp
                val cardHeight = if (isCompactHeight) 196.dp else 248.dp
                val horizontalEdgePadding = ((maxWidth - cardWidth) / 2).coerceAtLeast(28.dp)

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        TopHudBar(
                            gameCount = uiState.games.size,
                            folderName = uiState.selectedFolderName,
                            isUsingDummyData = uiState.isUsingDummyData,
                            emulatorStatus = uiState.emulatorStatus,
                            isAddFolderFocused = focusedZone == FocusZone.TOP_ADD_FOLDER && !uiState.isSettingsVisible,
                            isSettingsFocused = focusedZone == FocusZone.TOP_SETTINGS && !uiState.isSettingsVisible,
                            addFolderFocusRequester = addFolderFocusRequester,
                            settingsFocusRequester = settingsFocusRequester,
                            onAddFolderFocusGained = { focusedZone = FocusZone.TOP_ADD_FOLDER },
                            onSettingsFocusGained = { focusedZone = FocusZone.TOP_SETTINGS },
                            onAddFolderClick = {
                                focusedZone = FocusZone.TOP_ADD_FOLDER
                                folderPickerLauncher.launch(null)
                            },
                            onSettingsClick = {
                                focusedZone = FocusZone.TOP_SETTINGS
                                uiState = uiState.copy(isSettingsVisible = true)
                            }
                        )

                        if (uiState.isScanningFolder) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 28.dp),
                                color = PsBlueGlow,
                                trackColor = Color.White.copy(alpha = 0.12f)
                            )
                        }
                    }

                    // Carousel Kartu Game Horizontal ala PS5 / XMB
                    LazyRow(
                        state = lazyListState,
                        contentPadding = PaddingValues(
                            horizontal = horizontalEdgePadding,
                            vertical = if (isCompactHeight) 14.dp else 20.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 18.dp else 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(
                            items = uiState.games,
                            key = { _, game -> game.id }
                        ) { index, game ->
                            val isSelected = index == uiState.selectedGameIndex
                            val hasCardInputFocus = isSelected &&
                                focusedZone == FocusZone.CAROUSEL &&
                                !uiState.isSettingsVisible

                            GameCarouselCard(
                                game = game,
                                isSelected = isSelected,
                                hasInputFocus = hasCardInputFocus,
                                cardWidth = cardWidth,
                                cardHeight = cardHeight,
                                focusRequester = cardFocusRequesters[index],
                                onFocusGained = {
                                    uiState = uiState.copy(selectedGameIndex = index)
                                    focusedZone = FocusZone.CAROUSEL
                                },
                                onClick = {
                                    if (isSelected) {
                                        launchSelectedGame(game)
                                    } else {
                                        uiState = uiState.copy(selectedGameIndex = index)
                                        focusedZone = FocusZone.CAROUSEL
                                    }
                                }
                            )
                        }
                    }

                    // Panel Judul Game, Ukuran File & Tombol Play + Hint Kontroler
                    Column(modifier = Modifier.fillMaxWidth()) {
                        FocusedGameDetailPanel(
                            game = uiState.focusedGame,
                            isPlayButtonFocused = focusedZone == FocusZone.PLAY_BUTTON && !uiState.isSettingsVisible,
                            isCompactHeight = isCompactHeight,
                            playButtonFocusRequester = playButtonFocusRequester,
                            onPlayFocusGained = { focusedZone = FocusZone.PLAY_BUTTON },
                            onPlayClick = { game ->
                                focusedZone = FocusZone.PLAY_BUTTON
                                launchSelectedGame(game)
                            }
                        )

                        Spacer(modifier = Modifier.height(if (isCompactHeight) 2.dp else 6.dp))

                        ControllerHintsBar()
                    }
                }
            }
        }

        // Settings & SAF Folder Picker Overlay
        AnimatedVisibility(
            visible = uiState.isSettingsVisible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            SettingsOverlay(
                preferredEmulator = uiState.preferredEmulator,
                emulatorStatus = uiState.emulatorStatus,
                selectedFolderName = uiState.selectedFolderName,
                isUsingDummyData = uiState.isUsingDummyData,
                gamepadHandler = gamepadHandler,
                onSelectEmulator = { target ->
                    repository.savePreferredEmulator(target)
                    uiState = uiState.copy(preferredEmulator = target)
                    showFeedback("Target emulator diubah ke ${target.displayName}.")
                },
                onChooseFolder = {
                    uiState = uiState.copy(isSettingsVisible = false)
                    folderPickerLauncher.launch(null)
                },
                onResetToDummy = {
                    repository.saveFolderUri(null)
                    uiState = uiState.copy(
                        games = repository.getDummyPs2Games(),
                        selectedGameIndex = 0,
                        selectedFolderUri = null,
                        selectedFolderName = null,
                        isUsingDummyData = true,
                        isSettingsVisible = false
                    )
                    focusedZone = FocusZone.CAROUSEL
                    showFeedback("Menampilkan 5 game PS2 demo MVP.")
                },
                onOpenEmulatorHome = {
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
                },
                onDismiss = {
                    uiState = uiState.copy(isSettingsVisible = false)
                }
            )
        }
    }
}
