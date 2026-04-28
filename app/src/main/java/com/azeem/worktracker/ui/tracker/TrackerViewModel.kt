package com.azeem.worktracker.ui.tracker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azeem.worktracker.data.SessionRepository
import com.azeem.worktracker.data.WorkSession
import com.azeem.worktracker.util.TimeUtils
import com.google.firebase.Timestamp
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

/** UI state for the tracker / home screen. */
data class TrackerUiState(
    val isClockedIn: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val sessions: List<WorkSession> = emptyList(),
    val todaySeconds: Long = 0L,
    val weekSeconds: Long = 0L,
    val hourlyRate: Double = 0.0,
    val isLoading: Boolean = false,
    val error: String? = null,
)

/**
 * ViewModel for the main tracker screen.
 *
 * Manages the active session timer, Firestore session list, and daily/weekly totals.
 */
@HiltViewModel
class TrackerViewModel @Inject constructor(
    private val repository: SessionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrackerUiState())
    val uiState: StateFlow<TrackerUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var clockInTimeMs: Long = -1L

    // ------------------------------------------------------------------ Init

    init {
        // Restore active session from prefs (survives restart)
        val savedStart = repository.getActiveSessionStart()
        if (savedStart > 0) {
            clockInTimeMs = savedStart
            _uiState.value = _uiState.value.copy(isClockedIn = true)
            startTimer()
        }
        // Load hourly rate from local prefs immediately
        _uiState.value = _uiState.value.copy(hourlyRate = repository.getHourlyRate())

        // Observe sessions from Firestore
        viewModelScope.launch {
            repository.sessionsFlow().collect { sessions ->
                val nowMs        = System.currentTimeMillis()
                val todayStart   = TimeUtils.startOfDay(nowMs)
                val weekStart    = TimeUtils.startOfWeek(nowMs)

                val todaySecs = sessions
                    .filter { it.endTime != null && it.startTime.toDate().time >= todayStart }
                    .sumOf { it.computedDurationSeconds }

                val weekSecs = sessions
                    .filter { it.endTime != null && it.startTime.toDate().time >= weekStart }
                    .sumOf { it.computedDurationSeconds }

                _uiState.value = _uiState.value.copy(
                    sessions     = sessions,
                    todaySeconds = todaySecs,
                    weekSeconds  = weekSecs,
                    isLoading    = false,
                )
            }
        }

        // Load hourly rate from Firestore (async, updates local cache)
        viewModelScope.launch {
            val rate = repository.loadHourlyRate()
            _uiState.value = _uiState.value.copy(hourlyRate = rate)
        }
    }

    // ------------------------------------------------------------------ Clock in / out

    /** Toggle clock in / out. */
    fun toggleClockInOut() {
        if (_uiState.value.isClockedIn) {
            clockOut()
        } else {
            clockIn()
        }
    }

    private fun clockIn() {
        clockInTimeMs = System.currentTimeMillis()
        repository.saveActiveSession(clockInTimeMs)
        _uiState.value = _uiState.value.copy(
            isClockedIn    = true,
            elapsedSeconds = 0L,
        )
        startTimer()
    }

    private fun clockOut() {
        timerJob?.cancel()
        val endMs          = System.currentTimeMillis()
        val durationSec    = (endMs - clockInTimeMs) / 1000L
        val session = WorkSession(
            startTime       = Timestamp(Date(clockInTimeMs)),
            endTime         = Timestamp(Date(endMs)),
            durationSeconds = durationSec,
            hourlyRate      = _uiState.value.hourlyRate,
        )

        repository.clearActiveSession()
        _uiState.value = _uiState.value.copy(
            isClockedIn    = false,
            elapsedSeconds = 0L,
        )
        clockInTimeMs = -1L

        viewModelScope.launch {
            repository.addSession(session).onFailure { e ->
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    // ------------------------------------------------------------------ Timer

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val elapsed = (System.currentTimeMillis() - clockInTimeMs) / 1000L
                _uiState.value = _uiState.value.copy(elapsedSeconds = elapsed.coerceAtLeast(0L))
                delay(1_000L)
            }
        }
    }

    // ------------------------------------------------------------------ Session actions

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            repository.deleteSession(sessionId).onFailure { e ->
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun updateSession(session: WorkSession) {
        viewModelScope.launch {
            repository.updateSession(session).onFailure { e ->
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
