package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ClockHourHelper
import com.example.data.NaamJapperDatabase
import com.example.data.SessionRepository
import com.example.data.SessionStatus
import com.example.data.UserPreferences
import com.example.system.LockTaskHelper
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: NaamJapperDatabase
    private lateinit var repo: SessionRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, NaamJapperDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = SessionRepository(db.japSessionDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun appName_isNaamJapper() {
        assertEquals("NaamJapper", context.getString(R.string.app_name))
    }

    @Test
    fun nextClockHour_alignsToActualHourNotCompletionTime() {
        val completedAt620 = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 25, 6, 20, 45)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val nextMillis = ClockHourHelper.nextScheduledHourMillis(completedAt620, startHour = 0)
        val nextCal = Calendar.getInstance().apply { timeInMillis = nextMillis }

        assertEquals(7, nextCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, nextCal.get(Calendar.MINUTE))
        assertEquals(0, nextCal.get(Calendar.SECOND))
    }

    @Test
    fun sessionCounter_countsUpTo108_preventsOvershoot_andSupportsUndo() = runBlocking {
        val at6am = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 25, 6, 5, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val s1 = repo.ensureCurrentSession(at6am, "Radhe Radhe", hourlyEnabled = true, startHour = 0)
        assertNotNull(s1)
        assertEquals(0, s1?.count)
        assertEquals(SessionStatus.PENDING, s1?.status)

        // Ensure no duplicate created if called repeatedly
        val sDuplicate = repo.ensureCurrentSession(at6am + 60_000L, "Radhe Radhe", hourlyEnabled = true, startHour = 0)
        assertEquals(s1?.sessionKey, sDuplicate?.sessionKey)

        // Count to 108
        repeat(108) {
            repo.recordTap(at6am + it * 500L, "Radhe Radhe")
        }
        val completed = repo.getCurrentSessionOnce(at6am)
        assertNotNull(completed)
        assertEquals(108, completed?.count)
        assertEquals(SessionStatus.COMPLETED, completed?.status)
        assertNotNull(completed?.completedTimeMillis)

        // Extra tap must NOT overshoot 108
        val extra = repo.recordTap(at6am + 90_000L, "Radhe Radhe")
        assertEquals(108, extra.count)

        // Undo reverts back to 107 / PENDING
        val undone = repo.undoLastTap(at6am + 95_000L)
        assertEquals(107, undone?.count)
        assertEquals(SessionStatus.PENDING, undone?.status)
    }

    @Test
    fun hourlyTransition_marksPreviousUnfinishedSessionAsMissed_preservingProgress() = runBlocking {
        val at6am = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 25, 6, 10, 0)
        }.timeInMillis
        val at7am = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 25, 7, 1, 0)
        }.timeInMillis

        repo.ensureCurrentSession(at6am, "Radhe Radhe", hourlyEnabled = true, startHour = 0)
        repeat(36) { repo.recordTap(at6am + 1000L * it, "Radhe Radhe") }

        val sevenAmSession = repo.ensureCurrentSession(at7am, "Radhe Radhe", hourlyEnabled = true, startHour = 0)
        val sixAmAfter = repo.getCurrentSessionOnce(at6am)

        assertEquals(36, sixAmAfter?.count)
        assertEquals(SessionStatus.MISSED, sixAmAfter?.status)
        assertEquals(0, sevenAmSession?.count)
        assertEquals(SessionStatus.PENDING, sevenAmSession?.status)
    }

    @Test
    fun statsComputation_tracksStreakAndTotalsAccurately() = runBlocking {
        val today = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 25, 8, 10, 0)
        }.timeInMillis
        val yesterday = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 24, 8, 10, 0)
        }.timeInMillis

        repeat(108) { repo.recordTap(yesterday + it, "Radhe Radhe") }
        repeat(108) { repo.recordTap(today + it, "Radhe Radhe") }

        val all = db.japSessionDao().getAllSessionsOnce()
        val stats = ClockHourHelper.computeStats(all, today)

        assertEquals(216, stats.totalRepetitions)
        assertEquals(2, stats.totalCompletedSessions)
        assertEquals(1, stats.todayCompletedSessions)
        assertEquals(2, stats.dailyStreak)
        assertEquals(0, stats.missedSessions)
    }

    @Test
    fun lockTaskAllowlist_alwaysIncludesSelfWhatsAppAndEmergency() {
        val allowlist = LockTaskHelper.buildSafeLockTaskAllowlist(
            context = context,
            userAllowedPackages = UserPreferences.DEFAULT_ALLOWED_PACKAGES,
        ).toSet()

        assertTrue(allowlist.contains(context.packageName))
        assertTrue(allowlist.contains(UserPreferences.WHATSAPP_PACKAGE))
        assertTrue(allowlist.contains("com.android.phone"))
        assertTrue(allowlist.contains("com.android.server.telecom"))
        assertTrue(allowlist.contains("com.android.emergency"))
        assertFalse(allowlist.contains("com.example.randomblockedgame"))
    }

    @Test
    fun fontStyle_andTypographyInitializeWithoutCycle() {
        val style = com.example.ui.theme.AppFontStyle.fromId("serif_elegant")
        val typography = com.example.ui.theme.buildAppTypography(style)
        assertNotNull(typography.displayLarge)
        assertNotNull(com.example.ui.theme.Typography.bodyLarge)
    }
}
