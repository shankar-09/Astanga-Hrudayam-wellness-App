package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.BeginnerGuideBottomSheet
import com.example.ui.components.InteractiveOnboardingTourDialog
import com.example.ui.components.OnboardingDisclaimerDialog
import com.example.ui.screens.DinacharyaScreen
import com.example.ui.screens.RitucharyaScreen
import com.example.ui.screens.TipLibraryScreen
import com.example.ui.screens.TodayDashboardScreen
import com.example.ui.screens.WaterAndMealsScreen
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.SoftParchment
import com.example.viewmodel.WellnessDestination
import com.example.viewmodel.WellnessUiState
import com.example.viewmodel.WellnessViewModel

@Composable
fun AshtangaWellnessApp(
    viewModel: WellnessViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = uiState.currentTab != WellnessDestination.TODAY) {
        viewModel.selectTab(WellnessDestination.TODAY)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CrispWhite)
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        if (useNavigationRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationRail(
                    containerColor = SoftParchment,
                    contentColor = DeepForestGreen
                ) {
                    WellnessDestination.entries.forEach { destination ->
                        val selected = uiState.currentTab == destination
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(destination) },
                            modifier = Modifier.testTag("nav_rail_${destination.route}"),
                            icon = {
                                Icon(
                                    imageVector = destination.icon(selected),
                                    contentDescription = destination.shortLabel()
                                )
                            },
                            label = {
                                Text(
                                    text = destination.shortLabel(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = DeepForestGreen,
                                selectedTextColor = DeepForestGreen,
                                indicatorColor = ForestGreenContainer,
                                unselectedIconColor = MutedSlate,
                                unselectedTextColor = MutedSlate
                            )
                        )
                    }
                    NavigationRailItem(
                        selected = false,
                        onClick = { viewModel.openBeginnerGuide() },
                        modifier = Modifier.testTag("nav_rail_guide"),
                        icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                                contentDescription = "Beginner's Guide"
                            )
                        },
                        label = {
                            Text(
                                text = "Guide",
                                maxLines = 1,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = NavigationRailItemDefaults.colors(
                            unselectedIconColor = DeepForestGreen,
                            unselectedTextColor = DeepForestGreen
                        )
                    )
                }
                VerticalDivider(color = ParchmentBorder)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    ActiveTabContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxSize()
                    )
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = CrispWhite,
                contentWindowInsets = WindowInsets.statusBars,
                bottomBar = {
                    Box(modifier = Modifier.background(SoftParchment)) {
                        HorizontalDivider(color = ParchmentBorder)
                        NavigationBar(
                            containerColor = SoftParchment,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            WellnessDestination.entries.forEach { destination ->
                                val selected = uiState.currentTab == destination
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(destination) },
                                    modifier = Modifier.testTag("nav_bar_${destination.route}"),
                                    icon = {
                                        Icon(
                                            imageVector = destination.icon(selected),
                                            contentDescription = destination.shortLabel()
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = destination.shortLabel(),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = DeepForestGreen,
                                        selectedTextColor = DeepForestGreen,
                                        indicatorColor = ForestGreenContainer,
                                        unselectedIconColor = MutedSlate,
                                        unselectedTextColor = MutedSlate
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                ActiveTabContent(
                    uiState = uiState,
                    viewModel = viewModel,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }

    // 3-Step Interactive Onboarding Tour (first launch or Replay Tour)
    if (uiState.isLoaded && (uiState.showOnboardingDisclaimer || uiState.showTourReplayDialog)) {
        val manualReplay = !uiState.showOnboardingDisclaimer && uiState.showTourReplayDialog
        InteractiveOnboardingTourDialog(
            isDismissible = manualReplay,
            onFinish = { viewModel.acceptOnboardingDisclaimer() },
            onDismiss = { viewModel.dismissManualDisclaimerModal() }
        )
    }

    // Direct Responsible Preventive Wellness Notice when tapping the footer
    if (uiState.showDisclaimerDialogManual) {
        OnboardingDisclaimerDialog(
            isDismissible = true,
            onAccept = { viewModel.dismissManualDisclaimerModal() },
            onDismiss = { viewModel.dismissManualDisclaimerModal() }
        )
    }

    // Plain-English Beginner's Guide & Simple Sanskrit Glossary Bottom Sheet
    if (uiState.showBeginnerGuideSheet) {
        BeginnerGuideBottomSheet(
            onDismiss = { viewModel.dismissBeginnerGuide() },
            onReplayTour = { viewModel.replayOnboardingTour() }
        )
    }
}

@Composable
private fun ActiveTabContent(
    uiState: WellnessUiState,
    viewModel: WellnessViewModel,
    modifier: Modifier = Modifier
) {
    when (uiState.currentTab) {
        WellnessDestination.TODAY -> TodayDashboardScreen(
            uiState = uiState,
            onNavigate = viewModel::selectTab,
            onOpenWaterTimer = viewModel::openWaterTimer,
            onOpenFoodChecker = viewModel::openFoodChecker,
            onOpenBeginnerGuide = viewModel::openBeginnerGuide,
            onDismissStarterGuide = viewModel::dismissStarterGuide,
            onOpenDisclaimer = viewModel::openDisclaimerModal,
            modifier = modifier
        )

        WellnessDestination.DINACHARYA -> DinacharyaScreen(
            uiState = uiState,
            onToggleStep = viewModel::toggleDinacharyaStep,
            onSelectUrbanMode = viewModel::setUrbanMode,
            onToggleOilPullingTimer = viewModel::toggleOilPullingTimer,
            onResetOilPullingTimer = viewModel::resetOilPullingTimer,
            onOpenGuide = viewModel::openBeginnerGuide,
            onOpenDisclaimer = viewModel::openDisclaimerModal,
            modifier = modifier
        )

        WellnessDestination.WATER_MEALS -> WaterAndMealsScreen(
            uiState = uiState,
            onSelectSubTab = viewModel::selectMealsSubTab,
            onStartMealTimer = viewModel::startPostMealWaterTimer,
            onResetMealTimer = viewModel::resetPostMealWaterTimer,
            onSelectViruddhaA = viewModel::selectViruddhaItemA,
            onSelectViruddhaB = viewModel::selectViruddhaItemB,
            onApplyViruddhaPreset = viewModel::applyViruddhaPreset,
            onOpenGuide = viewModel::openBeginnerGuide,
            onOpenDisclaimer = viewModel::openDisclaimerModal,
            modifier = modifier
        )

        WellnessDestination.SEASONS -> RitucharyaScreen(
            uiState = uiState,
            onSelectRitu = viewModel::selectRitu,
            onOpenGuide = viewModel::openBeginnerGuide,
            onOpenDisclaimer = viewModel::openDisclaimerModal,
            modifier = modifier
        )

        WellnessDestination.LIBRARY -> TipLibraryScreen(
            uiState = uiState,
            onSelectCategory = viewModel::selectTipCategory,
            onSearchQueryChange = viewModel::updateTipSearchQuery,
            onOpenGuide = viewModel::openBeginnerGuide,
            onOpenDisclaimer = viewModel::openDisclaimerModal,
            modifier = modifier
        )
    }
}

private fun WellnessDestination.icon(selected: Boolean): ImageVector = when (this) {
    WellnessDestination.TODAY -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    WellnessDestination.DINACHARYA -> if (selected) Icons.Filled.Checklist else Icons.Outlined.Checklist
    WellnessDestination.WATER_MEALS -> if (selected) Icons.Filled.WaterDrop else Icons.Outlined.WaterDrop
    WellnessDestination.SEASONS -> if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
    WellnessDestination.LIBRARY -> if (selected) Icons.Filled.AutoStories else Icons.Outlined.AutoStories
}

private fun WellnessDestination.shortLabel(): String = when (this) {
    WellnessDestination.TODAY -> "Today"
    WellnessDestination.DINACHARYA -> "Routine"
    WellnessDestination.WATER_MEALS -> "Meals"
    WellnessDestination.SEASONS -> "Seasons"
    WellnessDestination.LIBRARY -> "Tips"
}
