package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.wellnessDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ashtanga_wellness_prefs"
)

data class PersistedWellnessState(
    val checklistDate: String = "",
    val completedStepIds: Set<String> = emptySet(),
    val isUrbanMode: Boolean = false,
    val streakCount: Int = 0,
    val lastStreakDate: String = "",
    val mealTimerEndEpochMs: Long = 0L,
    val mealTimerUsedDate: String = "",
    val disclaimerAccepted: Boolean = false,
    val starterGuideDismissed: Boolean = false,
    val viruddhaCheckedEver: Boolean = false
)

class WellnessPreferencesRepository(private val context: Context) {

    private object Keys {
        val CHECKLIST_DATE = stringPreferencesKey("checklist_date")
        val COMPLETED_STEPS = stringPreferencesKey("completed_steps_csv")
        val IS_URBAN_MODE = booleanPreferencesKey("is_urban_mode")
        val STREAK_COUNT = intPreferencesKey("streak_count")
        val LAST_STREAK_DATE = stringPreferencesKey("last_streak_date")
        val MEAL_TIMER_END_MS = longPreferencesKey("meal_timer_end_ms")
        val MEAL_TIMER_USED_DATE = stringPreferencesKey("meal_timer_used_date")
        val DISCLAIMER_ACCEPTED = booleanPreferencesKey("disclaimer_accepted")
        val STARTER_GUIDE_DISMISSED = booleanPreferencesKey("starter_guide_dismissed")
        val VIRUDDHA_CHECKED_EVER = booleanPreferencesKey("viruddha_checked_ever")
    }

    val stateFlow: Flow<PersistedWellnessState> = context.wellnessDataStore.data.map { prefs ->
        val rawCsv = prefs[Keys.COMPLETED_STEPS].orEmpty()
        val steps = rawCsv.split(",").filter { it.isNotBlank() }.toSet()
        PersistedWellnessState(
            checklistDate = prefs[Keys.CHECKLIST_DATE].orEmpty(),
            completedStepIds = steps,
            isUrbanMode = prefs[Keys.IS_URBAN_MODE] ?: false,
            streakCount = prefs[Keys.STREAK_COUNT] ?: 0,
            lastStreakDate = prefs[Keys.LAST_STREAK_DATE].orEmpty(),
            mealTimerEndEpochMs = prefs[Keys.MEAL_TIMER_END_MS] ?: 0L,
            mealTimerUsedDate = prefs[Keys.MEAL_TIMER_USED_DATE].orEmpty(),
            disclaimerAccepted = prefs[Keys.DISCLAIMER_ACCEPTED] ?: false,
            starterGuideDismissed = prefs[Keys.STARTER_GUIDE_DISMISSED] ?: false,
            viruddhaCheckedEver = prefs[Keys.VIRUDDHA_CHECKED_EVER] ?: false
        )
    }

    suspend fun saveChecklistAndStreak(
        todayDate: String,
        yesterdayDate: String,
        completedStepIds: Set<String>
    ) {
        context.wellnessDataStore.edit { prefs ->
            prefs[Keys.CHECKLIST_DATE] = todayDate
            prefs[Keys.COMPLETED_STEPS] = completedStepIds.joinToString(",")

            val currentStreak = prefs[Keys.STREAK_COUNT] ?: 0
            val lastDate = prefs[Keys.LAST_STREAK_DATE].orEmpty()

            if (completedStepIds.isNotEmpty()) {
                when (lastDate) {
                    todayDate -> {
                        if (currentStreak == 0) prefs[Keys.STREAK_COUNT] = 1
                    }
                    yesterdayDate -> {
                        prefs[Keys.STREAK_COUNT] = currentStreak + 1
                        prefs[Keys.LAST_STREAK_DATE] = todayDate
                    }
                    else -> {
                        prefs[Keys.STREAK_COUNT] = 1
                        prefs[Keys.LAST_STREAK_DATE] = todayDate
                    }
                }
            }
        }
    }

    suspend fun setUrbanMode(isUrban: Boolean) {
        context.wellnessDataStore.edit { prefs ->
            prefs[Keys.IS_URBAN_MODE] = isUrban
        }
    }

    suspend fun setMealTimerEnd(endEpochMs: Long, todayDate: String) {
        context.wellnessDataStore.edit { prefs ->
            prefs[Keys.MEAL_TIMER_END_MS] = endEpochMs
            if (endEpochMs > 0L) {
                prefs[Keys.MEAL_TIMER_USED_DATE] = todayDate
            }
        }
    }

    suspend fun acceptDisclaimer() {
        context.wellnessDataStore.edit { prefs ->
            prefs[Keys.DISCLAIMER_ACCEPTED] = true
        }
    }

    suspend fun dismissStarterGuide() {
        context.wellnessDataStore.edit { prefs ->
            prefs[Keys.STARTER_GUIDE_DISMISSED] = true
        }
    }

    suspend fun markViruddhaChecked() {
        context.wellnessDataStore.edit { prefs ->
            prefs[Keys.VIRUDDHA_CHECKED_EVER] = true
        }
    }
}
