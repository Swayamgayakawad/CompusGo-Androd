
package com.example.compusgo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.compusgo.viewmodel.LoginViewModel

@Composable
fun VerifyOTP(
    navController: NavController,
    viewModel: LoginViewModel
) {
    val colors = MaterialTheme.colorScheme
    val focusRequester = remember { FocusRequester() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Top(navController)

        Text(
            text = "Verify OTP",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground
        )

        Text(
            text = "Enter the 6-digit verification code sent to your email.",
            color = colors.onSurfaceVariant
        )

        BasicTextField(
            value = viewModel.Otp,
            onValueChange = { viewModel.onOtpChange(it) },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword
            ),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(
                color = colors.onBackground,
                textAlign = TextAlign.Center
            ),
            cursorBrush = SolidColor(colors.primary),
            decorationBox = { innerTextField ->

                Box {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        repeat(6) { index ->

                            val digit = viewModel.Otp
                                .getOrNull(index)?.toString() ?: ""

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.8f)
                                    .border(
                                        width = 1.5.dp,
                                        color = if (index == viewModel.Otp.length &&
                                            viewModel.Otp.length < 6
                                        ) colors.primary
                                        else colors.outlineVariant,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .background(
                                        colors.surface,
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = digit,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onSurface
                                )
                            }
                        }
                    }

                    // Hidden input field handles typing and pasting.
                    Box(
                        modifier = Modifier.size(1.dp)
                    ) {
                        innerTextField()
                    }
                }
            }
        )

        Button(
            onClick = {
                viewModel.verifyOtp(viewModel.Email, viewModel.Otp) { isVerified ->
                    if (isVerified) {
                        navController.navigate("Register") {
                            popUpTo("VerifyOTP") {
                                inclusive = true
                            }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Verify OTP")
        }

    }
}

@Composable
fun Top(navController: NavController) {
    TextButton(
        onClick = { navController.popBackStack() }
    ) {
        Text("← Back")
    }
}
