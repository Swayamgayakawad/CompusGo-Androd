
package com.example.compusgo.data.dto

data class AttendanceSummaryRequest(
    val usn: String,
    val department: String,
    val semester: Int,
    val section: String,
    val academicYear: String
)

// Overall attendance response
data class AttendanceSummaryResponse(
    val totalClasses: Int,
    val presentClasses: Int,
    val absentClasses: Int,
    val attendancePercentage: Double
)

// Individual subject attendance response
data class SubjectAttendanceResponse(
    val subject: String,
    val totalClasses: Int,
    val presentClasses: Int,
    val absentClasses: Int,
    val attendancePercentage: Double
)
