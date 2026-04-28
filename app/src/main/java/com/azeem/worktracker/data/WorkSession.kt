package com.azeem.worktracker.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import java.util.Date

/**
 * Represents a single tracked work session.
 *
 * Firestore path: users/{uid}/sessions/{sessionId}
 */
data class WorkSession(
    @DocumentId
    val id: String = "",
    val startTime: Timestamp = Timestamp.now(),
    val endTime: Timestamp? = null,
    val durationSeconds: Long = 0L,
    val note: String = "",
    val hourlyRate: Double = 0.0,
) {
    /** Convenience computed duration in seconds (from timestamps when durationSeconds is 0). */
    val computedDurationSeconds: Long
        get() = if (durationSeconds > 0) {
            durationSeconds
        } else {
            val end = endTime?.toDate()?.time ?: Date().time
            (end - startTime.toDate().time) / 1000L
        }

    /** Estimated earnings for this session based on hourlyRate. */
    val estimatedEarnings: Double
        get() = if (hourlyRate > 0) computedDurationSeconds / 3600.0 * hourlyRate else 0.0

    /** Convert to a Firestore-safe map for writes. */
    fun toMap(): Map<String, Any?> = mapOf(
        "startTime" to startTime,
        "endTime" to endTime,
        "durationSeconds" to durationSeconds,
        "note" to note,
        "hourlyRate" to hourlyRate,
    )
}
