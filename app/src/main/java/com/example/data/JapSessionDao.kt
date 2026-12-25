package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface JapSessionDao {

    @Query("SELECT * FROM jap_sessions ORDER BY dateKey DESC, hourOfDay DESC")
    fun observeAllSessions(): Flow<List<JapSessionEntity>>

    @Query("SELECT * FROM jap_sessions WHERE sessionKey = :sessionKey LIMIT 1")
    fun observeSessionByKey(sessionKey: String): Flow<JapSessionEntity?>

    @Query("SELECT * FROM jap_sessions WHERE dateKey = :dateKey ORDER BY hourOfDay ASC")
    fun observeSessionsForDate(dateKey: String): Flow<List<JapSessionEntity>>

    @Query("SELECT * FROM jap_sessions WHERE sessionKey = :sessionKey LIMIT 1")
    suspend fun getSessionByKey(sessionKey: String): JapSessionEntity?

    @Query("SELECT * FROM jap_sessions WHERE dateKey < :todayKey AND status = :pendingStatus")
    suspend fun getPastDayPending(todayKey: String, pendingStatus: String = SessionStatus.PENDING): List<JapSessionEntity>

    @Query(
        "UPDATE jap_sessions SET status = :missedStatus, lastUpdatedMillis = :nowMillis " +
            "WHERE status = :pendingStatus AND (dateKey < :todayKey OR (dateKey = :todayKey AND hourOfDay < :currentHour))"
    )
    suspend fun markEarlierPendingAsMissed(
        todayKey: String,
        currentHour: Int,
        nowMillis: Long,
        missedStatus: String = SessionStatus.MISSED,
        pendingStatus: String = SessionStatus.PENDING,
    )

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(session: JapSessionEntity): Long

    @Update
    suspend fun update(session: JapSessionEntity)

    @Query("SELECT * FROM jap_sessions ORDER BY dateKey DESC, hourOfDay DESC")
    suspend fun getAllSessionsOnce(): List<JapSessionEntity>
}
