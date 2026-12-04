package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AshtangaKnowledgeBase
import com.example.data.PairingVerdict
import com.example.data.ViruddhaEvaluation
import com.example.data.ViruddhaItem
import com.example.ui.theme.AvoidRed
import com.example.ui.theme.AvoidRedContainer
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.SafeLeafContainer
import com.example.ui.theme.SafeLeafGreen
import com.example.ui.theme.SoftParchment
import com.example.ui.theme.WarmTurmericAmber
import java.util.Locale

@Composable
fun ViruddhaCheckerCard(
    selectedA: ViruddhaItem,
    selectedB: ViruddhaItem,
    evaluation: ViruddhaEvaluation,
    onSelectA: (ViruddhaItem) -> Unit,
    onSelectB: (ViruddhaItem) -> Unit,
    onApplyPreset: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var pickingSlot by remember { mutableStateOf<Int?>(null) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("viruddha_checker_card"),
        colors = CardDefaults.cardColors(containerColor = SoftParchment),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, ParchmentBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "SECTIONS 2 & 3 • SUTRASTHANA CH. 5 & CH. 7",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmTurmericAmber,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Viruddha Ahara & Liquid Checker",
                    style = MaterialTheme.typography.headlineSmall,
                    color = DeepForestGreen
                )
                Text(
                    text = "Select or search two foods/liquids to check Vagbhata's compatibility verdict, classical reason, and wholesome alternative.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Quick Preset Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Quick Checks",
                    style = MaterialTheme.typography.labelMedium,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AshtangaKnowledgeBase.viruddhaPresets.forEach { preset ->
                        val isActive = (selectedA.id == preset.itemAId && selectedB.id == preset.itemBId) ||
                            (selectedA.id == preset.itemBId && selectedB.id == preset.itemAId)
                        FilterChip(
                            selected = isActive,
                            onClick = { onApplyPreset(preset.itemAId, preset.itemBId) },
                            modifier = Modifier.testTag("preset_${preset.itemAId}_${preset.itemBId}"),
                            label = {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (preset.isAvoid) AvoidRed else DeepForestGreen,
                                selectedLabelColor = Color.White,
                                containerColor = Color.White
                            )
                        )
                    }
                }
            }

            // Dual Food/Liquid Selectors
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IngredientSelectorButton(
                    caption = "Item 1",
                    value = selectedA.label,
                    testTag = "viruddha_picker_a",
                    onClick = { pickingSlot = 1 },
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "+",
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmTurmericAmber,
                    fontWeight = FontWeight.Bold
                )
                IngredientSelectorButton(
                    caption = "Item 2",
                    value = selectedB.label,
                    testTag = "viruddha_picker_b",
                    onClick = { pickingSlot = 2 },
                    modifier = Modifier.weight(1f)
                )
            }

            // Instant Verdict Banner
            val (verdictBg, verdictFg, verdictBadge, verdictIcon) = when (evaluation.verdict) {
                PairingVerdict.AVOID -> Quad(
                    AvoidRedContainer,
                    AvoidRed,
                    "AVOID",
                    Icons.Outlined.WarningAmber
                )
                PairingVerdict.WHOLESOME -> Quad(
                    SafeLeafContainer,
                    SafeLeafGreen,
                    "SAFE • WHOLESOME",
                    Icons.Outlined.Verified
                )
                PairingVerdict.SAFE -> Quad(
                    SafeLeafContainer.copy(alpha = 0.7f),
                    DeepForestGreen,
                    "SAFE",
                    Icons.Outlined.CheckCircle
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("viruddha_verdict_card"),
                color = Color.White,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.5.dp, verdictFg.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            color = verdictBg,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = verdictIcon,
                                    contentDescription = verdictBadge,
                                    tint = verdictFg,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = verdictBadge,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = verdictFg,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        ChapterCitationBadge(chapter = evaluation.sourceChapter)
                    }

                    Text(
                        text = evaluation.headline,
                        style = MaterialTheme.typography.titleMedium,
                        color = verdictFg,
                        fontWeight = FontWeight.Bold
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "CLASSICAL REASON",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmTurmericAmber,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = evaluation.classicalReason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Surface(
                        color = SoftParchment,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "WHOLESOME ALTERNATIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepForestGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = evaluation.wholesomeAlternative,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DeepForestGreen
                            )
                        }
                    }
                }
            }
        }
    }

    if (pickingSlot != null) {
        IngredientSearchDialog(
            title = if (pickingSlot == 1) "Select First Food or Liquid" else "Select Second Food or Liquid",
            items = AshtangaKnowledgeBase.viruddhaItems,
            onSelect = { item ->
                if (pickingSlot == 1) onSelectA(item) else onSelectB(item)
                pickingSlot = null
            },
            onDismiss = { pickingSlot = null }
        )
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun IngredientSelectorButton(
    caption: String,
    value: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .testTag(testTag)
            .clickable(onClick = onClick),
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = caption.uppercase(Locale.ENGLISH),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepForestGreen,
                    maxLines = 2
                )
            }
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = "Choose $caption",
                tint = DeepForestGreen,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun IngredientSearchDialog(
    title: String,
    items: List<ViruddhaItem>,
    onSelect: (ViruddhaItem) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, items) {
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) items
        else items.filter {
            it.label.lowercase(Locale.ROOT).contains(q) || it.group.lowercase(Locale.ROOT).contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SoftParchment,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = DeepForestGreen
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("viruddha_search_input"),
                    placeholder = { Text("Search milk, honey, curd, fish...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search foods"
                        )
                    },
                    singleLine = true
                )
                LazyColumn(
                    modifier = Modifier.heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(item) },
                            color = Color.White,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ParchmentBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.group,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmTurmericAmber
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = DeepForestGreen)
            }
        }
    )
}
