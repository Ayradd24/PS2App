package com.ps2app.launcher.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.ps2app.launcher.data.model.Ps2Game
import com.ps2app.launcher.ui.theme.PsBlueGlow
import com.ps2app.launcher.ui.theme.PsCyanAccent
import com.ps2app.launcher.ui.theme.PsSurfaceCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Menampilkan Cover Art dari folder jika tersedia (coverUri),
 * atau ikon cakram PS2 berwarna dinamis berdasarkan judul game.
 */
@Composable
fun Ps2CoverOrDiscArt(
    game: Ps2Game,
    size: Dp,
    isFocused: Boolean,
    pulseAlpha: Float = 1f,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coverBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = game.coverUri) {
        val uriString = game.coverUri
        value = if (uriString.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    val uri = uriString.toUri()
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, bounds)
                    }
                    val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
                    var sampleSize = 1
                    while (maxDim / sampleSize > 360) {
                        sampleSize *= 2
                    }
                    val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        }
    }

    val loadedCover = coverBitmap
    if (loadedCover != null) {
        val shape = RoundedCornerShape(10.dp)
        Surface(
            color = PsSurfaceCard,
            shape = shape,
            border = BorderStroke(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) PsBlueGlow.copy(alpha = pulseAlpha) else Color.White.copy(alpha = 0.25f)
            ),
            modifier = modifier
                .size(size)
                .then(
                    if (isFocused) {
                        Modifier.shadow(
                            elevation = 16.dp,
                            shape = shape,
                            ambientColor = PsBlueGlow,
                            spotColor = PsCyanAccent
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            Image(
                bitmap = loadedCover,
                contentDescription = game.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
            )
        }
    } else {
        Ps2DiscEmblem(
            game = game,
            size = size,
            isFocused = isFocused,
            pulseAlpha = pulseAlpha,
            modifier = modifier
        )
    }
}

@Composable
fun Ps2DiscEmblem(
    game: Ps2Game,
    size: Dp,
    isFocused: Boolean,
    pulseAlpha: Float = 1f,
    modifier: Modifier = Modifier
) {
    val palette = game.coverPalette
    Box(
        modifier = modifier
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

            drawCircle(
                color = Color.White.copy(alpha = 0.34f),
                radius = radius * 0.62f,
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )

            drawCircle(
                color = Color(0xFF151923),
                radius = radius * 0.24f,
                center = center
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.52f),
                radius = radius * 0.27f,
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )

            if (isFocused) {
                drawCircle(
                    color = PsBlueGlow.copy(alpha = 0.92f * pulseAlpha),
                    radius = radius * 0.96f,
                    center = center,
                    style = Stroke(width = 2.2.dp.toPx())
                )
            }
        }
    }
}
