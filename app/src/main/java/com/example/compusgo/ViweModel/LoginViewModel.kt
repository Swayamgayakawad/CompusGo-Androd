
package com.example.compusgo.viewmodel

import com.example.compusgo.RoomDB.StudentDB
import com.example.compusgo.RoomDB.StudentRepository
import com.example.compusgo.repository.StudentApiRepository

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

import java.util.Calendar

class LoginViewModel(
    private val repository: StudentRepository
) : ViewModel() {

    // Student information

    var year by mutableStateOf(0)
        private set

    var sem by mutableStateOf(0)
        private set

    var branch by mutableStateOf("")
        private set

    var serialNumber by mutableStateOf(0)
        private set

    var USN by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var ConfirmPassword by mutableStateOf("")
        private set

    var Name by mutableStateOf("")
        private set

    var Email by mutableStateOf("")
        private set

    var Otp by mutableStateOf("")
        private set

    var Phone by mutableStateOf("")
        private set

    // OTP state

    private val _otpSent = MutableStateFlow(false)
    val otpSent = _otpSent.asStateFlow()

    private val _otpVerified = MutableStateFlow(false)
    val otpVerified = _otpVerified.asStateFlow()

    private var verifiedEmail: String? = null

    // Status

    var registrationStatus by mutableStateOf("")
        private set

    var loginStatus by mutableStateOf("")
        private set

    // API repository

    val Apirepository = StudentApiRepository()

    var loginIdentifier by mutableStateOf("")
        private set

    var authToken by mutableStateOf<String?>(null)
        private set

    // Input functions

    fun onUSNChange(value: String) {
        USN = value.trim().uppercase()
        extractUSN(USN)
    }

    fun onOtpChange(value: String) {
        Otp = value.filter { it.isDigit() }.take(6)
    }

    fun onPasswordChange(value: String) {
        password = value
    }

    fun onConfirmPasswordChange(value: String) {
        ConfirmPassword = value
    }

    fun onNameChange(value: String) {
        Name = value
    }

    fun onLoginIdentifierChange(value: String) {
        loginIdentifier = value
    }

    fun onEmailChange(value: String) {
        val newEmail = value.trim()

        if (Email.trim().lowercase() != newEmail.lowercase()) {
            _otpVerified.value = false
            _otpSent.value = false
            verifiedEmail = null
        }

        Email = newEmail
    }

    fun onPhoneChange(value: String) {
        Phone = value
    }

    // Password validation

    fun checkRegistrationPassword(): Boolean {

        return if (
            password.isNotBlank() &&
            password == ConfirmPassword
        ) {
            registrationStatus = ""
            true
        } else {

            registrationStatus =
                if (password.isBlank()) {
                    "Password cannot be empty"
                } else {
                    "Passwords do not match"
                }

            false
        }
    }

    // USN extraction

    fun extractUSN(usn: String): Boolean {

        val pattern = Regex(
            """^\d[A-Z]{2}(\d{2})([A-Z]{2})(\d{3})$"""
        )

        val match = pattern.matchEntire(
            usn.trim().uppercase()
        )

        if (match == null) {
            year = 0
            branch = ""
            serialNumber = 0
            sem = 0
            return false
        }

        year = match.groupValues[1].toInt()
        branch = match.groupValues[2]
        serialNumber = match.groupValues[3].toInt()

        sem = calculateSemester(year)

        return true
    }

    // Calculate semester

    private fun calculateSemester(admissionYear: Int): Int {

        val calendar = Calendar.getInstance()

        val currentYear = calendar.get(Calendar.YEAR)
        val currentMonth = calendar.get(Calendar.MONTH) + 1

        val fullAdmissionYear = 2000 + admissionYear

        val academicYear = if (currentMonth >= 8) {
            currentYear
        } else {
            currentYear - 1
        }

        val yearDifference = academicYear - fullAdmissionYear

        if (yearDifference < 0) return 0

        val semester = if (currentMonth >= 8) {
            yearDifference * 2 + 1
        } else {
            yearDifference * 2 + 2
        }

        return if (semester in 1..8) semester else 0
    }

    // Registration

    fun registerUser(onSuccess: () -> Unit = {}) {

        if (!checkRegistrationPassword()) return

        val name = Name.trim()
        val email = Email.trim().lowercase()
        val usn = USN.trim().uppercase()
        val phone = Phone.trim()

        if (
            name.isBlank() ||
            email.isBlank() ||
            usn.isBlank() ||
            phone.isBlank()
        ) {
            registrationStatus =
                "Name, Email, USN and Phone cannot be empty"
            return
        }

        if (!extractUSN(usn)) {
            registrationStatus = "Invalid USN format"
            return
        }

        if (!_otpVerified.value || verifiedEmail != email) {
            registrationStatus = "Please verify your email first"
            return
        }

        if (sem == 0) {
            registrationStatus = "Invalid academic semester"
            return
        }

        viewModelScope.launch {
            try {

                registrationStatus = "Checking registration..."

                val existingStudent =
                    repository.getStudentByUSN(usn)

                if (existingStudent != null) {
                    registrationStatus = "USN already registered"
                    return@launch
                }

                registrationStatus = "Registering student..."

                val response = Apirepository.registerStudent(
                    name = name,
                    email = email,
                    usn = usn,
                    password = password
                )

                if (!response.success) {
                    registrationStatus = response.message
                    return@launch
                }

                val newStudent = StudentDB(
                    USN = usn,
                    Branch = branch,
                    Year = year,
                    seralNo = serialNumber,
                    Semester = sem,
                    Name = name,
                    Phone = phone,
                    password = password
                )

                repository.insertStudent(newStudent)

                registrationStatus = "Registration successful!"
                Status.isLoggedIn = true

                onSuccess()

            } catch (e: retrofit2.HttpException) {

                val errorBody =
                    e.response()?.errorBody()?.string()

                println("HTTP CODE: ${e.code()}")
                println("SERVER ERROR: $errorBody")

                registrationStatus =
                    "Registration failed: HTTP ${e.code()}"

            } catch (e: Exception) {

                println("REGISTRATION ERROR: ${e.message}")

                registrationStatus =
                    "Registration failed: ${e.message}"
            }
        }
    }

    // Login

    fun loginUser(onSuccess: () -> Unit = {}) {

        val identifier = loginIdentifier.trim()
        val loginPassword = password

        if (identifier.isBlank() || loginPassword.isBlank()) {
            loginStatus = "Email/USN and Password cannot be empty"
            return
        }

        viewModelScope.launch {
            try {

                loginStatus = "Logging in..."

                // 1. Login to backend

                val response = Apirepository.login(
                    identifier = identifier,
                    password = loginPassword
                )

                // 2. Store JWT temporarily

                authToken = response.token

                loginStatus = "Fetching student profile..."

                // 3. Fetch profile from backend

                val profile = Apirepository.getStudentProfile(
                    token = response.token
                )

                // 4. Extract academic details from USN

                val studentUSN = profile.usn.trim().uppercase()

                if (!extractUSN(studentUSN)) {
                    throw IllegalStateException("Invalid USN received from server")
                }

                USN = studentUSN
                Name = profile.name
                Email = profile.email

                if (sem == 0) {
                    throw IllegalStateException("Invalid academic semester")
                }

                // 5. Create RoomDB student object

                val student = StudentDB(
                    USN = studentUSN,
                    Branch = branch,
                    Year = year,
                    seralNo = serialNumber,
                    Semester = sem,
                    Name = profile.name,
                    Phone = "",
                    password = ""
                )

                // 6. Insert or update RoomDB

                repository.saveStudent(student)

                // 7. Login completed

                loginStatus = "Login successful!"
                Status.isLoggedIn = true

                onSuccess()

            } catch (e: retrofit2.HttpException) {

                val errorBody = e.response()?.errorBody()?.string()

                println("LOGIN HTTP CODE: ${e.code()}")
                println("LOGIN SERVER ERROR: $errorBody")

                loginStatus = when (e.code()) {
                    401, 403 -> "Invalid email/USN or password"
                    else -> "Login failed: HTTP ${e.code()}"
                }

            } catch (e: Exception) {

                println("LOGIN ERROR: ${e.message}")

                loginStatus = "Login failed: ${e.message}"
            }
        }
    }

    // Check logged-in user

    fun checkUser(onResult: (Boolean) -> Unit) {

        viewModelScope.launch {
            try {

                val user = repository.checkUser()

                Status.isLoggedIn = user != null

                onResult(user != null)

            } catch (e: Exception) {

                Status.isLoggedIn = false
                onResult(false)
            }
        }
    }

    // Send OTP

    fun sendOtp() {

        viewModelScope.launch {
            try {

                val email = Email.trim().lowercase()

                if (email.isBlank()) {
                    loginStatus = "Please enter your email"
                    return@launch
                }

                _otpVerified.value = false
                verifiedEmail = null
                _otpSent.value = false

                loginStatus = "Sending OTP..."

                println("EMAIL BEING SENT: '$email'")

                Apirepository.sendOtp(email)

                _otpSent.value = true

                loginStatus = "OTP sent successfully!"

                println(loginStatus)

            } catch (e: retrofit2.HttpException) {

                val errorBody =
                    e.response()?.errorBody()?.string()

                println("HTTP CODE: ${e.code()}")
                println("SERVER ERROR: $errorBody")

                loginStatus = "OTP failed: ${e.code()}"

            } catch (e: Exception) {

                println("NETWORK ERROR: ${e.message}")

                loginStatus = "OTP failed: ${e.message}"
            }
        }
    }

    // Verify OTP

    fun verifyOtp(
        email: String,
        otp: String,
        onResult: (Boolean) -> Unit
    ) {

        viewModelScope.launch {
            try {

                val normalizedEmail = email.trim().lowercase()

                if (normalizedEmail != Email.trim().lowercase()) {
                    _otpVerified.value = false
                    verifiedEmail = null
                    loginStatus = "Email does not match"
                    onResult(false)
                    return@launch
                }

                loginStatus = "Verifying OTP..."

                val response = Apirepository.verifyOtp(
                    normalizedEmail,
                    otp
                )

                if (response.success) {

                    _otpVerified.value = true
                    verifiedEmail = normalizedEmail

                    loginStatus = "OTP verified successfully!"

                    onResult(true)

                } else {

                    _otpVerified.value = false
                    verifiedEmail = null

                    loginStatus = response.message

                    onResult(false)
                }

            } catch (e: Exception) {

                _otpVerified.value = false
                verifiedEmail = null

                loginStatus =
                    "OTP verification failed: ${e.message}"

                onResult(false)
            }
        }
    }
}
