package com.example.compusgo.repository

data class VerifyOtpRequest(
    val email: String,
    val otp: String
)