
package com.example.compusgo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.compusgo.data.dto.AttendanceSummaryRequest
import com.example.compusgo.data.dto.AttendanceSummaryResponse
import com.example.compusgo.repository.AttendanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AttendanceSummaryViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {

    private val _summary = MutableStateFlow<AttendanceSummaryResponse?>(null)
    val summary: StateFlow<AttendanceSummaryResponse?> =
        _summary.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun loadAttendanceSummary(request: AttendanceSummaryRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                _summary.value = repository.getAttendanceSummary(request)
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Unable to load attendance"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
