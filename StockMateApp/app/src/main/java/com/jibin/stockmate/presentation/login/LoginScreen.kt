package com.jibin.stockmate.presentation.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jibin.stockmate.R
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
	onLoginSuccess: () -> Unit,
	viewModel: LoginViewModel = hiltViewModel()
) {
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()
	val snackbarHostState = remember { SnackbarHostState() }
	val scope = rememberCoroutineScope()

	LaunchedEffect(Unit) {
		viewModel.loginSucceeded.collect { onLoginSuccess() }
	}

	Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
		Column(
			modifier = Modifier
				.fillMaxSize()
				.padding(innerPadding)
				.padding(24.dp),
			verticalArrangement = Arrangement.Center
		) {
			Box(
				modifier = Modifier
					.size(60.dp)
					.shadow(
						elevation = 11.dp,
						shape = RoundedCornerShape(18.dp),
						ambientColor = Color.Black.copy(alpha = 0.22f),
						spotColor = Color.Black.copy(alpha = 0.22f)
					)
					.background(Color.White, RoundedCornerShape(18.dp)),
				contentAlignment = Alignment.Center
			) {
				Image(
					painter = painterResource(R.drawable.ic_stockmate_mark),
					contentDescription = null,
					modifier = Modifier.size(30.dp)
				)
			}

			Text(
				text = "StockMate",
				style = MaterialTheme.typography.headlineMedium,
				modifier = Modifier.padding(top = 22.dp)
			)
			Text(
				text = "Inventory and stock for your shop — nothing you don't need.",
				style = MaterialTheme.typography.bodyMedium,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
				modifier = Modifier.padding(top = 6.dp, bottom = 32.dp)
			)

			OutlinedTextField(
				value = uiState.email,
				onValueChange = viewModel::onEmailChange,
				label = { Text("Email") },
				singleLine = true,
				keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
				modifier = Modifier.fillMaxWidth()
			)

			OutlinedTextField(
				value = uiState.password,
				onValueChange = viewModel::onPasswordChange,
				label = { Text("Password") },
				singleLine = true,
				visualTransformation = if (uiState.passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
				keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
				trailingIcon = {
					IconButton(onClick = viewModel::onTogglePasswordVisibility) {
						Icon(
							if (uiState.passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
							contentDescription = if (uiState.passwordVisible) "Hide password" else "Show password"
						)
					}
				},
				modifier = Modifier
					.fillMaxWidth()
					.padding(top = 12.dp)
			)

			Row(modifier = Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.End) {
				TextButton(onClick = {
					scope.launch { snackbarHostState.showSnackbar("Password reset isn't available yet.") }
				}) {
					Text("Forgot password?")
				}
			}

			if (uiState.errorMessage != null) {
				Row(
					verticalAlignment = Alignment.Top,
					modifier = Modifier
						.fillMaxWidth()
						.padding(top = 8.dp)
						.background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(12.dp))
						.padding(12.dp)
				) {
					Icon(
						Icons.Filled.ErrorOutline,
						contentDescription = null,
						tint = MaterialTheme.colorScheme.error,
						modifier = Modifier.size(18.dp)
					)
					Text(
						text = uiState.errorMessage.orEmpty(),
						color = MaterialTheme.colorScheme.onErrorContainer,
						style = MaterialTheme.typography.bodyMedium,
						modifier = Modifier.padding(start = 9.dp)
					)
				}
			}

			Button(
				onClick = viewModel::login,
				enabled = !uiState.isLoading,
				modifier = Modifier
					.fillMaxWidth()
					.padding(top = 24.dp)
			) {
				if (uiState.isLoading) {
					CircularProgressIndicator(modifier = Modifier.size(20.dp))
				} else {
					Text("Log in")
				}
			}
		}
	}
}
