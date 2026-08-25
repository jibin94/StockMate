package com.jibin.stockmate.presentation.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jibin.stockmate.domain.model.User
import com.jibin.stockmate.presentation.common.AccentBg
import com.jibin.stockmate.presentation.common.AccentFg
import com.jibin.stockmate.ui.theme.RedContainer
import com.jibin.stockmate.ui.theme.RedStrong

@Composable
fun ProfileScreen(
	onLoggedOut: () -> Unit,
	viewModel: ProfileViewModel = hiltViewModel()
) {
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()

	LaunchedEffect(Unit) {
		viewModel.loggedOut.collect { onLoggedOut() }
	}

	// See DashboardScreen.kt for why this isn't the Scaffold default: the outer StockMateNavHost
	// Scaffold already owns the bottom-nav-bar inset, so the default WindowInsets.safeDrawing here
	// would double-reserve that space while still needing to keep the status bar inset (top).
	Scaffold(contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top)) { innerPadding ->
		Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
			Text(
				text = "Profile",
				style = MaterialTheme.typography.headlineSmall,
				modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
			)

			when {
				uiState.isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
					CircularProgressIndicator()
				}
				uiState.user != null -> ProfileContent(
					user = uiState.user!!,
					onLogoutClick = viewModel::askLogout
				)
				uiState.errorMessage != null -> Column(
					modifier = Modifier.fillMaxSize().padding(16.dp),
					horizontalAlignment = Alignment.CenterHorizontally,
					verticalArrangement = Arrangement.Center
				) {
					Text(uiState.errorMessage.orEmpty(), color = MaterialTheme.colorScheme.error)
					TextButton(onClick = viewModel::load) { Text("Retry") }
				}
			}
		}
	}

	if (uiState.logoutConfirmOpen) {
		AlertDialog(
			onDismissRequest = viewModel::cancelLogout,
			title = { Text("Log out?") },
			text = { Text("You'll need to sign in again to continue.") },
			confirmButton = { TextButton(onClick = viewModel::confirmLogout) { Text("Log out") } },
			dismissButton = { TextButton(onClick = viewModel::cancelLogout) { Text("Cancel") } }
		)
	}
}

@Composable
private fun ProfileContent(user: User, onLogoutClick: () -> Unit) {
	Column(
		modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
		horizontalAlignment = Alignment.CenterHorizontally
	) {
		Box(
			modifier = Modifier
				.padding(top = 16.dp)
				.size(76.dp)
				.background(AccentBg, CircleShape),
			contentAlignment = Alignment.Center
		) {
			Text(
				user.name.take(1).uppercase(),
				style = MaterialTheme.typography.headlineMedium,
				color = AccentFg
			)
		}

		Text(
			text = user.name,
			style = MaterialTheme.typography.titleLarge,
			modifier = Modifier.padding(top = 16.dp)
		)
		Text(
			text = user.email,
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant
		)
		Box(
			modifier = Modifier
				.padding(top = 8.dp)
				.background(AccentBg, RoundedCornerShape(8.dp))
				.padding(horizontal = 10.dp, vertical = 5.dp)
		) {
			Text(user.role.name, style = MaterialTheme.typography.labelSmall, color = AccentFg)
		}

		Card(modifier = Modifier.fillMaxWidth().padding(top = 32.dp)) {
			Column {
				ProfileMenuRow(icon = Icons.Filled.Person, label = "Edit profile")
				HorizontalDivider(color = MaterialTheme.colorScheme.outline)
				ProfileMenuRow(icon = Icons.Filled.Lock, label = "Change password")
			}
		}

		OutlinedButton(
			onClick = onLogoutClick,
			border = BorderStroke(1.5.dp, RedContainer),
			colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = RedStrong),
			modifier = Modifier.fillMaxWidth().padding(top = 14.dp)
		) {
			Text("Log out")
		}
	}
}

@Composable
private fun ProfileMenuRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
	Row(
		verticalAlignment = Alignment.CenterVertically,
		modifier = Modifier
			.fillMaxWidth()
			.clickable(onClick = {}) // Stub — no backend endpoint in v1 (§16 of docs/PROJECT_ARCHITECTURE.md).
			.padding(horizontal = 15.dp, vertical = 16.dp)
	) {
		Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
		Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f).padding(start = 12.dp))
		Icon(
			Icons.AutoMirrored.Filled.KeyboardArrowRight,
			contentDescription = null,
			tint = MaterialTheme.colorScheme.outline,
			modifier = Modifier.size(18.dp)
		)
	}
}
