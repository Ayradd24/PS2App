package com.ps2app.launcher.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ps2app.launcher.data.model.EmulatorTarget
import com.ps2app.launcher.data.model.InstalledEmulatorStatus
import com.ps2app.launcher.data.model.Ps2Game
import com.ps2app.launcher.ui.theme.PsBlueGlow
import com.ps2app.launcher.ui.theme.PsBluePrimary
import com.ps2app.launcher.ui.theme.PsCyanAccent
import com.ps2app.launcher.ui.theme.PsDeepMidnight
import com.ps2app.launcher.ui.theme.PsSuccessGreen
import com.ps2app.launcher.ui.theme.PsSurfaceCard
import com.ps2app.launcher.ui.theme.PsTextPrimary
import com.ps2app.launcher.ui.theme.PsTextSecondary
import com.ps2app.launcher.ui.theme.PsWarningAmber
import com.ps2app.launcher.util.FileFormatUtils

/**
 * Konten lengkap Tab Home (Beranda):
 * - Index 0: Kartu besar Continue / Recently Played
 * - Ringkasan Library (Quick Stats: jumlah game + status emulator aktif)
 * - Index 1..3: Quick Shortcuts (Games Library, Pilih Folder ROM, Rescan Folder)
 */
@Composable
fun XmbHomeDashboard(
    continueGame: Ps2Game?,
    hasPlayedBefore: Boolean,
    gameCount: Int,
    isUsingDummyData: Boolean,
    folderName: String?,
    emulatorStatus: InstalledEmulatorStatus,
    preferredEmulator: EmulatorTarget,
    selectedHomeIndex: Int,
    startPadding: Dp,
    isCompactHeight: Boolean,
    onSelectHomeIndex: (Int) -> Unit,
    onPlayContinue: (Ps2Game) -> Unit,
    onGoToGames: () -> Unit,
    onPickFolder: () -> Unit,
    onRescanFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "home_focus_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.62f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "home_pulse"
    )

    val endPad = 28.dp
    val leftPad = (startPadding - 28.dp).coerceAtLeast(24.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = leftPad, end = endPad),
        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 12.dp)
    ) {
        // 1. Kartu besar Continue / Recently Played (Index 0)
        if (continueGame != null) {
            val isContinueFocused = selectedHomeIndex == 0
            val cardShape = RoundedCornerShape(16.dp)
            val cardInteraction = remember(continueGame.id) { MutableInteractionSource() }

            val lastPlayedCaption = FileFormatUtils.formatLastPlayed(continueGame.lastPlayedTimestamp)
                ?: if (hasPlayedBefore) "Siap dilanjutkan" else "Belum dimainkan • Siap diluncurkan"

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = if (isContinueFocused) 18.dp else 4.dp,
                        shape = cardShape,
                        ambientColor = PsBlueGlow,
                        spotColor = PsBlueGlow
                    )
                    .clip(cardShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                if (isContinueFocused) PsBluePrimary.copy(alpha = 0.28f) else PsDeepMidnight.copy(alpha = 0.65f),
                                Color.Black.copy(alpha = 0.48f)
                            )
                        )
                    )
                    .border(
                        width = if (isContinueFocused) 2.dp else 1.dp,
                        color = if (isContinueFocused) PsBlueGlow.copy(alpha = pulseAlpha) else Color.White.copy(alpha = 0.16f),
                        shape = cardShape
                    )
                    .clickable(
                        interactionSource = cardInteraction,
                        indication = null,
                        onClick = {
                            onSelectHomeIndex(0)
                            onPlayContinue(continueGame)
                        }
                    )
                    .padding(horizontal = 14.dp, vertical = if (isCompactHeight) 10.dp else 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Ps2CoverOrDiscArt(
                    game = continueGame,
                    size = if (isCompactHeight) 56.dp else 68.dp,
                    isFocused = isContinueFocused,
                    pulseAlpha = pulseAlpha
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                ) {
                    Text(
                        text = if (hasPlayedBefore) "CONTINUE • RECENTLY PLAYED" else "FEATURED • SIAP DIMAINKAN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp
                        ),
                        color = PsCyanAccent
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = continueGame.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = if (isCompactHeight) 17.sp else 20.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = PsTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$lastPlayedCaption  •  ${continueGame.fileSizeFormatted} (${continueGame.format.label})",
                        style = MaterialTheme.typography.labelMedium,
                        color = PsTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Tombol Play
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(listOf(PsBlueGlow, PsBluePrimary))
                        )
                        .border(
                            width = if (isContinueFocused) 1.5.dp else 1.dp,
                            color = PsCyanAccent.copy(alpha = if (isContinueFocused) pulseAlpha else 0.6f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = if (isCompactHeight) 7.dp else 9.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (hasPlayedBefore) "Continue" else "Play",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }

        // 2. Ringkasan Library (Quick Stats)
        val (emuStatusText, emuStatusColor) = resolveEmulatorStatsLabel(emulatorStatus, preferredEmulator)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickStatPill(
                label = "Library",
                value = if (isUsingDummyData || folderName == null) {
                    "$gameCount Game Demo"
                } else {
                    "$gameCount Game ($folderName)"
                },
                dotColor = if (isUsingDummyData) PsCyanAccent else PsSuccessGreen,
                modifier = Modifier.weight(1f)
            )
            QuickStatPill(
                label = "Emulator",
                value = emuStatusText,
                dotColor = emuStatusColor,
                modifier = Modifier.weight(1f)
            )
        }

        // 3. Akses Cepat (Quick Shortcuts) — Index 1, 2, 3
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HomeShortcutCard(
                title = "Games Library",
                subtitle = "$gameCount judul & sortir",
                icon = Icons.Rounded.SportsEsports,
                isFocused = selectedHomeIndex == 1,
                pulseAlpha = pulseAlpha,
                isCompactHeight = isCompactHeight,
                onClick = {
                    onSelectHomeIndex(1)
                    onGoToGames()
                },
                modifier = Modifier.weight(1f)
            )

            HomeShortcutCard(
                title = "Folder ROM (SAF)",
                subtitle = "Pilih folder ISO/CHD",
                icon = Icons.Rounded.CreateNewFolder,
                isFocused = selectedHomeIndex == 2,
                pulseAlpha = pulseAlpha,
                isCompactHeight = isCompactHeight,
                onClick = {
                    onSelectHomeIndex(2)
                    onPickFolder()
                },
                modifier = Modifier.weight(1f)
            )

            HomeShortcutCard(
                title = "Rescan Folder",
                subtitle = "Muat ulang file ROM",
                icon = Icons.Rounded.Refresh,
                isFocused = selectedHomeIndex == 3,
                pulseAlpha = pulseAlpha,
                isCompactHeight = isCompactHeight,
                onClick = {
                    onSelectHomeIndex(3)
                    onRescanFolder()
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QuickStatPill(
    label: String,
    value: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.Black.copy(alpha = 0.34f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.14f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = "$label:",
                style = MaterialTheme.typography.labelMedium,
                color = PsTextSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = PsTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HomeShortcutCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isFocused: Boolean,
    pulseAlpha: Float,
    isCompactHeight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    val interaction = remember(title) { MutableInteractionSource() }

    Surface(
        color = if (isFocused) PsBluePrimary.copy(alpha = 0.28f) else PsSurfaceCard.copy(alpha = 0.60f),
        shape = shape,
        border = BorderStroke(
            width = if (isFocused) 2.dp else 1.dp,
            color = if (isFocused) PsBlueGlow.copy(alpha = pulseAlpha) else Color.White.copy(alpha = 0.14f)
        ),
        modifier = modifier
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = if (isCompactHeight) 8.dp else 11.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isFocused) PsCyanAccent else PsTextPrimary,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PsTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = PsTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun resolveEmulatorStatsLabel(
    status: InstalledEmulatorStatus,
    preferred: EmulatorTarget
): Pair<String, Color> {
    return when (preferred) {
        EmulatorTarget.AETHERSX2 -> if (status.aetherInstalled) {
            "AetherSX2 Ready" to PsSuccessGreen
        } else {
            "AetherSX2 Not Installed" to PsWarningAmber
        }
        EmulatorTarget.NETHERSX2 -> if (status.netherInstalled) {
            "NetherSX2 Ready" to PsSuccessGreen
        } else {
            "NetherSX2 Not Installed" to PsWarningAmber
        }
        EmulatorTarget.AUTO -> when {
            status.netherInstalled -> "NetherSX2 Ready" to PsSuccessGreen
            status.aetherInstalled -> "AetherSX2 Ready" to PsSuccessGreen
            else -> "Not Installed" to PsWarningAmber
        }
    }
}
