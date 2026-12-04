package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AshtangaKnowledgeBase
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.SoftParchment
import com.example.ui.theme.TurmericAmberContainer
import com.example.ui.theme.WarmTurmericAmber

private data class WalkthroughSlide(
    val stepLabel: String,
    val title: String,
    val description: String,
    val bulletOne: String,
    val bulletTwo: String,
    val icon: ImageVector
)

private val walkthroughSlides = listOf(
    WalkthroughSlide(
        stepLabel = "STEP 1 OF 3",
        title = "Your Simple Daily Rhythm",
        description = "No prior Ayurveda knowledge needed. The app watches the clock and tells you the single best habit to do right now.",
        bulletOne = "Check Today's Clock for your current energy window.",
        bulletTwo = "Tick off simple habits in Routine — try 20-Min Urban Mode if you're busy.",
        icon = Icons.Outlined.Schedule
    ),
    WalkthroughSlide(
        stepLabel = "STEP 2 OF 3",
        title = "Smarter Water & Food Choices",
        description = "Small changes around meals protect digestion and prevent bloating or sluggishness.",
        bulletOne = "Tap 'I Just Finished Eating' for a 60-minute reminder before drinking a full glass of water.",
        bulletTwo = "Use the Food Checker before pairing items like Milk + Banana or Honey + Hot Tea.",
        icon = Icons.Outlined.WaterDrop
    ),
    WalkthroughSlide(
        stepLabel = "STEP 3 OF 3",
        title = "Eat With the Season, Safely",
        description = "We auto-detect today's Indian season so you always know what foods keep your immunity strong.",
        bulletOne = "Tap the '?' Guide button anytime for plain-English meanings of Sanskrit words.",
        bulletTwo = "Every tip cites Acharya Vagbhata's Ashtanga Hridayam chapter.",
        icon = Icons.Outlined.Spa
    )
)

private data class GlossaryTerm(
    val term: String,
    val simpleMeaning: String
)

private val beginnerGlossary = listOf(
    GlossaryTerm("Dinacharya", "Daily routine — 8 simple morning-to-night habits."),
    GlossaryTerm("Dosha (Vata, Pitta, Kapha)", "Natural body rhythms that shift every 4 hours during the day."),
    GlossaryTerm("Agni", "Your digestive fire — strongest at lunch (10 AM – 2 PM)."),
    GlossaryTerm("Ama", "Undigested sticky residue that causes bloating or sluggishness."),
    GlossaryTerm("Ojas", "Deep everyday immunity, steady energy, and resilience."),
    GlossaryTerm("Viruddha Ahara", "Food combinations that clash in digestion (e.g., Milk + Banana)."),
    GlossaryTerm("Ritu & Ritusandhi", "India's 6 seasons and the 14-day season-change window when colds strike."),
    GlossaryTerm("Langhana", "Gentle digestive rest, such as an early light dinner or warm moong soup."),
    GlossaryTerm("Rasayana", "Daily natural rejuvenators like Amla (Amalaki), Triphala, and calm conduct.")
)

@Composable
fun InteractiveOnboardingTourDialog(
    isDismissible: Boolean,
    onFinish: () -> Unit,
    onDismiss: () -> Unit
) {
    var page by remember { mutableIntStateOf(0) }
    val isLastPage = page == walkthroughSlides.lastIndex

    AlertDialog(
        onDismissRequest = { if (isDismissible) onDismiss() },
        containerColor = Color.White,
        title = null,
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Step Indicator Dots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = walkthroughSlides[page].stepLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmTurmericAmber,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        walkthroughSlides.indices.forEach { index ->
                            Box(
                                modifier = Modifier
                                    .height(7.dp)
                                    .width(if (index == page) 22.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(if (index == page) DeepForestGreen else ParchmentBorder)
                            )
                        }
                    }
                }

                AnimatedContent(
                    targetState = walkthroughSlides[page],
                    label = "onboarding_slide"
                ) { slide ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(ForestGreenContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = slide.icon,
                                contentDescription = null,
                                tint = DeepForestGreen,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Text(
                            text = slide.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = DeepForestGreen
                        )

                        Text(
                            text = slide.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Surface(
                            color = SoftParchment,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ParchmentBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "• ${slide.bulletOne}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "• ${slide.bulletTwo}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // Required Responsible Preventive Wellness Notice on final step
                if (isLastPage) {
                    Surface(
                        color = TurmericAmberContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, WarmTurmericAmber.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Responsible Wellness Note",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmTurmericAmber,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = AshtangaKnowledgeBase.DISCLAIMER_TEXT,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isLastPage) onFinish() else page++
                },
                modifier = Modifier.testTag(if (isLastPage) "accept_disclaimer_button" else "onboarding_next_button"),
                colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen)
            ) {
                Text(if (isLastPage) "Start My Wellness" else "Next")
            }
        },
        dismissButton = {
            if (page > 0) {
                TextButton(
                    onClick = { page-- },
                    modifier = Modifier.testTag("onboarding_back_button")
                ) {
                    Text("Back", color = DeepForestGreen)
                }
            } else if (!isLastPage) {
                TextButton(
                    onClick = { page = walkthroughSlides.lastIndex },
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text("Skip", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeginnerGuideBottomSheet(
    onDismiss: () -> Unit,
    onReplayTour: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ForestGreenContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                        contentDescription = null,
                        tint = DeepForestGreen
                    )
                }
                Column {
                    Text(
                        text = "Quick Beginner's Guide",
                        style = MaterialTheme.typography.headlineSmall,
                        color = DeepForestGreen
                    )
                    Text(
                        text = "Plain-English guide to every tab & Sanskrit word",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Simple 5-Tab Guide
            Surface(
                color = SoftParchment,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ParchmentBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "HOW TO USE THIS APP",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmTurmericAmber,
                        fontWeight = FontWeight.Bold
                    )
                    TabGuideRow(Icons.Outlined.Schedule, "Today", "See your live energy clock, today's season, and immunity score.")
                    TabGuideRow(Icons.Outlined.Checklist, "Routine", "Check off up to 8 simple daily habits to build a streak.")
                    TabGuideRow(Icons.Outlined.Restaurant, "Meals", "Start the 60-min post-meal water timer & check food pairings.")
                    TabGuideRow(Icons.Outlined.CalendarMonth, "Seasons", "See what to eat and skip for India's 6 seasons.")
                    TabGuideRow(Icons.Outlined.AutoStories, "Tips", "Search remedies, soaked pulses, sleep rules & 13 natural urges.")
                }
            }

            // Plain-English Sanskrit Glossary
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "SIMPLE SANSKRIT GLOSSARY",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmTurmericAmber,
                    fontWeight = FontWeight.Bold
                )
                beginnerGlossary.forEachIndexed { index, item ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = item.term,
                            style = MaterialTheme.typography.titleSmall,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = item.simpleMeaning,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (index < beginnerGlossary.lastIndex) {
                        HorizontalDivider(
                            color = ParchmentBorder.copy(alpha = 0.7f),
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReplayTour,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("replay_tour_button"),
                    border = BorderStroke(1.dp, DeepForestGreen)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Replay,
                        contentDescription = null,
                        tint = DeepForestGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Replay Tour", color = DeepForestGreen)
                }
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("close_guide_sheet_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen)
                ) {
                    Text("Got It")
                }
            }
        }
    }
}

@Composable
private fun TabGuideRow(
    icon: ImageVector,
    tabName: String,
    summary: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = DeepForestGreen,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Column {
            Text(
                text = tabName,
                style = MaterialTheme.typography.labelLarge,
                color = DeepForestGreen,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SimpleHelperStrip(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ForestGreenContainer.copy(alpha = 0.45f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Lightbulb,
                contentDescription = null,
                tint = WarmTurmericAmber,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = DeepForestGreen,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
