
package com.example.compusgo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.compusgo.data.dto.MarkAttendanceRequest
import com.example.compusgo.data.dto.AttendanceSummaryRequest
import com.example.compusgo.data.dto.AttendanceSummaryResponse
import com.example.compusgo.data.dto.SubjectAttendanceResponse

import com.example.compusgo.repository.AttendanceRepository

import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

import retrofit2.HttpException

class AttendanceViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {

    // --------------------------------
    // MARK ATTENDANCE STATES
    // --------------------------------

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()


    // --------------------------------
    // OVERALL ATTENDANCE STATES
    // --------------------------------

    private val _summary =
        MutableStateFlow<AttendanceSummaryResponse?>(null)

    val summary: StateFlow<AttendanceSummaryResponse?> =
        _summary.asStateFlow()

    private val _summaryLoading = MutableStateFlow(false)
    val summaryLoading: StateFlow<Boolean> =
        _summaryLoading.asStateFlow()

    private val _summaryError = MutableStateFlow<String?>(null)
    val summaryError: StateFlow<String?> =
        _summaryError.asStateFlow()


    // --------------------------------
    // SUBJECT-WISE ATTENDANCE STATES
    // --------------------------------

    private val _subjectAttendance =
        MutableStateFlow<List<SubjectAttendanceResponse>>(emptyList())

    val subjectAttendance: StateFlow<List<SubjectAttendanceResponse>> =
        _subjectAttendance.asStateFlow()

    private val _subjectLoading = MutableStateFlow(false)
    val subjectLoading: StateFlow<Boolean> =
        _subjectLoading.asStateFlow()

    private val _subjectError = MutableStateFlow<String?>(null)
    val subjectError: StateFlow<String?> =
        _subjectError.asStateFlow()


    // --------------------------------
    // MARK STUDENT ATTENDANCE
    // --------------------------------

    fun markAttendance(request: MarkAttendanceRequest) {

        viewModelScope.launch {

            _isLoading.value = true
            _successMessage.value = null
            _errorMessage.value = null

            try {
                val response = repository.markAttendance(request)
                _successMessage.value = response.message

            } catch (e: HttpException) {

                _errorMessage.value = when (e.code()) {
                    400 -> "Invalid or expired attendance QR"
                    401, 403 -> "You are not authorized"
                    else -> "Server error: ${e.code()}"
                }

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message ?: "Unable to mark attendance"

            } finally {
                _isLoading.value = false
            }
        }
    }


    // --------------------------------
    // LOAD OVERALL ATTENDANCE SUMMARY
    // --------------------------------

    fun loadAttendanceSummary(request: AttendanceSummaryRequest) {

        viewModelScope.launch {

            _summaryLoading.value = true
            _summaryError.value = null

            try {
                _summary.value =
                    repository.getAttendanceSummary(request)

            } catch (e: HttpException) {

                _summaryError.value = when (e.code()) {
                    400 -> "Invalid student details"
                    401, 403 -> "You are not authorized"
                    404 -> "Attendance data not found"
                    else -> "Server error: ${e.code()}"
                }

            } catch (e: Exception) {

                _summaryError.value =
                    e.message ?: "Unable to load attendance"

            } finally {
                _summaryLoading.value = false
            }
        }
    }


    // --------------------------------
    // LOAD SUBJECT-WISE ATTENDANCE
    // --------------------------------

    fun loadSubjectAttendance(request: AttendanceSummaryRequest) {

        viewModelScope.launch {

            _subjectLoading.value = true
            _subjectError.value = null

            try {
                _subjectAttendance.value =
                    repository.getStudentSubjectAttendance(request)

            } catch (e: HttpException) {

                _subjectError.value = when (e.code()) {
                    400 -> "Invalid student details"
                    401, 403 -> "You are not authorized"
                    404 -> "Subject attendance not found"
                    else -> "Server error: ${e.code()}"
                }

            } catch (e: Exception) {

                _subjectError.value =
                    e.message ?: "Unable to load subject attendance"

            } finally {
                _subjectLoading.value = false
            }
        }
    }


    // --------------------------------
    // CLEAR ATTENDANCE RESULT
    // --------------------------------

    fun clearAttendanceResult() {
        _successMessage.value = null
        _errorMessage.value = null
    }
}
