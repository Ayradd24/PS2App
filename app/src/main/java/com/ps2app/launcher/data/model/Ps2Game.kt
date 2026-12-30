package com.ps2app.launcher.data.model

import androidx.compose.ui.graphics.Color

enum class RomFormat(val label: String) {
    ISO("ISO"),
    CHD("CHD"),
    CSO("CSO"),
    GZ("GZ"),
    BIN("BIN")
}

enum class CoverMotif {
    BLADE_CREST,
    MONOLITH,
    APEX_SPEED,
    OCEAN_CRYSTAL,
    TACTICAL_RADAR,
    PS2_DISC
}

data class GameCoverPalette(
    val primaryColor: Color,
    val secondaryColor: Color,
    val highlightColor: Color,
    val motif: CoverMotif
)

data class Ps2Game(
    val id: String,
    val title: String,
    val rawFileName: String = "",
    val serialCode: String,
    val region: String,
    val fileSizeBytes: Long,
    val fileSizeFormatted: String,
    val format: RomFormat,
    val releaseYear: Int,
    val genre: String,
    val description: String,
    val romUri: String,
    val coverUri: String? = null,
    val lastPlayedTimestamp: Long = 0L,
    val coverPalette: GameCoverPalette,
    val isDummy: Boolean = false
)
