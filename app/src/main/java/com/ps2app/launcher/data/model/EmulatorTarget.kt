package com.ps2app.launcher.data.model

enum class EmulatorTarget(
    val displayName: String,
    val packageName: String?
) {
    AUTO(
        displayName = "Auto (NetherSX2 / AetherSX2)",
        packageName = null
    ),
    NETHERSX2(
        displayName = "NetherSX2",
        packageName = "xyz.nethersx2.android"
    ),
    AETHERSX2(
        displayName = "AetherSX2",
        packageName = "xyz.aethersx2.android"
    )
}

data class InstalledEmulatorStatus(
    val aetherInstalled: Boolean = false,
    val netherInstalled: Boolean = false
) {
    val hasAnyEmulator: Boolean
        get() = aetherInstalled || netherInstalled
}
