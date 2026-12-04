package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AshtangaKnowledgeBase
import com.example.data.DinacharyaStep
import com.example.data.DoshaWindow
import com.example.data.IndianRitu
import com.example.data.RitusandhiInfo
import com.example.data.TipCategory
import com.example.data.ViruddhaEvaluation
import com.example.data.ViruddhaItem
import com.example.data.WellnessPreferencesRepository
import com.example.data.WellnessTip
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class WellnessDestination(val route: String, val label: String) {
    TODAY("today_dashboard", "Today"),
    DINACHARYA("dinacharya_tracker", "Dinacharya"),
    WATER_MEALS("water_and_meals", "Water & Meals"),
    SEASONS("ritucharya_seasons", "Seasons"),
    LIBRARY("tip_library", "Library")
}

data class WellnessUiState(
    val isLoaded: Boolean = false,
    val currentTab: WellnessDestination = WellnessDestination.TODAY,
    val currentTimeFormatted: String = "",
    val currentDateFormatted: String = "",
    val activeDoshaWindow: DoshaWindow = AshtangaKnowledgeBase.doshaWindows[2],
    val detectedRitu: IndianRitu = AshtangaKnowledgeBase.indianSeasons[0],
    val selectedRituId: String = AshtangaKnowledgeBase.indianSeasons[0].id,
    val ritusandhiInfo: RitusandhiInfo = AshtangaKnowledgeBase.detectRitusandhi(1, 1),
    val completedStepIds: Set<String> = emptySet(),
    val isUrbanMode: Boolean = false,
    val streakDays: Int = 0,
    val mealTimerEndEpochMs: Long = 0L,
    val mealTimerRemainingSeconds: Long = 0L,
    val mealTimerUsedToday: Boolean = false,
    val mealTimerCompleted: Boolean = false,
    val oilPullingRemainingSeconds: Int = 0,
    val oilPullingRunning: Boolean = false,
    val oilPullingCompleted: Boolean = false,
    val selectedItemA: ViruddhaItem = AshtangaKnowledgeBase.viruddhaItems[0], // Milk
    val selectedItemB: ViruddhaItem = AshtangaKnowledgeBase.viruddhaItems[1], // Banana
    val viruddhaEvaluation: ViruddhaEvaluation = AshtangaKnowledgeBase.evaluateFoodPairing(
        AshtangaKnowledgeBase.viruddhaItems[0],
        AshtangaKnowledgeBase.viruddhaItems[1]
    ),
    val selectedTipCategory: TipCategory = TipCategory.ALL,
    val tipSearchQuery: String = "",
    val showOnboardingDisclaimer: Boolean = false,
    val showTourReplayDialog: Boolean = false,
    val showDisclaimerDialogManual: Boolean = false,
    val showBeginnerGuideSheet: Boolean = false,
    val starterGuideDismissed: Boolean = false,
    val viruddhaCheckedEver: Boolean = false,
    val mealsSubTab: Int = 0 // 0 = Water & Stomach, 1 = Food Pairing Checker
) {
    val dinacharyaSteps: List<DinacharyaStep>
        get() = AshtangaKnowledgeBase.dinacharyaSteps

    val selectedRitu: IndianRitu
        get() = AshtangaKnowledgeBase.indianSeasons.firstOrNull { it.id == selectedRituId }
            ?: detectedRitu

    val completedCount: Int
        get() = completedStepIds.size

    val dailyImmunityScore: Int
        get() {
            val habitPoints = completedStepIds.size * 11 // 8 * 11 = 88
            val waterDisciplineBonus = if (mealTimerUsedToday || mealTimerRemainingSeconds > 0L) 12 else 0
            return (habitPoints + waterDisciplineBonus).coerceIn(0, 100)
        }

    val filteredTips: List<WellnessTip>
        get() {
            val query = tipSearchQuery.trim().lowercase(Locale.ROOT)
            return AshtangaKnowledgeBase.wellnessTips.filter { tip ->
                val matchesCategory = selectedTipCategory == TipCategory.ALL || tip.category == selectedTipCategory
                val matchesQuery = query.isEmpty() ||
                    tip.title.lowercase(Locale.ROOT).contains(query) ||
                    tip.sanskritTerm.lowercase(Locale.ROOT).contains(query) ||
                    tip.actionRule.lowercase(Locale.ROOT).contains(query) ||
                    tip.benefit.lowercase(Locale.ROOT).contains(query) ||
                    tip.sourceChapter.lowercase(Locale.ROOT).contains(query) ||
                    tip.seasonTags.any { it.lowercase(Locale.ROOT).contains(query) }
                matchesCategory && matchesQuery
            }
        }
}

class WellnessViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WellnessPreferencesRepository(application.applicationContext)
    private val _uiState = MutableStateFlow(WellnessUiState())
    val uiState: StateFlow<WellnessUiState> = _uiState.asStateFlow()

    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
    private val dateFormat = SimpleDateFormat("EEE, dd MMM", Locale.ENGLISH)
    private val isoDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)

    private var hasInitializedRituSelection = false

    init {
        refreshClockAndSeason()
        observePersistedPreferences()
        startLiveTicker()
    }

    private fun observePersistedPreferences() {
        viewModelScope.launch {
            repository.stateFlow.collect { persisted ->
                val today = todayIsoDate()
                val yesterday = yesterdayIsoDate()
                val activeSteps = if (persisted.checklistDate == today) {
                    persisted.completedStepIds
                } else {
                    emptySet()
                }
                val effectiveStreak = if (
                    persisted.lastStreakDate == today || persisted.lastStreakDate == yesterday
                ) {
                    persisted.streakCount
                } else {
                    0
                }
                val now = System.currentTimeMillis()
                val remainingSecs = ((persisted.mealTimerEndEpochMs - now) / 1000L).coerceAtLeast(0L)

                _uiState.update { state ->
                    state.copy(
                        isLoaded = true,
                        completedStepIds = activeSteps,
                        isUrbanMode = persisted.isUrbanMode,
                        streakDays = effectiveStreak,
                        mealTimerEndEpochMs = persisted.mealTimerEndEpochMs,
                        mealTimerRemainingSeconds = remainingSecs,
                        mealTimerUsedToday = persisted.mealTimerUsedDate == today,
                        showOnboardingDisclaimer = !persisted.disclaimerAccepted,
                        starterGuideDismissed = persisted.starterGuideDismissed,
                        viruddhaCheckedEver = persisted.viruddhaCheckedEver
                    )
                }
            }
        }
    }

    private fun startLiveTicker() {
        viewModelScope.launch {
            while (true) {
                refreshClockAndSeason()
                tickTimers()
                delay(1000L)
            }
        }
    }

    private fun refreshClockAndSeason() {
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val now = cal.time

        val doshaWindow = AshtangaKnowledgeBase.currentDoshaWindow(hour)
        val detectedRitu = AshtangaKnowledgeBase.detectRitu(month, day)
        val ritusandhi = AshtangaKnowledgeBase.detectRitusandhi(month, day)

        _uiState.update { state ->
            val rituSelection = if (!hasInitializedRituSelection) {
                hasInitializedRituSelection = true
                detectedRitu.id
            } else {
                state.selectedRituId
            }
            state.copy(
                currentTimeFormatted = timeFormat.format(now),
                currentDateFormatted = dateFormat.format(now),
                activeDoshaWindow = doshaWindow,
                detectedRitu = detectedRitu,
                selectedRituId = rituSelection,
                ritusandhiInfo = ritusandhi
            )
        }
    }

    private fun tickTimers() {
        val now = System.currentTimeMillis()
        _uiState.update { state ->
            val wasMealRunning = state.mealTimerRemainingSeconds > 0L
            val mealRemaining = if (state.mealTimerEndEpochMs > now) {
                (state.mealTimerEndEpochMs - now) / 1000L
            } else {
                0L
            }
            val mealJustFinished = wasMealRunning && mealRemaining == 0L

            val wasOilRunning = state.oilPullingRunning && state.oilPullingRemainingSeconds > 0
            val nextOilRemaining = if (wasOilRunning) {
                state.oilPullingRemainingSeconds - 1
            } else {
                state.oilPullingRemainingSeconds
            }
            val oilJustFinished = wasOilRunning && nextOilRemaining == 0
            val nextOilRunning = state.oilPullingRunning && nextOilRemaining > 0

            state.copy(
                mealTimerRemainingSeconds = mealRemaining,
                mealTimerCompleted = state.mealTimerCompleted || mealJustFinished,
                oilPullingRemainingSeconds = nextOilRemaining,
                oilPullingRunning = nextOilRunning,
                oilPullingCompleted = state.oilPullingCompleted || oilJustFinished
            )
        }
    }

    fun selectTab(destination: WellnessDestination) {
        _uiState.update { it.copy(currentTab = destination) }
    }

    fun toggleDinacharyaStep(stepId: String) {
        val updated = _uiState.value.completedStepIds.toMutableSet().apply {
            if (contains(stepId)) remove(stepId) else add(stepId)
        }
        val today = todayIsoDate()
        val yesterday = yesterdayIsoDate()
        _uiState.update { it.copy(completedStepIds = updated) }
        viewModelScope.launch {
            repository.saveChecklistAndStreak(today, yesterday, updated)
        }
    }

    fun setUrbanMode(isUrban: Boolean) {
        _uiState.update { it.copy(isUrbanMode = isUrban) }
        viewModelScope.launch {
            repository.setUrbanMode(isUrban)
        }
    }

    fun startPostMealWaterTimer() {
        val sixtyMinutesMs = 60L * 60L * 1000L
        val endMs = System.currentTimeMillis() + sixtyMinutesMs
        val today = todayIsoDate()
        _uiState.update {
            it.copy(
                mealTimerEndEpochMs = endMs,
                mealTimerRemainingSeconds = 3600L,
                mealTimerUsedToday = true,
                mealTimerCompleted = false
            )
        }
        viewModelScope.launch {
            repository.setMealTimerEnd(endMs, today)
        }
    }

    fun resetPostMealWaterTimer() {
        _uiState.update {
            it.copy(
                mealTimerEndEpochMs = 0L,
                mealTimerRemainingSeconds = 0L,
                mealTimerCompleted = false
            )
        }
        viewModelScope.launch {
            repository.setMealTimerEnd(0L, todayIsoDate())
        }
    }

    fun toggleOilPullingTimer() {
        _uiState.update { state ->
            if (state.oilPullingRunning) {
                state.copy(oilPullingRunning = false)
            } else {
                val startSeconds = if (state.oilPullingRemainingSeconds > 0) {
                    state.oilPullingRemainingSeconds
                } else {
                    5 * 60 // 5-minute Gandusha session
                }
                state.copy(
                    oilPullingRemainingSeconds = startSeconds,
                    oilPullingRunning = true,
                    oilPullingCompleted = false
                )
            }
        }
    }

    fun resetOilPullingTimer() {
        _uiState.update {
            it.copy(
                oilPullingRemainingSeconds = 0,
                oilPullingRunning = false,
                oilPullingCompleted = false
            )
        }
    }

    fun selectViruddhaItemA(item: ViruddhaItem) {
        val currentB = _uiState.value.selectedItemB
        _uiState.update {
            it.copy(
                selectedItemA = item,
                viruddhaEvaluation = AshtangaKnowledgeBase.evaluateFoodPairing(item, currentB),
                viruddhaCheckedEver = true
            )
        }
        viewModelScope.launch { repository.markViruddhaChecked() }
    }

    fun selectViruddhaItemB(item: ViruddhaItem) {
        val currentA = _uiState.value.selectedItemA
        _uiState.update {
            it.copy(
                selectedItemB = item,
                viruddhaEvaluation = AshtangaKnowledgeBase.evaluateFoodPairing(currentA, item),
                viruddhaCheckedEver = true
            )
        }
        viewModelScope.launch { repository.markViruddhaChecked() }
    }

    fun applyViruddhaPreset(itemAId: String, itemBId: String) {
        val itemA = AshtangaKnowledgeBase.viruddhaItems.firstOrNull { it.id == itemAId } ?: return
        val itemB = AshtangaKnowledgeBase.viruddhaItems.firstOrNull { it.id == itemBId } ?: return
        _uiState.update {
            it.copy(
                selectedItemA = itemA,
                selectedItemB = itemB,
                viruddhaEvaluation = AshtangaKnowledgeBase.evaluateFoodPairing(itemA, itemB),
                viruddhaCheckedEver = true
            )
        }
        viewModelScope.launch { repository.markViruddhaChecked() }
    }

    fun selectMealsSubTab(index: Int) {
        _uiState.update { it.copy(mealsSubTab = index.coerceIn(0, 1)) }
    }

    fun openFoodChecker() {
        _uiState.update {
            it.copy(
                currentTab = WellnessDestination.WATER_MEALS,
                mealsSubTab = 1
            )
        }
    }

    fun openWaterTimer() {
        _uiState.update {
            it.copy(
                currentTab = WellnessDestination.WATER_MEALS,
                mealsSubTab = 0
            )
        }
    }

    fun selectRitu(rituId: String) {
        _uiState.update { it.copy(selectedRituId = rituId) }
    }

    fun selectTipCategory(category: TipCategory) {
        _uiState.update { it.copy(selectedTipCategory = category) }
    }

    fun updateTipSearchQuery(query: String) {
        _uiState.update { it.copy(tipSearchQuery = query) }
    }

    fun acceptOnboardingDisclaimer() {
        _uiState.update {
            it.copy(
                showOnboardingDisclaimer = false,
                showTourReplayDialog = false
            )
        }
        viewModelScope.launch {
            repository.acceptDisclaimer()
        }
    }

    fun openDisclaimerModal() {
        _uiState.update { it.copy(showDisclaimerDialogManual = true) }
    }

    fun dismissManualDisclaimerModal() {
        _uiState.update {
            it.copy(
                showDisclaimerDialogManual = false,
                showTourReplayDialog = false
            )
        }
    }

    fun openBeginnerGuide() {
        _uiState.update { it.copy(showBeginnerGuideSheet = true) }
    }

    fun dismissBeginnerGuide() {
        _uiState.update { it.copy(showBeginnerGuideSheet = false) }
    }

    fun replayOnboardingTour() {
        _uiState.update {
            it.copy(
                showBeginnerGuideSheet = false,
                showTourReplayDialog = true
            )
        }
    }

    fun dismissStarterGuide() {
        _uiState.update { it.copy(starterGuideDismissed = true) }
        viewModelScope.launch { repository.dismissStarterGuide() }
    }

    private fun todayIsoDate(): String = isoDateFormat.format(Date())

    private fun yesterdayIsoDate(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return isoDateFormat.format(cal.time)
    }
}
