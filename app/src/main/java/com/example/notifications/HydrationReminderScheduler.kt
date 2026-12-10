package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.domain.DailyPrayerSchedule
import com.example.domain.HydrationAndPlanEngine
import java.util.Calendar
import java.util.TimeZone

object HydrationReminderScheduler {

    private const val REQUEST_CODE_BASE = 7100

    fun scheduleForSchedule(
        context: Context,
        schedule: DailyPrayerSchedule,
        targetWaterMl: Int,
        fastingActive: Boolean,
        enabled: Boolean
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelAll(context, alarmManager)
        if (!enabled) return

        val slots = HydrationAndPlanEngine.buildHydrationSchedule(targetWaterMl, fastingActive, schedule)
        val now = Calendar.getInstance()
        val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

        slots.forEachIndexed { index, slot ->
            val slotMinutes = parseTimeToMinutes(slot.timeLabel) ?: return@forEachIndexed
            val triggerCal = Calendar.getInstance(TimeZone.getDefault()).apply {
                set(Calendar.HOUR_OF_DAY, slotMinutes / 60)
                set(Calendar.MINUTE, slotMinutes % 60)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (slotMinutes <= nowMinutes) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            val prefix = if (fastingActive) "Mode Puasa • " else "Jadwal Hidrasi • "
            val title = "$prefix${slot.title} (${slot.timeLabel})"
            val body = "Target ${slot.targetMl} ml — ${slot.guidance}"

            val intent = Intent(context, HydrationReminderReceiver::class.java).apply {
                putExtra(HydrationReminderReceiver.EXTRA_TITLE, title)
                putExtra(HydrationReminderReceiver.EXTRA_MESSAGE, body)
                putExtra(HydrationReminderReceiver.EXTRA_NOTIF_ID, REQUEST_CODE_BASE + index)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_BASE + index,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerCal.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    triggerCal.timeInMillis,
                    pendingIntent
                )
            }
        }
    }

    private fun cancelAll(context: Context, alarmManager: AlarmManager) {
        for (i in 0 until 8) {
            val intent = Intent(context, HydrationReminderReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_BASE + i,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) {
                alarmManager.cancel(pi)
            }
        }
    }

    private fun parseTimeToMinutes(hhmm: String): Int? {
        val parts = hhmm.split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        return h * 60 + m
    }
}
