package com.ps2app.launcher.data.repository

import android.content.Context
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.core.content.edit
import androidx.documentfile.provider.DocumentFile
import com.ps2app.launcher.data.model.CoverMotif
import com.ps2app.launcher.data.model.EmulatorTarget
import com.ps2app.launcher.data.model.GameCoverPalette
import com.ps2app.launcher.data.model.GameSortOrder
import com.ps2app.launcher.data.model.Ps2Game
import com.ps2app.launcher.data.model.RomFormat
import com.ps2app.launcher.data.model.XmbBackgroundTheme
import com.ps2app.launcher.util.FileFormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

class GameLibraryRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getDummyPs2Games(): List<Ps2Game> {
        val defaults = listOf(
            Ps2Game(
                id = "dummy_gow2",
                title = "God of War II",
                rawFileName = "God_of_War_II_SCUS-97481.iso",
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
                rawFileName = "Shadow_of_the_Colossus_SCUS-97472.chd",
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
                rawFileName = "Gran_Turismo_4_SCUS-97328.iso",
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
                rawFileName = "Final_Fantasy_X_SLUS-20312.iso",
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
                rawFileName = "Metal_Gear_Solid_3_SLUS-20915.chd",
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
        return defaults.map { it.copy(lastPlayedTimestamp = getLastPlayedTimestamp(it.id)) }
    }

    /**
     * Memindai folder SAF (termasuk 1 level subfolder) untuk menemukan file ROM PS2:
     * .iso, .chd, .gz (termasuk .iso.gz), dan .cso, serta mencocokkan cover art lokal bila ada.
     */
    suspend fun scanSafFolder(context: Context, treeUri: Uri): FolderScanResult =
        withContext(Dispatchers.IO) {
            val root = try {
                DocumentFile.fromTreeUri(context, treeUri)
            } catch (_: SecurityException) {
                null
            } ?: return@withContext FolderScanResult(
                folderName = treeUri.lastPathSegment ?: "Selected Folder",
                games = emptyList(),
                permissionValid = false
            )

            val folderName = root.name ?: "ROMs Folder"
            val allFiles = mutableListOf<DocumentFile>()
            val coverMap = mutableMapOf<String, String>()

            fun collectFromDir(dir: DocumentFile, depth: Int) {
                val children = try {
                    dir.listFiles()
                } catch (_: SecurityException) {
                    emptyArray()
                }
                children.forEach { child ->
                    if (child.isFile) {
                        val name = child.name ?: return@forEach
                        val lower = name.lowercase(Locale.US)
                        if (isImageFile(lower)) {
                            val stem = name.substringBeforeLast('.').lowercase(Locale.US)
                            coverMap[stem] = child.uri.toString()
                        } else {
                            allFiles += child
                        }
                    } else if (child.isDirectory && depth < 1) {
                        collectFromDir(child, depth + 1)
                    }
                }
            }

            collectFromDir(root, depth = 0)

            val matchedGames = mutableListOf<Ps2Game>()
            allFiles.forEach { file ->
                val fileName = file.name ?: return@forEach
                val lowerName = fileName.lowercase(Locale.US)
                val format = when {
                    lowerName.endsWith(".iso.gz") || lowerName.endsWith(".gz") -> RomFormat.GZ
                    lowerName.endsWith(".iso") -> RomFormat.ISO
                    lowerName.endsWith(".chd") -> RomFormat.CHD
                    lowerName.endsWith(".cso") -> RomFormat.CSO
                    else -> null
                } ?: return@forEach

                val sizeBytes = file.length()
                val cleanedTitle = FileFormatUtils.cleanGameTitle(fileName)
                val serialCode = FileFormatUtils.extractSerialOrFallback(fileName)
                val rawStem = FileFormatUtils.stripKnownExtension(fileName).lowercase(Locale.US)
                val coverUri = coverMap[rawStem]
                    ?: coverMap[cleanedTitle.lowercase(Locale.US)]
                    ?: coverMap[serialCode.lowercase(Locale.US)]

                val palette = dynamicPalettes[
                    FileFormatUtils.paletteIndexForName(cleanedTitle, dynamicPalettes.size)
                ]
                val gameId = file.uri.toString()

                matchedGames += Ps2Game(
                    id = gameId,
                    title = cleanedTitle,
                    rawFileName = fileName,
                    serialCode = serialCode,
                    region = FileFormatUtils.detectRegionFromName(fileName),
                    fileSizeBytes = sizeBytes,
                    fileSizeFormatted = FileFormatUtils.formatFileSize(sizeBytes),
                    format = format,
                    releaseYear = 2000,
                    genre = "PlayStation 2 ROM",
                    description = "File $fileName • Siap dijalankan langsung ke emulator.",
                    romUri = file.uri.toString(),
                    coverUri = coverUri,
                    lastPlayedTimestamp = getLastPlayedTimestamp(gameId),
                    coverPalette = palette,
                    isDummy = false
                )
            }

            FolderScanResult(
                folderName = folderName,
                games = matchedGames.sortedBy { it.title.lowercase(Locale.US) },
                permissionValid = true
            )
        }

    private fun isImageFile(lowerName: String): Boolean {
        return lowerName.endsWith(".png") ||
            lowerName.endsWith(".jpg") ||
            lowerName.endsWith(".jpeg") ||
            lowerName.endsWith(".webp")
    }

    fun sortGames(games: List<Ps2Game>, sortOrder: GameSortOrder): List<Ps2Game> {
        return when (sortOrder) {
            GameSortOrder.TITLE_ASC -> games.sortedBy { it.title.lowercase(Locale.US) }
            GameSortOrder.LAST_PLAYED -> games.sortedWith(
                compareByDescending<Ps2Game> { it.lastPlayedTimestamp }
                    .thenBy { it.title.lowercase(Locale.US) }
            )
            GameSortOrder.FILE_SIZE_DESC -> games.sortedWith(
                compareByDescending<Ps2Game> { it.fileSizeBytes }
                    .thenBy { it.title.lowercase(Locale.US) }
            )
        }
    }

    fun recordLastPlayed(gameId: String, timestampMs: Long = System.currentTimeMillis()) {
        prefs.edit {
            putLong(lastPlayedKey(gameId), timestampMs)
            putString(KEY_RECENT_GAME_ID, gameId)
            putLong(KEY_RECENT_GAME_TS, timestampMs)
        }
    }

    fun getLastPlayedTimestamp(gameId: String): Long {
        return prefs.getLong(lastPlayedKey(gameId), 0L)
    }

    fun findMostRecentlyPlayed(games: List<Ps2Game>): Ps2Game? {
        return games
            .filter { it.lastPlayedTimestamp > 0L }
            .maxByOrNull { it.lastPlayedTimestamp }
    }

    private fun lastPlayedKey(gameId: String): String = "last_played_${gameId.hashCode()}"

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
        val raw = prefs.getString(KEY_XMB_THEME, XmbBackgroundTheme.PS3_GOLD_BROWN.name)
        return XmbBackgroundTheme.entries.firstOrNull { it.name == raw }
            ?: XmbBackgroundTheme.PS3_GOLD_BROWN
    }

    fun saveXmbTheme(theme: XmbBackgroundTheme) {
        prefs.edit {
            putString(KEY_XMB_THEME, theme.name)
        }
    }

    fun getSortOrder(): GameSortOrder {
        val raw = prefs.getString(KEY_SORT_ORDER, GameSortOrder.TITLE_ASC.name)
        return GameSortOrder.entries.firstOrNull { it.name == raw } ?: GameSortOrder.TITLE_ASC
    }

    fun saveSortOrder(sortOrder: GameSortOrder) {
        prefs.edit {
            putString(KEY_SORT_ORDER, sortOrder.name)
        }
    }

    fun isSfxEnabled(): Boolean = prefs.getBoolean(KEY_SFX_ENABLED, true)

    fun saveSfxEnabled(enabled: Boolean) {
        prefs.edit {
            putBoolean(KEY_SFX_ENABLED, enabled)
        }
    }

    data class FolderScanResult(
        val folderName: String,
        val games: List<Ps2Game>,
        val permissionValid: Boolean = true
    )

    companion object {
        private const val PREFS_NAME = "ps2_launcher_prefs"
        private const val KEY_FOLDER_URI = "saved_rom_folder_uri"
        private const val KEY_EMULATOR_TARGET = "preferred_emulator_target"
        private const val KEY_XMB_THEME = "xmb_background_theme"
        private const val KEY_SORT_ORDER = "games_sort_order"
        private const val KEY_SFX_ENABLED = "gamepad_sfx_enabled"
        private const val KEY_RECENT_GAME_ID = "recent_game_id"
        private const val KEY_RECENT_GAME_TS = "recent_game_ts"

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
