package com.example

import com.example.data.AshtangaKnowledgeBase
import com.example.data.TipCategory
import com.example.data.WellnessPreferencesRepository
import com.example.ui.components.formatCountdown
import com.example.ui.components.formatHoursMinutesSeconds
import com.example.viewmodel.WellnessUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WellnessUiStateTest {

    @Test
    fun `immunity score calculates cleanly from habits and water timer`() {
        val emptyState = WellnessUiState()
        assertEquals(0, emptyState.dailyImmunityScore)

        val threeHabits = emptyState.copy(
            completedStepIds = setOf(
                "step_1_brahma_muhurta",
                "step_2_oral_cleansing",
                "step_3_sensory_care"
            )
        )
        assertEquals(33, threeHabits.dailyImmunityScore)

        val allEightAndTimer = emptyState.copy(
            completedStepIds = AshtangaKnowledgeBase.dinacharyaSteps.map { it.id }.toSet(),
            mealTimerUsedToday = true
        )
        assertEquals(100, allEightAndTimer.dailyImmunityScore)
    }

    @Test
    fun `tip library filters accurately by category and search query`() {
        val allTipsState = WellnessUiState(selectedTipCategory = TipCategory.ALL)
        assertEquals(AshtangaKnowledgeBase.wellnessTips.size, allTipsState.filteredTips.size)

        val pulsesState = WellnessUiState(selectedTipCategory = TipCategory.PULSES_SUPERFOODS)
        assertTrue(pulsesState.filteredTips.all { it.category == TipCategory.PULSES_SUPERFOODS })
        assertTrue(pulsesState.filteredTips.any { it.sanskritTerm.contains("Mudga") })

        val searchTriphala = WellnessUiState(
            selectedTipCategory = TipCategory.ALL,
            tipSearchQuery = "triphala"
        )
        assertEquals(1, searchTriphala.filteredTips.size)
        assertEquals("AH-UT39-RAS-02", searchTriphala.filteredTips.first().tipId)
    }

    @Test
    fun `countdown formatters handle minutes, hours, zero, and negative safely`() {
        assertEquals("60:00", formatCountdown(3600L))
        assertEquals("05:09", formatCountdown(309L))
        assertEquals("00:00", formatCountdown(0L))
        assertEquals("00:00", formatCountdown(-15L))

        assertEquals("14:00:00", formatHoursMinutesSeconds(14L * 3600L))
        assertEquals("01:05:09", formatHoursMinutesSeconds(3909L))
        assertEquals("00:00:00", formatHoursMinutesSeconds(-5L))
    }

    @Test
    fun `seven-day habit history encodes and decodes cleanly`() {
        val sample = mapOf("2026-12-04" to 6, "2026-12-03" to 3, "2026-12-02" to 8)
        val encoded = WellnessPreferencesRepository.encodeHistory(sample)
        val decoded = WellnessPreferencesRepository.decodeHistory(encoded)
        assertEquals(sample, decoded)
        assertTrue(WellnessPreferencesRepository.decodeHistory("").isEmpty())
    }
}
