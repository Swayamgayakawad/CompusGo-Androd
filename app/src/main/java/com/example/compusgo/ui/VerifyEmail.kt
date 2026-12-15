
package com.example.compusgo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.compusgo.viewmodel.LoginViewModel


@Composable
fun VerifyEmailScreen(
    navController: NavController,
    viewModel: LoginViewModel
) {
    val colorScheme = MaterialTheme.colorScheme

    // Observe OTP sending status
    val otpSent by viewModel.otpSent.collectAsState()

    // Navigate only after successful API response
    LaunchedEffect(otpSent) {
        if (otpSent) {
            navController.navigate("VerifyOTP") {
                launchSingleTop = true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        top(navController)

        Text(
            text = "Verify Your Email",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onBackground
        )

        Text(
            text = "Enter your email address and the OTP sent to you.",
            color = colorScheme.onSurfaceVariant
        )

        EmailSection(viewModel)

        Button(
            onClick = {
                viewModel.sendOtp()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !otpSent
        ) {
            Text("Send OTP")
        }
    }
}


@Composable
fun top(navController: NavController) {
    TextButton(
        onClick = { navController.popBackStack() }
    ) {
        Text("← Back")
    }
}

@Composable
fun EmailSection(viewModel: LoginViewModel) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = viewModel.Email,
            onValueChange = { viewModel.onEmailChange(it) },
            label = { Text("Email") },
            placeholder = { Text("Enter your email") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )


    }
}
