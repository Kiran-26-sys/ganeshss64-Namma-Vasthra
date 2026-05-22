package com.mindmatrix.nammovastra.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mindmatrix.nammovastra.data.model.UiState
import com.mindmatrix.nammovastra.data.model.WeaverType
import com.mindmatrix.nammovastra.ui.components.NammaButton
import com.mindmatrix.nammovastra.ui.components.NammaTopBar
import com.mindmatrix.nammovastra.ui.theme.IlkalDeepRed
import com.mindmatrix.nammovastra.viewmodel.AuthViewModel

@Composable
fun ProfileSetupScreen(
    onProfileSaved: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val displayName by viewModel.displayName.collectAsState()
    val village by viewModel.village.collectAsState()
    val weaverType by viewModel.weaverType.collectAsState()
    val whatsappNumber by viewModel.whatsappNumber.collectAsState()
    val yearsOfExperience by viewModel.yearsOfExperience.collectAsState()
    val profileState by viewModel.profileState.collectAsState()

    LaunchedEffect(profileState) {
        if (profileState is UiState.Success) onProfileSaved()
    }

    Scaffold(
        topBar = { NammaTopBar(title = "Setup Your Profile") }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Tell us about yourself",
                style = MaterialTheme.typography.headlineSmall,
                color = IlkalDeepRed
            )

            OutlinedTextField(
                value = displayName,
                onValueChange = { viewModel.displayName.value = it },
                label = { Text("Full Name *") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IlkalDeepRed)
            )

            OutlinedTextField(
                value = village,
                onValueChange = { viewModel.village.value = it },
                label = { Text("Village / Town *") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IlkalDeepRed)
            )

            OutlinedTextField(
                value = whatsappNumber,
                onValueChange = { viewModel.whatsappNumber.value = it },
                label = { Text("WhatsApp Number (for buyer contact)") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IlkalDeepRed)
            )

            OutlinedTextField(
                value = yearsOfExperience,
                onValueChange = { viewModel.yearsOfExperience.value = it },
                label = { Text("Years of Weaving Experience") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IlkalDeepRed)
            )

            // Weaver type selector
            Text("I am a:", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WeaverType.entries.forEach { type ->
                    FilterChip(
                        selected = weaverType == type,
                        onClick = { viewModel.weaverType.value = type },
                        label = { Text(type.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IlkalDeepRed,
                            selectedLabelColor = androidx.compose.ui.graphics.Color.White
                        )
                    )
                }
            }

            if (profileState is UiState.Error) {
                Text(
                    text = (profileState as UiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(Modifier.height(8.dp))

            NammaButton(
                text = "Save Profile & Continue",
                onClick = { viewModel.saveProfile() },
                enabled = displayName.isNotBlank() && village.isNotBlank(),
                isLoading = profileState is UiState.Loading,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}