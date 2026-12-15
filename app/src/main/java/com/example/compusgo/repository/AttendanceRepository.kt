
package com.example.compusgo.repository

import com.example.compusgo.api.AttendanceApi
import com.example.compusgo.api.AttendanceSummaryApi
import com.example.compusgo.data.dto.AttendanceResponse
import com.example.compusgo.data.dto.MarkAttendanceRequest
import com.example.compusgo.data.dto.AttendanceSummaryRequest
import com.example.compusgo.data.dto.AttendanceSummaryResponse
import com.example.compusgo.data.dto.SubjectAttendanceResponse

class AttendanceRepository(
    private val api: AttendanceApi,
    private val summaryApi: AttendanceSummaryApi
) {

    // Mark student attendance
    suspend fun markAttendance(
        request: MarkAttendanceRequest
    ): AttendanceResponse {
        return api.markAttendance(request)
    }

    // Get overall attendance summary
    suspend fun getAttendanceSummary(
        request: AttendanceSummaryRequest
    ): AttendanceSummaryResponse {
        return summaryApi.getStudentAttendanceSummary(request)
    }

    // Get attendance for all subjects
    suspend fun getStudentSubjectAttendance(
        request: AttendanceSummaryRequest
    ): List<SubjectAttendanceResponse> {
        return summaryApi.getStudentSubjectAttendance(request)
    }
}
