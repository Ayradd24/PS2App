package com.ps2app.launcher.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object FileFormatUtils {

    private val serialRegex = Regex("""([A-Z]{4}[-_]\d{5})""", RegexOption.IGNORE_CASE)
    private val bracketTagRegex = Regex("""\s*[\[(][^\]\)]*[\])]""")
    private val knownExtensionsRegex = Regex("""\.(iso\.gz|iso|chd|cso|gz)$""", RegexOption.IGNORE_CASE)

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

    fun formatExactBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 bytes"
        return String.format(Locale.US, "%,d bytes", bytes)
    }

    fun stripKnownExtension(rawFileName: String): String {
        return rawFileName.replace(knownExtensionsRegex, "")
    }

    fun cleanGameTitle(rawFileName: String): String {
        val withoutExt = stripKnownExtension(rawFileName)
        val cleaned = withoutExt
            .replace(bracketTagRegex, " ")
            .replace(serialRegex, " ")
            .replace('_', ' ')
            .replace(Regex("""\s+[-–]\s*$"""), "")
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
            "(ASIA)" in upper || "(KOREA)" in upper -> "NTSC-J"
            else -> "AUTO"
        }
    }

    fun paletteIndexForName(name: String, paletteCount: Int): Int {
        if (paletteCount <= 0) return 0
        return abs(name.hashCode()) % paletteCount
    }

    fun formatLastPlayed(timestampMs: Long, includePrefix: Boolean = true): String? {
        if (timestampMs <= 0L) return null
        val nowCal = Calendar.getInstance()
        val playedCal = Calendar.getInstance().apply { timeInMillis = timestampMs }
        val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val timeText = timeFmt.format(Date(timestampMs))

        val isSameDay = nowCal.get(Calendar.YEAR) == playedCal.get(Calendar.YEAR) &&
            nowCal.get(Calendar.DAY_OF_YEAR) == playedCal.get(Calendar.DAY_OF_YEAR)

        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val isYesterday = yesterdayCal.get(Calendar.YEAR) == playedCal.get(Calendar.YEAR) &&
            yesterdayCal.get(Calendar.DAY_OF_YEAR) == playedCal.get(Calendar.DAY_OF_YEAR)

        val label = when {
            isSameDay -> "Hari ini, $timeText"
            isYesterday -> "Kemarin, $timeText"
            else -> SimpleDateFormat("d MMM, HH:mm", Locale("id", "ID")).format(Date(timestampMs))
        }
        return if (includePrefix) "Terakhir dimainkan: $label" else label
    }
}
