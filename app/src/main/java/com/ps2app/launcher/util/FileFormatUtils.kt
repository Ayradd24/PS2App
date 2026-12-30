package com.ps2app.launcher.util

import java.util.Locale
import kotlin.math.abs

object FileFormatUtils {

    private val serialRegex = Regex("""([A-Z]{4}[-_]\d{5})""", RegexOption.IGNORE_CASE)
    private val bracketTagRegex = Regex("""\s*[\[(][^\]\)]*[\])]""")

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "0 MB"
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0
        return when {
            bytes >= gb -> String.format(Locale.US, "%.2f GB", bytes / gb)
            bytes >= mb -> String.format(Locale.US, "%.1f MB", bytes / mb)
            else -> String.format(Locale.US, "%.0f KB", bytes / kb)
        }
    }

    fun cleanGameTitle(rawFileName: String): String {
        val withoutExt = rawFileName.substringBeforeLast('.')
        val cleaned = withoutExt
            .replace(bracketTagRegex, "")
            .replace('_', ' ')
            .replace(Regex("""\s+"""), " ")
            .trim()
        return cleaned.ifEmpty { withoutExt }
    }

    fun extractSerialOrFallback(rawFileName: String): String {
        val match = serialRegex.find(rawFileName)
        return match?.value?.uppercase(Locale.US)?.replace('_', '-') ?: "PS2-ROM"
    }

    fun detectRegionFromName(rawFileName: String): String {
        val upper = rawFileName.uppercase(Locale.US)
        return when {
            "(USA)" in upper || "(U)" in upper || "NTSC-U" in upper -> "NTSC-U"
            "(EUROPE)" in upper || "(EUR)" in upper || "(E)" in upper || "PAL" in upper -> "PAL"
            "(JAPAN)" in upper || "(JPN)" in upper || "(J)" in upper || "NTSC-J" in upper -> "NTSC-J"
            else -> "AUTO"
        }
    }

    fun paletteIndexForName(name: String, paletteCount: Int): Int {
        if (paletteCount <= 0) return 0
        return abs(name.hashCode()) % paletteCount
    }
}
