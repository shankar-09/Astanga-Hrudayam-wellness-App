package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.OnForestGreenContainer
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.SoftParchment
import com.example.ui.theme.SubtleText
import com.example.ui.theme.WarmTurmericAmber
import java.util.Locale

@Composable
fun ChapterCitationBadge(
    chapter: String,
    modifier: Modifier = Modifier,
    inverted: Boolean = false
) {
    val containerColor = if (inverted) Color.White.copy(alpha = 0.16f) else ForestGreenContainer.copy(alpha = 0.7f)
    val contentColor = if (inverted) Color.White else OnForestGreenContainer
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.AutoStories,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = chapter,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun EditorialSectionHeader(
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    onOpenGuide: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = eyebrow.uppercase(Locale.ENGLISH),
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmTurmericAmber,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = DeepForestGreen
                )
            }
            if (onOpenGuide != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    modifier = Modifier
                        .testTag("section_guide_button")
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onOpenGuide),
                    color = SoftParchment,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, ParchmentBorder)
                ) {
                    Text(
                        text = "? Guide",
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepForestGreen,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SutraCalloutCard(
    title: String,
    body: String,
    chapter: String,
    modifier: Modifier = Modifier,
    accentColor: Color = DeepForestGreen
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SoftParchment),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, ParchmentBorder)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(accentColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                ChapterCitationBadge(chapter = chapter)
            }
        }
    }
}

@Composable
fun ResponsibleWellnessFooter(
    onReadFullNotice: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("wellness_disclaimer_footer")
            .clickable(onClick = onReadFullNotice),
        colors = CardDefaults.cardColors(containerColor = SoftParchment),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, ParchmentBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.HealthAndSafety,
                    contentDescription = "Preventive wellness disclaimer",
                    tint = DeepForestGreen,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.disclaimer_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepForestGreen
                )
            }
            Text(
                text = AshtangaKnowledgeBase.DISCLAIMER_TEXT,
                style = MaterialTheme.typography.bodySmall,
                color = SubtleText
            )
            Text(
                text = "Grounded solely in Acharya Vagbhata's Ashtanga Hridayam (Sutrasthana & Uttarasthana)",
                style = MaterialTheme.typography.labelSmall,
                color = WarmTurmericAmber
            )
        }
    }
}

@Composable
fun OnboardingDisclaimerDialog(
    isDismissible: Boolean,
    onAccept: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (isDismissible) onDismiss() },
        containerColor = SoftParchment,
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(DeepForestGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Spa,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        },
        title = {
            Text(
                text = "Welcome to Ashtanga Wellness",
                style = MaterialTheme.typography.headlineSmall,
                color = DeepForestGreen
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Build daily immunity and prevent lifestyle imbalances with classical principles from Acharya Vagbhata's Ashtanga Hridayam.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ParchmentBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Responsible Preventive Wellness Notice",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmTurmericAmber
                        )
                        Text(
                            text = AshtangaKnowledgeBase.DISCLAIMER_TEXT,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAccept,
                modifier = Modifier.testTag("accept_disclaimer_button"),
                colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen)
            ) {
                Text(text = stringResource(R.string.disclaimer_accept))
            }
        },
        dismissButton = if (isDismissible) {
            {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_disclaimer_button")
                ) {
                    Text("Close", color = DeepForestGreen)
                }
            }
        } else {
            null
        }
    )
}

fun formatCountdown(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val mins = safe / 60L
    val secs = safe % 60L
    return String.format(Locale.ENGLISH, "%02d:%02d", mins, secs)
}
