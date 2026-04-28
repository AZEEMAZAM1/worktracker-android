package com.azeem.worktracker.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for work session CRUD operations backed by Firestore.
 *
 * Active session state (clock-in time) is persisted in SharedPreferences so the
 * timer survives app restarts.
 */
@Singleton
class SessionRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    @ApplicationContext private val context: Context,
) {
    // ------------------------------------------------------------------ SharedPrefs (active session)

    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences("worktracker_prefs", Context.MODE_PRIVATE)
    }

    companion object {
        private const val KEY_ACTIVE_START = "active_session_start_ms"
        private const val KEY_HOURLY_RATE  = "hourly_rate"
        private const val SESSIONS_COLLECTION = "sessions"
        private const val SETTINGS_DOC        = "settings/profile"
    }

    // ------------------------------------------------------------------ Active session persistence

    /** Persist clock-in timestamp in SharedPreferences. */
    fun saveActiveSession(startTimeMs: Long) {
        prefs.edit { putLong(KEY_ACTIVE_START, startTimeMs) }
    }

    /** Clear the active session from SharedPreferences. */
    fun clearActiveSession() {
        prefs.edit { remove(KEY_ACTIVE_START) }
    }

    /** Returns the persisted clock-in timestamp (ms), or -1 if none. */
    fun getActiveSessionStart(): Long = prefs.getLong(KEY_ACTIVE_START, -1L)

    // ------------------------------------------------------------------ Hourly rate (local cache)

    fun saveHourlyRate(rate: Double) {
        prefs.edit { putFloat(KEY_HOURLY_RATE, rate.toFloat()) }
    }

    fun getHourlyRate(): Double = prefs.getFloat(KEY_HOURLY_RATE, 0f).toDouble()

    // ------------------------------------------------------------------ Firestore helpers

    private fun sessionsRef() = firestore
        .collection("users")
        .document(auth.currentUser?.uid ?: error("User not signed in"))
        .collection(SESSIONS_COLLECTION)

    private fun settingsRef() = firestore
        .collection("users")
        .document(auth.currentUser?.uid ?: error("User not signed in"))
        .document(SETTINGS_DOC)

    // ------------------------------------------------------------------ Sessions stream

    /**
     * Returns a real-time Flow of all sessions for the current user,
     * ordered by startTime descending.
     */
    fun sessionsFlow(): Flow<List<WorkSession>> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val query = firestore
            .collection("users")
            .document(uid)
            .collection(SESSIONS_COLLECTION)
            .orderBy("startTime", Query.Direction.DESCENDING)

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val sessions = snapshot?.documents?.mapNotNull { doc ->
                try {
                    doc.toObject(WorkSession::class.java)?.copy(id = doc.id)
                } catch (e: Exception) {
                    null
                }
            } ?: emptyList()
            trySend(sessions)
        }
        awaitClose { listener.remove() }
    }

    // ------------------------------------------------------------------ Add / update / delete

    /** Add a completed session to Firestore. */
    suspend fun addSession(session: WorkSession): Result<String> {
        return try {
            val ref = sessionsRef().add(session.toMap()).await()
            Result.success(ref.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Update an existing session (e.g., after editing). */
    suspend fun updateSession(session: WorkSession): Result<Unit> {
        return try {
            sessionsRef().document(session.id).set(session.toMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Delete a session by ID. */
    suspend fun deleteSession(sessionId: String): Result<Unit> {
        return try {
            sessionsRef().document(sessionId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ------------------------------------------------------------------ Settings (hourly rate in Firestore)

    /** Persist hourly rate to Firestore and local prefs. */
    suspend fun saveHourlyRateRemote(rate: Double): Result<Unit> {
        saveHourlyRate(rate)
        return try {
            val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not signed in"))
            firestore.collection("users").document(uid)
                .collection("settings").document("profile")
                .set(mapOf("hourlyRate" to rate)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Load hourly rate from Firestore, falling back to local prefs. */
    suspend fun loadHourlyRate(): Double {
        return try {
            val uid = auth.currentUser?.uid ?: return getHourlyRate()
            val doc = firestore.collection("users").document(uid)
                .collection("settings").document("profile")
                .get().await()
            val rate = doc.getDouble("hourlyRate") ?: getHourlyRate()
            saveHourlyRate(rate) // Keep local cache in sync
            rate
        } catch (e: Exception) {
            getHourlyRate()
        }
    }
}
