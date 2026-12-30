package com.ps2app.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ps2app.launcher.data.model.InstalledEmulatorStatus
import com.ps2app.launcher.ui.theme.PsBlueGlow
import com.ps2app.launcher.ui.theme.PsBluePrimary
import com.ps2app.launcher.ui.theme.PsCyanAccent
import com.ps2app.launcher.ui.theme.PsSuccessGreen
import com.ps2app.launcher.ui.theme.PsSurfaceGlass
import com.ps2app.launcher.ui.theme.PsTextPrimary
import com.ps2app.launcher.ui.theme.PsTextSecondary
import com.ps2app.launcher.ui.theme.PsWarningAmber

@Composable
fun TopHudBar(
    gameCount: Int,
    folderName: String?,
    isUsingDummyData: Boolean,
    emulatorStatus: InstalledEmulatorStatus,
    isAddFolderFocused: Boolean,
    isSettingsFocused: Boolean,
    addFolderFocusRequester: FocusRequester,
    settingsFocusRequester: FocusRequester,
    onAddFolderFocusGained: () -> Unit,
    onSettingsFocusGained: () -> Unit,
    onAddFolderClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Kiri: Identitas konsol & status library/emulator
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(PsBluePrimary.copy(alpha = 0.25f))
                        .border(1.dp, PsBlueGlow.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsEsports,
                        contentDescription = null,
                        tint = PsCyanAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "PS2 LAUNCHER",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp
                    ),
                    color = PsTextPrimary
                )
            }

            Surface(
                color = PsSurfaceGlass,
                shape = RoundedCornerShape(50),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.14f))
            ) {
                val libraryText = if (isUsingDummyData || folderName == null) {
                    "Demo Library • $gameCount Games"
                } else {
                    "$folderName • $gameCount ROMs"
                }
                Text(
                    text = libraryText,
                    style = MaterialTheme.typography.labelMedium,
                    color = PsTextSecondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            EmulatorBadge(status = emulatorStatus)
        }

        // Kanan: Tombol Add Folder (SAF OpenDocumentTree) & Settings
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TopBarActionButton(
                label = "Add Folder",
                icon = Icons.Rounded.CreateNewFolder,
                isFocused = isAddFolderFocused,
                focusRequester = addFolderFocusRequester,
                onFocusGained = onAddFolderFocusGained,
                onClick = onAddFolderClick
            )

            TopBarActionButton(
                label = "Settings",
                icon = Icons.Rounded.Settings,
                isFocused = isSettingsFocused,
                focusRequester = settingsFocusRequester,
                onFocusGained = onSettingsFocusGained,
                onClick = onSettingsClick
            )
        }
    }
}

@Composable
private fun EmulatorBadge(status: InstalledEmulatorStatus) {
    val (label, dotColor) = when {
        status.netherInstalled && status.aetherInstalled -> "NetherSX2 & AetherSX2 Ready" to PsSuccessGreen
        status.netherInstalled -> "NetherSX2 Ready" to PsSuccessGreen
        status.aetherInstalled -> "AetherSX2 / NetherSX2 Ready" to PsSuccessGreen
        else -> "Emulator Not Installed" to PsWarningAmber
    }

    Surface(
        color = PsSurfaceGlass,
        shape = RoundedCornerShape(50),
        border = BorderStroke(0.8.dp, dotColor.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = PsTextPrimary
            )
        }
    }
}

@Composable
private fun TopBarActionButton(
    label: String,
    icon: ImageVector,
    isFocused: Boolean,
    focusRequester: FocusRequester,
    onFocusGained: () -> Unit,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(50)
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        color = if (isFocused) PsBluePrimary.copy(alpha = 0.36f) else PsSurfaceGlass,
        shape = shape,
        border = BorderStroke(
            width = if (isFocused) 2.dp else 1.dp,
            color = if (isFocused) PsBlueGlow else Color.White.copy(alpha = 0.16f)
        ),
        modifier = Modifier
            .focusRequester(focusRequester)
            .onFocusChanged { state ->
                if (state.isFocused) onFocusGained()
            }
            .focusable()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isFocused) PsCyanAccent else PsTextPrimary,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = PsTextPrimary
            )
        }
    }
}
