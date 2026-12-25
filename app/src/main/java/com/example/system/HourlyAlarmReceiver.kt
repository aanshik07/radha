package com.example.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.ClockHourHelper
import com.example.data.NaamJapperDatabase
import com.example.data.PreferencesRepository
import com.example.data.SessionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HourlyAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val relevant = action == HourlyScheduler.ACTION_HOURLY_CHECKPOINT ||
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_USER_PRESENT

        if (!relevant) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferencesRepository(context).getSnapshot()
                val now = System.currentTimeMillis()
                val repo = SessionRepository(NaamJapperDatabase.getInstance(context).japSessionDao())

                // Always reschedule next clock-hour alarm on boot, time change, timezone change, or trigger
                HourlyScheduler.scheduleNextClockHour(
                    context = context,
                    startHour = prefs.startHour,
                    enabled = prefs.hourlyEnabled,
                )

                if (!prefs.hourlyEnabled) {
                    NotificationHelper.cancelPendingReminder(context)
                    return@launch
                }

                val session = repo.ensureCurrentSession(
                    nowMillis = now,
                    mantraText = prefs.mantraText,
                    hourlyEnabled = prefs.hourlyEnabled,
                    startHour = prefs.startHour,
                )

                val isScheduled = ClockHourHelper.isHourScheduled(
                    ClockHourHelper.currentHour(now),
                    prefs.startHour,
                )

                if (isScheduled && session != null && !session.isCompleted) {
                    NotificationHelper.showPendingReminder(
                        context = context,
                        mantraText = prefs.mantraText,
                        count = session.count,
                        target = session.targetCount,
                    )
                } else {
                    NotificationHelper.cancelPendingReminder(context)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
