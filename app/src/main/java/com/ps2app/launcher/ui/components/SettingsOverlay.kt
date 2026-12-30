package com.ps2app.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Launch
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ps2app.launcher.data.model.EmulatorTarget
import com.ps2app.launcher.data.model.InstalledEmulatorStatus
import com.ps2app.launcher.ui.theme.PsBlueGlow
import com.ps2app.launcher.ui.theme.PsBluePrimary
import com.ps2app.launcher.ui.theme.PsCyanAccent
import com.ps2app.launcher.ui.theme.PsDeepMidnight
import com.ps2app.launcher.ui.theme.PsObsidian
import com.ps2app.launcher.ui.theme.PsSuccessGreen
import com.ps2app.launcher.ui.theme.PsSurfaceCard
import com.ps2app.launcher.ui.theme.PsTextPrimary
import com.ps2app.launcher.ui.theme.PsTextSecondary
import com.ps2app.launcher.ui.theme.PsWarningAmber
import com.ps2app.launcher.util.GamepadAction
import com.ps2app.launcher.util.GamepadInputHandler

/**
 * Overlay Settings bergaya konsol di dalam tree Compose yang sama,
 * sehingga D-Pad, Analog Stick, BUTTON_A, dan BUTTON_B tetap terkelola dengan mulus.
 */
@Composable
fun SettingsOverlay(
    preferredEmulator: EmulatorTarget,
    emulatorStatus: InstalledEmulatorStatus,
    selectedFolderName: String?,
    isUsingDummyData: Boolean,
    gamepadHandler: GamepadInputHandler,
    onSelectEmulator: (EmulatorTarget) -> Unit,
    onChooseFolder: () -> Unit,
    onResetToDummy: () -> Unit,
    onOpenEmulatorHome: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Urutan item focusable:
    // 0: AUTO, 1: NETHERSX2, 2: AETHERSX2, 3: Choose Folder, 4: Reset Dummy, 5: Open Emulator, 6: Close
    val itemCount = 7
    var focusedRow by remember { mutableIntStateOf(0) }
    val itemRequesters = remember { List(itemCount) { FocusRequester() } }
    val scrollState = rememberScrollState()

    fun triggerItem(index: Int) {
        when (index) {
            0 -> onSelectEmulator(EmulatorTarget.AUTO)
            1 -> onSelectEmulator(EmulatorTarget.NETHERSX2)
            2 -> onSelectEmulator(EmulatorTarget.AETHERSX2)
            3 -> onChooseFolder()
            4 -> onResetToDummy()
            5 -> onOpenEmulatorHome()
            6 -> onDismiss()
        }
    }

    fun handleSettingsAction(action: GamepadAction) {
        when (action) {
            GamepadAction.NAVIGATE_UP -> {
                focusedRow = if (focusedRow > 0) focusedRow - 1 else itemCount - 1
            }
            GamepadAction.NAVIGATE_DOWN -> {
                focusedRow = (focusedRow + 1) % itemCount
            }
            GamepadAction.CONFIRM -> triggerItem(focusedRow)
            GamepadAction.BACK,
            GamepadAction.OPEN_SETTINGS -> onDismiss()
            else -> Unit
        }
    }

    LaunchedEffect(focusedRow) {
        kotlinx.coroutines.yield()
        runCatching { itemRequesters.getOrNull(focusedRow)?.requestFocus() }
    }

    LaunchedEffect(gamepadHandler) {
        gamepadHandler.actions.collect { action ->
            handleSettingsAction(action)
        }
    }

    val backdropInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PsObsidian.copy(alpha = 0.80f))
            .clickable(
                interactionSource = backdropInteraction,
                indication = null,
                onClick = onDismiss
            )
            .onPreviewKeyEvent { keyEvent ->
                val mapped = gamepadHandler.mapKeyEvent(keyEvent.nativeKeyEvent) ?: return@onPreviewKeyEvent false
                handleSettingsAction(mapped)
                true
            },
        contentAlignment = Alignment.Center
    ) {
        val cardInteraction = remember { MutableInteractionSource() }

        Surface(
            color = PsDeepMidnight,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.2.dp, PsBlueGlow.copy(alpha = 0.55f)),
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(0.84f)
                .padding(vertical = 18.dp)
                .clickable(
                    interactionSource = cardInteraction,
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Launcher & Emulator Settings",
                            style = MaterialTheme.typography.titleLarge,
                            color = PsTextPrimary
                        )
                        Text(
                            text = "Pilih emulator target dan folder ROM PS2 (.iso / .chd)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PsTextSecondary
                        )
                    }

                    Text(
                        text = "B / ◯ Tutup",
                        style = MaterialTheme.typography.labelMedium,
                        color = PsCyanAccent
                    )
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                // Status instalasi paket emulator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatusChip(
                        name = "NetherSX2",
                        packageId = "xyz.nethersx2.android",
                        installed = emulatorStatus.netherInstalled,
                        modifier = Modifier.weight(1f)
                    )
                    StatusChip(
                        name = "AetherSX2",
                        packageId = "xyz.aethersx2.android",
                        installed = emulatorStatus.aetherInstalled,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = "Target Emulator Default",
                    style = MaterialTheme.typography.labelMedium,
                    color = PsCyanAccent
                )

                EmulatorTarget.entries.forEachIndexed { index, target ->
                    SettingsRowButton(
                        title = target.displayName,
                        subtitle = target.packageName ?: "Prioritaskan NetherSX2 lalu AetherSX2",
                        icon = Icons.Rounded.CheckCircle,
                        isSelected = preferredEmulator == target,
                        isFocused = focusedRow == index,
                        focusRequester = itemRequesters[index],
                        onFocusGained = { focusedRow = index },
                        onClick = { onSelectEmulator(target) }
                    )
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                Text(
                    text = "Library Folder (Storage Access Framework)",
                    style = MaterialTheme.typography.labelMedium,
                    color = PsCyanAccent
                )

                SettingsRowButton(
                    title = "Pilih Folder ISO / CHD (OpenDocumentTree)",
                    subtitle = if (selectedFolderName != null && !isUsingDummyData) {
                        "Folder aktif: $selectedFolderName"
                    } else {
                        "Saat ini menampilkan 5 game dummy MVP"
                    },
                    icon = Icons.Rounded.CreateNewFolder,
                    isSelected = false,
                    isFocused = focusedRow == 3,
                    focusRequester = itemRequesters[3],
                    onFocusGained = { focusedRow = 3 },
                    onClick = onChooseFolder
                )

                SettingsRowButton(
                    title = "Kembalikan ke Demo Library (5 Game Dummy)",
                    subtitle = "Berguna untuk pratinjau UI tanpa folder ISO",
                    icon = Icons.Rounded.Refresh,
                    isSelected = isUsingDummyData,
                    isFocused = focusedRow == 4,
                    focusRequester = itemRequesters[4],
                    onFocusGained = { focusedRow = 4 },
                    onClick = onResetToDummy
                )

                SettingsRowButton(
                    title = "Buka Aplikasi Emulator",
                    subtitle = "Langsung luncurkan AetherSX2 / NetherSX2 untuk setup BIOS",
                    icon = Icons.Rounded.Launch,
                    isSelected = false,
                    isFocused = focusedRow == 5,
                    focusRequester = itemRequesters[5],
                    onFocusGained = { focusedRow = 5 },
                    onClick = onOpenEmulatorHome
                )

                Spacer(modifier = Modifier.height(2.dp))

                SettingsRowButton(
                    title = "Tutup Settings",
                    subtitle = "Kembali ke daftar game PS2",
                    icon = Icons.Rounded.Close,
                    isSelected = false,
                    isFocused = focusedRow == 6,
                    focusRequester = itemRequesters[6],
                    onFocusGained = { focusedRow = 6 },
                    onClick = onDismiss
                )
            }
        }
    }
}

@Composable
private fun StatusChip(
    name: String,
    packageId: String,
    installed: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = if (installed) PsSuccessGreen else PsWarningAmber
    Surface(
        color = PsSurfaceCard,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = "$name • ${if (installed) "Terinstall" else "Belum Ada"}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            Text(
                text = packageId,
                style = MaterialTheme.typography.labelSmall,
                color = PsTextSecondary
            )
        }
    }
}

@Composable
private fun SettingsRowButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isSelected: Boolean,
    isFocused: Boolean,
    focusRequester: FocusRequester,
    onFocusGained: () -> Unit,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        color = when {
            isFocused -> PsBluePrimary.copy(alpha = 0.32f)
            isSelected -> PsBluePrimary.copy(alpha = 0.16f)
            else -> PsSurfaceCard
        },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (isFocused) 2.dp else 1.dp,
            color = when {
                isFocused -> PsBlueGlow
                isSelected -> PsCyanAccent.copy(alpha = 0.55f)
                else -> Color.White.copy(alpha = 0.10f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .onFocusChanged { if (it.isFocused) onFocusGained() }
            .focusable()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected || isFocused) PsCyanAccent else PsTextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PsTextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = PsTextSecondary
                )
            }
            if (isSelected) {
                Text(
                    text = "AKTIF",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = PsCyanAccent
                )
            }
        }
    }
}
