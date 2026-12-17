package com.example

import com.example.data.GameProfile
import com.example.data.PerformanceMode
import com.example.data.VisionFilter
import com.example.ui.FreeFirePreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun `default free fire profile values are within valid bounds`() {
        val profile = GameProfile(packageName = "com.dts.freefireth", displayName = "Free Fire")
        assertTrue(profile.swipeSensitivity in 0.5f..2.5f)
        assertTrue(profile.tapSensitivity in 0.5f..2.5f)
        assertTrue(profile.ffGeneral in 0..200)
        assertEquals(PerformanceMode.PRO_GAMER, PerformanceMode.fromId(profile.performanceMode))
        assertEquals(VisionFilter.VIVID_HDR, VisionFilter.fromId(profile.visionFilter))
    }

    @Test
    fun `all free fire presets fit 200-scale matrix`() {
        FreeFirePreset.entries.forEach { preset ->
            assertTrue(preset.general in 0..200)
            assertTrue(preset.redDot in 0..200)
            assertTrue(preset.scope2x in 0..200)
            assertTrue(preset.scope4x in 0..200)
            assertTrue(preset.sniper in 0..200)
            assertTrue(preset.freeLook in 0..200)
            assertTrue(preset.swipeSens in 0.5f..2.5f)
            assertTrue(preset.tapSens in 0.5f..2.5f)
        }
    }
}
