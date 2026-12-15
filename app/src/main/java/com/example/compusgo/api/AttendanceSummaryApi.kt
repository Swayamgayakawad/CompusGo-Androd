
package com.example.compusgo.api

import com.example.compusgo.data.dto.AttendanceSummaryRequest
import com.example.compusgo.data.dto.AttendanceSummaryResponse
import com.example.compusgo.data.dto.SubjectAttendanceResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AttendanceSummaryApi {

    // Get overall attendance summary
    @POST("api/attendance/student/summary")
    suspend fun getStudentAttendanceSummary(
        @Body request: AttendanceSummaryRequest
    ): AttendanceSummaryResponse

    // Get attendance for all subjects
    @POST("api/attendance/student/subjects")
    suspend fun getStudentSubjectAttendance(
        @Body request: AttendanceSummaryRequest
    ): List<SubjectAttendanceResponse>
}
