package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.NaturalUrge
import com.example.data.TipCategory
import com.example.data.WellnessTip
import com.example.ui.components.ChapterCitationBadge
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.ResponsibleWellnessFooter
import com.example.ui.components.SimpleHelperStrip
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.SoftParchment
import com.example.ui.theme.TimerMonoFontFamily
import com.example.ui.theme.TurmericAmberContainer
import com.example.ui.theme.WarmTurmericAmber
import com.example.viewmodel.WellnessUiState
import java.util.Locale

@Composable
fun TipLibraryScreen(
    uiState: WellnessUiState,
    onSelectCategory: (TipCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenGuide: () -> Unit,
    onOpenDisclaimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val showAll13Urges = uiState.selectedTipCategory == TipCategory.THIRTEEN_URGES
    val queryLower = uiState.tipSearchQuery.trim().lowercase(Locale.ROOT)
    val filteredUrges = if (queryLower.isEmpty()) {
        AshtangaKnowledgeBase.thirteenNaturalUrges
    } else {
        AshtangaKnowledgeBase.thirteenNaturalUrges.filter { urge ->
            urge.englishName.lowercase(Locale.ROOT).contains(queryLower) ||
                urge.sanskritName.lowercase(Locale.ROOT).contains(queryLower) ||
                urge.classicalConsequence.lowercase(Locale.ROOT).contains(queryLower) ||
                urge.preventiveTip.lowercase(Locale.ROOT).contains(queryLower)
        }
    }
    val showUrgesFromGlobalSearch =
        uiState.selectedTipCategory == TipCategory.ALL && queryLower.isNotEmpty() && filteredUrges.isNotEmpty()

    LazyColumn(
        modifier = modifier.testTag("tip_library_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "Preventive Wisdom • Sutrasthana & Uttarasthana",
                title = "Preventive Tip Library",
                subtitle = "Browse practical habits by topic, or search any food, symptom, or natural urge.",
                onOpenGuide = onOpenGuide
            )
        }

        item {
            SimpleHelperStrip(
                message = "Pick a topic chip below (like '13 Urges Never to Suppress' or 'Rasayana Immunity') to browse focused tips."
            )
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = uiState.tipSearchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tip_library_search_input"),
                placeholder = { Text(stringResource(R.string.search_tips_hint)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search tips",
                        tint = DeepForestGreen
                    )
                },
                trailingIcon = if (uiState.tipSearchQuery.isNotEmpty()) {
                    {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.testTag("clear_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Clear,
                                contentDescription = "Clear search",
                                tint = DeepForestGreen
                            )
                        }
                    }
                } else {
                    null
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SoftParchment,
                    unfocusedContainerColor = SoftParchment,
                    focusedBorderColor = DeepForestGreen,
                    unfocusedBorderColor = ParchmentBorder
                )
            )
        }

        // Dedicated Category Filter Tabs (exact 5 tabs from prompt + All)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TipCategory.entries.forEach { category ->
                    val isSelected = uiState.selectedTipCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectCategory(category) },
                        modifier = Modifier.testTag("tip_filter_${category.name.lowercase(Locale.ROOT)}"),
                        label = {
                            Text(
                                text = category.tabLabel,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepForestGreen,
                            selectedLabelColor = Color.White,
                            containerColor = SoftParchment,
                            labelColor = DeepForestGreen
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = ParchmentBorder,
                            selectedBorderColor = DeepForestGreen
                        )
                    )
                }
            }
        }

        // Dedicated Complete 13 Natural Urges & 5 Dharaniya Vegas view when that tab is active
        if (showAll13Urges) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DeepForestGreen),
                    shape = MaterialTheme.shapes.large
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
                                text = "ROGANUTPADANIYA",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFBBF24),
                                fontWeight = FontWeight.Bold
                            )
                            ChapterCitationBadge(
                                chapter = "Sutrasthana Ch. 4",
                                inverted = true
                            )
                        }
                        Text(
                            text = "13 Natural Urges Never to Suppress",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Vagbhata states that nearly all chronic internal imbalances begin with Vegadharana — repeatedly forcing back the body's 13 natural exit impulses (Adharaniya Vegas).",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            items(filteredUrges, key = { "urge_${it.number}" }) { urge ->
                NaturalUrgeCard(urge = urge)
            }

            // 5 Dharaniya Vegas (Mental Urges You SHOULD Control)
            item {
                MentalUrgesCard()
            }
        } else if (showUrgesFromGlobalSearch) {
            items(filteredUrges, key = { "search_urge_${it.number}" }) { urge ->
                NaturalUrgeCard(urge = urge)
            }
        }

        // Structured JSON-Schema Tip Cards
        if (uiState.filteredTips.isEmpty() && !showUrgesFromGlobalSearch && (!showAll13Urges || filteredUrges.isEmpty())) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SoftParchment),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, ParchmentBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Spa,
                            contentDescription = null,
                            tint = WarmTurmericAmber,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "No matching tips found",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepForestGreen
                        )
                        Text(
                            text = "Try searching for Moong, Amalaki, Triphala, Honey, Ghee, Sleep, or Fasting.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(uiState.filteredTips, key = { it.tipId }) { tip ->
                WellnessTipCard(tip = tip)
            }
        }

        item {
            ResponsibleWellnessFooter(onReadFullNotice = onOpenDisclaimer)
        }
    }
}

@Composable
private fun WellnessTipCard(tip: WellnessTip) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tip_card_${tip.tipId}"),
        colors = CardDefaults.cardColors(containerColor = SoftParchment),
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
                Text(
                    text = tip.sanskritTerm,
                    style = MaterialTheme.typography.labelLarge,
                    color = WarmTurmericAmber,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                ChapterCitationBadge(chapter = tip.sourceChapter)
            }

            Text(
                text = tip.title,
                style = MaterialTheme.typography.titleLarge,
                color = DeepForestGreen
            )

            Surface(
                color = Color.White,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ParchmentBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "ACTION RULE",
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tip.actionRule,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Text(
                text = "Benefit: ${tip.benefit}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Season Tags + Tip ID Metadata Strip (from Section 8 JSON Schema)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    tip.seasonTags.take(3).forEach { season ->
                        Surface(
                            color = TurmericAmberContainer.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = if (season == "All") "All Seasons" else season,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmTurmericAmber,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Text(
                    text = tip.tipId,
                    fontFamily = TimerMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun NaturalUrgeCard(urge: NaturalUrge) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("natural_urge_card_${urge.number}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, ParchmentBorder)
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(DeepForestGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${urge.number}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column {
                        Text(
                            text = urge.englishName,
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = urge.sanskritName,
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmTurmericAmber
                        )
                    }
                }
                ChapterCitationBadge(chapter = "Sutrasthana Ch. 4")
            }

            Text(
                text = "If suppressed: ${urge.classicalConsequence}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                color = ForestGreenContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "Preventive Tip: ${urge.preventiveTip}",
                    style = MaterialTheme.typography.bodySmall,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun MentalUrgesCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dharaniya_vegas_card"),
        colors = CardDefaults.cardColors(containerColor = SoftParchment),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, WarmTurmericAmber.copy(alpha = 0.45f))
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
                        imageVector = Icons.Outlined.Psychology,
                        contentDescription = "Mental urges to control",
                        tint = WarmTurmericAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "The 5 Dharaniya Vegas",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
                ChapterCitationBadge(chapter = "Sutrasthana Ch. 4")
            }

            Text(
                text = "While physical urges must flow naturally, Vagbhata instructs us to consciously restrain five destructive mental waves through a 1-minute evening mindfulness reflection:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AshtangaKnowledgeBase.fiveDharaniyaVegas.forEach { mentalUrge ->
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ParchmentBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = mentalUrge.sanskritName,
                                style = MaterialTheme.typography.labelLarge,
                                color = WarmTurmericAmber,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = mentalUrge.meaning,
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepForestGreen
                            )
                        }
                    }
                }
            }
        }
    }
}
