package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AshtangaKnowledgeBase
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.SafeLeafGreen
import com.example.ui.theme.SoftParchment
import com.example.ui.theme.TurmericAmberContainer
import com.example.ui.theme.WarmTurmericAmber
import com.example.viewmodel.DayHabitSummary
import java.util.Locale

@Composable
fun SevenDayHabitStrip(
    history: List<DayHabitSummary>,
    modifier: Modifier = Modifier
) {
    if (history.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("seven_day_habit_strip"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LAST 7 DAYS",
                style = MaterialTheme.typography.labelSmall,
                color = WarmTurmericAmber,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Green = 4+ habits • Amber = 1–3",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            history.forEach { day ->
                val fillColor = when {
                    day.completedCount >= 4 -> DeepForestGreen
                    day.completedCount in 1..3 -> WarmTurmericAmber
                    else -> Color.White
                }
                val ringColor = when {
                    day.isToday -> DeepForestGreen
                    day.completedCount > 0 -> fillColor
                    else -> ParchmentBorder
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(32.dp),
                        shape = CircleShape,
                        color = fillColor,
                        border = BorderStroke(if (day.isToday) 2.dp else 1.dp, ringColor)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (day.completedCount >= 4) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "${day.completedCount} habits completed",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else if (day.completedCount > 0) {
                                Text(
                                    text = "${day.completedCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Text(
                        text = day.shortDayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (day.isToday) DeepForestGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
fun DailyRemindersCard(
    brahmaEnabled: Boolean,
    mealAlertEnabled: Boolean,
    pulseSoakEnabled: Boolean,
    statusNote: String?,
    onToggleBrahma: (Boolean) -> Unit,
    onToggleMealAlert: (Boolean) -> Unit,
    onTogglePulseSoak: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val activeCount = listOf(brahmaEnabled, mealAlertEnabled, pulseSoakEnabled).count { it }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_reminders_card"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, ParchmentBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("toggle_reminders_drawer")
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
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
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(TurmericAmberContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsActive,
                            contentDescription = "Background reminders",
                            tint = WarmTurmericAmber,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Background Reminders",
                            style = MaterialTheme.typography.titleSmall,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (activeCount == 0) {
                                "Optional alerts for waking, meals & soaking"
                            } else {
                                "$activeCount of 3 alerts active"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "Hide reminders" else "Show reminders",
                    tint = DeepForestGreen
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SoftParchment.copy(alpha = 0.7f))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReminderSwitchRow(
                        title = "Brahma Muhurta (5:15 AM)",
                        subtitle = "Calm pre-sunrise wake-up alert (Sutrasthana Ch. 2)",
                        checked = brahmaEnabled,
                        testTag = "switch_brahma_reminder",
                        onCheckedChange = onToggleBrahma
                    )
                    ReminderSwitchRow(
                        title = "60-Min Post-Meal Water Alert",
                        subtitle = "Notifies when safe to drink a full glass (Ch. 5)",
                        checked = mealAlertEnabled,
                        testTag = "switch_meal_alert",
                        onCheckedChange = onToggleMealAlert
                    )
                    ReminderSwitchRow(
                        title = "Overnight Pulse Soak (9:00 PM)",
                        subtitle = "Reminds you to soak Moong or Chana (Ch. 6)",
                        checked = pulseSoakEnabled,
                        testTag = "switch_routine_pulse_alert",
                        onCheckedChange = onTogglePulseSoak
                    )
                    if (!statusNote.isNullOrBlank()) {
                        Text(
                            text = statusNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmTurmericAmber,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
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
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = DeepForestGreen
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EveningReflectionCard(
    completedToday: Boolean,
    selectedUrges: Set<String>,
    note: String,
    onToggleUrge: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSaveReflection: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("evening_reflection_card"),
        colors = CardDefaults.cardColors(containerColor = SoftParchment),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(
            1.dp,
            if (completedToday) DeepForestGreen.copy(alpha = 0.5f) else ParchmentBorder
        )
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Psychology,
                        contentDescription = "1-Minute Evening Reflection",
                        tint = WarmTurmericAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "1-Min Evening Reflection",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepForestGreen
                    )
                }
                ChapterCitationBadge(chapter = "Ch. 2 & Ch. 4")
            }

            Text(
                text = "Vagbhata pairs physical habits with mental calm (Sadvritta). Tap any of the 5 Dharaniya Vegas you consciously released today:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AshtangaKnowledgeBase.fiveDharaniyaVegas.forEach { urge ->
                    val selected = selectedUrges.contains(urge.sanskritName)
                    FilterChip(
                        selected = selected,
                        onClick = { onToggleUrge(urge.sanskritName) },
                        modifier = Modifier.testTag("mental_urge_${urge.sanskritName.lowercase(Locale.ROOT)}"),
                        label = {
                            Text(
                                text = "${urge.sanskritName} (${urge.meaning.substringBefore(" ")})",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepForestGreen,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = DeepForestGreen
                        )
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = onNoteChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("evening_reflection_note_input"),
                placeholder = { Text("Optional: one calm thought or gratitude tonight...") },
                maxLines = 2,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = DeepForestGreen,
                    unfocusedBorderColor = ParchmentBorder
                )
            )

            Button(
                onClick = onSaveReflection,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_evening_reflection_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (completedToday) SafeLeafGreen else DeepForestGreen
                )
            ) {
                if (completedToday) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(if (completedToday) "Evening Reflection Saved Today" else "Complete 1-Min Evening Reflection")
            }
        }
    }
}
