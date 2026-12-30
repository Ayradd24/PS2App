package com.ps2app.launcher.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ps2app.launcher.data.model.XmbCategory
import com.ps2app.launcher.ui.theme.PsBlueGlow
import com.ps2app.launcher.ui.theme.PsTextPrimary
import com.ps2app.launcher.ui.theme.XmbCreamIcon

@Composable
fun XmbCategoryBar(
    selectedCategory: XmbCategory,
    crossbarCenterX: Dp,
    categorySpacing: Dp,
    isCompactHeight: Boolean,
    onSelectCategory: (XmbCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedIndex = XmbCategory.entries.indexOf(selectedCategory).coerceAtLeast(0)
    val slotWidth = if (isCompactHeight) 74.dp else 88.dp
    val barHeight = if (isCompactHeight) 68.dp else 82.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
    ) {
        XmbCategory.entries.forEachIndexed { index, category ->
            val isSelected = index == selectedIndex
            val relativeOffset = (index - selectedIndex)
            val targetX = crossbarCenterX - (slotWidth / 2) + (categorySpacing * relativeOffset)

            val animatedX by animateDpAsState(
                targetValue = targetX,
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                label = "xmb_cat_x_$index"
            )
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.14f else 0.84f,
                animationSpec = tween(durationMillis = 220),
                label = "xmb_cat_scale_$index"
            )
            val alpha by animateFloatAsState(
                targetValue = if (isSelected) 1f else 0.52f,
                animationSpec = tween(durationMillis = 220),
                label = "xmb_cat_alpha_$index"
            )

            val icon = when (category) {
                XmbCategory.HOME -> Icons.Rounded.Home
                XmbCategory.GAMES -> Icons.Rounded.SportsEsports
                XmbCategory.SETTING -> Icons.Rounded.Settings
            }
            val interactionSource = remember(category) { MutableInteractionSource() }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .offset(x = animatedX)
                    .width(slotWidth)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .alpha(alpha)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { onSelectCategory(category) }
                    )
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = category.title,
                    tint = if (isSelected) XmbCreamIcon else XmbCreamIcon.copy(alpha = 0.85f),
                    modifier = Modifier.size(if (isCompactHeight) 36.dp else 44.dp)
                )
                if (isSelected) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = if (isCompactHeight) 12.sp else 13.sp,
                            shadow = Shadow(
                                color = PsBlueGlow.copy(alpha = 0.7f),
                                blurRadius = 10f
                            )
                        ),
                        color = PsTextPrimary
                    )
                }
            }
        }
    }
}
