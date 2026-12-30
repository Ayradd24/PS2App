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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ps2app.launcher.data.model.Ps2Game
import com.ps2app.launcher.ui.theme.PsBlueGlow
import com.ps2app.launcher.ui.theme.PsBluePrimary
import com.ps2app.launcher.ui.theme.PsCyanAccent
import com.ps2app.launcher.ui.theme.PsDeepMidnight
import com.ps2app.launcher.ui.theme.PsObsidian
import com.ps2app.launcher.ui.theme.PsSurfaceCard
import com.ps2app.launcher.ui.theme.PsTextPrimary
import com.ps2app.launcher.ui.theme.PsTextSecondary
import com.ps2app.launcher.util.FileFormatUtils

/**
 * Dialog/Overlay Detail Game yang muncul ketika tombol Info (△ / Y) ditekan.
 * Menampilkan URI lengkap file, ukuran exact bytes, format, status terakhir main, serta tombol Play & Rescan Folder.
 * 0 = Play Now, 1 = Rescan Folder, 2 = Tutup
 */
@Composable
fun GameDetailOverlay(
    game: Ps2Game,
    focusedActionIndex: Int,
    onSelectActionIndex: (Int) -> Unit,
    onPlay: (Ps2Game) -> Unit,
    onRescanFolder: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "detail_glow")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "detail_pulse"
    )

    val backdropInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PsObsidian.copy(alpha = 0.80f))
            .clickable(
                interactionSource = backdropInteraction,
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = PsDeepMidnight,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, PsBlueGlow.copy(alpha = 0.72f)),
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth(0.86f)
                .padding(vertical = 16.dp)
                .clickable(
                    interactionSource = cardInteraction,
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Ps2CoverOrDiscArt(
                        game = game,
                        size = 64.dp,
                        isFocused = true,
                        pulseAlpha = pulseAlpha
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = game.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = PsTextPrimary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "${game.format.label} • ${game.serialCode} • ${game.region}",
                            style = MaterialTheme.typography.labelMedium,
                            color = PsCyanAccent
                        )
                    }

                    Text(
                        text = "◯ / B Tutup",
                        style = MaterialTheme.typography.labelMedium,
                        color = PsTextSecondary
                    )
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                DetailInfoLine(
                    label = "Ukuran File",
                    value = "${game.fileSizeFormatted} (${FileFormatUtils.formatExactBytes(game.fileSizeBytes)})"
                )
                if (game.rawFileName.isNotBlank()) {
                    DetailInfoLine(
                        label = "Nama File Asli",
                        value = game.rawFileName
                    )
                }
                DetailInfoLine(
                    label = "Terakhir Dimainkan",
                    value = FileFormatUtils.formatLastPlayed(game.lastPlayedTimestamp, includePrefix = false)
                        ?: "Belum pernah dimainkan"
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Path / URI ROM",
                        style = MaterialTheme.typography.labelMedium,
                        color = PsCyanAccent
                    )
                    Surface(
                        color = Color.Black.copy(alpha = 0.36f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = game.romUri,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.5.sp
                            ),
                            color = PsTextSecondary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DetailActionButton(
                        label = "Play Now",
                        icon = Icons.Rounded.PlayArrow,
                        isPrimary = true,
                        isFocused = focusedActionIndex == 0,
                        pulseAlpha = pulseAlpha,
                        onClick = {
                            onSelectActionIndex(0)
                            onPlay(game)
                        },
                        modifier = Modifier.weight(1f)
                    )

                    DetailActionButton(
                        label = "Rescan Folder",
                        icon = Icons.Rounded.Refresh,
                        isPrimary = false,
                        isFocused = focusedActionIndex == 1,
                        pulseAlpha = pulseAlpha,
                        onClick = {
                            onSelectActionIndex(1)
                            onRescanFolder()
                        },
                        modifier = Modifier.weight(1f)
                    )

                    DetailActionButton(
                        label = "Tutup",
                        icon = Icons.Rounded.Close,
                        isPrimary = false,
                        isFocused = focusedActionIndex == 2,
                        pulseAlpha = pulseAlpha,
                        onClick = {
                            onSelectActionIndex(2)
                            onDismiss()
                        },
                        modifier = Modifier.weight(0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailInfoLine(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = PsTextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = PsTextPrimary
        )
    }
}

@Composable
private fun DetailActionButton(
    label: String,
    icon: ImageVector,
    isPrimary: Boolean,
    isFocused: Boolean,
    pulseAlpha: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    val interaction = remember(label) { MutableInteractionSource() }

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                brush = when {
                    isPrimary -> Brush.horizontalGradient(listOf(PsBlueGlow, PsBluePrimary))
                    isFocused -> Brush.horizontalGradient(
                        listOf(PsBluePrimary.copy(alpha = 0.45f), PsBluePrimary.copy(alpha = 0.25f))
                    )
                    else -> Brush.horizontalGradient(listOf(PsSurfaceCard, PsSurfaceCard))
                }
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) PsCyanAccent.copy(alpha = pulseAlpha) else Color.White.copy(alpha = 0.16f),
                shape = shape
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 10.dp, horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                ),
                color = Color.White
            )
        }
    }
}
