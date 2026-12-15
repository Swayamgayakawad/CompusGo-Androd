package com.example.compusgo.repository


data class StudentRegisterRequest(
    val name: String,
    val email: String,
    val usn: String,
    val password: String
)
