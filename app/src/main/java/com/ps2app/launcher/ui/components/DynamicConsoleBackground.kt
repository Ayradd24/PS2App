package com.ps2app.launcher.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.ps2app.launcher.data.model.GameCoverPalette
import com.ps2app.launcher.ui.theme.PsBluePrimary
import com.ps2app.launcher.ui.theme.PsDeepMidnight
import com.ps2app.launcher.ui.theme.PsObsidian

@Composable
fun DynamicConsoleBackground(
    palette: GameCoverPalette?,
    modifier: Modifier = Modifier
) {
    val targetPrimary = palette?.primaryColor ?: PsBluePrimary
    val targetSecondary = palette?.secondaryColor ?: PsDeepMidnight
    val targetHighlight = palette?.highlightColor ?: Color(0xFF3EC6FF)

    val animatedPrimary by animateColorAsState(
        targetValue = targetPrimary,
        animationSpec = tween(durationMillis = 650),
        label = "bg_primary"
    )
    val animatedSecondary by animateColorAsState(
        targetValue = targetSecondary,
        animationSpec = tween(durationMillis = 650),
        label = "bg_secondary"
    )
    val animatedHighlight by animateColorAsState(
        targetValue = targetHighlight,
        animationSpec = tween(durationMillis = 650),
        label = "bg_highlight"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        PsObsidian,
                        animatedSecondary.copy(alpha = 0.92f),
                        PsObsidian
                    )
                )
            )
    ) {
        val glowModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier.fillMaxSize().blur(72.dp)
        } else {
            Modifier.fillMaxSize()
        }

        Canvas(modifier = glowModifier) {
            // Ambient glow kiri-atas mengikuti warna game yang sedang fokus
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        animatedPrimary.copy(alpha = 0.42f),
                        animatedPrimary.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.28f, size.height * 0.32f),
                    radius = size.maxDimension * 0.52f
                ),
                radius = size.maxDimension * 0.52f,
                center = Offset(size.width * 0.28f, size.height * 0.32f)
            )

            // Ambient highlight kanan-bawah
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        animatedHighlight.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.78f, size.height * 0.72f),
                    radius = size.maxDimension * 0.42f
                ),
                radius = size.maxDimension * 0.42f,
                center = Offset(size.width * 0.78f, size.height * 0.72f)
            )
        }

        // Gelombang cahaya halus ala PS3 XMB / PS5
        Canvas(modifier = Modifier.fillMaxSize()) {
            val wavePath = Path().apply {
                moveTo(0f, size.height * 0.62f)
                cubicTo(
                    size.width * 0.28f,
                    size.height * 0.46f,
                    size.width * 0.65f,
                    size.height * 0.78f,
                    size.width,
                    size.height * 0.48f
                )
            }
            drawPath(
                path = wavePath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        animatedHighlight.copy(alpha = 0.18f),
                        animatedPrimary.copy(alpha = 0.20f),
                        Color.Transparent
                    )
                ),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            val secondaryWave = Path().apply {
                moveTo(0f, size.height * 0.72f)
                cubicTo(
                    size.width * 0.34f,
                    size.height * 0.85f,
                    size.width * 0.72f,
                    size.height * 0.52f,
                    size.width,
                    size.height * 0.64f
                )
            }
            drawPath(
                path = secondaryWave,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.06f),
                        animatedHighlight.copy(alpha = 0.10f),
                        Color.Transparent
                    )
                ),
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
            )

            // Vignette gelap di tepi bawah agar detail text & button kontras
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.35f),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.68f)
                    )
                )
            )
        }
    }
}
