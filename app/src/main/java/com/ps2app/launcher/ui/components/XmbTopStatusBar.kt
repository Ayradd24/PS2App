package com.ps2app.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ps2app.launcher.data.model.InstalledEmulatorStatus
import com.ps2app.launcher.ui.theme.PsBlueGlow
import com.ps2app.launcher.ui.theme.PsSuccessGreen
import com.ps2app.launcher.ui.theme.PsTextPrimary
import com.ps2app.launcher.ui.theme.PsTextSecondary
import com.ps2app.launcher.ui.theme.PsWarningAmber
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun XmbTopStatusBar(
    emulatorStatus: InstalledEmulatorStatus,
    folderName: String?,
    isUsingDummyData: Boolean,
    onAddFolderClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var clockText by remember { mutableStateOf(formatCurrentXmbTime()) }

    LaunchedEffect(Unit) {
        while (true) {
            clockText = formatCurrentXmbTime()
            delay(15_000L)
        }
    }

    val (emuLabel, emuDotColor) = when {
        emulatorStatus.netherInstalled && emulatorStatus.aetherInstalled -> "NetherSX2 / AetherSX2" to PsSuccessGreen
        emulatorStatus.netherInstalled -> "NetherSX2 Ready" to PsSuccessGreen
        emulatorStatus.aetherInstalled -> "AetherSX2 Ready" to PsSuccessGreen
        else -> "No Emulator" to PsWarningAmber
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, end = 0.dp, start = 20.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Quick SAF Folder pill untuk sentuhan cepat dari layar mana pun
        val folderInteraction = remember { MutableInteractionSource() }
        Surface(
            color = Color.Black.copy(alpha = 0.28f),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.26f)),
            modifier = Modifier.clickable(
                interactionSource = folderInteraction,
                indication = null,
                onClick = onAddFolderClick
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CreateNewFolder,
                    contentDescription = "Add Folder",
                    tint = PsBlueGlow,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = if (isUsingDummyData || folderName == null) "Demo ISO" else folderName,
                    style = MaterialTheme.typography.labelMedium,
                    color = PsTextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Status Emulator ringkas
        Surface(
            color = Color.Black.copy(alpha = 0.28f),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.26f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(emuDotColor)
                )
                Text(
                    text = emuLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = PsTextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Kotak Jam XMB khas PS3 yang menempel di sisi kanan atas
        Surface(
            color = Color.Black.copy(alpha = 0.24f),
            shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.48f))
        ) {
            Row(
                modifier = Modifier.padding(start = 24.dp, end = 18.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = clockText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        letterSpacing = 0.4.sp
                    ),
                    color = PsTextPrimary
                )
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = "Clock",
                    tint = PsTextPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private fun formatCurrentXmbTime(): String {
    val formatter = SimpleDateFormat("d/M HH:mm", Locale.getDefault())
    return formatter.format(Date())
}
