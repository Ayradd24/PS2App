package com.ps2app.launcher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Launch
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ps2app.launcher.data.model.Ps2Game
import com.ps2app.launcher.data.model.XmbActionKind
import com.ps2app.launcher.data.model.XmbListItem
import com.ps2app.launcher.ui.theme.PsBlueGlow
import com.ps2app.launcher.ui.theme.PsBluePrimary
import com.ps2app.launcher.ui.theme.PsCyanAccent
import com.ps2app.launcher.ui.theme.PsSurfaceCard
import com.ps2app.launcher.ui.theme.PsTextPrimary
import com.ps2app.launcher.ui.theme.PsTextSecondary
import com.ps2app.launcher.ui.theme.XmbCreamIcon

@Composable
fun XmbAboveBarItem(
    item: XmbListItem?,
    iconCenterOffset: Dp,
    isCompactHeight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val slotHeight = if (isCompactHeight) 52.dp else 64.dp
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(slotHeight),
        contentAlignment = Alignment.BottomStart
    ) {
        if (item == null) return@Box
        val iconSize = if (isCompactHeight) 32.dp else 38.dp
        val startPadding = (iconCenterOffset - iconSize / 2).coerceAtLeast(16.dp)
        val interaction = remember(item.id) { MutableInteractionSource() }

        Row(
            modifier = Modifier
                .padding(start = startPadding, end = 310.dp, bottom = 6.dp)
                .alpha(0.76f)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            XmbItemEmblem(
                item = item,
                size = iconSize,
                isFocused = false
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = if (isCompactHeight) 14.sp else 15.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = PsTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = PsTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun XmbBelowColumn(
    items: List<XmbListItem>,
    selectedIndex: Int,
    iconCenterOffset: Dp,
    isCompactHeight: Boolean,
    onSelectIndex: (Int) -> Unit,
    onActivateItem: (XmbListItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val spotlightItem = items.getOrNull(selectedIndex) ?: return
    val nextItem1 = items.getOrNull(selectedIndex + 1)
    val nextItem2 = items.getOrNull(selectedIndex + 2)

    val spotlightIconSize = if (isCompactHeight) 56.dp else 66.dp
    val subIconSize = if (isCompactHeight) 36.dp else 44.dp

    val spotlightStart = (iconCenterOffset - spotlightIconSize / 2).coerceAtLeast(16.dp)
    val subStart = (iconCenterOffset - subIconSize / 2).coerceAtLeast(16.dp)

    val infiniteTransition = rememberInfiniteTransition(label = "xmb_spotlight_pulse")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.60f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "xmb_glow_pulse"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 12.dp)
    ) {
        // Spotlight item tepat di bawah kategori aktif
        AnimatedContent(
            targetState = spotlightItem,
            transitionSpec = {
                fadeIn(tween(180)) togetherWith fadeOut(tween(140))
            },
            label = "xmb_spotlight_content"
        ) { activeItem ->
            val spotlightInteraction = remember(activeItem.id) { MutableInteractionSource() }
            val rowShape = RoundedCornerShape(16.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = spotlightStart, end = 28.dp)
                    .clip(rowShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                PsBluePrimary.copy(alpha = 0.16f),
                                Color.Black.copy(alpha = 0.22f),
                                Color.Transparent
                            )
                        )
                    )
                    .border(
                        width = 1.4.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                PsBlueGlow.copy(alpha = glowPulse),
                                PsCyanAccent.copy(alpha = 0.45f * glowPulse),
                                Color.Transparent
                            )
                        ),
                        shape = rowShape
                    )
                    .clickable(
                        interactionSource = spotlightInteraction,
                        indication = null,
                        onClick = { onActivateItem(activeItem) }
                    )
                    .padding(horizontal = 12.dp, vertical = if (isCompactHeight) 8.dp else 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                XmbItemEmblem(
                    item = activeItem,
                    size = spotlightIconSize,
                    isFocused = true,
                    pulseAlpha = glowPulse
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                ) {
                    Text(
                        text = activeItem.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = if (isCompactHeight) 18.sp else 21.sp,
                            fontWeight = FontWeight.Bold,
                            shadow = Shadow(
                                color = Color.White.copy(alpha = 0.42f * glowPulse),
                                blurRadius = 14f
                            )
                        ),
                        color = PsTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = activeItem.subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = if (isCompactHeight) 12.sp else 13.sp
                        ),
                        color = PsCyanAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Tombol Play / Select bergaya PlayStation
                XmbSpotlightActionButton(
                    item = activeItem,
                    isCompactHeight = isCompactHeight,
                    pulseAlpha = glowPulse,
                    onClick = { onActivateItem(activeItem) }
                )
            }
        }

        // Item berikutnya di bawah spotlight (+1)
        if (nextItem1 != null) {
            SecondaryBelowRow(
                item = nextItem1,
                startPadding = subStart,
                iconSize = subIconSize,
                alpha = 0.72f,
                isCompactHeight = isCompactHeight,
                onClick = { onSelectIndex(selectedIndex + 1) }
            )
        }

        // Item berikutnya lagi (+2)
        if (nextItem2 != null) {
            SecondaryBelowRow(
                item = nextItem2,
                startPadding = subStart,
                iconSize = subIconSize,
                alpha = 0.40f,
                isCompactHeight = isCompactHeight,
                onClick = { onSelectIndex(selectedIndex + 2) }
            )
        }
    }
}

@Composable
private fun SecondaryBelowRow(
    item: XmbListItem,
    startPadding: Dp,
    iconSize: Dp,
    alpha: Float,
    isCompactHeight: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember(item.id) { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = startPadding + 12.dp, end = 48.dp)
            .alpha(alpha)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        XmbItemEmblem(
            item = item,
            size = iconSize,
            isFocused = false
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = if (isCompactHeight) 14.sp else 15.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = PsTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = PsTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun XmbSpotlightActionButton(
    item: XmbListItem,
    isCompactHeight: Boolean,
    pulseAlpha: Float,
    onClick: () -> Unit
) {
    val (label, icon) = when (item) {
        is XmbListItem.GameItem -> "Play" to Icons.Rounded.PlayArrow
        is XmbListItem.ActionItem -> when (item.actionKind) {
            XmbActionKind.LAUNCH_FEATURED_GAME -> "Play" to Icons.Rounded.PlayArrow
            XmbActionKind.PICK_ROM_FOLDER -> "Browse" to Icons.Rounded.CreateNewFolder
            XmbActionKind.OPEN_EMULATOR_APP -> "Open" to Icons.Rounded.Launch
            XmbActionKind.SELECT_EMULATOR_AUTO,
            XmbActionKind.SELECT_EMULATOR_NETHER,
            XmbActionKind.SELECT_EMULATOR_AETHER -> (if (item.isActiveOption) "Active" else "Select") to Icons.Rounded.CheckCircle
            XmbActionKind.CYCLE_XMB_THEME -> "Switch" to Icons.Rounded.Palette
            XmbActionKind.GO_TO_GAMES -> "Open" to Icons.Rounded.SportsEsports
            XmbActionKind.RESET_DUMMY_GAMES -> "Reset" to Icons.Rounded.Refresh
        }
    }

    val shape = RoundedCornerShape(12.dp)
    val interaction = remember(item.id) { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = PsBlueGlow,
                spotColor = PsBlueGlow
            )
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(PsBlueGlow, PsBluePrimary)
                )
            )
            .border(
                width = 1.6.dp,
                color = PsCyanAccent.copy(alpha = pulseAlpha),
                shape = shape
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(
                horizontal = if (isCompactHeight) 14.dp else 18.dp,
                vertical = if (isCompactHeight) 7.dp else 9.dp
            )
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
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
        }
    }
}

@Composable
private fun XmbItemEmblem(
    item: XmbListItem,
    size: Dp,
    isFocused: Boolean,
    pulseAlpha: Float = 1f
) {
    when (item) {
        is XmbListItem.GameItem -> {
            Ps2DiscEmblem(
                game = item.game,
                size = size,
                isFocused = isFocused,
                pulseAlpha = pulseAlpha
            )
        }

        is XmbListItem.ActionItem -> {
            val featured = item.featuredGame
            if (featured != null) {
                Ps2DiscEmblem(
                    game = featured,
                    size = size,
                    isFocused = isFocused,
                    pulseAlpha = pulseAlpha
                )
            } else {
                val icon: ImageVector = when (item.actionKind) {
                    XmbActionKind.PICK_ROM_FOLDER -> Icons.Rounded.CreateNewFolder
                    XmbActionKind.RESET_DUMMY_GAMES -> Icons.Rounded.Refresh
                    XmbActionKind.GO_TO_GAMES -> Icons.Rounded.SportsEsports
                    XmbActionKind.OPEN_EMULATOR_APP -> Icons.Rounded.Launch
                    XmbActionKind.SELECT_EMULATOR_AUTO,
                    XmbActionKind.SELECT_EMULATOR_NETHER,
                    XmbActionKind.SELECT_EMULATOR_AETHER -> Icons.Rounded.CheckCircle
                    XmbActionKind.CYCLE_XMB_THEME -> Icons.Rounded.Palette
                    XmbActionKind.LAUNCH_FEATURED_GAME -> Icons.Rounded.PlayArrow
                }
                val isSelectedOpt = item.isActiveOption
                Surface(
                    color = if (isFocused) PsBluePrimary.copy(alpha = 0.34f) else PsSurfaceCard.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (isFocused) 1.8.dp else 1.dp,
                        color = when {
                            isFocused -> PsBlueGlow.copy(alpha = pulseAlpha)
                            isSelectedOpt -> PsCyanAccent.copy(alpha = 0.65f)
                            else -> Color.White.copy(alpha = 0.22f)
                        }
                    ),
                    modifier = Modifier.size(size)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = icon,
                            contentDescription = item.title,
                            tint = if (isSelectedOpt || isFocused) PsCyanAccent else XmbCreamIcon,
                            modifier = Modifier.size(size * 0.54f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Ikon cakram PS2 mengilap ala XMB seperti pada gambar referensi,
 * dengan warna dinamis game dan glow biru PlayStation saat fokus.
 */
@Composable
private fun Ps2DiscEmblem(
    game: Ps2Game,
    size: Dp,
    isFocused: Boolean,
    pulseAlpha: Float
) {
    val palette = game.coverPalette
    Box(
        modifier = Modifier
            .size(size)
            .then(
                if (isFocused) {
                    Modifier.shadow(
                        elevation = 16.dp,
                        shape = CircleShape,
                        ambientColor = PsBlueGlow,
                        spotColor = PsBlueGlow
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = this.size.minDimension / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            // Cakram utama bernuansa warna game + kilau PS2
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        palette.primaryColor,
                        palette.highlightColor.copy(alpha = 0.85f),
                        Color(0xFF91A7FF),
                        palette.primaryColor,
                        palette.secondaryColor,
                        palette.primaryColor
                    ),
                    center = center
                ),
                radius = radius * 0.94f,
                center = center
            )

            // Ring reflektif dalam
            drawCircle(
                color = Color.White.copy(alpha = 0.32f),
                radius = radius * 0.62f,
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )

            // Lubang tengah cakram
            drawCircle(
                color = Color(0xFF151923),
                radius = radius * 0.24f,
                center = center
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.50f),
                radius = radius * 0.27f,
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )

            if (isFocused) {
                drawCircle(
                    color = PsBlueGlow.copy(alpha = 0.90f * pulseAlpha),
                    radius = radius * 0.96f,
                    center = center,
                    style = Stroke(width = 2.2.dp.toPx())
                )
            }
        }
    }
}
