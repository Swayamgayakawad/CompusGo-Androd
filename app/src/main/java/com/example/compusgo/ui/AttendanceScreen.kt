package com.example.compusgo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.compusgo.viewmodel.AttendanceViewModel
import com.example.compusgo.RoomDB.StudentRepository
import com.example.compusgo.data.dto.AttendanceSummaryRequest

@Composable
fun AttendanceScreen(
    navController: NavHostController,
    attendanceViewModel: AttendanceViewModel,
    studentRepository: StudentRepository
) {
    val isLoading by attendanceViewModel.isLoading.collectAsState()
    val successMessage by attendanceViewModel.successMessage.collectAsState()
    val errorMessage by attendanceViewModel.errorMessage.collectAsState()

    val summary by attendanceViewModel.summary.collectAsState()
    val summaryLoading by attendanceViewModel.summaryLoading.collectAsState()
    val summaryError by attendanceViewModel.summaryError.collectAsState()

    val subjectLoading by attendanceViewModel.subjectLoading.collectAsState()
    val subjectError by attendanceViewModel.subjectError.collectAsState()

    LaunchedEffect(Unit) {
        val student = studentRepository.checkUser()
        if (student != null && summary == null && !summaryLoading) {
            val department = when (student.Branch.uppercase()) {
                "CS" -> "CSE"
                "IS" -> "ISE"
                "EC" -> "ECE"
                "EE" -> "EEE"
                "ME" -> "ME"
                "CV" -> "CV"
                else -> student.Branch
            }

            val request = AttendanceSummaryRequest(
                usn = student.USN,
                department = department,
                semester = student.Semester,
                section = student.Section.ifBlank { "A" },
                academicYear = "2026-27"
            )

            attendanceViewModel.loadAttendanceSummary(request)
            attendanceViewModel.loadSubjectAttendance(request)
        }
    }

    when {
        isLoading -> {
            AttendanceLoadingScreen()
        }
        successMessage != null -> {
            AttendanceResultScreen(
                isSuccess = true,
                message = successMessage ?: "Attendance marked successfully!",
                onDone = {
                    attendanceViewModel.clearAttendanceResult()
                }
            )
        }
        errorMessage != null -> {
            AttendanceResultScreen(
                isSuccess = false,
                message = errorMessage ?: "Failed to mark attendance",
                onRetry = {
                    attendanceViewModel.clearAttendanceResult()
                    navController.navigate("qr")
                },
                onDone = {
                    attendanceViewModel.clearAttendanceResult()
                }
            )
        }
        else -> {
            AttendanceViewScreen(
                totalClasses = summary?.totalClasses,
                presentClasses = summary?.presentClasses,
                isLoading = summaryLoading || subjectLoading,
                errorMessage = summaryError ?: subjectError,
                onRetry = {
                    // reload summary
                },
                onDone = {
                    navController.popBackStack()
                }
            )
        }
    }
}

@Composable
fun AttendanceResultScreen(
    isSuccess: Boolean,
    message: String,
    onRetry: (() -> Unit)? = null,
    onDone: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (isSuccess) "Attendance Marked! 🎉" else "Mark Attendance Failed ❌",
                style = MaterialTheme.typography.headlineMedium,
                color = if (isSuccess) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(32.dp))
            if (onRetry != null && !isSuccess) {
                Button(
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Scan Again / Retry")
                }
                Spacer(Modifier.height(12.dp))
            }
            Button(
                onClick = onDone,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("View Attendance Summary")
            }
        }
    }
}
