package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

class WellnessNotificationScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun schedulePostMealWaterReminder(triggerAtMillis: Long) {
        WellnessReminderReceiver.ensureChannel(context)
        val pendingIntent = buildPendingIntent(
            id = ID_POST_MEAL_WATER,
            title = "60 Minutes Complete — Safe to Drink Water",
            message = "Your post-meal digestive window is complete. You can now drink a full glass of lukewarm water (Sutrasthana Ch. 5)."
        )
        alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
    }

    fun cancelPostMealWaterReminder() {
        val pendingIntent = buildPendingIntent(ID_POST_MEAL_WATER, "", "")
        alarmManager.cancel(pendingIntent)
    }

    fun scheduleBrahmaMuhurtaReminder(enabled: Boolean) {
        val pendingIntent = buildPendingIntent(
            id = ID_BRAHMA_MUHURTA,
            title = "Brahma Muhurta — Calm Morning Awakening",
            message = "Rise 45–90 minutes before sunrise while the air is calm and cool for mental clarity (Sutrasthana Ch. 2)."
        )
        if (!enabled) {
            alarmManager.cancel(pendingIntent)
            return
        }
        WellnessReminderReceiver.ensureChannel(context)
        val nextTrigger = nextDailyTriggerMillis(hour = 5, minute = 15)
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            nextTrigger,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun schedulePulseSoakReminder(enabled: Boolean, pulseName: String) {
        val pendingIntent = buildPendingIntent(
            id = ID_PULSE_SOAK,
            title = "Soak $pulseName Tonight",
            message = "Soak whole $pulseName overnight (8–12 hours) and rinse well tomorrow for light, gas-free digestion (Sutrasthana Ch. 6)."
        )
        if (!enabled) {
            alarmManager.cancel(pendingIntent)
            return
        }
        WellnessReminderReceiver.ensureChannel(context)
        val nextTrigger = nextDailyTriggerMillis(hour = 21, minute = 0)
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            nextTrigger,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    private fun nextDailyTriggerMillis(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(now)) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return target.timeInMillis
    }

    private fun buildPendingIntent(id: Int, title: String, message: String): PendingIntent {
        val intent = Intent(context, WellnessReminderReceiver::class.java).apply {
            putExtra(WellnessReminderReceiver.EXTRA_NOTIFICATION_ID, id)
            putExtra(WellnessReminderReceiver.EXTRA_TITLE, title)
            putExtra(WellnessReminderReceiver.EXTRA_MESSAGE, message)
        }
        return PendingIntent.getBroadcast(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        private const val ID_POST_MEAL_WATER = 1001
        private const val ID_BRAHMA_MUHURTA = 1002
        private const val ID_PULSE_SOAK = 1003
    }
}
