package com.ps2app.launcher.data.model

enum class XmbCategory(val title: String) {
    HOME("Home"),
    GAMES("Games"),
    SETTING("Setting")
}

enum class XmbBackgroundTheme(val displayName: String, val description: String) {
    CLASSIC_XMB(
        displayName = "Classic XMB Olive-Gold",
        description = "Nuansa hangat PS3 XMB klasik dengan pita cahaya & partikel"
    ),
    DYNAMIC_GAME(
        displayName = "Dynamic Game Tint",
        description = "Warna latar berubah mengikuti game PS2 yang sedang dipilih"
    ),
    PS_MIDNIGHT(
        displayName = "PlayStation Midnight Blue",
        description = "Tema biru konsol PlayStation gelap klasik"
    )
}

enum class XmbActionKind {
    LAUNCH_FEATURED_GAME,
    PICK_ROM_FOLDER,
    RESET_DUMMY_GAMES,
    GO_TO_GAMES,
    OPEN_EMULATOR_APP,
    SELECT_EMULATOR_AUTO,
    SELECT_EMULATOR_NETHER,
    SELECT_EMULATOR_AETHER,
    CYCLE_XMB_THEME
}

sealed interface XmbListItem {
    val id: String
    val title: String
    val subtitle: String

    data class GameItem(
        val game: Ps2Game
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
