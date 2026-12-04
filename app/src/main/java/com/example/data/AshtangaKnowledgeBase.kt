package com.example.data

object AshtangaKnowledgeBase {

    const val DISCLAIMER_TEXT =
        "These classical Ayurvedic lifestyle practices are for general preventive wellness and education. " +
            "They do not replace medical diagnosis or treatment; always consult a qualified physician " +
            "before stopping or changing prescribed medications."

    const val WATER_SUTRA_VERSE =
        "\"Sama-sthula-krisha bhukta-madhyanta-prathamambupah\" (Ashtanga Hridayam, Sutrasthana Ch. 5)"

    const val USHAPANA_GUIDANCE =
        "Drinking lukewarm or copper-stored water upon waking (Ushapana) is a widely practiced ancient " +
            "Indian preventive ritual detailed in later Ayurvedic texts like Bhavaprakasha to stimulate " +
            "bowel clearance and hydration. Note for classical accuracy: Ashtanga Hridayam itself does not " +
            "mandate large-volume Ushapana for everyone — sip 1–2 glasses of warm water (never ice-cold) " +
            "and leave a gap before breakfast so morning Agni stays strong."

    // Section 1: Daily Dosha Clock (Page 3)
    val doshaWindows: List<DoshaWindow> = listOf(
        DoshaWindow(
            id = "vata_morning",
            timeLabel = "2:00 AM – 6:00 AM",
            startHour = 2,
            endHour = 6,
            dosha = DoshaType.VATA,
            recommendedHabit = "Light sleep phase; rise in the final window (Brahma Muhurta) before sunrise for mental clarity.",
            quickActionLabel = "Rise in Brahma Muhurta (5:00–5:30 AM)"
        ),
        DoshaWindow(
            id = "kapha_morning",
            timeLabel = "6:00 AM – 10:00 AM",
            startHour = 6,
            endHour = 10,
            dosha = DoshaType.KAPHA,
            recommendedHabit = "Best window for oil massage (Abhyanga), exercise (Vyayama) to half capacity, bath, and a light, warm breakfast only when hungry.",
            quickActionLabel = "Complete Abhyanga & Vyayama"
        ),
        DoshaWindow(
            id = "pitta_midday",
            timeLabel = "10:00 AM – 2:00 PM",
            startHour = 10,
            endHour = 14,
            dosha = DoshaType.PITTA,
            recommendedHabit = "Digestive fire (Agni) is strongest; eat the largest, most nourishing meal of the day sitting calmly.",
            quickActionLabel = "Enjoy main meal & start 60-min water timer"
        ),
        DoshaWindow(
            id = "vata_afternoon",
            timeLabel = "2:00 PM – 6:00 PM",
            startHour = 14,
            endHour = 18,
            dosha = DoshaType.VATA,
            recommendedHabit = "Focused creative work; avoid heavy meals; take a brief walk or light warm snack only if truly hungry.",
            quickActionLabel = "Stay hydrated; avoid heavy snacking"
        ),
        DoshaWindow(
            id = "kapha_evening",
            timeLabel = "6:00 PM – 10:00 PM",
            startHour = 18,
            endHour = 22,
            dosha = DoshaType.KAPHA,
            recommendedHabit = "Eat a light dinner by 8:00 PM; avoid screens after 9:30 PM; sleep before 10:00 PM to prevent late-night hunger.",
            quickActionLabel = "Light dinner by 8 PM & wind down"
        ),
        DoshaWindow(
            id = "pitta_night",
            timeLabel = "10:00 PM – 2:00 AM",
            startHour = 22,
            endHour = 2,
            dosha = DoshaType.PITTA,
            recommendedHabit = "Deep cellular repair and metabolic cleansing; staying awake triggers craving and weakens morning energy.",
            quickActionLabel = "Prioritize restorative sleep (Nidra)"
        )
    )

    fun currentDoshaWindow(hour24: Int): DoshaWindow {
        return when (hour24) {
            in 2..5 -> doshaWindows[0]
            in 6..9 -> doshaWindows[1]
            in 10..13 -> doshaWindows[2]
            in 14..17 -> doshaWindows[3]
            in 18..21 -> doshaWindows[4]
            else -> doshaWindows[5]
        }
    }

    // Section 1: 8-Step Dinacharya Routine (Page 2)
    val dinacharyaSteps: List<DinacharyaStep> = listOf(
        DinacharyaStep(
            id = "step_1_brahma_muhurta",
            stepNumber = 1,
            title = "Wake in Brahma Muhurta",
            sanskritName = "Pratarutthana",
            timeWindow = "5:00 – 5:30 AM",
            classicalGuidance = "Rise roughly 45 to 90 minutes before sunrise after adequate rest. Waking early synchronizes the body clock while the air is calm and cool.",
            urbanGuidance = "Wake at least 45 minutes before sunrise (5:30 AM) and step near fresh morning air for 1 minute before checking your phone.",
            urbanMinutes = 1
        ),
        DinacharyaStep(
            id = "step_2_oral_cleansing",
            stepNumber = 2,
            title = "Elimination & Oral Cleansing",
            sanskritName = "Dantadhavana",
            timeWindow = "5:30 – 5:45 AM",
            classicalGuidance = "Empty the bladder and bowels without straining. Clean teeth with bitter, astringent, or pungent herbs (neem, khadira, or karanja twigs) and gently scrape the tongue back-to-front to remove overnight coating.",
            urbanGuidance = "Unstrained morning elimination, herbal/neem brushing, and 7 gentle strokes with a copper or steel tongue scraper.",
            urbanMinutes = 3
        ),
        DinacharyaStep(
            id = "step_3_sensory_care",
            stepNumber = 3,
            title = "Sensory Cleansing",
            sanskritName = "Anjana, Gandusha & Nasya",
            timeWindow = "5:45 – 6:00 AM",
            classicalGuidance = "Protect eye clarity with classical collyrium (Anjana), swish warm sesame oil in the mouth for 5–10 minutes (Gandusha/oil pulling) to strengthen gums and voice, and apply 2 drops of warm sesame oil or ghee in each nostril (Pratimarsha Nasya).",
            urbanGuidance = "Splash cool water on eyes, do 5 minutes of warm sesame oil pulling while prepping, and apply 2 drops of ghee/sesame oil per nostril.",
            urbanMinutes = 5,
            supportsOilPullingTimer = true
        ),
        DinacharyaStep(
            id = "step_4_abhyanga",
            stepNumber = 4,
            title = "Daily Oil Massage",
            sanskritName = "Abhyanga",
            timeWindow = "6:00 – 6:15 AM",
            classicalGuidance = "Massage warm sesame or coconut oil onto the body before bathing. Vagbhata highlights three priority zones every day: the scalp (calms the mind), outer ears (prevents dryness), and soles of the feet (improves vision and deep sleep).",
            urbanGuidance = "Express 3-zone Abhyanga: rub warm sesame or coconut oil on scalp, outer ears, and soles of the feet for 3 minutes before bathing.",
            urbanMinutes = 3
        ),
        DinacharyaStep(
            id = "step_5_vyayama",
            stepNumber = 5,
            title = "Exercise to Half Capacity",
            sanskritName = "Vyayama — Ardhashakti",
            timeWindow = "6:15 – 6:45 AM",
            classicalGuidance = "Move daily until light sweat appears on the forehead, nose, and underarms and breathing deepens. Stop at half capacity so exercise sharpens digestion and stamina without exhausting tissues.",
            urbanGuidance = "5-minute brisk sun salutations or brisk walk until light sweat appears on forehead and nose—stop energized, never exhausted.",
            urbanMinutes = 5
        ),
        DinacharyaStep(
            id = "step_6_bath",
            stepNumber = 6,
            title = "Herbal Powder Massage & Bath",
            sanskritName = "Udvartana & Snana",
            timeWindow = "6:45 – 7:05 AM",
            classicalGuidance = "Dry-rubbing fragrant herbal powders helps clear sluggishness and excess fat. Follow with a warm bath for the body, but use cool or lukewarm water on the head to protect hair and eyes.",
            urbanGuidance = "Warm shower for the body, finishing with cool or lukewarm water over the head to protect hair and eye health.",
            urbanMinutes = 2
        ),
        DinacharyaStep(
            id = "step_7_meals",
            stepNumber = 7,
            title = "Midday Main Meal & Early Dinner",
            sanskritName = "Ahara Kala",
            timeWindow = "12:00 PM & Before 8:00 PM",
            classicalGuidance = "Eat your largest meal between 10:00 AM and 2:00 PM when digestive fire peaks. Finish a light dinner by 8:00 PM and wind down by 10:00 PM so the stomach empties before sleep.",
            urbanGuidance = "Anchor lunch between 12–2 PM, finish light dinner by 8:00 PM, and leave 2–3 hours before sleeping by 10:00 PM.",
            urbanMinutes = 0
        ),
        DinacharyaStep(
            id = "step_8_sadvritta",
            stepNumber = 8,
            title = "Righteous Conduct & Reflection",
            sanskritName = "Sadvritta",
            timeWindow = "Evening Wind-Down",
            classicalGuidance = "Vagbhata closes Dinacharya with mental hygiene: speak truthfully and kindly, avoid jealousy and harsh speech, keep nails and clothes clean, and adopt the middle path in work and emotion.",
            urbanGuidance = "1-minute evening reflection: release anger, greed, or harsh words and choose calm balance before sleep.",
            urbanMinutes = 1
        )
    )

    // Section 2: Kitchen Liquid Rules (Page 4)
    val kitchenLiquidRules: List<KitchenLiquidRule> = listOf(
        KitchenLiquidRule(
            id = "ushnodaka",
            name = "Boiled Warm Water",
            sanskritName = "Ushnodaka",
            classicalRule = "Sip lukewarm boiled water when feeling sluggish, bloated, or during monsoon and winter.",
            whyItMatters = "Kindles digestive fire (Agni), clears throat mucus, and helps flush metabolic toxins (Ama)."
        ),
        KitchenLiquidRule(
            id = "takra",
            name = "Buttermilk",
            sanskritName = "Takra",
            classicalRule = "Prefer freshly churned, spiced buttermilk at lunchtime over plain curd.",
            whyItMatters = "Light to digest (Laghu), strengthens gut absorption, and balances Kapha and Vata without clogging channels."
        ),
        KitchenLiquidRule(
            id = "dadhi",
            name = "Curd / Yogurt",
            sanskritName = "Dadhi",
            classicalRule = "Never eat curd at night, never heat it, and avoid daily heavy consumption without spices or moong soup.",
            whyItMatters = "Curd is heavy and channel-obstructing (Abhishyandi); night intake aggravates Kapha, sinus congestion, and sluggishness."
        ),
        KitchenLiquidRule(
            id = "madhu",
            name = "Honey",
            sanskritName = "Madhu",
            classicalRule = "Never heat honey or mix it into boiling tea, hot water, or cooked dishes.",
            whyItMatters = "Vagbhata warns that heated honey becomes toxic (Visha-sama) and hard to digest; use only raw at room or lukewarm temperature."
        ),
        KitchenLiquidRule(
            id = "ghrita",
            name = "Cow's Ghee",
            sanskritName = "Ghrita",
            classicalRule = "Include 1–2 teaspoons of pure cow's ghee daily with warm grains or dal.",
            whyItMatters = "Nourishes memory, eyesight, immunity (Ojas), and digestive fire without raising Pitta heat."
        ),
        KitchenLiquidRule(
            id = "godugdha",
            name = "Cow's Milk",
            sanskritName = "Godugdha",
            classicalRule = "Always drink warm boiled milk, never paired with sour fruits, salt, or fish; best taken at night with a pinch of turmeric or ginger.",
            whyItMatters = "Acts as a daily rejuvenator (Rasayana) that calms Vata and Pitta and supports tissue repair."
        )
    )

    // Section 2 & 3: Viruddha Ahara & Liquid Checker (Pages 4–6)
    val viruddhaItems: List<ViruddhaItem> = listOf(
        ViruddhaItem("milk", "Cow's Milk", "Dairy"),
        ViruddhaItem("banana", "Banana", "Fruits"),
        ViruddhaItem("sour_fruits", "Sour Fruits (Citrus/Berries)", "Fruits"),
        ViruddhaItem("fish", "Fish", "Savory"),
        ViruddhaItem("salty_dishes", "Salty Dishes", "Savory"),
        ViruddhaItem("honey", "Raw Honey (Madhu)", "Sweetener"),
        ViruddhaItem("hot_water_tea", "Boiling Tea / Hot Water / Cooking", "Temperature"),
        ViruddhaItem("equal_ghee", "Equal-Weight Ghee", "Dairy"),
        ViruddhaItem("unequal_ghee", "Unequal-Ratio Ghee", "Dairy"),
        ViruddhaItem("curd", "Curd / Yogurt (Dadhi)", "Dairy"),
        ViruddhaItem("night_or_heat", "Nighttime / Heated", "Timing & Heat"),
        ViruddhaItem("iced_water", "Cold Iced Drinks / Water", "Liquid"),
        ViruddhaItem("hot_meal", "Hot Freshly Cooked Meal", "Meal"),
        ViruddhaItem("warm_water_sips", "Warm Water (Small Sips)", "Liquid"),
        ViruddhaItem("buttermilk", "Spiced Buttermilk (Takra)", "Dairy"),
        ViruddhaItem("moong_dal", "Moong Dal / Warm Grains", "Daily Staples"),
        ViruddhaItem("turmeric_ginger", "Pinch of Turmeric / Ginger", "Spices")
    )

    val viruddhaPresets: List<ViruddhaQuickPreset> = listOf(
        ViruddhaQuickPreset("Milk + Banana", "milk", "banana", isAvoid = true),
        ViruddhaQuickPreset("Milk + Fish", "milk", "fish", isAvoid = true),
        ViruddhaQuickPreset("Honey + Hot Tea", "honey", "hot_water_tea", isAvoid = true),
        ViruddhaQuickPreset("Curd at Night", "curd", "night_or_heat", isAvoid = true),
        ViruddhaQuickPreset("Iced Water + Hot Meal", "iced_water", "hot_meal", isAvoid = true),
        ViruddhaQuickPreset("Honey + Equal Ghee", "honey", "equal_ghee", isAvoid = true),
        ViruddhaQuickPreset("Milk + Turmeric/Ginger", "milk", "turmeric_ginger", isAvoid = false),
        ViruddhaQuickPreset("Buttermilk + Hot Meal", "buttermilk", "hot_meal", isAvoid = false)
    )

    fun evaluateFoodPairing(a: ViruddhaItem, b: ViruddhaItem): ViruddhaEvaluation {
        if (a.id == b.id) {
            return ViruddhaEvaluation(
                itemA = a,
                itemB = b,
                verdict = PairingVerdict.SAFE,
                headline = "Same Item Selected Twice",
                classicalReason = "You selected ${a.label} for both slots. Pick two different foods, liquids, or conditions to check whether they are compatible.",
                wholesomeAlternative = "Tap Item 2 or choose any Quick Check chip above to test a real combination (like Milk + Banana or Honey + Hot Tea).",
                sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 7"
            )
        }

        val pair = setOf(a.id, b.id)

        return when {
            pair == setOf("milk", "banana") || pair == setOf("milk", "sour_fruits") ->
                ViruddhaEvaluation(
                    itemA = a,
                    itemB = b,
                    verdict = PairingVerdict.AVOID,
                    headline = "Avoid — Viruddha Ahara (Incompatible Pairing)",
                    classicalReason = "Opposite potencies curdle milk in the gut, forming sticky metabolic toxins (Ama) and sluggishness. Vagbhata warns incompatible pairings act like slow poison (Visha-garopama).",
                    wholesomeAlternative = "Eat sweet ripe fruits alone as a morning snack; take warm spiced milk separately.",
                    sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 7"
                )

            pair == setOf("milk", "fish") || pair == setOf("milk", "salty_dishes") ->
                ViruddhaEvaluation(
                    itemA = a,
                    itemB = b,
                    verdict = PairingVerdict.AVOID,
                    headline = "Avoid — Viruddha Ahara (Blood & Skin Disturbance)",
                    classicalReason = "Opposing thermal qualities disturb blood tissue (Rakta) and skin health, quietly eroding immunity over time.",
                    wholesomeAlternative = "Keep dairy and savory or fish meals separated by at least 3–4 hours.",
                    sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 7"
                )

            pair == setOf("honey", "hot_water_tea") ||
                pair == setOf("honey", "night_or_heat") ||
                pair == setOf("honey", "hot_meal") ->
                ViruddhaEvaluation(
                    itemA = a,
                    itemB = b,
                    verdict = PairingVerdict.AVOID,
                    headline = "Avoid — Heated Honey Becomes Toxic (Visha-sama)",
                    classicalReason = "Heat alters honey's properties; Vagbhata warns that heated honey or honey mixed into boiling tea, hot water, or hot cooked dishes becomes toxic (Visha-sama) and hard to digest.",
                    wholesomeAlternative = "Add raw honey only after drinks or dishes cool to room or lukewarm temperature.",
                    sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 5 & Ch. 7"
                )

            pair == setOf("honey", "equal_ghee") ->
                ViruddhaEvaluation(
                    itemA = a,
                    itemB = b,
                    verdict = PairingVerdict.AVOID,
                    headline = "Avoid — Equal Weights of Ghee & Honey",
                    classicalReason = "Equal weights of ghee and honey are classically contraindicated as incompatible (Viruddha Ahara) and act like slow toxins.",
                    wholesomeAlternative = "Always use distinctly unequal proportions (e.g., 2:1) when combining raw honey with cow's ghee, as with morning Triphala.",
                    sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 7 & Uttarasthana Ch. 39"
                )

            pair == setOf("curd", "night_or_heat") || pair == setOf("curd", "hot_water_tea") ->
                ViruddhaEvaluation(
                    itemA = a,
                    itemB = b,
                    verdict = PairingVerdict.AVOID,
                    headline = "Avoid — Curd at Night or Heated",
                    classicalReason = "Curd (Dadhi) is heavy, heating post-digestion, and channel-obstructing (Abhishyandi). Eating it at night or heating it clogs micro-channels (Srotas) and aggravates Kapha, sinus congestion, and sluggishness.",
                    wholesomeAlternative = "Switch to freshly churned, spiced, diluted buttermilk (Takra) at lunchtime instead, or pair daytime curd with spices or moong soup.",
                    sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 5 & Ch. 7"
                )

            pair == setOf("iced_water", "hot_meal") ->
                ViruddhaEvaluation(
                    itemA = a,
                    itemB = b,
                    verdict = PairingVerdict.AVOID,
                    headline = "Avoid — Cold Iced Drinks with Hot Meals",
                    classicalReason = "Cold iced water extinguishes digestive fire (Agni) mid-meal, causing bloating, sluggishness, and incomplete nutrient absorption.",
                    wholesomeAlternative = "Sip warm or room-temperature water in small sips during meals, and wait 45–60 minutes after eating for a full glass.",
                    sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 5 & Ch. 7"
                )

            pair == setOf("milk", "turmeric_ginger") ->
                ViruddhaEvaluation(
                    itemA = a,
                    itemB = b,
                    verdict = PairingVerdict.WHOLESOME,
                    headline = "Wholesome Classical Pairing (Rasayana)",
                    classicalReason = "Warm boiled cow's milk paired with a pinch of turmeric or ginger at night acts as a daily rejuvenator (Rasayana) that calms Vata and Pitta and supports tissue repair.",
                    wholesomeAlternative = "Enjoy warm boiled milk in the evening after keeping a 3–4 hour gap from salty or fish dishes.",
                    sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 5"
                )

            pair == setOf("warm_water_sips", "hot_meal") ->
                ViruddhaEvaluation(
                    itemA = a,
                    itemB = b,
                    verdict = PairingVerdict.WHOLESOME,
                    headline = "Wholesome Classical Habit (Sama Balance)",
                    classicalReason = "Sipping small amounts of warm water during a meal (Bhukta-Madhya Ambupana) moistens food and keeps the body balanced (Sama).",
                    wholesomeAlternative = "Keep sips light during meals and wait 45–60 minutes afterward before drinking a full glass.",
                    sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 5"
                )

            pair == setOf("buttermilk", "hot_meal") || pair == setOf("buttermilk", "moong_dal") ->
                ViruddhaEvaluation(
                    itemA = a,
                    itemB = b,
                    verdict = PairingVerdict.WHOLESOME,
                    headline = "Wholesome Lunchtime Pairing (Takra)",
                    classicalReason = "Freshly churned, spiced buttermilk (Takra) at lunch is light to digest (Laghu), strengthens gut absorption, and balances Kapha and Vata without clogging channels.",
                    wholesomeAlternative = "Enjoy spiced Takra during the midday Pitta window (10 AM – 2 PM) instead of plain curd.",
                    sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 5"
                )

            pair == setOf("moong_dal", "unequal_ghee") || pair == setOf("hot_meal", "unequal_ghee") ||
                pair == setOf("moong_dal", "equal_ghee") || pair == setOf("moong_dal", "turmeric_ginger") ->
                ViruddhaEvaluation(
                    itemA = a,
                    itemB = b,
                    verdict = PairingVerdict.WHOLESOME,
                    headline = "Wholesome Nitya Sevaniya Staple",
                    classicalReason = "Moong (Mudga) is Vagbhata's supreme daily legume; pairing warm grains or dal with 1–2 tsp pure cow's ghee and ginger/cumin nourishes Ojas and sharpens Agni without aggravating Pitta.",
                    wholesomeAlternative = "Soak whole moong overnight (8–12 hours), rinse well, and lightly cook or steam with ginger, cumin, or rock salt.",
                    sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 5, 6 & 8"
                )

            pair == setOf("honey", "unequal_ghee") ->
                ViruddhaEvaluation(
                    itemA = a,
                    itemB = b,
                    verdict = PairingVerdict.WHOLESOME,
                    headline = "Safe & Classical When Strictly Unequal Ratio",
                    classicalReason = "Raw honey and cow's ghee in unequal weights (never equal) at room temperature is a classical vehicle (Anupana), traditionally used with morning Triphala.",
                    wholesomeAlternative = "Ensure proportions are clearly unequal (e.g., twice as much ghee as honey or vice versa) and never apply heat.",
                    sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 7 & Uttarasthana Ch. 39"
                )

            pair == setOf("curd", "moong_dal") || pair == setOf("curd", "turmeric_ginger") ->
                ViruddhaEvaluation(
                    itemA = a,
                    itemB = b,
                    verdict = PairingVerdict.SAFE,
                    headline = "Safe in Daytime Only (Never at Night)",
                    classicalReason = "Ashtanga Hridayam advises avoiding plain daily curd without spices or moong soup. Adding moong soup or digestive spices mitigates heaviness when consumed at midday.",
                    wholesomeAlternative = "Keep curd strictly to lunchtime and never heat it; for daily use, prefer spiced buttermilk (Takra).",
                    sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 5"
                )

            else ->
                ViruddhaEvaluation(
                    itemA = a,
                    itemB = b,
                    verdict = PairingVerdict.SAFE,
                    headline = "Safe — No Classical Conflict Listed",
                    classicalReason = "This pairing is not flagged among Vagbhata's major incompatible combinations in Sutrasthana Ch. 5 & 7. Eat freshly prepared warm food in the right quantity for your digestive fire (Agni).",
                    wholesomeAlternative = "Follow the 4-part stomach rule (2 parts solid, 1 part liquid, 1 part empty) and eat only after the previous meal digests.",
                    sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 7 & Ch. 8"
                )
        }
    }

    // Section 6: 6-Season Ritucharya Calendar (Pages 9–10)
    val indianSeasons: List<IndianRitu> = listOf(
        IndianRitu(
            id = "hemanta",
            name = "Hemanta",
            englishName = "Early Winter",
            indianMonths = "Mid-Nov – Mid-Jan",
            solarCycle = "Visarga Kala (Moon & coolness restore strength)",
            strengthLevel = "Peak strength",
            agniLevel = "Strong Agni",
            keyRuleSummary = "Eat nourishing, warm, slightly oily foods (ghee, sesame, jaggery, pulses). Do daily oil massage and exercise; never skip breakfast.",
            foodsToFavor = listOf(
                "Pure cow's ghee & sesame oil",
                "Jaggery, pulses & warm nourishing meals",
                "Chyawanprash for winter respiratory immunity"
            ),
            foodsToAvoid = listOf(
                "Skipping morning breakfast",
                "Cold, dry, or overly light fasting diets"
            ),
            lifestyleTips = listOf(
                "Daily warm oil Abhyanga and full half-capacity Vyayama",
                "Sip boiled warm water (Ushnodaka) to keep channels clear"
            )
        ),
        IndianRitu(
            id = "shishira",
            name = "Shishira",
            englishName = "Late Winter",
            indianMonths = "Mid-Jan – Mid-Mar",
            solarCycle = "Adana Kala (Sun & wind begin drawing moisture)",
            strengthLevel = "High strength",
            agniLevel = "Strong Agni",
            keyRuleSummary = "Follow Hemanta rules with extra warmth against cold winds; avoid cold, dry, or bitter foods that aggravate Vata.",
            foodsToFavor = listOf(
                "Warm, nourishing, slightly oily winter staples",
                "Ghee, sesame, jaggery, moong & warm grains",
                "Chyawanprash for respiratory resilience"
            ),
            foodsToAvoid = listOf(
                "Cold, dry, or bitter foods that aggravate Vata",
                "Exposure to harsh cold winds without warmth"
            ),
            lifestyleTips = listOf(
                "Follow Hemanta oil massage & exercise with extra warmth",
                "Protect ears, scalp, and feet with warm sesame oil"
            )
        ),
        IndianRitu(
            id = "vasanta",
            name = "Vasanta",
            englishName = "Spring",
            indianMonths = "Mid-Mar – Mid-May",
            solarCycle = "Adana Kala (Stored winter Kapha melts)",
            strengthLevel = "Medium strength",
            agniLevel = "Kapha melts (sluggish if unchecked)",
            keyRuleSummary = "Switch to light, warm, spiced foods (barley, old grains, honey in lukewarm water, ginger). Avoid heavy sweets, curd, and daytime sleep.",
            foodsToFavor = listOf(
                "Barley (Yava) and aged / old grains",
                "Raw honey in lukewarm (never hot) water",
                "Ginger and light, warm, spiced meals"
            ),
            foodsToAvoid = listOf(
                "Heavy sweets and fried foods",
                "Curd / yogurt (Dadhi)",
                "Daytime sleep (Divaswapna)"
            ),
            lifestyleTips = listOf(
                "Practice Udvartana (herbal powder dry massage) to clear sluggishness",
                "Stay active in the morning Kapha window (6–10 AM)"
            )
        ),
        IndianRitu(
            id = "grishma",
            name = "Grishma",
            englishName = "Summer",
            indianMonths = "Mid-May – Mid-Jul",
            solarCycle = "Adana Kala (Peak solar intensity drains strength)",
            strengthLevel = "Low strength",
            agniLevel = "Mild Agni",
            keyRuleSummary = "Favor sweet, cooling, hydrating foods (seasonal fruits, buttermilk, rice, ghee). Avoid harsh sun, excess spice, and intense midday workouts.",
            foodsToFavor = listOf(
                "Sweet seasonal fruits & pomegranate",
                "Freshly churned buttermilk (Takra)",
                "Aged rice and pure cow's ghee"
            ),
            foodsToAvoid = listOf(
                "Excess pungent spices and sour/heating foods",
                "Harsh midday sun exposure",
                "Intense midday workouts"
            ),
            lifestyleTips = listOf(
                "Only season where Vagbhata permits a short daytime nap (short nights)",
                "Use coconut oil for cooling Abhyanga before bath"
            )
        ),
        IndianRitu(
            id = "varsha",
            name = "Varsha",
            englishName = "Monsoon",
            indianMonths = "Mid-Jul – Mid-Sep",
            solarCycle = "Visarga Kala (Transition begins; humidity weakens gut)",
            strengthLevel = "Lowest strength",
            agniLevel = "Weak Agni",
            keyRuleSummary = "Drink boiled warm water; eat freshly cooked light soups (moong dal with ginger and rock salt). Avoid raw leafy salads, street food, and daytime naps.",
            foodsToFavor = listOf(
                "Boiled lukewarm water (Ushnodaka)",
                "Freshly cooked light moong dal soup (Mudga Yusha)",
                "Ginger and rock salt (Saindhava) to kindle Agni"
            ),
            foodsToAvoid = listOf(
                "Raw leafy salads and street food",
                "Heavy, cold, or stale foods",
                "Daytime naps (Divaswapna)"
            ),
            lifestyleTips = listOf(
                "Keep meals warm, simple, and freshly cooked",
                "Use gentle Langhana (digestive rest) if appetite feels sluggish"
            )
        ),
        IndianRitu(
            id = "sharad",
            name = "Sharad",
            englishName = "Autumn",
            indianMonths = "Mid-Sep – Mid-Nov",
            solarCycle = "Visarga Kala (Clear post-monsoon sun flares Pitta)",
            strengthLevel = "Recovering strength",
            agniLevel = "Pitta flares",
            keyRuleSummary = "Favor cooling sweet and bitter foods (amla, pomegranate, ghee, moong, rice). Avoid harsh midday sun, fermented sour foods, and excess oil.",
            foodsToFavor = listOf(
                "Indian gooseberry (Amalaki) & pomegranate (Dadima)",
                "Pure cow's ghee, green gram (Mudga), and rice",
                "Cooling sweet and naturally bitter foods"
            ),
            foodsToAvoid = listOf(
                "Harsh midday sun",
                "Fermented sour foods and curd",
                "Excess heavy oil and pungent heat"
            ),
            lifestyleTips = listOf(
                "Eat calmly only when genuine hunger arrives",
                "Protect evening cool air walks and early sleep before 10 PM"
            )
        )
    )

    /**
     * Auto-detect Indian Ritu from month (1..12) and dayOfMonth (1..31).
     * Boundaries per Section 6 (Page 9):
     * Hemanta: Nov 15 – Jan 14
     * Shishira: Jan 15 – Mar 14
     * Vasanta: Mar 15 – May 14
     * Grishma: May 15 – Jul 14
     * Varsha: Jul 15 – Sep 14
     * Sharad: Sep 15 – Nov 14
     */
    fun detectRitu(month: Int, dayOfMonth: Int): IndianRitu {
        val md = month * 100 + dayOfMonth
        return when {
            md >= 1115 || md <= 114 -> indianSeasons[0] // Hemanta
            md in 115..314 -> indianSeasons[1]          // Shishira
            md in 315..514 -> indianSeasons[2]          // Vasanta
            md in 515..714 -> indianSeasons[3]          // Grishma
            md in 715..914 -> indianSeasons[4]          // Varsha
            else -> indianSeasons[5]                    // Sharad (Sep 15 - Nov 14)
        }
    }

    /**
     * Ritusandhi: last 7 days of an outgoing season and first 7 days of incoming season
     * (around the 15th of Jan, Mar, May, Jul, Sep, Nov -> days 8..21 of odd months).
     */
    fun detectRitusandhi(month: Int, dayOfMonth: Int): RitusandhiInfo {
        val transitions = mapOf(
            1 to Pair("Hemanta (Early Winter)", "Shishira (Late Winter)"),
            3 to Pair("Shishira (Late Winter)", "Vasanta (Spring)"),
            5 to Pair("Vasanta (Spring)", "Grishma (Summer)"),
            7 to Pair("Grishma (Summer)", "Varsha (Monsoon)"),
            9 to Pair("Varsha (Monsoon)", "Sharad (Autumn)"),
            11 to Pair("Sharad (Autumn)", "Hemanta (Early Winter)")
        )

        val currentTransition = transitions[month]
        if (currentTransition != null && dayOfMonth in 8..21) {
            val phaseLabel = if (dayOfMonth <= 14) {
                "Final ${15 - dayOfMonth} day(s) of ${currentTransition.first}"
            } else {
                "Day ${dayOfMonth - 14} of 7 entering ${currentTransition.second}"
            }
            return RitusandhiInfo(
                isActiveToday = true,
                outgoingRituName = currentTransition.first,
                incomingRituName = currentTransition.second,
                windowDescription = "Active Ritusandhi Transition • $phaseLabel",
                guidance = "Seasonal fevers, colds, and gut upsets strike most often during Ritusandhi (last 7 days of outgoing season + first 7 days of incoming season). Phase out ${currentTransition.first} foods gradually and ease into ${currentTransition.second} habits over 14 days rather than switching abruptly."
            )
        }

        // Next upcoming transition info
        val nextMonth = listOf(1, 3, 5, 7, 9, 11).firstOrNull {
            it > month || (it == month && dayOfMonth < 8)
        } ?: 1
        val nextPair = transitions[nextMonth]!!
        val nextMonthLabel = when (nextMonth) {
            1 -> "Jan 8–21"
            3 -> "Mar 8–21"
            5 -> "May 8–21"
            7 -> "Jul 8–21"
            9 -> "Sep 8–21"
            else -> "Nov 8–21"
        }
        return RitusandhiInfo(
            isActiveToday = false,
            outgoingRituName = nextPair.first,
            incomingRituName = nextPair.second,
            windowDescription = "Next 14-Day Ritusandhi: $nextMonthLabel (${nextPair.first.substringBefore(" ")} → ${nextPair.second.substringBefore(" ")})",
            guidance = "Six times a year, Vagbhata highlights the 14-day Ritusandhi junction (last 7 days of an outgoing season + first 7 days of the incoming season). Gradually taper old seasonal foods and adopt incoming seasonal foods to prevent colds, fevers, and gut upsets."
        )
    }

    // Section 4: 13 Natural Urges Never to Suppress (Pages 6–7)
    val thirteenNaturalUrges: List<NaturalUrge> = listOf(
        NaturalUrge(
            1, "Flatus", "Adhovata",
            "Bloating, abdominal pain, fatigue, constipation, impaired vision and digestion.",
            "Release privately without holding; sip warm cumin-ginger water."
        ),
        NaturalUrge(
            2, "Feces", "Purisha / Vit",
            "Calf cramps, headaches, nasal congestion, upward gas pressure, sluggish gut.",
            "Keep a fixed morning toilet window right after waking."
        ),
        NaturalUrge(
            3, "Urine", "Mutra",
            "Body ache, bladder and groin pain, kidney stone tendency, urinary difficulty.",
            "Never delay bathroom breaks during meetings or long commutes."
        ),
        NaturalUrge(
            4, "Sneezing", "Kshavathu",
            "Neck stiffness, headache, facial nerve weakness, sensory heaviness.",
            "Cover politely and let sneezes release naturally without pinching the nose."
        ),
        NaturalUrge(
            5, "Thirst", "Trishna",
            "Dry mouth, dizziness, fatigue, hearing dullness, heart strain.",
            "Sip clean water promptly when thirsty instead of ignoring dehydration."
        ),
        NaturalUrge(
            6, "Hunger", "Kshudha",
            "Body aches, weakness, loss of luster, dizziness, tissue depletion.",
            "Eat a warm, light meal when true hunger arrives; do not skip meals chronically."
        ),
        NaturalUrge(
            7, "Sleep", "Nidra",
            "Excess yawning, heavy head and eyes, body ache, poor digestion, mental fog.",
            "Honor evening sleepiness by 10:00 PM instead of pushing through with screens."
        ),
        NaturalUrge(
            8, "Cough", "Kasa",
            "Worsening cough, breathlessness, appetite loss, chest tightness.",
            "Clear airways gently; soothe with warm water and turmeric-ginger infusion."
        ),
        NaturalUrge(
            9, "Exertion Panting", "Shramashvasa",
            "Faintness, chest discomfort, abdominal bloating.",
            "Rest and breathe deeply after brisk activity until breathing normalizes."
        ),
        NaturalUrge(
            10, "Yawning", "Jrumbha",
            "Similar to sneeze suppression: neck stiffness, head heaviness, jaw tension.",
            "Allow natural yawns; take a 2-minute stretch and fresh-air break."
        ),
        NaturalUrge(
            11, "Tears", "Ashru",
            "Sinus congestion, eye pain, headache, dizziness, heavy chest.",
            "Allow healthy emotional release rather than bottling grief."
        ),
        NaturalUrge(
            12, "Vomiting", "Chardi",
            "Skin flare-ups, itching, nausea, swelling, loss of appetite.",
            "Do not forcibly suppress nausea from spoiled food; rest and hydrate gently."
        ),
        NaturalUrge(
            13, "Semen", "Retas",
            "Groin and pelvic pain, urinary discomfort, restlessness.",
            "Respect natural physiology without forceful suppression."
        )
    )

    // Section 4: 5 Dharaniya Vegas (Mental Urges to Restrain, Page 7)
    val fiveDharaniyaVegas: List<MentalUrge> = listOf(
        MentalUrge("Lobha", "Greed"),
        MentalUrge("Irshya", "Jealousy"),
        MentalUrge("Dvesha", "Hatred"),
        MentalUrge("Matsarya", "Envy"),
        MentalUrge("Raga", "Excessive attachment or anger")
    )

    // Section 8 Seeded Tip Library across all 5 categories (strictly grounded in PDF Sections 2, 3, 4, 5 & 7)
    val wellnessTips: List<WellnessTip> = listOf(
        // --- 1. Water & Liquids (Sutrasthana Ch. 5) ---
        WellnessTip(
            tipId = "AH-SU05-WATER-01",
            category = TipCategory.WATER_LIQUIDS,
            sanskritTerm = "Bhukta-Madhya Ambupana",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 5",
            title = "Sip Warm Water During Meals, Wait 1 Hour After",
            actionRule = "Take small sips of warm water between bites; avoid full glasses right before or within 45–60 minutes after eating.",
            benefit = "Preserves digestive fire (Agni), improves nutrient absorption, and prevents toxic buildup (Ama).",
            seasonTags = listOf("All"),
            timeTrigger = "meal_end_plus_60m"
        ),
        WellnessTip(
            tipId = "AH-SU05-WATER-02",
            category = TipCategory.WATER_LIQUIDS,
            sanskritTerm = "Ushnodaka",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 5",
            title = "Boiled Lukewarm Water for Sluggish Digestion",
            actionRule = "Sip boiled lukewarm water when feeling bloated, heavy, congested, or during monsoon and winter.",
            benefit = "Kindles digestive fire (Agni), clears throat mucus, and flushes metabolic toxins (Ama).",
            seasonTags = listOf("Varsha", "Hemanta", "Shishira"),
            timeTrigger = "morning_and_sluggish"
        ),
        WellnessTip(
            tipId = "AH-SU05-WATER-03",
            category = TipCategory.WATER_LIQUIDS,
            sanskritTerm = "Ushapana (Classical Balance)",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 5",
            title = "Gentle Morning Warm Water (1–2 Glasses)",
            actionRule = "Sip 1–2 glasses of lukewarm or copper-stored water (never ice-cold) upon waking and leave a gap before breakfast.",
            benefit = "Stimulates morning bowel clearance and hydration while keeping morning digestive fire strong.",
            seasonTags = listOf("All"),
            timeTrigger = "upon_waking"
        ),
        WellnessTip(
            tipId = "AH-SU05-LIQUID-04",
            category = TipCategory.WATER_LIQUIDS,
            sanskritTerm = "Takra vs. Dadhi",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 5",
            title = "Choose Spiced Buttermilk at Lunch, Never Curd at Night",
            actionRule = "Drink freshly churned, spiced buttermilk at lunchtime instead of plain curd; never heat curd or eat it at night.",
            benefit = "Light to digest (Laghu), strengthens gut absorption, and avoids Kapha channel clogging (Abhishyandi).",
            seasonTags = listOf("Grishma", "Vasanta", "Sharad"),
            timeTrigger = "midday_lunch"
        ),
        WellnessTip(
            tipId = "AH-SU05-LIQUID-05",
            category = TipCategory.WATER_LIQUIDS,
            sanskritTerm = "Madhu (Raw Honey Rule)",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 5",
            title = "Never Heat Honey or Add to Boiling Tea",
            actionRule = "Use honey strictly raw at room or lukewarm temperature; never cook it or stir it into hot water or boiling tea.",
            benefit = "Prevents honey from turning toxic (Visha-sama) and hard to digest.",
            seasonTags = listOf("Vasanta", "All"),
            timeTrigger = "drink_cooled_lukewarm"
        ),
        WellnessTip(
            tipId = "AH-SU05-LIQUID-06",
            category = TipCategory.WATER_LIQUIDS,
            sanskritTerm = "Ghrita & Godugdha",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 5",
            title = "Daily Cow's Ghee & Evening Spiced Warm Milk",
            actionRule = "Add 1–2 tsp pure cow's ghee to warm grains/dal daily; take warm boiled milk at night with turmeric or ginger (never with fish, salt, or sour fruits).",
            benefit = "Nourishes memory, eyesight, immunity (Ojas), and calms Vata and Pitta without raising heat.",
            seasonTags = listOf("Hemanta", "Shishira", "Sharad", "All"),
            timeTrigger = "lunch_and_night"
        ),

        // --- 2. Soaked Pulses & Daily Superfoods (Sutrasthana Ch. 6 & 8) ---
        WellnessTip(
            tipId = "AH-SU06-PULSE-01",
            category = TipCategory.PULSES_SUPERFOODS,
            sanskritTerm = "Mudga (Shimbhi Dhanya)",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 6",
            title = "Green Gram (Moong) — Best Among All Pulses",
            actionRule = "Make green gram / moong (Mudga) your primary everyday legume in dal, khichdi, or warm soup.",
            benefit = "Light to digest (Laghu), balances Kapha and Pitta, supports eyesight, and builds clean protein without heaviness.",
            seasonTags = listOf("All", "Varsha", "Sharad"),
            timeTrigger = "daily_lunch_or_dinner"
        ),
        WellnessTip(
            tipId = "AH-SU06-PULSE-02",
            category = TipCategory.PULSES_SUPERFOODS,
            sanskritTerm = "Pulse Soaking & Light Steaming",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 6 & Ch. 8",
            title = "Soak Pulses 8–12 Hours & Steam with Digestive Spices",
            actionRule = "Soak whole moong, chana, or horse gram overnight (8–12 hrs), rinse well, and lightly steam with ginger, cumin, or rock salt rather than eating big raw sprouted bowls if prone to bloating.",
            benefit = "Softens outer skins, reduces gas-forming Vata compounds, and unlocks bioavailable minerals.",
            seasonTags = listOf("All"),
            timeTrigger = "soak_overnight"
        ),
        WellnessTip(
            tipId = "AH-SU06-FOOD-03",
            category = TipCategory.PULSES_SUPERFOODS,
            sanskritTerm = "Nitya Sevaniya Dravya",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 6 & Ch. 8",
            title = "Everyday Immunity Staples (Amalaki, Barley, Pomegranate)",
            actionRule = "Build everyday meals around aged red/Shashtika rice, barley (Yava), whole wheat (Godhuma), Amalaki, pomegranate (Dadima), rock salt (Saindhava), and cow's ghee.",
            benefit = "Strengthens all tissues gently every day without accumulating Dosha imbalance.",
            seasonTags = listOf("All"),
            timeTrigger = "daily_meal_planning"
        ),
        WellnessTip(
            tipId = "AH-SU08-FOOD-04",
            category = TipCategory.PULSES_SUPERFOODS,
            sanskritTerm = "Matrashitiya (4-Part Stomach)",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 8",
            title = "Leave 1/4 of Your Stomach Empty at Every Meal",
            actionRule = "Fill 2 parts with solid food, 1 part with warm liquids, and leave 1 part empty; stop heavy foods at half satiation and avoid snacking before the prior meal digests.",
            benefit = "Gives digestive gases and enzymes room to churn freely for steady energy and zero heaviness.",
            seasonTags = listOf("All"),
            timeTrigger = "every_meal"
        ),

        // --- 3. 13 Urges Never to Suppress (Sutrasthana Ch. 4) ---
        WellnessTip(
            tipId = "AH-SU04-URGE-01",
            category = TipCategory.THIRTEEN_URGES,
            sanskritTerm = "Adhovata, Purisha & Mutra",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 4",
            title = "Never Hold Elimination Urges (Flatus, Bowel, Urine)",
            actionRule = "Keep a fixed morning toilet window right after waking, never delay bathroom breaks during meetings or commutes, and release gas privately.",
            benefit = "Prevents bloating, calf cramps, headaches, upward gas pressure, bladder strain, and sluggish digestion.",
            seasonTags = listOf("All"),
            timeTrigger = "morning_and_workday"
        ),
        WellnessTip(
            tipId = "AH-SU04-URGE-02",
            category = TipCategory.THIRTEEN_URGES,
            sanskritTerm = "Kshavathu, Jrumbha & Ashru",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 4",
            title = "Never Suppress Sneezes, Yawns, or Emotional Tears",
            actionRule = "Cover politely and let sneezes release without pinching the nose, allow natural yawns with a stretch break, and allow healthy emotional release.",
            benefit = "Protects against neck stiffness, headaches, jaw tension, sinus congestion, and facial nerve strain.",
            seasonTags = listOf("All"),
            timeTrigger = "whenever_urge_arises"
        ),
        WellnessTip(
            tipId = "AH-SU04-URGE-03",
            category = TipCategory.THIRTEEN_URGES,
            sanskritTerm = "Trishna, Kshudha & Nidra",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 4",
            title = "Honor True Thirst, Hunger & Evening Sleepiness",
            actionRule = "Sip clean water when thirsty, eat a warm light meal when true hunger arrives, and honor evening sleepiness by 10:00 PM instead of pushing through with screens.",
            benefit = "Prevents dizziness, tissue depletion, mental fog, heavy head, and weakened digestion.",
            seasonTags = listOf("All"),
            timeTrigger = "daily_body_signals"
        ),
        WellnessTip(
            tipId = "AH-SU04-URGE-04",
            category = TipCategory.THIRTEEN_URGES,
            sanskritTerm = "Kasa, Shramashvasa, Chardi & Retas",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 4",
            title = "Respect Cough, Exertion Breathing, Nausea & Physiology",
            actionRule = "Clear cough gently with warm turmeric-ginger infusion, rest until breathing normalizes after exertion, never forcibly suppress vomiting from spoiled food, and respect natural physiology.",
            benefit = "Avoids chest tightness, faintness, skin flare-ups, pelvic discomfort, and chronic internal imbalances.",
            seasonTags = listOf("All"),
            timeTrigger = "whenever_urge_arises"
        ),
        WellnessTip(
            tipId = "AH-SU04-URGE-05",
            category = TipCategory.THIRTEEN_URGES,
            sanskritTerm = "5 Dharaniya Vegas",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 4",
            title = "Restrain the 5 Destructive Mental Urges",
            actionRule = "Practice a 1-minute evening reflection to consciously restrain Lobha (greed), Irshya (jealousy), Dvesha (hatred), Matsarya (envy), and Raga (excessive attachment/anger).",
            benefit = "Protects mental clarity, emotional steadiness, and immune resilience.",
            seasonTags = listOf("All"),
            timeTrigger = "evening_reflection"
        ),

        // --- 4. Langhana Fasting & Sleep (Sutrasthana Ch. 7 & 14) ---
        WellnessTip(
            tipId = "AH-SU14-FAST-01",
            category = TipCategory.LANGHANA_SLEEP,
            sanskritTerm = "Langhana (Upavasa)",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 14",
            title = "Weekly 12–16 Hour Overnight Digestive Rest",
            actionRule = "Finish dinner at 7:00 PM and eat breakfast at 9:00 AM, or take a light weekly mono-meal day of warm moong soup (Mudga Yusha) and ginger water when feeling heavy or bloated. Never fast when weak, pregnant, or underweight.",
            benefit = "Allows digestive fire (Agni) to burn accumulated metabolic toxins (Ama) without aggravating Vata.",
            seasonTags = listOf("Vasanta", "Varsha", "All"),
            timeTrigger = "weekly_digestive_reset"
        ),
        WellnessTip(
            tipId = "AH-SU14-FAST-02",
            category = TipCategory.LANGHANA_SLEEP,
            sanskritTerm = "Samyak Langhana Lakshana",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 14",
            title = "Know When Fasting Is Working — And When to Stop",
            actionRule = "Look for clear burps, mental freshness, keen natural appetite, and lightness in limbs. Stop fasting immediately if dizziness, extreme dryness, or irritability appears.",
            benefit = "Balances cleansing (Langhana) with nourishment (Brimhana) safely without depleting tissues.",
            seasonTags = listOf("All"),
            timeTrigger = "during_fasting_window"
        ),
        WellnessTip(
            tipId = "AH-SU07-SLEEP-01",
            category = TipCategory.LANGHANA_SLEEP,
            sanskritTerm = "Ratri Jagarana & Post-Dinner Gap",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 7",
            title = "Sleep Before 10:30 PM & Leave 2–3 Hours After Dinner",
            actionRule = "Finish a light dinner at least 2–3 hours before bed and avoid staying awake past 10:30 PM.",
            benefit = "Prevents Vata dryness (Rukshata), protects gut motility, and lets tissues repair deeply overnight.",
            seasonTags = listOf("All"),
            timeTrigger = "evening_2000_to_2200"
        ),
        WellnessTip(
            tipId = "AH-SU07-SLEEP-02",
            category = TipCategory.LANGHANA_SLEEP,
            sanskritTerm = "Divaswapna (Daytime Sleep Rule)",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 7",
            title = "Avoid Daytime Naps Except in Peak Summer (Grishma)",
            actionRule = "Skip daytime sleeping across most seasons; short naps are classically permitted only in peak Summer (Grishma), or for elderly, young children, and those recovering from exertion.",
            benefit = "Prevents Kapha heaviness, sinus congestion, and afternoon sluggishness.",
            seasonTags = listOf("Vasanta", "Varsha", "Grishma"),
            timeTrigger = "post_lunch_afternoon"
        ),
        WellnessTip(
            tipId = "AH-SU07-SLEEP-03",
            category = TipCategory.LANGHANA_SLEEP,
            sanskritTerm = "Trayopastambha",
            sourceChapter = "Ashtanga Hridayam, Sutrasthana Ch. 7",
            title = "Protect the Three Supporting Pillars of Health",
            actionRule = "Align daily balanced food (Ahara), restorative sleep (Nidra), and regulated vital energy (Brahmacharya).",
            benefit = "Builds resilient everyday immunity and long-term vitality at zero cost.",
            seasonTags = listOf("All"),
            timeTrigger = "daily_foundation"
        ),

        // --- 5. Rasayana Immunity (Uttarasthana Ch. 39) ---
        WellnessTip(
            tipId = "AH-UT39-RAS-01",
            category = TipCategory.RASAYANA_IMMUNITY,
            sanskritTerm = "Amalaki (Nitya Rasayana)",
            sourceChapter = "Ashtanga Hridayam, Uttarasthana Ch. 39",
            title = "Amalaki (Indian Gooseberry) — Premier Tridoshic Rejuvenator",
            actionRule = "Include fresh Amalaki or classical amla preparations regularly once daily habits and clean digestion are established.",
            benefit = "Rich in natural Vitamin C and antioxidants; supports cellular defense, liver health, and healthy aging.",
            seasonTags = listOf("Sharad", "Hemanta", "All"),
            timeTrigger = "daily_rasayana"
        ),
        WellnessTip(
            tipId = "AH-UT39-RAS-02",
            category = TipCategory.RASAYANA_IMMUNITY,
            sanskritTerm = "Triphala Rasayana",
            sourceChapter = "Ashtanga Hridayam, Uttarasthana Ch. 39",
            title = "Triphala for Gut Cleansing & Eye Clarity",
            actionRule = "Take Triphala (Haritaki, Bibhitaki, Amalaki) at night with warm water, or in the morning with raw honey and ghee in strictly unequal ratio.",
            benefit = "Supports gentle gut cleansing, clear vision, and daily antioxidant Ojas protection.",
            seasonTags = listOf("All"),
            timeTrigger = "night_or_morning"
        ),
        WellnessTip(
            tipId = "AH-UT39-RAS-03",
            category = TipCategory.RASAYANA_IMMUNITY,
            sanskritTerm = "Chyawanprash",
            sourceChapter = "Ashtanga Hridayam, Uttarasthana Ch. 39",
            title = "Chyawanprash for Winter Respiratory Immunity",
            actionRule = "Take classical amla-based Chyawanprash especially during Hemanta (Early Winter) and Shishira (Late Winter).",
            benefit = "Fortifies respiratory resilience, stamina, and deep tissue Ojas during cold months.",
            seasonTags = listOf("Hemanta", "Shishira"),
            timeTrigger = "winter_morning"
        ),
        WellnessTip(
            tipId = "AH-UT39-RAS-04",
            category = TipCategory.RASAYANA_IMMUNITY,
            sanskritTerm = "Ashwagandha, Guduchi & Seasonal Spices",
            sourceChapter = "Ashtanga Hridayam, Uttarasthana Ch. 39",
            title = "Adaptogenic Herbs & Seasonal Digestive Spices",
            actionRule = "Use classical rejuvenators like Ashwagandha and Guduchi for strength, and seasonal controlled amounts of Pippali, Ginger, and Garlic (Lashuna) to clear sluggishness.",
            benefit = "Restores stress resilience, immunomodulatory balance, and clears Kapha-Vata stagnation.",
            seasonTags = listOf("Hemanta", "Shishira", "Vasanta", "Varsha"),
            timeTrigger = "seasonal_support"
        ),
        WellnessTip(
            tipId = "AH-UT39-RAS-05",
            category = TipCategory.RASAYANA_IMMUNITY,
            sanskritTerm = "Achara Rasayana",
            sourceChapter = "Ashtanga Hridayam, Uttarasthana Ch. 39",
            title = "Behavioral Immunity — Rejuvenation Through Conduct",
            actionRule = "Speak truthfully, avoid chronic anger, practice compassion, wake early, eat clean fresh food, respect elders, and stay calm in success and hardship.",
            benefit = "Generates deep Ojas through nervous-system calm—as essential to immunity as any herb.",
            seasonTags = listOf("All"),
            timeTrigger = "all_day_mindset"
        )
    )
}
