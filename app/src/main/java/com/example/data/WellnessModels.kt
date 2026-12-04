package com.example.data

enum class DoshaType(val displayName: String, val elementHint: String) {
    VATA("Vata", "Air & Ether • Movement & Clarity"),
    PITTA("Pitta", "Fire & Water • Agni & Transformation"),
    KAPHA("Kapha", "Earth & Water • Stability & Ojas")
}

data class DoshaWindow(
    val id: String,
    val timeLabel: String,
    val startHour: Int,
    val endHour: Int,
    val dosha: DoshaType,
    val recommendedHabit: String,
    val quickActionLabel: String,
    val sourceChapter: String = "Ashtanga Hridayam, Sutrasthana Ch. 2"
)

data class DinacharyaStep(
    val id: String,
    val stepNumber: Int,
    val title: String,
    val sanskritName: String,
    val timeWindow: String,
    val classicalGuidance: String,
    val urbanGuidance: String,
    val urbanMinutes: Int,
    val sourceChapter: String = "Ashtanga Hridayam, Sutrasthana Ch. 2",
    val supportsOilPullingTimer: Boolean = false
)

data class KitchenLiquidRule(
    val id: String,
    val name: String,
    val sanskritName: String,
    val classicalRule: String,
    val whyItMatters: String,
    val sourceChapter: String = "Ashtanga Hridayam, Sutrasthana Ch. 5"
)

enum class PairingVerdict {
    AVOID,
    SAFE,
    WHOLESOME
}

data class ViruddhaItem(
    val id: String,
    val label: String,
    val group: String
)

data class ViruddhaEvaluation(
    val itemA: ViruddhaItem,
    val itemB: ViruddhaItem,
    val verdict: PairingVerdict,
    val headline: String,
    val classicalReason: String,
    val wholesomeAlternative: String,
    val sourceChapter: String
)

data class ViruddhaQuickPreset(
    val label: String,
    val itemAId: String,
    val itemBId: String,
    val isAvoid: Boolean
)

data class IndianRitu(
    val id: String,
    val name: String,
    val englishName: String,
    val indianMonths: String,
    val solarCycle: String,
    val strengthLevel: String,
    val agniLevel: String,
    val keyRuleSummary: String,
    val foodsToFavor: List<String>,
    val foodsToAvoid: List<String>,
    val lifestyleTips: List<String>,
    val sourceChapter: String = "Ashtanga Hridayam, Sutrasthana Ch. 3"
)

data class RitusandhiInfo(
    val isActiveToday: Boolean,
    val outgoingRituName: String,
    val incomingRituName: String,
    val windowDescription: String,
    val guidance: String,
    val sourceChapter: String = "Ashtanga Hridayam, Sutrasthana Ch. 3"
)

data class NaturalUrge(
    val number: Int,
    val englishName: String,
    val sanskritName: String,
    val classicalConsequence: String,
    val preventiveTip: String,
    val sourceChapter: String = "Ashtanga Hridayam, Sutrasthana Ch. 4"
)

data class MentalUrge(
    val sanskritName: String,
    val meaning: String
)

enum class TipCategory(val tabLabel: String) {
    ALL("All Tips"),
    WATER_LIQUIDS("Water & Liquids"),
    PULSES_SUPERFOODS("Soaked Pulses & Daily Superfoods"),
    THIRTEEN_URGES("13 Urges Never to Suppress"),
    LANGHANA_SLEEP("Langhana Fasting & Sleep"),
    RASAYANA_IMMUNITY("Rasayana Immunity")
}

/**
 * Mirrors the exact Structured JSON Tip Schema from Section 8 of the
 * Ashtanga Hridayam Wellness App Knowledge Base.
 */
data class WellnessTip(
    val tipId: String,
    val category: TipCategory,
    val sanskritTerm: String,
    val sourceChapter: String,
    val title: String,
    val actionRule: String,
    val benefit: String,
    val seasonTags: List<String>,
    val timeTrigger: String
)
