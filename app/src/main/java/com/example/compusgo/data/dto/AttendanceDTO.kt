package com.example.compusgo.data.dto

data class MarkAttendanceRequest(
    val token: String,
    val usn: String
)

data class AttendanceResponse(
    val message: String,
    val usn: String,
    val status: String
)