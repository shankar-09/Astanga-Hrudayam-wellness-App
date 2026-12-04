package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AshtangaKnowledgeBase
import com.example.data.IndianRitu
import com.example.data.RitusandhiInfo
import com.example.ui.components.ChapterCitationBadge
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.ResponsibleWellnessFooter
import com.example.ui.components.SimpleHelperStrip
import com.example.ui.components.SutraCalloutCard
import com.example.ui.theme.AvoidRed
import com.example.ui.theme.AvoidRedContainer
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.SafeLeafGreen
import com.example.ui.theme.SoftParchment
import com.example.ui.theme.TurmericAmberContainer
import com.example.ui.theme.WarmTurmericAmber
import com.example.viewmodel.WellnessUiState

@Composable
fun RitucharyaScreen(
    uiState: WellnessUiState,
    onSelectRitu: (String) -> Unit,
    onOpenGuide: () -> Unit,
    onOpenDisclaimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedRitu = uiState.selectedRitu
    val detectedRitu = uiState.detectedRitu
    val ritusandhi = uiState.ritusandhiInfo

    LazyColumn(
        modifier = modifier.testTag("ritucharya_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "Seasonal Guide • Sutrasthana Ch. 3",
                title = "6-Season Calendar",
                subtitle = "Today's Indian season is pre-selected for you. Tap any season pill to see what to eat and skip.",
                onOpenGuide = onOpenGuide
            )
        }

        item {
            SimpleHelperStrip(
                message = "Eating the same foods year-round can weaken immunity. Follow the 'NOW' season badge for today's climate."
            )
        }

        // 14-Day Ritusandhi Transition Alert Banner
        item {
            RitusandhiAlertBanner(info = ritusandhi)
        }

        // Interactive 6-Season Selector Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Select an Indian Season (Shad Ritu)",
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepForestGreen
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AshtangaKnowledgeBase.indianSeasons.forEach { ritu ->
                        val isSelected = ritu.id == selectedRitu.id
                        val isToday = ritu.id == detectedRitu.id
                        SeasonPillCard(
                            ritu = ritu,
                            isSelected = isSelected,
                            isToday = isToday,
                            onClick = { onSelectRitu(ritu.id) }
                        )
                    }
                }
            }
        }

        // Selected Season Complete Editorial Guide
        item {
            SelectedRituDetailCard(
                ritu = selectedRitu,
                isCurrentSeason = selectedRitu.id == detectedRitu.id
            )
        }

        // Two Solar Cycles Reference Card (Adana Kala vs Visarga Kala)
        item {
            SutraCalloutCard(
                title = "Two Solar Cycles: Adana Kala & Visarga Kala",
                body = "Adana Kala (northern solstice, mid-Jan to mid-July: Shishira, Vasanta, Grishma) is when sun and wind gradually drain body strength. Visarga Kala (southern solstice, mid-July to mid-Jan: Varsha, Sharad, Hemanta) is when the moon and coolness restore strength and immunity.",
                chapter = "Ashtanga Hridayam, Sutrasthana Ch. 3",
                accentColor = DeepForestGreen
            )
        }

        item {
            ResponsibleWellnessFooter(onReadFullNotice = onOpenDisclaimer)
        }
    }
}

@Composable
private fun RitusandhiAlertBanner(info: RitusandhiInfo) {
    var expanded by remember(info.isActiveToday) { mutableStateOf(info.isActiveToday) }
    val containerColor = if (info.isActiveToday) TurmericAmberContainer else SoftParchment
    val borderColor = if (info.isActiveToday) WarmTurmericAmber else ParchmentBorder

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ritusandhi_alert_banner")
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.5.dp, borderColor)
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = "Ritusandhi alert",
                        tint = WarmTurmericAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.ritusandhi_alert_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = WarmTurmericAmber,
                        fontWeight = FontWeight.Bold
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "Hide season transition details" else "Show season transition details",
                    tint = DeepForestGreen
                )
            }

            Surface(
                color = Color.White.copy(alpha = 0.85f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = info.windowDescription,
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepForestGreen,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = info.guidance,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    ChapterCitationBadge(chapter = "Ashtanga Hridayam, Sutrasthana Ch. 3")
                }
            }
        }
    }
}

@Composable
private fun SeasonPillCard(
    ritu: IndianRitu,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit
) {
    val bg = if (isSelected) DeepForestGreen else SoftParchment
    val titleColor = if (isSelected) Color.White else DeepForestGreen
    val subColor = if (isSelected) Color.White.copy(alpha = 0.82f) else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = Modifier
            .testTag("season_chip_${ritu.id}")
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = bg,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (isSelected) DeepForestGreen else ParchmentBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = ritu.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = titleColor,
                    fontWeight = FontWeight.Bold
                )
                if (isToday) {
                    Surface(
                        color = if (isSelected) Color(0xFFFBBF24) else TurmericAmberContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "NOW",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) DeepForestGreen else WarmTurmericAmber,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(
                text = ritu.englishName,
                style = MaterialTheme.typography.bodySmall,
                color = subColor
            )
            Text(
                text = ritu.indianMonths,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) Color(0xFFFBBF24) else WarmTurmericAmber
            )
        }
    }
}

@Composable
private fun SelectedRituDetailCard(
    ritu: IndianRitu,
    isCurrentSeason: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("selected_ritu_detail_${ritu.id}"),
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
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (isCurrentSeason) {
                        Text(
                            text = "AUTO-DETECTED TODAY'S SEASON",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmTurmericAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${ritu.name} — ${ritu.englishName}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = DeepForestGreen
                    )
                    Text(
                        text = "${ritu.indianMonths} • ${ritu.solarCycle}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ChapterCitationBadge(chapter = ritu.sourceChapter)
            }

            // Strength & Agni Stat Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    color = SoftParchment,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ParchmentBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Spa,
                                contentDescription = null,
                                tint = DeepForestGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "BODY STRENGTH",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = ritu.strengthLevel,
                            style = MaterialTheme.typography.titleSmall,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    color = SoftParchment,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ParchmentBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocalFireDepartment,
                                contentDescription = null,
                                tint = WarmTurmericAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "DIGESTIVE FIRE (AGNI)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = ritu.agniLevel,
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmTurmericAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Classical Summary
            Text(
                text = ritu.keyRuleSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Foods to Favor
            Surface(
                color = ForestGreenContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "Foods to favor",
                            tint = SafeLeafGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Foods to Favor",
                            style = MaterialTheme.typography.titleSmall,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    ritu.foodsToFavor.forEach { food ->
                        Text(
                            text = "• $food",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Foods & Habits to Avoid
            Surface(
                color = AvoidRedContainer.copy(alpha = 0.65f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Block,
                            contentDescription = "Foods to avoid",
                            tint = AvoidRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Foods & Habits to Avoid",
                            style = MaterialTheme.typography.titleSmall,
                            color = AvoidRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    ritu.foodsToAvoid.forEach { item ->
                        Text(
                            text = "• $item",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Seasonal Lifestyle Notes
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WbSunny,
                        contentDescription = null,
                        tint = WarmTurmericAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Seasonal Lifestyle Discipline",
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepForestGreen
                    )
                }
                ritu.lifestyleTips.forEach { tip ->
                    Text(
                        text = "• $tip",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
