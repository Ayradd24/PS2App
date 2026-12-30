package com.ps2app.launcher.data.model

enum class XmbCategory(val title: String) {
    HOME("Home"),
    GAMES("Games"),
    SETTING("Setting")
}

enum class XmbBackgroundTheme(val displayName: String, val description: String) {
    CLASSIC_BLUE(
        displayName = "Classic Blue",
        description = "Gelombang biru PlayStation klasik yang ikonik"
    ),
    PS3_GOLD_BROWN(
        displayName = "PS3 Gold/Brown",
        description = "Nuansa hangat PS3 XMB klasik dengan pita cahaya & partikel"
    ),
    MIDNIGHT_BLACK(
        displayName = "Midnight Black",
        description = "Tema gelap obsidian minimalis dengan aksen perak-biru"
    ),
    DYNAMIC_GAME(
        displayName = "Dynamic Game Tint",
        description = "Warna latar berubah mengikuti game PS2 yang sedang dipilih"
    )
}

enum class GameSortOrder(val label: String) {
    TITLE_ASC("Abjad A-Z"),
    LAST_PLAYED("Terakhir Dimainkan"),
    FILE_SIZE_DESC("Ukuran File")
}

enum class XmbActionKind {
    LAUNCH_FEATURED_GAME,
    PICK_ROM_FOLDER,
    RESCAN_FOLDER,
    RESET_DUMMY_GAMES,
    GO_TO_GAMES,
    OPEN_EMULATOR_APP,
    SELECT_EMULATOR_AUTO,
    SELECT_EMULATOR_NETHER,
    SELECT_EMULATOR_AETHER,
    CYCLE_XMB_THEME,
    CYCLE_SORT_ORDER,
    TOGGLE_SFX
}

sealed interface XmbListItem {
    val id: String
    val title: String
    val subtitle: String

    data class GameItem(
        val game: Ps2Game,
        val lastPlayedText: String? = null
    ) : XmbListItem {
        override val id: String = "game_${game.id}"
        override val title: String = game.title
        override val subtitle: String = buildString {
            append(game.fileSizeFormatted)
            append(" • ")
            append(game.format.label)
            append(" • ")
            append(game.serialCode)
            if (game.isDummy) append(" • DEMO")
            if (!lastPlayedText.isNullOrBlank()) {
                append(" • ")
                append(lastPlayedText)
            }
        }
    }

    data class ActionItem(
        override val id: String,
        override val title: String,
        override val subtitle: String,
        val actionKind: XmbActionKind,
        val badgeText: String? = null,
        val isActiveOption: Boolean = false,
        val featuredGame: Ps2Game? = null
    ) : XmbListItem
}
