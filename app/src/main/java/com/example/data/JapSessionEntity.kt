package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object SessionStatus {
    const val PENDING = "PENDING"
    const val COMPLETED = "COMPLETED"
    const val MISSED = "MISSED"
}

@Entity(tableName = "jap_sessions")
data class JapSessionEntity(
    @PrimaryKey val sessionKey: String,
    val dateKey: String,
    val hourOfDay: Int,
    val targetCount: Int = 108,
    val count: Int = 0,
    val status: String = SessionStatus.PENDING,
    val startTimeMillis: Long,
    val completedTimeMillis: Long? = null,
    val lastUpdatedMillis: Long,
    val mantraText: String = "Radhe Radhe",
) {
    val isCompleted: Boolean get() = status == SessionStatus.COMPLETED || count >= targetCount
    val remaining: Int get() = (targetCount - count).coerceAtLeast(0)
    val progressFraction: Float get() = (count.toFloat() / targetCount.toFloat()).coerceIn(0f, 1f)
}
