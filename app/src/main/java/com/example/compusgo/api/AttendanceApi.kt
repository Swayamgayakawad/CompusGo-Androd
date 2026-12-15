package com.example.compusgo.api

import com.example.compusgo.data.dto.AttendanceResponse
import com.example.compusgo.data.dto.MarkAttendanceRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AttendanceApi {

    @POST("api/attendance/mark")
    suspend fun markAttendance(
        @Body request: MarkAttendanceRequest
    ): AttendanceResponse
}