package com.example

import com.example.data.NutritionEngine
import com.example.model.*
import org.junit.Assert.*
import org.junit.Test

class NutritionEngineTest {

    @Test
    fun `katch mcardle bmr and red clay match day targets calculate accurately`() {
        val marco = AthleteProfile(
            weightKg = 76.0f,
            bodyFatPct = 9.0f,
            playingStyle = PlayingStyle.AGGRESSIVE_BASELINER,
            courtSurface = CourtSurface.RED_CLAY,
            sweatProfile = SweatProfile.SALTY
        )
        val targets = NutritionEngine.calculateTargets(marco, TrainingLoadType.MATCH_DAY, 0)

        // Lean mass = 76 * 0.91 = 69.16 kg -> 370 + 21.6 * 69.16 = 1864 kcal
        assertTrue(targets.bmrKcal in 1850..1880)
        assertTrue(targets.carbsGKg >= 9.0)
        assertTrue(targets.sodiumMgPerHour >= 1000)
    }

    @Test
    fun `rain delay shifts caffeine dose and adds bridge carbs`() {
        val marco = AthleteProfile(matchHour = 15, matchMinute = 30)
        val bridge = NutritionEngine.computeDelayBridge(marco, 90)

        assertEquals("17:00", bridge.effectiveMatchTime)
        assertEquals("16:10", bridge.caffeineHoldTime)
        assertEquals(35, bridge.bridgeCarbGrams)
    }

    @Test
    fun `evening match triggers sleep conflict warning on caffeine`() {
        val eveningProfile = AthleteProfile(
            matchHour = 19,
            matchMinute = 30,
            sleepHour = 23,
            sleepMinute = 0
        )
        val stack = NutritionEngine.buildSupplementStack(eveningProfile, 0)
        val caffeine = stack.first { it.id == "supp_caffeine" }

        assertEquals("18:40", caffeine.exactClockTime)
        assertNotNull(caffeine.conflictWarningIt)
        assertNotNull(caffeine.conflictWarningEn)
    }
}
