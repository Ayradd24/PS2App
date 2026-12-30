package com.ps2app.launcher.util

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.net.toUri
import com.ps2app.launcher.data.model.EmulatorTarget
import com.ps2app.launcher.data.model.InstalledEmulatorStatus
import com.ps2app.launcher.data.model.Ps2Game

object EmulatorPackages {
    const val AETHERSX2 = "xyz.aethersx2.android"
    const val NETHERSX2 = "xyz.nethersx2.android"
    const val AETHERSX2_EMULATION_ACTIVITY = "xyz.aethersx2.android.EmulationActivity"
    const val NETHERSX2_EMULATION_ACTIVITY = "xyz.nethersx2.android.EmulationActivity"
}

sealed interface LaunchResult {
    data class Launched(
        val emulatorName: String,
        val packageName: String,
        val isDummyPlaceholder: Boolean
    ) : LaunchResult

    data class EmulatorNotInstalled(
        val requestedTarget: EmulatorTarget
    ) : LaunchResult

    data class LaunchFailed(
        val message: String
    ) : LaunchResult
}

object EmulatorLauncher {

    fun getInstalledStatus(context: Context): InstalledEmulatorStatus {
        return InstalledEmulatorStatus(
            aetherInstalled = isPackageInstalled(context, EmulatorPackages.AETHERSX2),
            netherInstalled = isPackageInstalled(context, EmulatorPackages.NETHERSX2)
        )
    }

    fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    /**
     * Menjalankan game PS2 (.iso / .chd) ke emulator AetherSX2 atau NetherSX2 via Android Intent.
     *
     * Catatan arsitektur AetherSX2 / NetherSX2:
     * - Banyak build NetherSX2 mempertahankan package ID `xyz.aethersx2.android`, sementara build fork
     *   tertentu memakai `xyz.nethersx2.android`. Keduanya diperiksa di sini.
     * - Intent langsung ke `EmulationActivity` memakai `ACTION_MAIN` dengan extra `bootPath` + `data` URI,
     *   lalu fallback ke `ACTION_VIEW` dengan URI + `FLAG_GRANT_READ_URI_PERMISSION`.
     */
    fun launchGame(
        context: Context,
        game: Ps2Game,
        preferredTarget: EmulatorTarget = EmulatorTarget.AUTO
    ): LaunchResult {
        val resolved = resolveTargetPackage(context, preferredTarget)
            ?: return LaunchResult.EmulatorNotInstalled(preferredTarget)

        val (emulatorName, targetPackage) = resolved
        val romUri = game.romUri.toUri()

        val launchIntent = buildEmulatorIntent(
            context = context,
            targetPackage = targetPackage,
            romUri = romUri,
            rawPathOrUri = game.romUri
        ) ?: return LaunchResult.LaunchFailed(
            "Activity emulator pada $targetPackage tidak ditemukan."
        )

        return try {
            context.startActivity(launchIntent)
            LaunchResult.Launched(
                emulatorName = emulatorName,
                packageName = targetPackage,
                isDummyPlaceholder = game.isDummy
            )
        } catch (ex: ActivityNotFoundException) {
            LaunchResult.LaunchFailed(
                "Gagal membuka $emulatorName (${ex.localizedMessage ?: "Activity not found"})."
            )
        } catch (ex: SecurityException) {
            LaunchResult.LaunchFailed(
                "Izin akses file ISO ditolak oleh sistem (${ex.localizedMessage ?: "SecurityException"})."
            )
        } catch (ex: Exception) {
            LaunchResult.LaunchFailed(
                "Terjadi kesalahan saat meluncurkan game: ${ex.localizedMessage ?: "Unknown error"}"
            )
        }
    }

    fun openEmulatorHome(
        context: Context,
        preferredTarget: EmulatorTarget = EmulatorTarget.AUTO
    ): LaunchResult {
        val resolved = resolveTargetPackage(context, preferredTarget)
            ?: return LaunchResult.EmulatorNotInstalled(preferredTarget)
        val (emulatorName, targetPackage) = resolved
        val launchIntent = context.packageManager.getLaunchIntentForPackage(targetPackage)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } ?: return LaunchResult.LaunchFailed("Tidak dapat membuka beranda $emulatorName.")

        return try {
            context.startActivity(launchIntent)
            LaunchResult.Launched(
                emulatorName = emulatorName,
                packageName = targetPackage,
                isDummyPlaceholder = false
            )
        } catch (ex: Exception) {
            LaunchResult.LaunchFailed("Gagal membuka $emulatorName: ${ex.localizedMessage}")
        }
    }

    private fun resolveTargetPackage(
        context: Context,
        preferredTarget: EmulatorTarget
    ): Pair<String, String>? {
        val aetherInstalled = isPackageInstalled(context, EmulatorPackages.AETHERSX2)
        val netherInstalled = isPackageInstalled(context, EmulatorPackages.NETHERSX2)

        return when (preferredTarget) {
            EmulatorTarget.NETHERSX2 -> {
                if (netherInstalled) "NetherSX2" to EmulatorPackages.NETHERSX2 else null
            }
            EmulatorTarget.AETHERSX2 -> {
                if (aetherInstalled) "AetherSX2" to EmulatorPackages.AETHERSX2 else null
            }
            EmulatorTarget.AUTO -> when {
                netherInstalled -> "NetherSX2" to EmulatorPackages.NETHERSX2
                aetherInstalled -> "AetherSX2 / NetherSX2" to EmulatorPackages.AETHERSX2
                else -> null
            }
        }
    }

    private fun buildEmulatorIntent(
        context: Context,
        targetPackage: String,
        romUri: Uri,
        rawPathOrUri: String
    ): Intent? {
        val pm = context.packageManager

        // Strategi 1: Direct boot ke EmulationActivity (ACTION_MAIN + bootPath + URI permission)
        val candidateActivities = buildList {
            if (targetPackage == EmulatorPackages.NETHERSX2) {
                add(EmulatorPackages.NETHERSX2_EMULATION_ACTIVITY)
            }
            add(EmulatorPackages.AETHERSX2_EMULATION_ACTIVITY)
        }

        for (activityClass in candidateActivities) {
            val directIntent = Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName(targetPackage, activityClass)
                putExtra("bootPath", rawPathOrUri)
                if (romUri.scheme == "content" || romUri.scheme == "file") {
                    data = romUri
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
                )
            }
            if (isResolvable(pm, directIntent)) {
                return directIntent
            }
        }

        // Strategi 2: ACTION_VIEW dengan URI file ISO/CHD yang diarahkan ke package emulator
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setPackage(targetPackage)
            setDataAndType(romUri, "application/octet-stream")
            putExtra("bootPath", rawPathOrUri)
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        if (isResolvable(pm, viewIntent)) {
            return viewIntent
        }

        // Strategi 3: Fallback ke launcher utama emulator jika EmulationActivity tidak diekspos
        return pm.getLaunchIntentForPackage(targetPackage)?.apply {
            putExtra("bootPath", rawPathOrUri)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun isResolvable(pm: PackageManager, intent: Intent): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.resolveActivity(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            ) != null
        } else {
            @Suppress("DEPRECATION")
            pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY) != null
        }
    }
}
