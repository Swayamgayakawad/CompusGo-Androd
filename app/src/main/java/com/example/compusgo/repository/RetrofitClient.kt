
package com.example.compusgo.repository

import com.example.compusgo.api.AuthApi
import com.example.compusgo.api.AttendanceApi
import com.example.compusgo.api.AttendanceSummaryApi

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "http://192.168.29.161:8080/"

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Authentication API
    val authApi: AuthApi by lazy {
        retrofit.create(AuthApi::class.java)
    }

    // Mark attendance API
    val attendanceApi: AttendanceApi by lazy {
        retrofit.create(AttendanceApi::class.java)
    }

    // Attendance summary API
    val attendanceSummaryApi: AttendanceSummaryApi by lazy {
        retrofit.create(AttendanceSummaryApi::class.java)
    }
}
