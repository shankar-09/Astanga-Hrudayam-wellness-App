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
    val dailyHabitHistory: Map<String, Int> = emptyMap(),
    val isUrbanMode: Boolean = false,
    val streakCount: Int = 0,
    val lastStreakDate: String = "",
    val mealTimerEndEpochMs: Long = 0L,
    val mealTimerUsedDate: String = "",
    val disclaimerAccepted: Boolean = false,
    val starterGuideDismissed: Boolean = false,
    val viruddhaCheckedEver: Boolean = false,
    // Notifications
    val brahmaMuhurtaReminderEnabled: Boolean = false,
    val mealWaterAlertEnabled: Boolean = false,
    val pulseSoakReminderEnabled: Boolean = false,
    // Weekly Langhana & Overnight Pulse-Soaking Planner
    val selectedPulseName: String = "Green Gram / Moong (Mudga)",
    val pulseSoakedDate: String = "",
    val langhanaFastEndEpochMs: Long = 0L,
    val langhanaMoongDayDate: String = "",
    // 1-Minute Evening Reflection (Sadvritta & 5 Dharaniya Vegas)
    val eveningReflectionDate: String = "",
    val releasedMentalUrges: Set<String> = emptySet(),
    val eveningReflectionNote: String = ""
)

class WellnessPreferencesRepository(private val context: Context) {

    private object Keys {
        val CHECKLIST_DATE = stringPreferencesKey("checklist_date")
        val COMPLETED_STEPS = stringPreferencesKey("completed_steps_csv")
        val DAILY_HISTORY = stringPreferencesKey("daily_habit_history_csv")
        val IS_URBAN_MODE = booleanPreferencesKey("is_urban_mode")
        val STREAK_COUNT = intPreferencesKey("streak_count")
        val LAST_STREAK_DATE = stringPreferencesKey("last_streak_date")
        val MEAL_TIMER_END_MS = longPreferencesKey("meal_timer_end_ms")
        val MEAL_TIMER_USED_DATE = stringPreferencesKey("meal_timer_used_date")
        val DISCLAIMER_ACCEPTED = booleanPreferencesKey("disclaimer_accepted")
        val STARTER_GUIDE_DISMISSED = booleanPreferencesKey("starter_guide_dismissed")
        val VIRUDDHA_CHECKED_EVER = booleanPreferencesKey("viruddha_checked_ever")
        val BRAHMA_REMINDER = booleanPreferencesKey("brahma_muhurta_reminder")
        val MEAL_ALERT = booleanPreferencesKey("meal_water_alert")
        val PULSE_REMINDER = booleanPreferencesKey("pulse_soak_reminder")
        val SELECTED_PULSE = stringPreferencesKey("selected_pulse_name")
        val PULSE_SOAKED_DATE = stringPreferencesKey("pulse_soaked_date")
        val LANGHANA_FAST_END_MS = longPreferencesKey("langhana_fast_end_ms")
        val LANGHANA_MOONG_DATE = stringPreferencesKey("langhana_moong_date")
        val REFLECTION_DATE = stringPreferencesKey("evening_reflection_date")
        val RELEASED_URGES = stringPreferencesKey("released_mental_urges_csv")
        val REFLECTION_NOTE = stringPreferencesKey("evening_reflection_note")
    }

    val stateFlow: Flow<PersistedWellnessState> = context.wellnessDataStore.data.map { prefs ->
        val rawCsv = prefs[Keys.COMPLETED_STEPS].orEmpty()
        val steps = rawCsv.split(",").filter { it.isNotBlank() }.toSet()
        val history = decodeHistory(prefs[Keys.DAILY_HISTORY].orEmpty())
        val releasedUrges = prefs[Keys.RELEASED_URGES].orEmpty()
            .split(",")
            .filter { it.isNotBlank() }
            .toSet()

        PersistedWellnessState(
            checklistDate = prefs[Keys.CHECKLIST_DATE].orEmpty(),
            completedStepIds = steps,
            dailyHabitHistory = history,
            isUrbanMode = prefs[Keys.IS_URBAN_MODE] ?: false,
            streakCount = prefs[Keys.STREAK_COUNT] ?: 0,
            lastStreakDate = prefs[Keys.LAST_STREAK_DATE].orEmpty(),
            mealTimerEndEpochMs = prefs[Keys.MEAL_TIMER_END_MS] ?: 0L,
            mealTimerUsedDate = prefs[Keys.MEAL_TIMER_USED_DATE].orEmpty(),
            disclaimerAccepted = prefs[Keys.DISCLAIMER_ACCEPTED] ?: false,
            starterGuideDismissed = prefs[Keys.STARTER_GUIDE_DISMISSED] ?: false,
            viruddhaCheckedEver = prefs[Keys.VIRUDDHA_CHECKED_EVER] ?: false,
            brahmaMuhurtaReminderEnabled = prefs[Keys.BRAHMA_REMINDER] ?: false,
            mealWaterAlertEnabled = prefs[Keys.MEAL_ALERT] ?: false,
            pulseSoakReminderEnabled = prefs[Keys.PULSE_REMINDER] ?: false,
            selectedPulseName = prefs[Keys.SELECTED_PULSE] ?: "Green Gram / Moong (Mudga)",
            pulseSoakedDate = prefs[Keys.PULSE_SOAKED_DATE].orEmpty(),
            langhanaFastEndEpochMs = prefs[Keys.LANGHANA_FAST_END_MS] ?: 0L,
            langhanaMoongDayDate = prefs[Keys.LANGHANA_MOONG_DATE].orEmpty(),
            eveningReflectionDate = prefs[Keys.REFLECTION_DATE].orEmpty(),
            releasedMentalUrges = releasedUrges,
            eveningReflectionNote = prefs[Keys.REFLECTION_NOTE].orEmpty()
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

            // Keep 14-day rolling habit history for the 7-day dot strip
            val history = decodeHistory(prefs[Keys.DAILY_HISTORY].orEmpty()).toMutableMap()
            history[todayDate] = completedStepIds.size
            val trimmed = history.entries
                .sortedByDescending { it.key }
                .take(14)
                .associate { it.key to it.value }
            prefs[Keys.DAILY_HISTORY] = encodeHistory(trimmed)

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
        context.wellnessDataStore.edit { prefs -> prefs[Keys.IS_URBAN_MODE] = isUrban }
    }

    suspend fun setMealTimerEnd(endEpochMs: Long, todayDate: String) {
        context.wellnessDataStore.edit { prefs ->
            prefs[Keys.MEAL_TIMER_END_MS] = endEpochMs
            if (endEpochMs > 0L) prefs[Keys.MEAL_TIMER_USED_DATE] = todayDate
        }
    }

    suspend fun acceptDisclaimer() {
        context.wellnessDataStore.edit { prefs -> prefs[Keys.DISCLAIMER_ACCEPTED] = true }
    }

    suspend fun dismissStarterGuide() {
        context.wellnessDataStore.edit { prefs -> prefs[Keys.STARTER_GUIDE_DISMISSED] = true }
    }

    suspend fun markViruddhaChecked() {
        context.wellnessDataStore.edit { prefs -> prefs[Keys.VIRUDDHA_CHECKED_EVER] = true }
    }

    suspend fun setBrahmaMuhurtaReminder(enabled: Boolean) {
        context.wellnessDataStore.edit { prefs -> prefs[Keys.BRAHMA_REMINDER] = enabled }
    }

    suspend fun setMealWaterAlert(enabled: Boolean) {
        context.wellnessDataStore.edit { prefs -> prefs[Keys.MEAL_ALERT] = enabled }
    }

    suspend fun setPulseSoakReminder(enabled: Boolean) {
        context.wellnessDataStore.edit { prefs -> prefs[Keys.PULSE_REMINDER] = enabled }
    }

    suspend fun setSelectedPulse(pulseName: String) {
        context.wellnessDataStore.edit { prefs -> prefs[Keys.SELECTED_PULSE] = pulseName }
    }

    suspend fun setPulseSoakedDate(date: String) {
        context.wellnessDataStore.edit { prefs -> prefs[Keys.PULSE_SOAKED_DATE] = date }
    }

    suspend fun setLanghanaFastEnd(endEpochMs: Long) {
        context.wellnessDataStore.edit { prefs -> prefs[Keys.LANGHANA_FAST_END_MS] = endEpochMs }
    }

    suspend fun setLanghanaMoongDayDate(date: String) {
        context.wellnessDataStore.edit { prefs -> prefs[Keys.LANGHANA_MOONG_DATE] = date }
    }

    suspend fun saveEveningReflection(
        todayDate: String,
        releasedUrges: Set<String>,
        note: String
    ) {
        context.wellnessDataStore.edit { prefs ->
            prefs[Keys.REFLECTION_DATE] = todayDate
            prefs[Keys.RELEASED_URGES] = releasedUrges.joinToString(",")
            prefs[Keys.REFLECTION_NOTE] = note.trim()
        }
    }

    companion object {
        internal fun encodeHistory(map: Map<String, Int>): String =
            map.entries.joinToString(",") { "${it.key}:${it.value}" }

        internal fun decodeHistory(raw: String): Map<String, Int> {
            if (raw.isBlank()) return emptyMap()
            return raw.split(",").mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) {
                    val count = parts[1].toIntOrNull()
                    if (count != null) parts[0] to count else null
                } else null
            }.toMap()
        }
    }
}
