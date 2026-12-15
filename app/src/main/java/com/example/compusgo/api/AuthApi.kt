package com.example.compusgo.api

import com.example.compusgo.repository.ApiResponse
import com.example.compusgo.repository.LoginRequest
import com.example.compusgo.repository.LoginResponse
import com.example.compusgo.repository.SendOtpRequest
import com.example.compusgo.repository.StudentProfileResponse
import com.example.compusgo.repository.StudentRegisterRequest
import com.example.compusgo.repository.VerifyOtpRequest
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.Header
interface AuthApi {

    @POST("api/auth/send-otp")
    suspend fun sendOtp(
        @Body request: SendOtpRequest
    ): ApiResponse

    @POST("api/auth/verify-otp")
    suspend fun verifyOtp(
        @Body request: VerifyOtpRequest
    ): ApiResponse

    @POST("api/auth/register/student")
    suspend fun registerStudent(
        @Body request: StudentRegisterRequest
    ): ApiResponse

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): LoginResponse

    @GET("api/auth/profile")
    suspend fun getStudentProfile(
        @Header("Authorization") token: String
    ): StudentProfileResponse
}
