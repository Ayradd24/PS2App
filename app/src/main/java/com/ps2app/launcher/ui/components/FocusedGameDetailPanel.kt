package com.ps2app.launcher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ps2app.launcher.data.model.Ps2Game
import com.ps2app.launcher.ui.theme.PsBlueGlow
import com.ps2app.launcher.ui.theme.PsBluePrimary
import com.ps2app.launcher.ui.theme.PsCyanAccent
import com.ps2app.launcher.ui.theme.PsSurfaceGlass
import com.ps2app.launcher.ui.theme.PsTextPrimary
import com.ps2app.launcher.ui.theme.PsTextSecondary

@Composable
fun FocusedGameDetailPanel(
    game: Ps2Game?,
    isPlayButtonFocused: Boolean,
    isCompactHeight: Boolean,
    playButtonFocusRequester: FocusRequester,
    onPlayFocusGained: () -> Unit,
    onPlayClick: (Ps2Game) -> Unit,
    modifier: Modifier = Modifier
) {
    if (game == null) return

    AnimatedContent(
        targetState = game,
        transitionSpec = {
            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
        },
        label = "focused_game_detail",
        modifier = modifier.fillMaxWidth()
    ) { activeGame ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Judul, ukuran file, dan metadata game yang sedang disorot
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 20.dp)
            ) {
                Text(
                    text = activeGame.title,
                    style = if (isCompactHeight) {
                        MaterialTheme.typography.titleLarge
                    } else {
                        MaterialTheme.typography.headlineMedium
                    },
                    color = PsTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetadataPill(text = activeGame.fileSizeFormatted, highlighted = true)
                    MetadataPill(text = activeGame.format.label)
                    MetadataPill(text = activeGame.serialCode)
                    MetadataPill(text = activeGame.region)
                    if (activeGame.isDummy) {
                        MetadataPill(text = "DEMO")
                    }
                }

                if (!isCompactHeight) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = activeGame.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PsTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Tombol aksi "Play" di bawah area kartu fokus
            val buttonShape = RoundedCornerShape(14.dp)
            val interactionSource = remember { MutableInteractionSource() }

            Box(
                modifier = Modifier
                    .shadow(
                        elevation = if (isPlayButtonFocused) 18.dp else 8.dp,
                        shape = buttonShape,
                        ambientColor = PsBlueGlow,
                        spotColor = PsBlueGlow
                    )
                    .clip(buttonShape)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = if (isPlayButtonFocused) {
                                listOf(PsBlueGlow, PsBluePrimary)
                            } else {
                                listOf(
                                    PsBluePrimary.copy(alpha = 0.92f),
                                    Color(0xFF004C99)
                                )
                            }
                        )
                    )
                    .border(
                        width = if (isPlayButtonFocused) 2.5.dp else 1.dp,
                        color = if (isPlayButtonFocused) PsCyanAccent else PsBlueGlow.copy(alpha = 0.65f),
                        shape = buttonShape
                    )
                    .focusRequester(playButtonFocusRequester)
                    .onFocusChanged { state ->
                        if (state.isFocused) {
                            onPlayFocusGained()
                        }
                    }
                    .focusable()
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { onPlayClick(activeGame) }
                    )
                    .padding(horizontal = 24.dp, vertical = if (isCompactHeight) 10.dp else 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Play",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Surface(
                        color = Color.Black.copy(alpha = 0.28f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "A / ✕",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = PsCyanAccent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetadataPill(
    text: String,
    highlighted: Boolean = false
) {
    Surface(
        color = if (highlighted) PsBluePrimary.copy(alpha = 0.25f) else PsSurfaceGlass,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            width = 0.8.dp,
            color = if (highlighted) PsBlueGlow.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.14f)
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (highlighted) PsCyanAccent else PsTextSecondary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
