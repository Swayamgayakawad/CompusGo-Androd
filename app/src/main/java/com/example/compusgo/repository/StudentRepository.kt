
package com.example.compusgo.repository

class StudentApiRepository {

    suspend fun sendOtp(email: String): ApiResponse {
        return RetrofitClient.authApi.sendOtp(
            SendOtpRequest(email = email)
        )
    }

    suspend fun verifyOtp(email: String, otp: String): ApiResponse {
        return RetrofitClient.authApi.verifyOtp(
            VerifyOtpRequest(
                email = email,
                otp = otp
            )
        )
    }

    suspend fun registerStudent(
        name: String,
        email: String,
        usn: String,
        password: String
    ): ApiResponse {
        return RetrofitClient.authApi.registerStudent(
            StudentRegisterRequest(
                name = name,
                email = email,
                usn = usn,
                password = password
            )
        )
    }
    suspend fun login(
        identifier: String,
        password: String
    ): LoginResponse {

        return RetrofitClient.authApi.login(
            LoginRequest(
                identifier = identifier,
                password = password
            )
        )
    }
    suspend fun getStudentProfile(token: String): StudentProfileResponse {
        return RetrofitClient.authApi.getStudentProfile(
            "Bearer $token"
        )
    }
}
