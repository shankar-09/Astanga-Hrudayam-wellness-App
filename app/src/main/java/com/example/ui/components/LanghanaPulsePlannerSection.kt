package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RiceBowl
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.SafeLeafGreen
import com.example.ui.theme.SoftParchment
import com.example.ui.theme.TimerMonoFontFamily
import com.example.ui.theme.TurmericAmberContainer
import com.example.ui.theme.WarmTurmericAmber
import com.example.viewmodel.WellnessUiState
import java.util.Locale

private val soakingPulseOptions = listOf(
    "Green Gram / Moong (Mudga)",
    "Chana (Chickpeas)",
    "Horse Gram (Kulatha)"
)

@Composable
fun LanghanaPulsePlannerSection(
    uiState: WellnessUiState,
    onSelectPulse: (String) -> Unit,
    onTogglePulseSoakedTonight: () -> Unit,
    onTogglePulseReminder: (Boolean) -> Unit,
    onStartOvernightFast: (Int) -> Unit,
    onResetOvernightFast: () -> Unit,
    onToggleMoongSoupDay: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Overnight Pulse-Soaking Planner (Section 3 & Section 8)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pulse_soaking_planner_card"),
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RiceBowl,
                            contentDescription = "Overnight Pulse Soaking",
                            tint = DeepForestGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Overnight Pulse Soaker",
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepForestGreen
                        )
                    }
                    ChapterCitationBadge(chapter = "Sutrasthana Ch. 6")
                }

                Text(
                    text = "Pick tomorrow's legume. Vagbhata praises Green Gram / Moong (Mudga) as the best everyday pulse — light, balanced, and easy on digestion.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    soakingPulseOptions.forEach { pulse ->
                        val selected = uiState.selectedPulseName == pulse
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectPulse(pulse) },
                            modifier = Modifier.testTag("pulse_option_${pulse.substringBefore(" ").lowercase(Locale.ROOT)}"),
                            label = {
                                Text(
                                    text = pulse,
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

                // Mark Pulses Soaked Tonight Button
                Button(
                    onClick = onTogglePulseSoakedTonight,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("toggle_pulse_soaked_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.pulseSoakedTonight) SafeLeafGreen else DeepForestGreen
                    )
                ) {
                    Icon(
                        imageVector = if (uiState.pulseSoakedTonight) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (uiState.pulseSoakedTonight) {
                            "Soaked Tonight (${uiState.selectedPulseName.substringBefore(" (")})"
                        } else {
                            "Mark '${uiState.selectedPulseName.substringBefore(" (")}' Soaked Tonight"
                        }
                    )
                }

                // 9:00 PM Reminder Toggle
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ParchmentBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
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
                                contentDescription = "Pulse soak reminder",
                                tint = WarmTurmericAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "9:00 PM Soak Reminder",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DeepForestGreen
                                )
                                Text(
                                    text = "Daily alert to soak pulses 8–12 hrs overnight",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = uiState.pulseSoakReminderEnabled,
                            onCheckedChange = onTogglePulseReminder,
                            modifier = Modifier.testTag("switch_pulse_soak_reminder"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = DeepForestGreen
                            )
                        )
                    }
                }

                Text(
                    text = "Classical prep: Rinse soaked pulses well and lightly steam with ginger, cumin, or rock salt rather than eating big raw sprouted bowls if prone to bloating.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 2. Weekly Langhana (12–16 Hour Digestive Rest) Planner (Section 5, Sutrasthana Ch. 14)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("langhana_fasting_planner_card"),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, ParchmentBorder)
        ) {
            val fastRunning = uiState.langhanaFastRemainingSeconds > 0L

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
                            imageVector = Icons.Outlined.Bedtime,
                            contentDescription = "Weekly Langhana Fasting",
                            tint = WarmTurmericAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Weekly Langhana Reset",
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepForestGreen
                        )
                    }
                    ChapterCitationBadge(chapter = "Sutrasthana Ch. 14")
                }

                Text(
                    text = "Give your stomach a gentle weekly reset with a 12–16 hour overnight fast (e.g., 7 PM dinner → 9 AM breakfast) or a light warm moong soup (Mudga Yusha) day.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Active Countdown or Start Fast Buttons
                if (fastRunning) {
                    Surface(
                        color = ForestGreenContainer.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "OVERNIGHT DIGESTIVE REST ACTIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = formatHoursMinutesSeconds(uiState.langhanaFastRemainingSeconds),
                                    fontFamily = TimerMonoFontFamily,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepForestGreen
                                )
                            }
                            OutlinedButton(
                                onClick = onResetOvernightFast,
                                modifier = Modifier.testTag("btn_end_langhana_fast"),
                                border = BorderStroke(1.dp, DeepForestGreen)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "End fast",
                                    tint = DeepForestGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("End Fast", color = DeepForestGreen)
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onStartOvernightFast(12) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_start_12h_fast"),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen)
                        ) {
                            Text("Start 12-Hr Fast")
                        }
                        OutlinedButton(
                            onClick = { onStartOvernightFast(14) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_start_14h_fast"),
                            border = BorderStroke(1.dp, DeepForestGreen)
                        ) {
                            Text("Start 14-Hr Fast", color = DeepForestGreen)
                        }
                    }
                }

                // Weekly Light Moong Soup (Mudga Yusha) Day Toggle
                Surface(
                    color = if (uiState.langhanaMoongDayLoggedToday) ForestGreenContainer.copy(alpha = 0.5f) else SoftParchment,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ParchmentBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Spa,
                                contentDescription = null,
                                tint = DeepForestGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "Light Moong Soup (Mudga Yusha) Day",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DeepForestGreen
                                )
                                Text(
                                    text = "Warm moong soup + ginger water burns accumulated Ama",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = uiState.langhanaMoongDayLoggedToday,
                            onCheckedChange = { onToggleMoongSoupDay() },
                            modifier = Modifier.testTag("switch_moong_soup_day"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = DeepForestGreen
                            )
                        )
                    }
                }

                // Safety note strictly from Section 5 (Page 8)
                Surface(
                    color = TurmericAmberContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Safety rule: Fast only when feeling heavy, bloated, or coated tongue — never when weak, pregnant, or underweight. Stop immediately if dizziness, extreme dryness, or irritability appears.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

fun formatHoursMinutesSeconds(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val hrs = safe / 3600L
    val mins = (safe % 3600L) / 60L
    val secs = safe % 60L
    return String.format(Locale.ENGLISH, "%02d:%02d:%02d", hrs, mins, secs)
}
