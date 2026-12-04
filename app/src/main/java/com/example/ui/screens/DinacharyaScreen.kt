package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DinacharyaStep
import com.example.ui.components.ChapterCitationBadge
import com.example.ui.components.DailyRemindersCard
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EveningReflectionCard
import com.example.ui.components.ResponsibleWellnessFooter
import com.example.ui.components.SevenDayHabitStrip
import com.example.ui.components.SimpleHelperStrip
import com.example.ui.components.formatCountdown
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.SoftParchment
import com.example.ui.theme.TimerMonoFontFamily
import com.example.ui.theme.TurmericAmberContainer
import com.example.ui.theme.WarmTurmericAmber
import com.example.viewmodel.WellnessUiState

@Composable
fun DinacharyaScreen(
    uiState: WellnessUiState,
    onToggleStep: (String) -> Unit,
    onSelectUrbanMode: (Boolean) -> Unit,
    onToggleOilPullingTimer: () -> Unit,
    onResetOilPullingTimer: () -> Unit,
    onToggleBrahmaReminder: (Boolean) -> Unit,
    onToggleMealAlert: (Boolean) -> Unit,
    onTogglePulseReminder: (Boolean) -> Unit,
    onToggleMentalUrge: (String) -> Unit,
    onUpdateReflectionNote: (String) -> Unit,
    onSaveEveningReflection: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenDisclaimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = if (uiState.dinacharyaSteps.isEmpty()) 0f
    else uiState.completedCount.toFloat() / uiState.dinacharyaSteps.size.toFloat()

    // Track which step's classical instructions are expanded (start with first unchecked step expanded!)
    val firstUncheckedId = remember(uiState.completedStepIds) {
        uiState.dinacharyaSteps.firstOrNull { !uiState.completedStepIds.contains(it.id) }?.id
    }
    var expandedStepId by remember { mutableStateOf(firstUncheckedId ?: uiState.dinacharyaSteps.first().id) }

    LazyColumn(
        modifier = modifier.testTag("dinacharya_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "Daily Routine • Sutrasthana Ch. 2",
                title = "8-Step Daily Routine",
                subtitle = "Simple morning-to-night habits to protect digestion and build steady energy.",
                onOpenGuide = onOpenGuide
            )
        }

        item {
            SimpleHelperStrip(
                message = "Tap the circle to check off a habit. Tap any row to read instructions — short on time? Pick 20-Min Urban Mode."
            )
        }

        // Streak, Progress & Clean Mode Switcher
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SoftParchment),
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, ParchmentBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${uiState.completedCount} of ${uiState.dinacharyaSteps.size} done today",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = TurmericAmberContainer,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocalFireDepartment,
                                    contentDescription = "Daily streak count",
                                    tint = WarmTurmericAmber,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "${uiState.streakDays}-day streak",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WarmTurmericAmber,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = DeepForestGreen,
                        trackColor = ParchmentBorder
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ModeSegmentButton(
                            label = stringResource(R.string.mode_classical),
                            selected = !uiState.isUrbanMode,
                            testTag = "toggle_classical_mode",
                            onClick = { onSelectUrbanMode(false) },
                            modifier = Modifier.weight(1f)
                        )
                        ModeSegmentButton(
                            label = stringResource(R.string.mode_urban),
                            selected = uiState.isUrbanMode,
                            testTag = "toggle_urban_mode",
                            onClick = { onSelectUrbanMode(true) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // 7-Day Habit History Dot Strip
                    SevenDayHabitStrip(history = uiState.last7DaysHistory)
                }
            }
        }

        // Collapsible Background Alerts & Reminders (Brahma Muhurta, Meal Water, Pulse Soaking)
        item {
            DailyRemindersCard(
                brahmaEnabled = uiState.brahmaMuhurtaReminderEnabled,
                mealAlertEnabled = uiState.mealWaterAlertEnabled,
                pulseSoakEnabled = uiState.pulseSoakReminderEnabled,
                statusNote = uiState.notificationStatusNote,
                onToggleBrahma = onToggleBrahmaReminder,
                onToggleMealAlert = onToggleMealAlert,
                onTogglePulseSoak = onTogglePulseReminder
            )
        }

        // Clean Expandable 8-Step Checklist
        items(uiState.dinacharyaSteps, key = { it.id }) { step ->
            val isChecked = uiState.completedStepIds.contains(step.id)
            val isExpanded = expandedStepId == step.id
            CleanDinacharyaStepCard(
                step = step,
                isChecked = isChecked,
                isExpanded = isExpanded,
                isUrbanMode = uiState.isUrbanMode,
                oilPullingSeconds = uiState.oilPullingRemainingSeconds,
                oilPullingRunning = uiState.oilPullingRunning,
                oilPullingCompleted = uiState.oilPullingCompleted,
                onToggleCheck = { onToggleStep(step.id) },
                onToggleExpand = {
                    expandedStepId = if (isExpanded) "" else step.id
                },
                onToggleOilPullingTimer = onToggleOilPullingTimer,
                onResetOilPullingTimer = onResetOilPullingTimer
            )
        }

        // 1-Minute Evening Reflection (Sadvritta & 5 Dharaniya Vegas)
        item {
            EveningReflectionCard(
                completedToday = uiState.eveningReflectionCompletedToday,
                selectedUrges = uiState.selectedMentalUrgesToRelease,
                note = uiState.eveningReflectionNote,
                onToggleUrge = onToggleMentalUrge,
                onNoteChange = onUpdateReflectionNote,
                onSaveReflection = onSaveEveningReflection
            )
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            ResponsibleWellnessFooter(onReadFullNotice = onOpenDisclaimer)
        }
    }
}

@Composable
private fun ModeSegmentButton(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick),
        color = if (selected) DeepForestGreen else Color.Transparent,
        shape = RoundedCornerShape(9.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 11.dp, horizontal = 8.dp),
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
private fun CleanDinacharyaStepCard(
    step: DinacharyaStep,
    isChecked: Boolean,
    isExpanded: Boolean,
    isUrbanMode: Boolean,
    oilPullingSeconds: Int,
    oilPullingRunning: Boolean,
    oilPullingCompleted: Boolean,
    onToggleCheck: () -> Unit,
    onToggleExpand: () -> Unit,
    onToggleOilPullingTimer: () -> Unit,
    onResetOilPullingTimer: () -> Unit
) {
    val cardBg = if (isChecked) ForestGreenContainer.copy(alpha = 0.4f) else Color.White
    val borderColor = if (isChecked) DeepForestGreen.copy(alpha = 0.4f) else ParchmentBorder

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dinacharya_step_${step.stepNumber}"),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Compact Clean Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Dedicated 48dp accessible touch target with unmistakable checkbox ring
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("dinacharya_check_${step.stepNumber}")
                        .clip(CircleShape)
                        .clickable(onClick = onToggleCheck),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier.size(32.dp),
                        shape = CircleShape,
                        color = if (isChecked) DeepForestGreen else SoftParchment,
                        border = BorderStroke(1.5.dp, DeepForestGreen)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isChecked) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Completed step ${step.stepNumber}",
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            } else {
                                Text(
                                    text = "${step.stepNumber}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = step.timeWindow,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isUrbanMode && step.urbanMinutes > 0) {
                            Text(
                                text = "• ${step.urbanMinutes} min",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmTurmericAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                IconButton(onClick = onToggleExpand) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (isExpanded) "Hide instructions" else "Show instructions",
                        tint = DeepForestGreen
                    )
                }
            }

            // Expandable Instructions & Oil-Pulling Timer
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SoftParchment.copy(alpha = 0.7f))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Sanskrit name: ${step.sanskritName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmTurmericAmber,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = if (isUrbanMode) step.urbanGuidance else step.classicalGuidance,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (step.supportsOilPullingTimer) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ParchmentBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Timer,
                                        contentDescription = "Oil pulling timer",
                                        tint = WarmTurmericAmber,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "5-Min Oil-Pulling Timer",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = DeepForestGreen
                                        )
                                        Text(
                                            text = when {
                                                oilPullingCompleted -> "Done! Spit oil & rinse warm"
                                                oilPullingSeconds > 0 -> formatCountdown(oilPullingSeconds.toLong())
                                                else -> "05:00"
                                            },
                                            fontFamily = if (oilPullingCompleted) MaterialTheme.typography.labelSmall.fontFamily else TimerMonoFontFamily,
                                            fontSize = 13.sp,
                                            color = if (oilPullingCompleted) DeepForestGreen else WarmTurmericAmber,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Button(
                                        onClick = onToggleOilPullingTimer,
                                        modifier = Modifier.testTag("oil_pulling_timer_toggle"),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen)
                                    ) {
                                        Icon(
                                            imageVector = if (oilPullingRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                            contentDescription = if (oilPullingRunning) "Pause timer" else "Start timer",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (oilPullingRunning) "Pause" else "Start")
                                    }
                                    if (oilPullingSeconds > 0) {
                                        OutlinedButton(
                                            onClick = onResetOilPullingTimer,
                                            modifier = Modifier.testTag("oil_pulling_timer_reset"),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            border = BorderStroke(1.dp, ParchmentBorder)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Refresh,
                                                contentDescription = "Reset timer",
                                                tint = DeepForestGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    ChapterCitationBadge(chapter = step.sourceChapter)
                }
            }
        }
    }
}
