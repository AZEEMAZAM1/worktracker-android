package com.azeem.worktracker.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azeem.worktracker.data.AuthRepository
import com.azeem.worktracker.data.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val hourlyRate: Double = 0.0,
    val email: String = "",
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: String? = null,
)

/**
 * ViewModel for the Settings screen.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        _uiState.value = _uiState.value.copy(
            email      = authRepository.currentUser?.email ?: "",
            hourlyRate = sessionRepository.getHourlyRate(),
        )
        viewModelScope.launch {
            val rate = sessionRepository.loadHourlyRate()
            _uiState.value = _uiState.value.copy(hourlyRate = rate)
        }
    }

    fun saveHourlyRate(rateString: String) {
        val rate = rateString.toDoubleOrNull()
        if (rate == null || rate < 0) {
            _uiState.value = _uiState.value.copy(error = "Please enter a valid positive number")
            return
        }
        _uiState.value = _uiState.value.copy(isSaving = true, error = null)
        viewModelScope.launch {
            sessionRepository.saveHourlyRateRemote(rate).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        hourlyRate  = rate,
                        isSaving    = false,
                        saveSuccess = true,
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        error    = e.message,
                    )
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(saveSuccess = false, error = null)
    }
}
