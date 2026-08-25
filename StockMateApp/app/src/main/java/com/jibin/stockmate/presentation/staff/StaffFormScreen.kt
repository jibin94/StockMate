package com.jibin.stockmate.presentation.staff

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun StaffFormScreen(
	onBack: () -> Unit,
	onSaved: () -> Unit,
	viewModel: StaffFormViewModel = hiltViewModel()
) {
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()

	LaunchedEffect(Unit) {
		viewModel.saved.collect { onSaved() }
	}

	Scaffold { innerPadding ->
		Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
			Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
				TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) { Text("Back") }
				Text(
					text = if (uiState.mode == StaffFormMode.EDIT) "Edit staff" else "Add staff",
					style = MaterialTheme.typography.titleLarge,
					fontWeight = FontWeight.Bold,
					modifier = Modifier.align(Alignment.Center)
				)
			}

			if (uiState.isLoading) {
				Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
					CircularProgressIndicator()
				}
			} else {
				Column(
					modifier = Modifier
						.weight(1f)
						.verticalScroll(rememberScrollState())
						.padding(horizontal = 16.dp)
				) {
					FormField(
						label = "Name",
						value = uiState.name,
						onValueChange = viewModel::onNameChange,
						error = uiState.fieldErrors["name"]
					)

					FormField(
						label = "Email",
						value = uiState.email,
						onValueChange = viewModel::onEmailChange,
						error = uiState.fieldErrors["email"],
						keyboardType = KeyboardType.Email
					)

					FormField(
						label = if (uiState.mode == StaffFormMode.EDIT) "New password (leave blank to keep current)" else "Password",
						value = uiState.password,
						onValueChange = viewModel::onPasswordChange,
						error = uiState.fieldErrors["password"],
						keyboardType = KeyboardType.Password,
						obscure = true
					)

					FormField(
						label = "Confirm password",
						value = uiState.confirmPassword,
						onValueChange = viewModel::onConfirmPasswordChange,
						error = uiState.fieldErrors["confirmPassword"],
						keyboardType = KeyboardType.Password,
						obscure = true
					)

					if (uiState.errorMessage != null) {
						Text(
							text = uiState.errorMessage.orEmpty(),
							color = MaterialTheme.colorScheme.error,
							modifier = Modifier.padding(top = 16.dp)
						)
					}
				}

				Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
					OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Cancel") }
					Button(onClick = viewModel::save, enabled = !uiState.isSaving, modifier = Modifier.weight(1.4f)) {
						if (uiState.isSaving) {
							CircularProgressIndicator(modifier = Modifier.padding(vertical = 2.dp))
						} else {
							Text("Save staff")
						}
					}
				}
			}
		}
	}
}

@Composable
private fun FormField(
	label: String,
	value: String,
	onValueChange: (String) -> Unit,
	error: String? = null,
	keyboardType: KeyboardType = KeyboardType.Text,
	obscure: Boolean = false
) {
	// Only the plain-text case (the name field) wants auto-capitalized words; email and password
	// must stay exactly as typed.
	val capitalization = if (keyboardType == KeyboardType.Text) KeyboardCapitalization.Words else KeyboardCapitalization.None
	Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 16.dp, bottom = 6.dp))
	OutlinedTextField(
		value = value,
		onValueChange = onValueChange,
		singleLine = true,
		isError = error != null,
		visualTransformation = if (obscure) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
		keyboardOptions = KeyboardOptions(keyboardType = keyboardType, capitalization = capitalization),
		modifier = Modifier.fillMaxWidth()
	)
	if (error != null) {
		Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp))
	}
}
