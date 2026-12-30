package com.ps2app.launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ps2app.launcher.data.model.CoverMotif
import com.ps2app.launcher.data.model.GameCoverPalette
import com.ps2app.launcher.data.model.Ps2Game
import com.ps2app.launcher.ui.theme.PsBlueGlow
import com.ps2app.launcher.ui.theme.PsBluePrimary
import com.ps2app.launcher.ui.theme.PsCyanAccent
import com.ps2app.launcher.ui.theme.PsObsidian
import com.ps2app.launcher.ui.theme.PsSurfaceCard
import com.ps2app.launcher.ui.theme.PsTextPrimary
import com.ps2app.launcher.ui.theme.PsTextSecondary

@Composable
fun GameCarouselCard(
    game: Ps2Game,
    isSelected: Boolean,
    hasInputFocus: Boolean,
    cardWidth: Dp,
    cardHeight: Dp,
    focusRequester: FocusRequester,
    onFocusGained: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = when {
            isSelected && hasInputFocus -> 1.08f
            isSelected -> 1.04f
            else -> 0.93f
        },
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "card_scale"
    )

    val cardAlpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.72f,
        animationSpec = tween(durationMillis = 220),
        label = "card_alpha"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "focus_glow")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val glowColor by animateColorAsState(
        targetValue = when {
            hasInputFocus -> PsBlueGlow.copy(alpha = pulseAlpha)
            isSelected -> PsBluePrimary.copy(alpha = 0.75f)
            else -> Color.White.copy(alpha = 0.14f)
        },
        animationSpec = tween(durationMillis = 240),
        label = "card_glow_color"
    )

    val cardShape = RoundedCornerShape(18.dp)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .width(cardWidth)
            .height(cardHeight)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(cardAlpha)
            .focusRequester(focusRequester)
            .onFocusChanged { focusState ->
                if (focusState.isFocused) {
                    onFocusGained()
                }
            }
            .focusable()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // Halo biru PlayStation di belakang kartu yang sedang disorot
        if (isSelected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                PsBlueGlow.copy(alpha = if (hasInputFocus) 0.42f else 0.22f),
                                Color.Transparent
                            )
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = if (isSelected) 22.dp else 6.dp,
                    shape = cardShape,
                    ambientColor = if (isSelected) PsBlueGlow else Color.Black,
                    spotColor = if (isSelected) PsBlueGlow else Color.Black
                )
                .then(
                    if (isSelected) {
                        Modifier.border(
                            width = if (hasInputFocus) 2.5.dp else 1.8.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    PsCyanAccent.copy(alpha = if (hasInputFocus) pulseAlpha else 0.65f),
                                    PsBlueGlow,
                                    PsBluePrimary
                                )
                            ),
                            shape = cardShape
                        )
                    } else {
                        Modifier.border(
                            BorderStroke(1.dp, glowColor),
                            shape = cardShape
                        )
                    }
                ),
            shape = cardShape,
            color = PsSurfaceCard
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Procedural PS2 cover artwork
                ProceduralCoverArtwork(
                    palette = game.coverPalette,
                    modifier = Modifier.fillMaxSize()
                )

                // Classic PS2 header strip ala DVD case PlayStation 2
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.85f),
                                    PsBluePrimary.copy(alpha = 0.42f),
                                    Color.Black.copy(alpha = 0.72f)
                                )
                            )
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(PsBlueGlow)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PS2",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            ),
                            color = PsTextPrimary
                        )
                    }

                    Surface(
                        color = Color.Black.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.22f))
                    ) {
                        Text(
                            text = game.format.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = PsCyanAccent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Bottom scrim dengan judul dan ukuran file
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    PsObsidian.copy(alpha = 0.82f),
                                    PsObsidian.copy(alpha = 0.96f)
                                )
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isSelected) 14.sp else 13.sp
                        ),
                        color = PsTextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = game.fileSizeFormatted,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) PsCyanAccent else PsTextSecondary
                        )
                        Text(
                            text = game.region,
                            style = MaterialTheme.typography.labelSmall,
                            color = PsTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProceduralCoverArtwork(
    palette: GameCoverPalette,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    palette.secondaryColor,
                    palette.primaryColor.copy(alpha = 0.72f),
                    palette.secondaryColor
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
        )

        // Subtle highlight orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.highlightColor.copy(alpha = 0.34f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.5f, size.height * 0.42f),
                radius = size.minDimension * 0.6f
            ),
            radius = size.minDimension * 0.6f,
            center = Offset(size.width * 0.5f, size.height * 0.42f)
        )

        val cx = size.width * 0.5f
        val cy = size.height * 0.44f
        val strokeColor = palette.highlightColor.copy(alpha = 0.68f)

        when (palette.motif) {
            CoverMotif.BLADE_CREST -> {
                val slash = Path().apply {
                    moveTo(cx - size.width * 0.24f, cy - size.height * 0.16f)
                    lineTo(cx + size.width * 0.22f, cy + size.height * 0.15f)
                    moveTo(cx + size.width * 0.24f, cy - size.height * 0.16f)
                    lineTo(cx - size.width * 0.22f, cy + size.height * 0.15f)
                }
                drawPath(slash, color = strokeColor, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))
                drawCircle(
                    color = palette.highlightColor.copy(alpha = 0.35f),
                    radius = size.minDimension * 0.22f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.dp.toPx())
                )
            }

            CoverMotif.MONOLITH -> {
                val rectW = size.width * 0.28f
                val rectH = size.height * 0.34f
                drawRect(
                    color = palette.highlightColor.copy(alpha = 0.22f),
                    topLeft = Offset(cx - rectW / 2f, cy - rectH / 2f),
                    size = Size(rectW, rectH)
                )
                drawRect(
                    color = strokeColor,
                    topLeft = Offset(cx - rectW / 2f, cy - rectH / 2f),
                    size = Size(rectW, rectH),
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = palette.highlightColor,
                    radius = 5.dp.toPx(),
                    center = Offset(cx, cy - rectH * 0.18f)
                )
            }

            CoverMotif.APEX_SPEED -> {
                for (i in -2..2) {
                    val yOffset = i * 11.dp.toPx()
                    drawLine(
                        color = strokeColor.copy(alpha = 0.55f - kotlin.math.abs(i) * 0.1f),
                        start = Offset(size.width * 0.15f, cy + yOffset + 16.dp.toPx()),
                        end = Offset(size.width * 0.85f, cy + yOffset - 16.dp.toPx()),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            CoverMotif.OCEAN_CRYSTAL -> {
                val diamond = Path().apply {
                    moveTo(cx, cy - size.height * 0.18f)
                    lineTo(cx + size.width * 0.20f, cy)
                    lineTo(cx, cy + size.height * 0.18f)
                    lineTo(cx - size.width * 0.20f, cy)
                    close()
                }
                drawPath(diamond, color = palette.highlightColor.copy(alpha = 0.22f))
                drawPath(diamond, color = strokeColor, style = Stroke(width = 2.2.dp.toPx()))
            }

            CoverMotif.TACTICAL_RADAR -> {
                listOf(0.12f, 0.22f, 0.32f).forEach { factor ->
                    drawCircle(
                        color = strokeColor.copy(alpha = 0.48f),
                        radius = size.minDimension * factor,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
                drawLine(
                    color = strokeColor,
                    start = Offset(cx, cy),
                    end = Offset(cx + size.minDimension * 0.28f, cy - size.minDimension * 0.16f),
                    strokeWidth = 2.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            CoverMotif.PS2_DISC -> {
                drawCircle(
                    color = strokeColor,
                    radius = size.minDimension * 0.26f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3.dp.toPx())
                )
                drawCircle(
                    color = palette.secondaryColor,
                    radius = size.minDimension * 0.08f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = strokeColor,
                    radius = size.minDimension * 0.08f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
        }
    }
}
