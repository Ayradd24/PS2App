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
import com.ps2app.launcher.ui.theme.PsTextSecondary

@Composable
fun ControllerHintsBar(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HintChip(keyLabel = "←/→", actionLabel = "Tab")
        HintChip(keyLabel = "↑/↓", actionLabel = "Daftar")
        HintChip(keyLabel = "✕/A", actionLabel = "Play/Pilih")
        HintChip(keyLabel = "◯/B", actionLabel = "Kembali")
        HintChip(keyLabel = "△/Y", actionLabel = "Info/Rescan")
        HintChip(keyLabel = "□/X", actionLabel = "Folder ROM")
        HintChip(keyLabel = "Start", actionLabel = "Setting")
    }
}

@Composable
private fun HintChip(
    keyLabel: String,
    actionLabel: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            color = Color.Black.copy(alpha = 0.28f),
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f))
        ) {
            Text(
                text = keyLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = PsCyanAccent,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
            )
        }
        Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelSmall,
            color = PsTextSecondary
        )
    }
}
