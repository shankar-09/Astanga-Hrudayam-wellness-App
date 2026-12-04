package com.example

import com.example.data.AshtangaKnowledgeBase
import com.example.data.DoshaType
import com.example.data.PairingVerdict
import com.example.data.TipCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AshtangaKnowledgeBaseTest {

    @Test
    fun `dosha clock covers all 24 hours with exact classical windows`() {
        assertEquals(DoshaType.VATA, AshtangaKnowledgeBase.currentDoshaWindow(5).dosha)
        assertEquals(DoshaType.KAPHA, AshtangaKnowledgeBase.currentDoshaWindow(8).dosha)
        assertEquals(DoshaType.PITTA, AshtangaKnowledgeBase.currentDoshaWindow(12).dosha)
        assertEquals(DoshaType.VATA, AshtangaKnowledgeBase.currentDoshaWindow(16).dosha)
        assertEquals(DoshaType.KAPHA, AshtangaKnowledgeBase.currentDoshaWindow(20).dosha)
        assertEquals(DoshaType.PITTA, AshtangaKnowledgeBase.currentDoshaWindow(23).dosha)
        assertEquals(DoshaType.PITTA, AshtangaKnowledgeBase.currentDoshaWindow(0).dosha)
        assertEquals(DoshaType.PITTA, AshtangaKnowledgeBase.currentDoshaWindow(1).dosha)
    }

    @Test
    fun `indian 6 seasons auto-detect accurately across all boundary dates`() {
        assertEquals("hemanta", AshtangaKnowledgeBase.detectRitu(11, 15).id)
        assertEquals("hemanta", AshtangaKnowledgeBase.detectRitu(12, 31).id)
        assertEquals("hemanta", AshtangaKnowledgeBase.detectRitu(1, 14).id)
        assertEquals("shishira", AshtangaKnowledgeBase.detectRitu(1, 15).id)
        assertEquals("shishira", AshtangaKnowledgeBase.detectRitu(3, 14).id)
        assertEquals("vasanta", AshtangaKnowledgeBase.detectRitu(3, 15).id)
        assertEquals("grishma", AshtangaKnowledgeBase.detectRitu(5, 15).id)
        assertEquals("varsha", AshtangaKnowledgeBase.detectRitu(7, 15).id)
        assertEquals("sharad", AshtangaKnowledgeBase.detectRitu(9, 15).id)
        assertEquals("sharad", AshtangaKnowledgeBase.detectRitu(11, 14).id)
    }

    @Test
    fun `ritusandhi 14-day window activates during transition days and deactivates mid-season`() {
        // Active transitions (days 8..21 of Jan, Mar, May, Jul, Sep, Nov)
        assertTrue(AshtangaKnowledgeBase.detectRitusandhi(1, 8).isActiveToday)
        assertTrue(AshtangaKnowledgeBase.detectRitusandhi(1, 21).isActiveToday)
        assertTrue(AshtangaKnowledgeBase.detectRitusandhi(7, 14).isActiveToday)
        assertTrue(AshtangaKnowledgeBase.detectRitusandhi(11, 15).isActiveToday)

        // Mid-season non-transition dates
        assertFalse(AshtangaKnowledgeBase.detectRitusandhi(2, 10).isActiveToday)
        assertFalse(AshtangaKnowledgeBase.detectRitusandhi(12, 4).isActiveToday)
        assertFalse(AshtangaKnowledgeBase.detectRitusandhi(7, 25).isActiveToday)
    }

    @Test
    fun `viruddha ahara flags all incompatible pairings and handles same-item selection`() {
        val items = AshtangaKnowledgeBase.viruddhaItems.associateBy { it.id }

        // Incompatible AVOID pairings
        assertEquals(
            PairingVerdict.AVOID,
            AshtangaKnowledgeBase.evaluateFoodPairing(items["milk"]!!, items["banana"]!!).verdict
        )
        assertEquals(
            PairingVerdict.AVOID,
            AshtangaKnowledgeBase.evaluateFoodPairing(items["milk"]!!, items["fish"]!!).verdict
        )
        assertEquals(
            PairingVerdict.AVOID,
            AshtangaKnowledgeBase.evaluateFoodPairing(items["honey"]!!, items["hot_water_tea"]!!).verdict
        )
        assertEquals(
            PairingVerdict.AVOID,
            AshtangaKnowledgeBase.evaluateFoodPairing(items["honey"]!!, items["hot_meal"]!!).verdict
        )
        assertEquals(
            PairingVerdict.AVOID,
            AshtangaKnowledgeBase.evaluateFoodPairing(items["honey"]!!, items["equal_ghee"]!!).verdict
        )
        assertEquals(
            PairingVerdict.AVOID,
            AshtangaKnowledgeBase.evaluateFoodPairing(items["curd"]!!, items["night_or_heat"]!!).verdict
        )
        assertEquals(
            PairingVerdict.AVOID,
            AshtangaKnowledgeBase.evaluateFoodPairing(items["iced_water"]!!, items["hot_meal"]!!).verdict
        )

        // Wholesome pairings
        assertEquals(
            PairingVerdict.WHOLESOME,
            AshtangaKnowledgeBase.evaluateFoodPairing(items["milk"]!!, items["turmeric_ginger"]!!).verdict
        )
        assertEquals(
            PairingVerdict.WHOLESOME,
            AshtangaKnowledgeBase.evaluateFoodPairing(items["buttermilk"]!!, items["hot_meal"]!!).verdict
        )

        // Same item selected twice gives clear guidance
        val sameItemEval = AshtangaKnowledgeBase.evaluateFoodPairing(items["milk"]!!, items["milk"]!!)
        assertTrue(sameItemEval.headline.contains("Same Item", ignoreCase = true))
    }

    @Test
    fun `all knowledge base sections are completely seeded with exact chapter citations`() {
        assertEquals(8, AshtangaKnowledgeBase.dinacharyaSteps.size)
        assertEquals(6, AshtangaKnowledgeBase.kitchenLiquidRules.size)
        assertEquals(6, AshtangaKnowledgeBase.indianSeasons.size)
        assertEquals(13, AshtangaKnowledgeBase.thirteenNaturalUrges.size)
        assertEquals(5, AshtangaKnowledgeBase.fiveDharaniyaVegas.size)

        // Every tip category (excluding ALL) has tips and every tip cites Ashtanga Hridayam
        TipCategory.entries.filter { it != TipCategory.ALL }.forEach { category ->
            val count = AshtangaKnowledgeBase.wellnessTips.count { it.category == category }
            assertTrue("Expected tips in category $category", count >= 4)
        }
        AshtangaKnowledgeBase.wellnessTips.forEach { tip ->
            assertTrue(
                "Missing chapter citation on ${tip.tipId}",
                tip.sourceChapter.contains("Ashtanga Hridayam") && tip.sourceChapter.contains("Ch.")
            )
        }
    }
}
