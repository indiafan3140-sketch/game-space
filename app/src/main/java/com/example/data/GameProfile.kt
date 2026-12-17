package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PerformanceMode(
    val id: String,
    val label: String,
    val subtitle: String,
    val cpuTargetLabel: String
) {
    ECO("ECO", "Low Power", "Saves battery & reduces heat", "60% Cap"),
    BALANCED("BALANCED", "Balanced", "Smooth stable frame pacing", "85% Dynamic"),
    PRO_GAMER("PRO_GAMER", "Pro Gamer", "High touch priority & 120Hz", "100% Locked"),
    X_BOOST("X_BOOST", "X-Boost Turbo", "Maximum drag response & shield", "Turbo Peak");

    companion object {
        fun fromId(id: String): PerformanceMode = entries.find { it.id == id } ?: PRO_GAMER
    }
}

enum class VisionFilter(
    val id: String,
    val label: String,
    val description: String
) {
    STANDARD("STANDARD", "Original", "Native display calibration"),
    VIVID_HDR("VIVID_HDR", "Vivid HDR", "Boosted color pop for spotting enemies"),
    NIGHT_VISION("NIGHT_VISION", "Night Boost", "Lifts dark shadows in buildings"),
    CRISP_SHARP("CRISP_SHARP", "Ultra Crisp", "High-contrast tactical edge clarity"),
    EYE_CARE("EYE_CARE", "Warm Shield", "Reduced blue glare for long rank push");

    companion object {
        fun fromId(id: String): VisionFilter = entries.find { it.id == id } ?: VIVID_HDR
    }
}

@Entity(tableName = "game_profiles")
data class GameProfile(
    @PrimaryKey val packageName: String,
    val displayName: String,
    val category: String = "Battle Royale",
    val isPinned: Boolean = true,
    val performanceMode: String = PerformanceMode.PRO_GAMER.id,

    // Touch & Tap/Swipe Engine
    val touchSamplingBoost: Int = 85,          // 0..100
    val swipeSensitivity: Float = 1.35f,       // 0.50f..2.50f (drag & swipe speed)
    val tapSensitivity: Float = 1.25f,         // 0.50f..2.50f (fire tap speed)
    val swipeAcceleration: Int = 72,           // 0..100 (fast flick boost)
    val mistouchEdgeDp: Int = 12,              // 0..32 dp edge deadzone
    val touchHoldDelayMs: Int = 65,            // 40..250 ms tap threshold

    // Free Fire 6-Axis Sensitivity & HUD Matrix (0..200 scale)
    val ffGeneral: Int = 178,
    val ffRedDot: Int = 165,
    val ffScope2x: Int = 152,
    val ffScope4x: Int = 138,
    val ffSniperScope: Int = 110,
    val ffFreeLook: Int = 145,
    val ffFireButtonSize: Int = 48,            // 30..85 %
    val ffRecommendedDpi: Int = 520,           // 360..960

    // Display, Audio & Shield
    val targetRefreshRate: Int = 120,          // 0=Auto, 60, 90, 120, 144
    val visionFilter: String = VisionFilter.VIVID_HDR.id,
    val brightnessLock: Boolean = true,
    val brightnessLevel: Int = 85,             // 20..100
    val dndShield: Boolean = true,
    val blockHeadsUp: Boolean = true,
    val autoBoostOnLaunch: Boolean = true,
    val showFloatingSidebar: Boolean = true,
    val showCrosshair: Boolean = false,
    val crosshairStyle: Int = 0,               // 0..4
    val crosshairColorHex: Long = 0xFF00E5FF,
    val crosshairSizeDp: Int = 22,             // 14..40
    val lastPlayedAt: Long = 0L
)
