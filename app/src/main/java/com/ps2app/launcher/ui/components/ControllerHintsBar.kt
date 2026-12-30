package com.ps2app.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ps2app.launcher.ui.theme.PsCyanAccent
import com.ps2app.launcher.ui.theme.PsSurfaceGlass
import com.ps2app.launcher.ui.theme.PsTextSecondary

@Composable
fun ControllerHintsBar(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HintChip(keyLabel = "D-Pad / L-Stick", actionLabel = "Navigate")
        HintChip(keyLabel = "A / ✕", actionLabel = "Play Game")
        HintChip(keyLabel = "B / ◯", actionLabel = "Back")
        HintChip(keyLabel = "L1 / R1", actionLabel = "Quick Jump")
        HintChip(keyLabel = "X / □", actionLabel = "Add Folder")
        HintChip(keyLabel = "Start / Y", actionLabel = "Settings")
    }
}

@Composable
private fun HintChip(
    keyLabel: String,
    actionLabel: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            color = PsSurfaceGlass,
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.16f))
        ) {
            Text(
                text = keyLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = PsCyanAccent,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            )
        }
        Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelSmall,
            color = PsTextSecondary
        )
    }
}
