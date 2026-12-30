package com.ps2app.launcher.data.repository

import android.content.Context
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.core.content.edit
import androidx.documentfile.provider.DocumentFile
import com.ps2app.launcher.data.model.CoverMotif
import com.ps2app.launcher.data.model.EmulatorTarget
import com.ps2app.launcher.data.model.GameCoverPalette
import com.ps2app.launcher.data.model.Ps2Game
import com.ps2app.launcher.data.model.RomFormat
import com.ps2app.launcher.data.model.XmbBackgroundTheme
import com.ps2app.launcher.util.FileFormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GameLibraryRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getDummyPs2Games(): List<Ps2Game> = listOf(
        Ps2Game(
            id = "dummy_gow2",
            title = "God of War II",
            serialCode = "SCUS-97481",
            region = "NTSC-U",
            fileSizeBytes = 4_692_251_770L,
            fileSizeFormatted = "4.37 GB",
            format = RomFormat.ISO,
            releaseYear = 2007,
            genre = "Action Adventure",
            description = "Kratos menantang takdir melawan para dewa Olympus dalam epik PS2 legendaris.",
            romUri = "content://com.ps2app.launcher.dummy/roms/God_of_War_II_SCUS-97481.iso",
            coverPalette = GameCoverPalette(
                primaryColor = Color(0xFF9C1D18),
                secondaryColor = Color(0xFF1F0C10),
                highlightColor = Color(0xFFFF8C42),
                motif = CoverMotif.BLADE_CREST
            ),
            isDummy = true
        ),
        Ps2Game(
            id = "dummy_sotc",
            title = "Shadow of the Colossus",
            serialCode = "SCUS-97472",
            region = "NTSC-U",
            fileSizeBytes = 2_845_415_833L,
            fileSizeFormatted = "2.65 GB",
            format = RomFormat.CHD,
            releaseYear = 2005,
            genre = "Action Puzzle",
            description = "Menjelajahi tanah terlarang dan menaklukkan enam belas raksasa kuno.",
            romUri = "content://com.ps2app.launcher.dummy/roms/Shadow_of_the_Colossus_SCUS-97472.chd",
            coverPalette = GameCoverPalette(
                primaryColor = Color(0xFF1C5F5B),
                secondaryColor = Color(0xFF0A1B1E),
                highlightColor = Color(0xFF63E2C6),
                motif = CoverMotif.MONOLITH
            ),
            isDummy = true
        ),
        Ps2Game(
            id = "dummy_gt4",
            title = "Gran Turismo 4",
            serialCode = "SCUS-97328",
            region = "NTSC-U",
            fileSizeBytes = 5_497_558_138L,
            fileSizeFormatted = "5.12 GB",
            format = RomFormat.ISO,
            releaseYear = 2004,
            genre = "Racing Simulator",
            description = "Simulasi balap ikonik PlayStation 2 dengan lebih dari 700 mobil dan lintasan dunia.",
            romUri = "content://com.ps2app.launcher.dummy/roms/Gran_Turismo_4_SCUS-97328.iso",
            coverPalette = GameCoverPalette(
                primaryColor = Color(0xFF0055B8),
                secondaryColor = Color(0xFF071329),
                highlightColor = Color(0xFF3EC6FF),
                motif = CoverMotif.APEX_SPEED
            ),
            isDummy = true
        ),
        Ps2Game(
            id = "dummy_ffx",
            title = "Final Fantasy X",
            serialCode = "SLUS-20312",
            region = "NTSC-U",
            fileSizeBytes = 4_273_492_459L,
            fileSizeFormatted = "3.98 GB",
            format = RomFormat.ISO,
            releaseYear = 2001,
            genre = "JRPG",
            description = "Perjalanan Tidus dan Yuna melintasi dunia Spira dengan sistem pertempuran CTB.",
            romUri = "content://com.ps2app.launcher.dummy/roms/Final_Fantasy_X_SLUS-20312.iso",
            coverPalette = GameCoverPalette(
                primaryColor = Color(0xFF0E6888),
                secondaryColor = Color(0xFF081829),
                highlightColor = Color(0xFF7BE7FF),
                motif = CoverMotif.OCEAN_CRYSTAL
            ),
            isDummy = true
        ),
        Ps2Game(
            id = "dummy_mgs3",
            title = "Metal Gear Solid 3: Snake Eater",
            serialCode = "SLUS-20915",
            region = "NTSC-U",
            fileSizeBytes = 4_123_168_604L,
            fileSizeFormatted = "3.84 GB",
            format = RomFormat.CHD,
            releaseYear = 2004,
            genre = "Tactical Espionage",
            description = "Misi penyusupan Naked Snake di hutan Tselinoyarsk dengan mekanik survival.",
            romUri = "content://com.ps2app.launcher.dummy/roms/Metal_Gear_Solid_3_SLUS-20915.chd",
            coverPalette = GameCoverPalette(
                primaryColor = Color(0xFF3F5E2A),
                secondaryColor = Color(0xFF10180D),
                highlightColor = Color(0xFFD6B94C),
                motif = CoverMotif.TACTICAL_RADAR
            ),
            isDummy = true
        )
    )

    suspend fun scanSafFolder(context: Context, treeUri: Uri): FolderScanResult =
        withContext(Dispatchers.IO) {
            val root = try {
                DocumentFile.fromTreeUri(context, treeUri)
            } catch (_: SecurityException) {
                null
            } ?: return@withContext FolderScanResult(
                folderName = treeUri.lastPathSegment ?: "Selected Folder",
                games = emptyList()
            )

            val folderName = root.name ?: "ROMs Folder"
            val matchedGames = mutableListOf<Ps2Game>()
            val files = try {
                root.listFiles()
            } catch (_: SecurityException) {
                emptyArray()
            }

            files.forEach { file ->
                if (!file.isFile) return@forEach
                val fileName = file.name ?: return@forEach
                val ext = fileName.substringAfterLast('.', "").lowercase()
                val format = when (ext) {
                    "iso" -> RomFormat.ISO
                    "chd" -> RomFormat.CHD
                    else -> null
                } ?: return@forEach

                val sizeBytes = file.length()
                val palette = dynamicPalettes[
                    FileFormatUtils.paletteIndexForName(fileName, dynamicPalettes.size)
                ]

                matchedGames += Ps2Game(
                    id = file.uri.toString(),
                    title = FileFormatUtils.cleanGameTitle(fileName),
                    serialCode = FileFormatUtils.extractSerialOrFallback(fileName),
                    region = FileFormatUtils.detectRegionFromName(fileName),
                    fileSizeBytes = sizeBytes,
                    fileSizeFormatted = FileFormatUtils.formatFileSize(sizeBytes),
                    format = format,
                    releaseYear = 2000,
                    genre = "PlayStation 2 ROM",
                    description = "Siap dijalankan langsung ke emulator melalui Storage Access Framework.",
                    romUri = file.uri.toString(),
                    coverPalette = palette,
                    isDummy = false
                )
            }

            FolderScanResult(
                folderName = folderName,
                games = matchedGames.sortedBy { it.title.lowercase() }
            )
        }

    fun getSavedFolderUri(): String? = prefs.getString(KEY_FOLDER_URI, null)

    fun saveFolderUri(uri: String?) {
        prefs.edit {
            if (uri == null) remove(KEY_FOLDER_URI) else putString(KEY_FOLDER_URI, uri)
        }
    }

    fun getPreferredEmulator(): EmulatorTarget {
        val raw = prefs.getString(KEY_EMULATOR_TARGET, EmulatorTarget.AUTO.name)
        return EmulatorTarget.entries.firstOrNull { it.name == raw } ?: EmulatorTarget.AUTO
    }

    fun savePreferredEmulator(target: EmulatorTarget) {
        prefs.edit {
            putString(KEY_EMULATOR_TARGET, target.name)
        }
    }

    fun getXmbTheme(): XmbBackgroundTheme {
        val raw = prefs.getString(KEY_XMB_THEME, XmbBackgroundTheme.CLASSIC_XMB.name)
        return XmbBackgroundTheme.entries.firstOrNull { it.name == raw } ?: XmbBackgroundTheme.CLASSIC_XMB
    }

    fun saveXmbTheme(theme: XmbBackgroundTheme) {
        prefs.edit {
            putString(KEY_XMB_THEME, theme.name)
        }
    }

    data class FolderScanResult(
        val folderName: String,
        val games: List<Ps2Game>
    )

    companion object {
        private const val PREFS_NAME = "ps2_launcher_prefs"
        private const val KEY_FOLDER_URI = "saved_rom_folder_uri"
        private const val KEY_EMULATOR_TARGET = "preferred_emulator_target"
        private const val KEY_XMB_THEME = "xmb_background_theme"

        private val dynamicPalettes = listOf(
            GameCoverPalette(
                primaryColor = Color(0xFF0055B8),
                secondaryColor = Color(0xFF071329),
                highlightColor = Color(0xFF3EC6FF),
                motif = CoverMotif.PS2_DISC
            ),
            GameCoverPalette(
                primaryColor = Color(0xFF6B21A8),
                secondaryColor = Color(0xFF160926),
                highlightColor = Color(0xFFC084FC),
                motif = CoverMotif.OCEAN_CRYSTAL
            ),
            GameCoverPalette(
                primaryColor = Color(0xFF9C1D18),
                secondaryColor = Color(0xFF1F0C10),
                highlightColor = Color(0xFFFF8C42),
                motif = CoverMotif.BLADE_CREST
            ),
            GameCoverPalette(
                primaryColor = Color(0xFF1C5F5B),
                secondaryColor = Color(0xFF0A1B1E),
                highlightColor = Color(0xFF63E2C6),
                motif = CoverMotif.MONOLITH
            ),
            GameCoverPalette(
                primaryColor = Color(0xFF3F5E2A),
                secondaryColor = Color(0xFF10180D),
                highlightColor = Color(0xFFD6B94C),
                motif = CoverMotif.TACTICAL_RADAR
            )
        )
    }
}
