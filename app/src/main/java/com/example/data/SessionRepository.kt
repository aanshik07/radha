package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Calendar
import java.util.Locale

data class DayProgressStat(
    val dateKey: String,
    val dayLabel: String,
    val completedSessions: Int,
    val totalReps: Int,
    val missedSessions: Int,
)

data class SadhanaStats(
    val totalRepetitions: Int = 0,
    val totalCompletedSessions: Int = 0,
    val todayCompletedSessions: Int = 0,
    val todayTotalSessions: Int = 0,
    val todayRepetitions: Int = 0,
    val dailyStreak: Int = 0,
    val missedSessions: Int = 0,
    val completionRate: Float = 0f,
    val weeklyDays: List<DayProgressStat> = emptyList(),
    val monthlyDays: List<DayProgressStat> = emptyList(),
    val monthlyTotalReps: Int = 0,
    val monthlyCompletedSessions: Int = 0,
)

object ClockHourHelper {
    const val TARGET_JAP = 108

    fun formatDateKey(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun currentHour(millis: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return cal.get(Calendar.HOUR_OF_DAY)
    }

    fun sessionKey(dateKey: String, hourOfDay: Int): String =
        String.format(Locale.US, "%s_%02d", dateKey, hourOfDay)

    fun sessionKeyFor(millis: Long): String =
        sessionKey(formatDateKey(millis), currentHour(millis))

    fun startOfCurrentHourMillis(millis: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun nextClockHourMillis(millis: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = startOfCurrentHourMillis(millis)
            add(Calendar.HOUR_OF_DAY, 1)
        }.timeInMillis
    }

    fun isHourScheduled(hourOfDay: Int, startHour: Int): Boolean {
        return if (startHour <= 0) true else hourOfDay >= startHour
    }

    fun formatHourLabel(hourOfDay: Int): String {
        val normalized = ((hourOfDay % 24) + 24) % 24
        val period = if (normalized < 12) "AM" else "PM"
        val display12 = when {
            normalized == 0 -> 12
            normalized > 12 -> normalized - 12
            else -> normalized
        }
        return "$display12:00 $period"
    }

    fun formatHourWindow(hourOfDay: Int): String {
        return "${formatHourLabel(hourOfDay)} – ${formatHourLabel(hourOfDay + 1)}"
    }

    fun nextScheduledHourMillis(nowMillis: Long, startHour: Int): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = startOfCurrentHourMillis(nowMillis)
            add(Calendar.HOUR_OF_DAY, 1)
        }
        if (startHour > 0) {
            repeat(24) {
                if (isHourScheduled(cal.get(Calendar.HOUR_OF_DAY), startHour)) {
                    return cal.timeInMillis
                }
                cal.add(Calendar.HOUR_OF_DAY, 1)
            }
        }
        return cal.timeInMillis
    }

    fun shortWeekdayLabel(dateMillis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = dateMillis }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "M"
            Calendar.TUESDAY -> "T"
            Calendar.WEDNESDAY -> "W"
            Calendar.THURSDAY -> "T"
            Calendar.FRIDAY -> "F"
            Calendar.SATURDAY -> "S"
            else -> "S"
        }
    }

    fun computeStats(sessions: List<JapSessionEntity>, nowMillis: Long): SadhanaStats {
        val todayKey = formatDateKey(nowMillis)
        val totalReps = sessions.sumOf { it.count }
        val completedSessions = sessions.count { it.status == SessionStatus.COMPLETED }
        val missedSessions = sessions.count { it.status == SessionStatus.MISSED }

        val todayList = sessions.filter { it.dateKey == todayKey }
        val todayCompleted = todayList.count { it.status == SessionStatus.COMPLETED }
        val todayReps = todayList.sumOf { it.count }

        val settledCount = completedSessions + missedSessions
        val rate = if (settledCount > 0) completedSessions.toFloat() / settledCount.toFloat() else 0f

        val byDate = sessions.groupBy { it.dateKey }
        val completedDates = byDate
            .filterValues { list -> list.any { it.status == SessionStatus.COMPLETED } }
            .keys

        var streak = 0
        val streakCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        // Start from today if completed; otherwise allow yesterday to keep an active streak alive.
        if (!completedDates.contains(formatDateKey(streakCal.timeInMillis))) {
            streakCal.add(Calendar.DAY_OF_YEAR, -1)
        }
        while (completedDates.contains(formatDateKey(streakCal.timeInMillis))) {
            streak += 1
            streakCal.add(Calendar.DAY_OF_YEAR, -1)
        }

        val weeklyDays = (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, -offset)
            }
            val key = formatDateKey(cal.timeInMillis)
            val list = byDate[key].orEmpty()
            DayProgressStat(
                dateKey = key,
                dayLabel = shortWeekdayLabel(cal.timeInMillis),
                completedSessions = list.count { it.status == SessionStatus.COMPLETED },
                totalReps = list.sumOf { it.count },
                missedSessions = list.count { it.status == SessionStatus.MISSED },
            )
        }

        val monthlyDays = (29 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, -offset)
            }
            val key = formatDateKey(cal.timeInMillis)
            val list = byDate[key].orEmpty()
            DayProgressStat(
                dateKey = key,
                dayLabel = cal.get(Calendar.DAY_OF_MONTH).toString(),
                completedSessions = list.count { it.status == SessionStatus.COMPLETED },
                totalReps = list.sumOf { it.count },
                missedSessions = list.count { it.status == SessionStatus.MISSED },
            )
        }

        return SadhanaStats(
            totalRepetitions = totalReps,
            totalCompletedSessions = completedSessions,
            todayCompletedSessions = todayCompleted,
            todayTotalSessions = todayList.size,
            todayRepetitions = todayReps,
            dailyStreak = streak,
            missedSessions = missedSessions,
            completionRate = rate,
            weeklyDays = weeklyDays,
            monthlyDays = monthlyDays,
            monthlyTotalReps = monthlyDays.sumOf { it.totalReps },
            monthlyCompletedSessions = monthlyDays.sumOf { it.completedSessions },
        )
    }
}

class SessionRepository(private val dao: JapSessionDao) {
    private val mutationMutex = Mutex()

    val allSessions: Flow<List<JapSessionEntity>> = dao.observeAllSessions()

    fun observeSession(sessionKey: String): Flow<JapSessionEntity?> =
        dao.observeSessionByKey(sessionKey)

    suspend fun ensureCurrentSession(
        nowMillis: Long,
        mantraText: String,
        hourlyEnabled: Boolean,
        startHour: Int,
    ): JapSessionEntity? = mutationMutex.withLock {
        val todayKey = ClockHourHelper.formatDateKey(nowMillis)
        val hour = ClockHourHelper.currentHour(nowMillis)
        dao.markEarlierPendingAsMissed(todayKey = todayKey, currentHour = hour, nowMillis = nowMillis)

        if (!hourlyEnabled || !ClockHourHelper.isHourScheduled(hour, startHour)) {
            return@withLock dao.getSessionByKey(ClockHourHelper.sessionKey(todayKey, hour))
        }

        val key = ClockHourHelper.sessionKey(todayKey, hour)
        val existing = dao.getSessionByKey(key)
        if (existing != null) return@withLock existing

        val fresh = JapSessionEntity(
            sessionKey = key,
            dateKey = todayKey,
            hourOfDay = hour,
            targetCount = ClockHourHelper.TARGET_JAP,
            count = 0,
            status = SessionStatus.PENDING,
            startTimeMillis = ClockHourHelper.startOfCurrentHourMillis(nowMillis),
            completedTimeMillis = null,
            lastUpdatedMillis = nowMillis,
            mantraText = mantraText,
        )
        dao.insertIgnore(fresh)
        return@withLock dao.getSessionByKey(key) ?: fresh
    }

    suspend fun recordTap(nowMillis: Long, mantraText: String): JapSessionEntity = mutationMutex.withLock {
        val todayKey = ClockHourHelper.formatDateKey(nowMillis)
        val hour = ClockHourHelper.currentHour(nowMillis)
        val key = ClockHourHelper.sessionKey(todayKey, hour)

        val current = dao.getSessionByKey(key) ?: run {
            val fresh = JapSessionEntity(
                sessionKey = key,
                dateKey = todayKey,
                hourOfDay = hour,
                targetCount = ClockHourHelper.TARGET_JAP,
                count = 0,
                status = SessionStatus.PENDING,
                startTimeMillis = ClockHourHelper.startOfCurrentHourMillis(nowMillis),
                completedTimeMillis = null,
                lastUpdatedMillis = nowMillis,
                mantraText = mantraText,
            )
            dao.insertIgnore(fresh)
            dao.getSessionByKey(key) ?: fresh
        }

        if (current.count >= current.targetCount) return@withLock current

        val nextCount = (current.count + 1).coerceAtMost(current.targetCount)
        val justCompleted = nextCount >= current.targetCount
        val updated = current.copy(
            count = nextCount,
            status = if (justCompleted) SessionStatus.COMPLETED else SessionStatus.PENDING,
            completedTimeMillis = if (justCompleted) nowMillis else current.completedTimeMillis,
            lastUpdatedMillis = nowMillis,
            mantraText = mantraText,
        )
        dao.update(updated)
        return@withLock updated
    }

    suspend fun undoLastTap(nowMillis: Long): JapSessionEntity? = mutationMutex.withLock {
        val key = ClockHourHelper.sessionKeyFor(nowMillis)
        val current = dao.getSessionByKey(key) ?: return@withLock null
        if (current.count <= 0) return@withLock current

        val nextCount = (current.count - 1).coerceAtLeast(0)
        val updated = current.copy(
            count = nextCount,
            status = if (nextCount >= current.targetCount) SessionStatus.COMPLETED else SessionStatus.PENDING,
            completedTimeMillis = if (nextCount >= current.targetCount) current.completedTimeMillis else null,
            lastUpdatedMillis = nowMillis,
        )
        dao.update(updated)
        return@withLock updated
    }

    suspend fun getCurrentSessionOnce(nowMillis: Long): JapSessionEntity? {
        return dao.getSessionByKey(ClockHourHelper.sessionKeyFor(nowMillis))
    }
}
