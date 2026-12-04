package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AshtangaKnowledgeBase
import com.example.data.KitchenLiquidRule
import com.example.data.ViruddhaItem
import com.example.ui.components.ChapterCitationBadge
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.LanghanaPulsePlannerSection
import com.example.ui.components.ResponsibleWellnessFooter
import com.example.ui.components.SimpleHelperStrip
import com.example.ui.components.SutraCalloutCard
import com.example.ui.components.ViruddhaCheckerCard
import com.example.ui.components.formatCountdown
import com.example.ui.theme.AvoidRed
import com.example.ui.theme.AvoidRedContainer
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.ForestGreenLight
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.SoftParchment
import com.example.ui.theme.TimerMonoFontFamily
import com.example.ui.theme.TurmericAmberContainer
import com.example.ui.theme.WarmTurmericAmber
import com.example.viewmodel.WellnessUiState

@Composable
fun WaterAndMealsScreen(
    uiState: WellnessUiState,
    onSelectSubTab: (Int) -> Unit,
    onStartMealTimer: () -> Unit,
    onResetMealTimer: () -> Unit,
    onToggleMealAlert: (Boolean) -> Unit,
    onSelectViruddhaA: (ViruddhaItem) -> Unit,
    onSelectViruddhaB: (ViruddhaItem) -> Unit,
    onApplyViruddhaPreset: (String, String) -> Unit,
    onSelectPulse: (String) -> Unit,
    onTogglePulseSoakedTonight: () -> Unit,
    onTogglePulseReminder: (Boolean) -> Unit,
    onStartOvernightFast: (Int) -> Unit,
    onResetOvernightFast: () -> Unit,
    onToggleMoongSoupDay: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenDisclaimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showKitchenLiquids by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.testTag("water_and_meals_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "Water, Meals & Fasting • Sutrasthana Ch. 5–14",
                title = "Water & Meals",
                subtitle = "Protect digestion with smart water timing, safe food pairings, and weekly fasting & pulse planning.",
                onOpenGuide = onOpenGuide
            )
        }

        // Clean 3-Tab Switcher: Water | Checker | Planner
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SoftParchment)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MealsSubTabPill(
                    label = "Water",
                    selected = uiState.mealsSubTab == 0,
                    testTag = "meals_subtab_water",
                    onClick = { onSelectSubTab(0) },
                    modifier = Modifier.weight(1f)
                )
                MealsSubTabPill(
                    label = "Checker",
                    selected = uiState.mealsSubTab == 1,
                    testTag = "meals_subtab_checker",
                    onClick = { onSelectSubTab(1) },
                    modifier = Modifier.weight(1f)
                )
                MealsSubTabPill(
                    label = "Planner",
                    selected = uiState.mealsSubTab == 2,
                    testTag = "meals_subtab_planner",
                    onClick = { onSelectSubTab(2) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        when (uiState.mealsSubTab) {
            0 -> {
                item {
                    SimpleHelperStrip(
                        message = "Tap 'I Just Finished Eating' after a meal. Small warm sips during meals are great — wait 60 minutes for a full glass."
                    )
                }

                // 1. Smart 60-Minute Post-Meal Water Timer
                item {
                    PostMealWaterTimerCard(
                        remainingSeconds = uiState.mealTimerRemainingSeconds,
                        isCompleted = uiState.mealTimerCompleted,
                        mealAlertEnabled = uiState.mealWaterAlertEnabled,
                        onStartTimer = onStartMealTimer,
                        onResetTimer = onResetMealTimer,
                        onToggleMealAlert = onToggleMealAlert
                    )
                }

                // 2. Visual 4-Part Stomach Rule Diagram
                item {
                    FourPartStomachDiagramCard()
                }

                // 3. Morning Water (Ushapana) Classical Context
                item {
                    SutraCalloutCard(
                        title = "Morning Water (Ushapana)",
                        body = AshtangaKnowledgeBase.USHAPANA_GUIDANCE,
                        chapter = "Ashtanga Hridayam, Sutrasthana Ch. 5",
                        accentColor = WarmTurmericAmber
                    )
                }

                // 4. Collapsible 6 Kitchen Liquid Rules so page stays clean
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("toggle_kitchen_liquids_button")
                            .clickable { showKitchenLiquids = !showKitchenLiquids },
                        colors = CardDefaults.cardColors(containerColor = SoftParchment),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, ParchmentBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Everyday Kitchen Liquid Rules (6)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Warm water, buttermilk, curd, honey, ghee & milk",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = if (showKitchenLiquids) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = "Expand kitchen liquid rules",
                                tint = DeepForestGreen
                            )
                        }
                    }
                }

                if (showKitchenLiquids) {
                    items(AshtangaKnowledgeBase.kitchenLiquidRules, key = { it.id }) { rule ->
                        KitchenLiquidCard(rule = rule)
                    }
                }
            }

            1 -> {
                item {
                    SimpleHelperStrip(
                        message = "Tap any Quick Check button below, or pick two foods to see instantly if they are safe together."
                    )
                }

                // Focused Viruddha Ahara & Liquid Compatibility Checker
                item {
                    ViruddhaCheckerCard(
                        selectedA = uiState.selectedItemA,
                        selectedB = uiState.selectedItemB,
                        evaluation = uiState.viruddhaEvaluation,
                        onSelectA = onSelectViruddhaA,
                        onSelectB = onSelectViruddhaB,
                        onApplyPreset = onApplyViruddhaPreset
                    )
                }
            }

            else -> {
                item {
                    SimpleHelperStrip(
                        message = "Plan overnight pulse soaking (Moong/Chana) and a gentle weekly 12–14 hour digestive rest."
                    )
                }

                item {
                    LanghanaPulsePlannerSection(
                        uiState = uiState,
                        onSelectPulse = onSelectPulse,
                        onTogglePulseSoakedTonight = onTogglePulseSoakedTonight,
                        onTogglePulseReminder = onTogglePulseReminder,
                        onStartOvernightFast = onStartOvernightFast,
                        onResetOvernightFast = onResetOvernightFast,
                        onToggleMoongSoupDay = onToggleMoongSoupDay
                    )
                }
            }
        }

        item {
            ResponsibleWellnessFooter(onReadFullNotice = onOpenDisclaimer)
        }
    }
}

@Composable
private fun MealsSubTabPill(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        color = if (selected) DeepForestGreen else Color.Transparent,
        shape = RoundedCornerShape(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else DeepForestGreen,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun PostMealWaterTimerCard(
    remainingSeconds: Long,
    isCompleted: Boolean,
    mealAlertEnabled: Boolean,
    onStartTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onToggleMealAlert: (Boolean) -> Unit
) {
    val isRunning = remainingSeconds > 0L
    val progress = (remainingSeconds / 3600f).coerceIn(0f, 1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("post_meal_timer_card"),
        colors = CardDefaults.cardColors(containerColor = SoftParchment),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, ParchmentBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WaterDrop,
                        contentDescription = "Smart Water Timer",
                        tint = DeepForestGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "60-Min Water Timer",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepForestGreen
                    )
                }
                ChapterCitationBadge(chapter = "Sutrasthana Ch. 5")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier.size(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(100.dp)) {
                        val stroke = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
                        drawArc(
                            color = ParchmentBorder,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = stroke
                        )
                        drawArc(
                            color = if (isRunning) WarmTurmericAmber else DeepForestGreen,
                            startAngle = -90f,
                            sweepAngle = if (isRunning) progress * 360f else 360f,
                            useCenter = false,
                            style = stroke
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = when {
                                isRunning -> formatCountdown(remainingSeconds)
                                isCompleted -> "00:00"
                                else -> "60:00"
                            },
                            fontFamily = TimerMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = if (isRunning) WarmTurmericAmber else DeepForestGreen
                        )
                        Text(
                            text = when {
                                isRunning -> "WAIT"
                                isCompleted -> "SAFE"
                                else -> "READY"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = when {
                            isRunning -> "Hold off on a full glass of water so digestion finishes cleanly."
                            isCompleted -> "60 minutes complete! It is now safe to drink a full glass of lukewarm water."
                            else -> "Finished eating? Start a 60-minute countdown for optimal digestion."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isCompleted) DeepForestGreen else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (isCompleted) FontWeight.SemiBold else FontWeight.Normal
                    )

                    Button(
                        onClick = onStartTimer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_just_finished_eating"),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Restaurant,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_finished_eating),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    AnimatedVisibility(visible = isRunning) {
                        OutlinedButton(
                            onClick = onResetTimer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_reset_meal_timer"),
                            border = BorderStroke(1.dp, ParchmentBorder)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Reset timer",
                                tint = DeepForestGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.btn_reset_timer), color = DeepForestGreen)
                        }
                    }
                }
            }

            // Optional Background Alert Toggle right on the Water Timer Card
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ParchmentBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsActive,
                            contentDescription = "Post-meal notification toggle",
                            tint = WarmTurmericAmber,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "Notify me after 60 minutes",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepForestGreen
                        )
                    }
                    Switch(
                        checked = mealAlertEnabled,
                        onCheckedChange = onToggleMealAlert,
                        modifier = Modifier.testTag("switch_water_card_alert"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = DeepForestGreen
                        )
                    )
                }
            }

            // Before / During / After 3-Column Plain-English Rule Comparison
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WaterTimingMiniBox(
                    timing = "Before",
                    sanskrit = "Krisha",
                    detail = "Weakens digestion",
                    bg = AvoidRedContainer.copy(alpha = 0.7f),
                    fg = AvoidRed,
                    modifier = Modifier.weight(1f)
                )
                WaterTimingMiniBox(
                    timing = "During",
                    sanskrit = "Sama",
                    detail = "Small warm sips",
                    bg = ForestGreenContainer,
                    fg = DeepForestGreen,
                    modifier = Modifier.weight(1f)
                )
                WaterTimingMiniBox(
                    timing = "After",
                    sanskrit = "Sthula",
                    detail = "Wait 45–60 min",
                    bg = TurmericAmberContainer,
                    fg = WarmTurmericAmber,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = AshtangaKnowledgeBase.WATER_SUTRA_VERSE,
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WaterTimingMiniBox(
    timing: String,
    sanskrit: String,
    detail: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = timing,
                style = MaterialTheme.typography.labelLarge,
                color = fg,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = sanskrit,
                style = MaterialTheme.typography.labelSmall,
                color = fg.copy(alpha = 0.85f)
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun FourPartStomachDiagramCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("four_part_stomach_card"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, ParchmentBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "4-Part Stomach Guide",
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepForestGreen
                )
                ChapterCitationBadge(chapter = "Sutrasthana Ch. 8")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 104.dp, height = 140.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(SoftParchment)
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val w = size.width
                        val h = size.height
                        val q = h / 4f

                        drawRoundRect(
                            color = Color(0xFFF7F4EC),
                            topLeft = Offset(0f, 0f),
                            size = Size(w, q),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                        drawRect(
                            color = Color(0xFFD97706).copy(alpha = 0.28f),
                            topLeft = Offset(0f, q),
                            size = Size(w, q)
                        )
                        drawRect(
                            color = Color(0xFF1B4332).copy(alpha = 0.85f),
                            topLeft = Offset(0f, q * 2f),
                            size = Size(w, q * 2f)
                        )
                        for (i in 1..3) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.7f),
                                start = Offset(0f, q * i),
                                end = Offset(w, q * i),
                                strokeWidth = 2.dp.toPx()
                            )
                        }
                        drawRoundRect(
                            color = Color(0xFF1B4332),
                            topLeft = Offset(2f, 2f),
                            size = Size(w - 4f, h - 4f),
                            cornerRadius = CornerRadius(26.dp.toPx(), 26.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                    Column(modifier = Modifier.matchParentSize()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "1/4 EMPTY",
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepForestGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "1/4 LIQUID",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmTurmericAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(2f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "2/4 SOLID\nFOOD",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StomachLegendRow(
                        dotColor = DeepForestGreen,
                        title = "Half Solid Food",
                        description = "Fresh grains, dal & cooked veggies."
                    )
                    StomachLegendRow(
                        dotColor = WarmTurmericAmber,
                        title = "Quarter Liquid",
                        description = "Warm water sips, dal or buttermilk."
                    )
                    StomachLegendRow(
                        dotColor = ParchmentBorder,
                        title = "Quarter Empty",
                        description = "Room for digestion to churn freely."
                    )
                }
            }

            Surface(
                color = SoftParchment,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Eat only when truly hungry after your last meal digests. Stop heavy or fried foods at half satiation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun StomachLegendRow(
    dotColor: Color,
    title: String,
    description: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(10.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = DeepForestGreen
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun KitchenLiquidCard(rule: KitchenLiquidRule) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, ParchmentBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocalDrink,
                        contentDescription = null,
                        tint = ForestGreenLight,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${rule.name} (${rule.sanskritName})",
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
                ChapterCitationBadge(chapter = "Ch. 5")
            }

            Text(
                text = rule.classicalRule,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = rule.whyItMatters,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
