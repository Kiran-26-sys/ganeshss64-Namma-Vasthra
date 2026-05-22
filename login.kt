package com.mindmatrix.nammovastra.ui.screens.auth

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.mindmatrix.nammovastra.ui.components.NammaButton
import com.mindmatrix.nammovastra.ui.theme.IlkalCream
import com.mindmatrix.nammovastra.ui.theme.IlkalDeepRed
import com.mindmatrix.nammovastra.ui.theme.IlkalGold
import java.util.concurrent.TimeUnit

@Composable
fun LoginScreen(
    onNavigateToOtp: (String) -> Unit
) {
    var phoneNumber by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(IlkalDeepRed, IlkalDeepRed.copy(alpha = 0.85f), IlkalCream)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App logo / title
            Text(
                text = "ನಮ್ಮ ವಸ್ತ್ರ",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = IlkalGold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Namma Vastra",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Empowering Ilkal & Molakalmuru Weavers",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(48.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "Enter your mobile number",
                        style = MaterialTheme.typography.titleMedium,
                        color = IlkalDeepRed
                    )
                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = {
                            if (it.length <= 10) phoneNumber = it.filter { c -> c.isDigit() }
                            errorMessage = ""
                        },
                        label = { Text("Mobile Number") },
                        leadingIcon = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 8.dp)
                            ) {
                                Icon(Icons.Default.Phone, contentDescription = null, tint = IlkalDeepRed)
                                Spacer(Modifier.width(4.dp))
                                Text("+91", style = MaterialTheme.typography.bodyMedium)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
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
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    NammaButton(
                        text = "Send OTP",
                        onClick = {
                            if (phoneNumber.length != 10) {
                                errorMessage = "Please enter a valid 10-digit number"
                                return@NammaButton
                            }
                            isLoading = true
                            val fullPhone = "+91$phoneNumber"
                            val options = PhoneAuthOptions.newBuilder(FirebaseAuth.getInstance())
                                .setPhoneNumber(fullPhone)
                                .setTimeout(60L, TimeUnit.SECONDS)
                                .setActivity(context as Activity)
                                .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                                    override fun onVerificationCompleted(credential: com.google.firebase.auth.PhoneAuthCredential) {
                                        isLoading = false
                                    }
                                    override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
                                        isLoading = false
                                        errorMessage = e.message ?: "Verification failed"
                                    }
                                    override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                                        isLoading = false
                                        // Store verificationId for OTP screen
                                        OtpStore.verificationId = verificationId
                                        onNavigateToOtp(fullPhone)
                                    }
                                })
                                .build()
                            PhoneAuthProvider.verifyPhoneNumber(options)
                        },
                        isLoading = isLoading,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "By continuing, you agree to our Terms of Service",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}

// Simple singleton to pass verificationId between screens
object OtpStore {
    var verificationId: String = ""
}