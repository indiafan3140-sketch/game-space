package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val icon: Drawable?,
    val isLikelyGame: Boolean,
    val isAddedToSpace: Boolean
)

class GameSpaceRepository(
    private val context: Context,
    private val dao: GameSpaceDao,
    private val prefs: PreferencesRepository
) {
    val profilesFlow: Flow<List<GameProfile>> = dao.observeAllProfiles()
    val settingsFlow: Flow<GlobalSpaceSettings> = prefs.settingsFlow

    suspend fun ensureSeedProfiles() = withContext(Dispatchers.IO) {
        if (dao.getCount() == 0) {
            val defaults = listOf(
                GameProfile(
                    packageName = "com.dts.freefireth",
                    displayName = "Free Fire",
                    category = "Battle Royale",
                    isPinned = true,
                    performanceMode = PerformanceMode.X_BOOST.id,
                    touchSamplingBoost = 92,
                    swipeSensitivity = 1.45f,
                    tapSensitivity = 1.35f,
                    swipeAcceleration = 80,
                    mistouchEdgeDp = 14,
                    touchHoldDelayMs = 55,
                    ffGeneral = 188,
                    ffRedDot = 174,
                    ffScope2x = 160,
                    ffScope4x = 144,
                    ffSniperScope = 115,
                    ffFreeLook = 155,
                    ffFireButtonSize = 46,
                    ffRecommendedDpi = 560,
                    targetRefreshRate = 120,
                    visionFilter = VisionFilter.VIVID_HDR.id,
                    showFloatingSidebar = true
                ),
                GameProfile(
                    packageName = "com.dts.freefiremax",
                    displayName = "Free Fire MAX",
                    category = "Battle Royale",
                    isPinned = true,
                    performanceMode = PerformanceMode.PRO_GAMER.id,
                    touchSamplingBoost = 88,
                    swipeSensitivity = 1.40f,
                    tapSensitivity = 1.30f,
                    swipeAcceleration = 75,
                    mistouchEdgeDp = 14,
                    touchHoldDelayMs = 60,
                    ffGeneral = 182,
                    ffRedDot = 170,
                    ffScope2x = 156,
                    ffScope4x = 140,
                    ffSniperScope = 112,
                    ffFreeLook = 150,
                    ffFireButtonSize = 48,
                    ffRecommendedDpi = 540,
                    targetRefreshRate = 120,
                    visionFilter = VisionFilter.CRISP_SHARP.id,
                    showFloatingSidebar = true
                )
            )
            dao.insertAllIgnore(defaults)
        }
    }

    suspend fun upsertProfile(profile: GameProfile) = withContext(Dispatchers.IO) {
        dao.upsertProfile(profile)
    }

    suspend fun deleteProfile(packageName: String) = withContext(Dispatchers.IO) {
        dao.deleteByPackage(packageName)
    }

    suspend fun selectGame(packageName: String) {
        prefs.setSelectedPackage(packageName)
    }

    suspend fun updateBooleanSetting(keyName: String, value: Boolean) {
        prefs.updateBooleanSetting(keyName, value)
    }

    suspend fun setSidebarOpacity(opacity: Int) {
        prefs.setSidebarOpacity(opacity)
    }

    suspend fun setStylePreset(preset: String) {
        prefs.setStylePreset(preset)
    }

    fun isPackageInstalled(packageName: String): Boolean {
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
        } catch (_: Exception) {
            false
        }
    }

    fun loadAppIcon(packageName: String): Drawable? {
        return try {
            context.packageManager.getApplicationIcon(packageName)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun scanLauncherApps(existingPackages: Set<String>): List<InstalledAppInfo> =
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.queryIntentActivities(
                        intent,
                        PackageManager.ResolveInfoFlags.of(0L)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    pm.queryIntentActivities(intent, 0)
                }
            } catch (_: Exception) {
                emptyList()
            }

            val gameKeywords = listOf(
                "freefire", "pubg", "bgmi", "cod", "callofduty", "mobile.legends",
                "clash", "roblox", "minecraft", "valorant", "fortnite", "arena",
                "game", "ff", "brawl", "genshin", "asphalt", "ea.", "garena", "tencent"
            )

            resolveInfos
                .distinctBy { it.activityInfo.packageName }
                .filter { it.activityInfo.packageName != context.packageName }
                .map { info ->
                    val pkg = info.activityInfo.packageName
                    val label = info.loadLabel(pm)?.toString().orEmpty().ifBlank { pkg }
                    val icon = try {
                        info.loadIcon(pm)
                    } catch (_: Exception) {
                        null
                    }
                    val lower = "$pkg $label".lowercase()
                    val isGame = gameKeywords.any { lower.contains(it) } ||
                        (info.activityInfo.applicationInfo.category == android.content.pm.ApplicationInfo.CATEGORY_GAME)
                    InstalledAppInfo(
                        packageName = pkg,
                        label = label,
                        icon = icon,
                        isLikelyGame = isGame,
                        isAddedToSpace = pkg in existingPackages
                    )
                }
                .sortedWith(
                    compareByDescending<InstalledAppInfo> { it.isLikelyGame }
                        .thenByDescending { it.isAddedToSpace }
                        .thenBy { it.label.lowercase() }
                )
        }
}
