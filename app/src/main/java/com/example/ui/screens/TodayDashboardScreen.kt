package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AshtangaKnowledgeBase
import com.example.data.DoshaType
import com.example.data.DoshaWindow
import com.example.ui.components.ChapterCitationBadge
import com.example.ui.components.ResponsibleWellnessFooter
import com.example.ui.components.formatCountdown
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.ForestGreenLight
import com.example.ui.theme.KaphaContainer
import com.example.ui.theme.KaphaTint
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.PittaContainer
import com.example.ui.theme.PittaTint
import com.example.ui.theme.SafeLeafGreen
import com.example.ui.theme.SoftParchment
import com.example.ui.theme.TimerMonoFontFamily
import com.example.ui.theme.TurmericAmberContainer
import com.example.ui.theme.VataContainer
import com.example.ui.theme.VataTint
import com.example.ui.theme.WarmTurmericAmber
import com.example.viewmodel.WellnessDestination
import com.example.viewmodel.WellnessUiState

@Composable
fun TodayDashboardScreen(
    uiState: WellnessUiState,
    onNavigate: (WellnessDestination) -> Unit,
    onOpenWaterTimer: () -> Unit,
    onOpenFoodChecker: () -> Unit,
    onOpenBeginnerGuide: () -> Unit,
    onDismissStarterGuide: () -> Unit,
    onOpenDisclaimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeDosha = uiState.activeDoshaWindow
    val seasonalTip = AshtangaKnowledgeBase.wellnessTips.firstOrNull { tip ->
        tip.seasonTags.any { it.equals(uiState.detectedRitu.name, ignoreCase = true) }
    } ?: AshtangaKnowledgeBase.wellnessTips.first()

    val step1Done = uiState.completedCount > 0
    val step2Done = uiState.mealTimerUsedToday || uiState.mealTimerRemainingSeconds > 0L
    val step3Done = uiState.viruddhaCheckedEver
    val allStarterDone = step1Done && step2Done && step3Done

    LazyColumn(
        modifier = modifier.testTag("today_dashboard_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Clean Masthead with Time & Beginner "?" Guide Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${uiState.currentDateFormatted}  •  ${uiState.currentTimeFormatted.ifEmpty { "--:--" }}",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmTurmericAmber,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Today's Wellness",
                        style = MaterialTheme.typography.headlineLarge,
                        color = DeepForestGreen
                    )
                }

                Surface(
                    modifier = Modifier
                        .testTag("open_beginner_guide_button")
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onOpenBeginnerGuide),
                    color = SoftParchment,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, ParchmentBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                            contentDescription = "Open Beginner's Guide and Glossary",
                            tint = DeepForestGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Guide",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepForestGreen
                        )
                    }
                }
            }
        }

        // Beginner Starter Card: "Start Here: 3 Simple Steps" (dismissible, auto-checks off!)
        if (!uiState.starterGuideDismissed) {
            item {
                StarterStepsCard(
                    step1Done = step1Done,
                    step2Done = step2Done,
                    step3Done = step3Done,
                    allDone = allStarterDone,
                    onGoRoutine = { onNavigate(WellnessDestination.DINACHARYA) },
                    onGoWaterTimer = onOpenWaterTimer,
                    onGoFoodChecker = onOpenFoodChecker,
                    onDismiss = onDismissStarterGuide
                )
            }
        }

        // Clean Daily Immunity Score Hero Card
        item {
            ImmunityScoreHero(
                score = uiState.dailyImmunityScore,
                completedSteps = uiState.completedCount,
                totalSteps = uiState.dinacharyaSteps.size,
                streakDays = uiState.streakDays,
                onOpenDinacharya = { onNavigate(WellnessDestination.DINACHARYA) }
            )
        }

        // Clean "Right Now" Dosha Clock Card (24-hr schedule neatly collapsible)
        item {
            CleanDoshaClockCard(
                activeWindow = activeDosha,
                allWindows = AshtangaKnowledgeBase.doshaWindows
            )
        }

        // Two-Column Quick Actions: Post-Meal Timer + Food Checker
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CleanQuickActionTile(
                    title = if (uiState.mealTimerRemainingSeconds > 0L) {
                        formatCountdown(uiState.mealTimerRemainingSeconds)
                    } else {
                        "Just Ate?"
                    },
                    subtitle = if (uiState.mealTimerRemainingSeconds > 0L) {
                        "Wait to drink full water"
                    } else {
                        "Start 60-min water timer"
                    },
                    icon = Icons.Outlined.WaterDrop,
                    accent = WarmTurmericAmber,
                    testTag = "quick_meal_timer_card",
                    onClick = onOpenWaterTimer,
                    modifier = Modifier.weight(1f)
                )
                CleanQuickActionTile(
                    title = "Food Checker",
                    subtitle = "Check if 2 foods clash",
                    icon = Icons.Outlined.Restaurant,
                    accent = DeepForestGreen,
                    testTag = "quick_viruddha_card",
                    onClick = onOpenFoodChecker,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Clean Today's Indian Season Summary Card
        item {
            CleanSeasonCard(
                uiState = uiState,
                onExploreSeasons = { onNavigate(WellnessDestination.SEASONS) }
            )
        }

        // One Calm Daily Sutra Tip Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("today_featured_tip_card")
                    .clickable { onNavigate(WellnessDestination.LIBRARY) },
                colors = CardDefaults.cardColors(containerColor = SoftParchment),
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, ParchmentBorder)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TIP OF THE DAY",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmTurmericAmber,
                            fontWeight = FontWeight.Bold
                        )
                        ChapterCitationBadge(chapter = seasonalTip.sourceChapter)
                    }
                    Text(
                        text = seasonalTip.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepForestGreen
                    )
                    Text(
                        text = seasonalTip.actionRule,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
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
private fun StarterStepsCard(
    step1Done: Boolean,
    step2Done: Boolean,
    step3Done: Boolean,
    allDone: Boolean,
    onGoRoutine: () -> Unit,
    onGoWaterTimer: () -> Unit,
    onGoFoodChecker: () -> Unit,
    onDismiss: () -> Unit
) {
    val completed = listOf(step1Done, step2Done, step3Done).count { it }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("starter_steps_card"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.5.dp, DeepForestGreen.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (allDone) "GREAT START! ($completed/3)" else "NEW HERE? START WITH 3 EASY STEPS ($completed/3)",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmTurmericAmber,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (allDone) "You've tried all core tools!" else "Tap any step below to try it",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("dismiss_starter_guide_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Hide starter checklist",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            StarterStepRow(
                done = step1Done,
                title = "Check off 1 morning habit",
                subtitle = "Try 20-Min Urban Mode in Routine",
                testTag = "starter_step_routine",
                onClick = onGoRoutine
            )
            StarterStepRow(
                done = step2Done,
                title = "Try the 60-min post-meal water timer",
                subtitle = "Protects digestion after meals",
                testTag = "starter_step_water",
                onClick = onGoWaterTimer
            )
            StarterStepRow(
                done = step3Done,
                title = "Test a food pairing (e.g., Milk + Banana)",
                subtitle = "Instant Avoid / Safe answer",
                testTag = "starter_step_food",
                onClick = onGoFoodChecker
            )
        }
    }
}

@Composable
private fun StarterStepRow(
    done: Boolean,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = if (done) ForestGreenContainer.copy(alpha = 0.5f) else SoftParchment,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (done) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = if (done) "Completed" else "Pending",
                tint = if (done) SafeLeafGreen else DeepForestGreen,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepForestGreen
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = DeepForestGreen,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ImmunityScoreHero(
    score: Int,
    completedSteps: Int,
    totalSteps: Int,
    streakDays: Int,
    onOpenDinacharya: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_open_dinacharya_chip")
            .clickable(onClick = onOpenDinacharya),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = DeepForestGreen)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(DeepForestGreen, ForestGreenLight)))
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    modifier = Modifier.size(86.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(86.dp)) {
                        val stroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        drawArc(
                            color = Color.White.copy(alpha = 0.2f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = stroke
                        )
                        drawArc(
                            color = Color(0xFFFBBF24),
                            startAngle = -90f,
                            sweepAngle = (score / 100f) * 360f,
                            useCenter = false,
                            style = stroke
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$score",
                            fontFamily = TimerMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = Color.White
                        )
                        Text(
                            text = "/100",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Daily Immunity Score",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$completedSteps of $totalSteps daily habits done today",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocalFireDepartment,
                                    contentDescription = "Daily streak",
                                    tint = Color(0xFFFBBF24),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "$streakDays-day streak",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                        Text(
                            text = "Open Routine →",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFBBF24),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CleanDoshaClockCard(
    activeWindow: DoshaWindow,
    allWindows: List<DoshaWindow>
) {
    var showFullClock by remember { mutableStateOf(false) }

    val (doshaBg, doshaFg) = when (activeWindow.dosha) {
        DoshaType.VATA -> VataContainer to VataTint
        DoshaType.PITTA -> PittaContainer to PittaTint
        DoshaType.KAPHA -> KaphaContainer to KaphaTint
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_dosha_clock_card"),
        colors = CardDefaults.cardColors(containerColor = SoftParchment),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, ParchmentBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = "Right Now Body Clock",
                        tint = DeepForestGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "What To Do Right Now",
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepForestGreen
                        )
                        Text(
                            text = activeWindow.timeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmTurmericAmber
                        )
                    }
                }
                Surface(
                    color = doshaBg,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "${activeWindow.dosha.displayName} Time",
                        style = MaterialTheme.typography.labelMedium,
                        color = doshaFg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            Text(
                text = activeWindow.recommendedHabit,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChapterCitationBadge(chapter = activeWindow.sourceChapter)
                TextButton(
                    onClick = { showFullClock = !showFullClock },
                    modifier = Modifier.testTag("toggle_full_dosha_clock")
                ) {
                    Text(
                        text = if (showFullClock) "Hide 24h Clock" else "Full 24h Clock",
                        color = DeepForestGreen,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Icon(
                        imageVector = if (showFullClock) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        tint = DeepForestGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            AnimatedVisibility(visible = showFullClock) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allWindows.forEach { window ->
                        val isCurrent = window.id == activeWindow.id
                        Surface(
                            color = if (isCurrent) DeepForestGreen else Color.White,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (isCurrent) DeepForestGreen else ParchmentBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = window.dosha.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCurrent) Color.White else DeepForestGreen
                                )
                                Text(
                                    text = window.timeLabel.replace(" ", ""),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCurrent) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CleanSeasonCard(
    uiState: WellnessUiState,
    onExploreSeasons: () -> Unit
) {
    val ritu = uiState.detectedRitu
    val ritusandhi = uiState.ritusandhiInfo

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("today_ritu_card")
            .clickable(onClick = onExploreSeasons),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, ParchmentBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(TurmericAmberContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WbSunny,
                            contentDescription = "Today's Indian Season",
                            tint = WarmTurmericAmber,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "TODAY'S SEASON • ${ritu.indianMonths.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmTurmericAmber,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${ritu.englishName} (${ritu.name})",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = "View 6-season guide",
                    tint = DeepForestGreen
                )
            }

            Text(
                text = "${ritu.strengthLevel} • ${ritu.agniLevel}. Tap to see what to eat and avoid.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (ritusandhi.isActiveToday) {
                Surface(
                    color = TurmericAmberContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = "Season change alert",
                            tint = WarmTurmericAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Season-change window active (Ritusandhi) — switch foods gently.",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmTurmericAmber,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CleanQuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag(testTag)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = SoftParchment),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, ParchmentBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(21.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = DeepForestGreen,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
