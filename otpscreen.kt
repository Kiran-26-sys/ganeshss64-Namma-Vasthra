package com.mindmatrix.nammovastra.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.firebase.auth.PhoneAuthProvider
import com.mindmatrix.nammovastra.data.model.UiState
import com.mindmatrix.nammovastra.ui.components.NammaButton
import com.mindmatrix.nammovastra.ui.theme.IlkalCream
import com.mindmatrix.nammovastra.ui.theme.IlkalDeepRed
import com.mindmatrix.nammovastra.ui.theme.IlkalGold
import com.mindmatrix.nammovastra.viewmodel.AuthViewModel

@Composable
fun OtpVerifyScreen(
    phoneNumber: String,
    onVerified: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var otp by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    val authState by viewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        if (authState is UiState.Success) onVerified()
        if (authState is UiState.Error) errorMessage = (authState as UiState.Error).message
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(IlkalDeepRed, IlkalDeepRed.copy(alpha = 0.85f), IlkalCream))
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Verify OTP",
                style = MaterialTheme.typography.headlineMedium,
                color = IlkalGold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Enter the 6-digit code sent to\n$phoneNumber",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(0.85f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    OutlinedTextField(
                        value = otp,
                        onValueChange = {
                            if (it.length <= 6) otp = it.filter { c -> c.isDigit() }
                            errorMessage = ""
                        },
                        label = { Text("6-digit OTP") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IlkalDeepRed,
                            focusedLabelColor = IlkalDeepRed
                        )
                    )

                    if (errorMessage.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    NammaButton(
                        text = "Verify & Continue",
                        onClick = {
                            if (otp.length != 6) {
                                errorMessage = "Please enter the 6-digit OTP"
                                return@NammaButton
                            }
                            val verificationId = OtpStore.verificationId
                            if (verificationId.isBlank()) {
                                errorMessage = "Session expired. Go back and try again."
                                return@NammaButton
                            }
                            val credential = PhoneAuthProvider.getCredential(verificationId, otp)
                            viewModel.signInWithCredential(credential)
                        },
                        isLoading = authState is UiState.Loading,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}