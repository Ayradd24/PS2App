package com.ps2app.launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.ps2app.launcher.data.model.GameCoverPalette
import com.ps2app.launcher.data.model.XmbBackgroundTheme
import com.ps2app.launcher.ui.theme.PsBluePrimary
import com.ps2app.launcher.ui.theme.PsDeepMidnight
import com.ps2app.launcher.ui.theme.PsObsidian
import com.ps2app.launcher.ui.theme.XmbOliveBottom
import com.ps2app.launcher.ui.theme.XmbOliveMid
import com.ps2app.launcher.ui.theme.XmbOliveTop
import com.ps2app.launcher.ui.theme.XmbRibbonLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class SparkleParticle(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val phaseOffset: Float,
    val baseAlpha: Float
)

@Composable
fun XmbBackground(
    theme: XmbBackgroundTheme,
    focusedPalette: GameCoverPalette?,
    modifier: Modifier = Modifier
) {
    val targetTop = when (theme) {
        XmbBackgroundTheme.CLASSIC_XMB -> XmbOliveTop
        XmbBackgroundTheme.PS_MIDNIGHT -> PsObsidian
        XmbBackgroundTheme.DYNAMIC_GAME -> lerp(
            PsObsidian,
            focusedPalette?.secondaryColor ?: PsDeepMidnight,
            0.65f
        )
    }
    val targetMid = when (theme) {
        XmbBackgroundTheme.CLASSIC_XMB -> if (focusedPalette != null) {
            lerp(XmbOliveMid, focusedPalette.primaryColor, 0.14f)
        } else {
            XmbOliveMid
        }
        XmbBackgroundTheme.PS_MIDNIGHT -> Color(0xFF0E294D)
        XmbBackgroundTheme.DYNAMIC_GAME -> lerp(
            PsDeepMidnight,
            focusedPalette?.primaryColor ?: PsBluePrimary,
            0.48f
        )
    }
    val targetBottom = when (theme) {
        XmbBackgroundTheme.CLASSIC_XMB -> XmbOliveBottom
        XmbBackgroundTheme.PS_MIDNIGHT -> Color(0xFF050A14)
        XmbBackgroundTheme.DYNAMIC_GAME -> lerp(
            PsObsidian,
            focusedPalette?.secondaryColor ?: PsObsidian,
            0.55f
        )
    }
    val targetAccent = when (theme) {
        XmbBackgroundTheme.CLASSIC_XMB -> XmbRibbonLight
        XmbBackgroundTheme.PS_MIDNIGHT -> Color(0xFF69C9FF)
        XmbBackgroundTheme.DYNAMIC_GAME -> focusedPalette?.highlightColor ?: Color(0xFF7BE7FF)
    }

    val topColor by animateColorAsState(targetTop, tween(700), label = "xmb_top")
    val midColor by animateColorAsState(targetMid, tween(700), label = "xmb_mid")
    val bottomColor by animateColorAsState(targetBottom, tween(700), label = "xmb_bottom")
    val accentColor by animateColorAsState(targetAccent, tween(700), label = "xmb_accent")

    val infiniteTransition = rememberInfiniteTransition(label = "xmb_wave_anim")
    val waveProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val particles = remember {
        List(38) { idx ->
            val seed = (idx * 7919 + 104729) % 1000
            SparkleParticle(
                xFraction = ((idx * 37 + seed) % 100) / 100f,
                yFraction = 0.28f + (((idx * 53 + seed) % 46) / 100f),
                radiusDp = 0.9f + (idx % 3) * 0.55f,
                speedFactor = 0.4f + (idx % 5) * 0.18f,
                phaseOffset = (idx * 0.63f),
                baseAlpha = 0.22f + (idx % 4) * 0.12f
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to topColor,
                        0.42f to midColor,
                        0.72f to lerp(midColor, bottomColor, 0.45f),
                        1.0f to bottomColor
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft radial spotlight di tengah pita XMB
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.45f, h * 0.46f),
                    radius = size.maxDimension * 0.55f
                ),
                radius = size.maxDimension * 0.55f,
                center = Offset(w * 0.45f, h * 0.46f)
            )

            val drift1 = sin(waveProgress) * h * 0.045f
            val drift2 = cos(waveProgress * 0.8f) * h * 0.035f

            // Pita sutra transparan khas PS3 XMB
            val ribbonFillPath = Path().apply {
                moveTo(0f, h * 0.36f + drift1)
                cubicTo(
                    w * 0.26f, h * 0.28f - drift2,
                    w * 0.64f, h * 0.58f + drift1,
                    w, h * 0.43f - drift2
                )
                lineTo(w, h * 0.53f + drift1)
                cubicTo(
                    w * 0.62f, h * 0.67f - drift2,
                    w * 0.28f, h * 0.42f + drift1,
                    0f, h * 0.50f - drift2
                )
                close()
            }
            drawPath(
                path = ribbonFillPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.08f),
                        accentColor.copy(alpha = 0.19f),
                        Color.White.copy(alpha = 0.12f),
                        accentColor.copy(alpha = 0.07f)
                    )
                )
            )

            // Garis gelombang tipis berlapis di atas pita XMB
            val strandSpecs = listOf(
                Triple(0.37f, 0.55f, 2.2.dp.toPx() to 0.30f),
                Triple(0.41f, 0.49f, 1.4.dp.toPx() to 0.22f),
                Triple(0.46f, 0.60f, 1.1.dp.toPx() to 0.16f)
            )
            strandSpecs.forEachIndexed { idx, (startYFactor, endYFactor, styleInfo) ->
                val (strokeWidth, alpha) = styleInfo
                val waveOffset = if (idx % 2 == 0) drift1 else -drift2
                val linePath = Path().apply {
                    moveTo(0f, h * startYFactor + waveOffset)
                    cubicTo(
                        w * 0.28f, h * (startYFactor - 0.10f) - waveOffset,
                        w * 0.64f, h * (endYFactor + 0.06f) + waveOffset,
                        w, h * endYFactor - waveOffset * 0.6f
                    )
                }
                drawPath(
                    path = linePath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = alpha * 0.45f),
                            accentColor.copy(alpha = alpha),
                            Color.White.copy(alpha = alpha * 0.8f),
                            Color.Transparent
                        )
                    ),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            // Partikel kilau lembut melayang tanpa jeda loop
            particles.forEach { p ->
                val twinkle = 0.5f + 0.5f * sin(waveProgress + p.phaseOffset)
                val x = (p.xFraction * w + cos(waveProgress + p.phaseOffset * 1.3f) * 14.dp.toPx())
                    .coerceIn(0f, w)
                val y = p.yFraction * h + sin(waveProgress + p.phaseOffset) * 9.dp.toPx()
                drawCircle(
                    color = accentColor.copy(alpha = p.baseAlpha * twinkle),
                    radius = p.radiusDp.dp.toPx(),
                    center = Offset(x, y)
                )
            }

            // Vignette atas & bawah agar teks putih tetap tajam
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.36f),
                        Color.Transparent,
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.48f)
                    )
                )
            )
        }
    }
}
