package com.scold.app.data.icon

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log

/**
 * Defines all supported launcher icon styles for Scold.
 * Each option maps to a dedicated `<activity-alias>` in `AndroidManifest.xml`
 * so switching icons never changes the package name or clears app data.
 */
data class AppIconOption(
    val id: String,
    val label: String,
    val subtitle: String,
    val aliasClassName: String,
    val bgTopHex: Long,
    val bgBottomHex: Long,
    val fgTopHex: Long,
    val fgMidHex: Long,
    val fgBottomHex: Long,
    val playAccentHex: Long = 0xFFFFFFFF
)

object AppIconManager {
    private const val TAG = "ScoldAppIcon"

    val options: List<AppIconOption> = listOf(
        AppIconOption(
            id = "Default",
            label = "Classic Scold",
            subtitle = "Obsidian & crimson ribbon",
            aliasClassName = "com.scold.app.MainActivityDefault",
            bgTopHex = 0xFF1A090C,
            bgBottomHex = 0xFF0A0A0D,
            fgTopHex = 0xFFFF2D3A,
            fgMidHex = 0xFFE50914,
            fgBottomHex = 0xFFB80710,
            playAccentHex = 0xFFFFFFFF
        ),
        AppIconOption(
            id = "AMOLED",
            label = "AMOLED Mono",
            subtitle = "Pure black & silver chrome",
            aliasClassName = "com.scold.app.MainActivityAmoled",
            bgTopHex = 0xFF121215,
            bgBottomHex = 0xFF000000,
            fgTopHex = 0xFFFFFFFF,
            fgMidHex = 0xFFD4D7DD,
            fgBottomHex = 0xFF9EA4B0,
            playAccentHex = 0xFF0A0A0D
        ),
        AppIconOption(
            id = "Crimson",
            label = "Crimson Solid",
            subtitle = "Bold red & pure white mark",
            aliasClassName = "com.scold.app.MainActivityCrimson",
            bgTopHex = 0xFFFF2E3B,
            bgBottomHex = 0xFFA30710,
            fgTopHex = 0xFFFFFFFF,
            fgMidHex = 0xFFF4F4F6,
            fgBottomHex = 0xFFE2E4E9,
            playAccentHex = 0xFFE50914
        ),
        AppIconOption(
            id = "Gold",
            label = "Champagne Gold",
            subtitle = "Obsidian & luxury gold",
            aliasClassName = "com.scold.app.MainActivityGold",
            bgTopHex = 0xFF1C160C,
            bgBottomHex = 0xFF090806,
            fgTopHex = 0xFFFCE09B,
            fgMidHex = 0xFFE6B556,
            fgBottomHex = 0xFFB98427,
            playAccentHex = 0xFF151008
        ),
        AppIconOption(
            id = "Arctic",
            label = "Arctic Cyan",
            subtitle = "Deep slate & ice blue",
            aliasClassName = "com.scold.app.MainActivityArctic",
            bgTopHex = 0xFF0D1B2A,
            bgBottomHex = 0xFF060C14,
            fgTopHex = 0xFF67E8F9,
            fgMidHex = 0xFF22D3EE,
            fgBottomHex = 0xFF0284C7,
            playAccentHex = 0xFF06131E
        ),
        AppIconOption(
            id = "Violet",
            label = "Royal Violet",
            subtitle = "Midnight indigo & neon purple",
            aliasClassName = "com.scold.app.MainActivityViolet",
            bgTopHex = 0xFF1C1033,
            bgBottomHex = 0xFF0A0614,
            fgTopHex = 0xFFC4B5FD,
            fgMidHex = 0xFF8B5CF6,
            fgBottomHex = 0xFF6D28D9,
            playAccentHex = 0xFFFFFFFF
        )
    )

    val validIds: Set<String> = options.map { it.id }.toSet()

    fun resolve(iconId: String?): AppIconOption =
        options.firstOrNull { it.id.equals(iconId?.trim(), ignoreCase = true) } ?: options.first()

    /**
     * Switches the active launcher icon safely:
     * 1. Enables the target alias FIRST so there is never a zero-launcher state.
     * 2. Disables every other alias with `DONT_KILL_APP` so user data and session stay intact.
     */
    fun applyIcon(context: Context, iconId: String): Boolean {
        val target = resolve(iconId)
        val pm = context.packageManager
        val pkg = context.packageName
        return runCatching {
            val targetComponent = ComponentName(pkg, target.aliasClassName)
            val currentTargetState = pm.getComponentEnabledSetting(targetComponent)
            if (currentTargetState != PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                pm.setComponentEnabledSetting(
                    targetComponent,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP
                )
            }
            for (option in options) {
                if (option.aliasClassName == target.aliasClassName) continue
                val other = ComponentName(pkg, option.aliasClassName)
                val otherState = pm.getComponentEnabledSetting(other)
                if (otherState != PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
                    pm.setComponentEnabledSetting(
                        other,
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                    )
                }
            }
            true
        }.onFailure { err ->
            Log.e(TAG, "Failed to switch app icon to ${target.id}", err)
        }.getOrDefault(false)
    }

    /**
     * Ensures exactly one launcher alias is enabled on startup, matching persisted [savedIconId].
     */
    fun reconcileOnStartup(context: Context, savedIconId: String) {
        val target = resolve(savedIconId)
        val pm = context.packageManager
        val pkg = context.packageName
        runCatching {
            val enabledAliases = options.filter { opt ->
                val state = pm.getComponentEnabledSetting(ComponentName(pkg, opt.aliasClassName))
                state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
                    (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && opt.id == "Default")
            }
            if (enabledAliases.size != 1 || enabledAliases.first().id != target.id) {
                applyIcon(context, target.id)
            }
        }.onFailure { err ->
            Log.w(TAG, "reconcileOnStartup failed", err)
        }
    }
}
