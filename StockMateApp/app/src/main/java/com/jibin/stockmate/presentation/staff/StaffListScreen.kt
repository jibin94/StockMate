package com.jibin.stockmate.presentation.staff

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jibin.stockmate.domain.model.StaffMember
import com.jibin.stockmate.domain.model.UserStatus
import com.jibin.stockmate.presentation.common.StatusInStockBg
import com.jibin.stockmate.presentation.common.StatusInStockFg
import com.jibin.stockmate.presentation.common.StatusOutBg
import com.jibin.stockmate.presentation.common.StatusOutFg

@Composable
fun StaffListScreen(
	onAddStaff: () -> Unit,
	onOpenStaff: (String) -> Unit,
	viewModel: StaffListViewModel = hiltViewModel()
) {
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()

	// Reload on every resume rather than just on first composition — this is how the list picks up
	// a newly added/edited staff member when popping back from StaffFormScreen, since there's no
	// shared cache/event bus between the two screens' ViewModels.
	val lifecycleOwner = LocalLifecycleOwner.current
	DisposableEffect(lifecycleOwner) {
		val observer = LifecycleEventObserver { _, event ->
			if (event == Lifecycle.Event.ON_RESUME) viewModel.load()
		}
		lifecycleOwner.lifecycle.addObserver(observer)
		onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
	}

	// See DashboardScreen.kt for why this isn't the Scaffold default: the outer StockMateNavHost
	// Scaffold already owns the bottom-nav-bar inset, so the default WindowInsets.safeDrawing here
	// would double-reserve that space while still needing to keep the status bar inset (top).
	Scaffold(contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top)) { innerPadding ->
		Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
			Row(
				verticalAlignment = Alignment.CenterVertically,
				modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)
			) {
				Text(text = "Staff", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
				TextButton(onClick = onAddStaff) {
					Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(17.dp))
					Text("Add", modifier = Modifier.padding(start = 4.dp))
				}
			}

			if (uiState.errorMessage != null) {
				Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
					Text(uiState.errorMessage.orEmpty(), color = MaterialTheme.colorScheme.error)
					TextButton(onClick = viewModel::load) { Text("Retry") }
				}
			}

			when {
				uiState.isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
					CircularProgressIndicator()
				}
				uiState.staff.isEmpty() -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
					Text("No staff accounts yet", style = MaterialTheme.typography.bodyLarge)
				}
				else -> LazyColumn(
					contentPadding = PaddingValues(16.dp),
					verticalArrangement = Arrangement.spacedBy(12.dp),
					modifier = Modifier.weight(1f)
				) {
					items(uiState.staff, key = { it.id }) { member ->
						StaffRow(
							member = member,
							statusChangePending = uiState.statusChangeInProgressId == member.id,
							onClick = { onOpenStaff(member.id) },
							onToggleStatus = { viewModel.toggleStatus(member) }
						)
					}
				}
			}
		}
	}
}

@Composable
private fun StaffRow(
	member: StaffMember,
	statusChangePending: Boolean,
	onClick: () -> Unit,
	onToggleStatus: () -> Unit
) {
	val isActive = member.status == UserStatus.ACTIVE
	val fg = if (isActive) StatusInStockFg else StatusOutFg
	val bg = if (isActive) StatusInStockBg else StatusOutBg

	Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
		Row(modifier = Modifier.padding(13.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
			Column(modifier = Modifier.weight(1f)) {
				Text(member.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
				Text(
					member.email,
					style = MaterialTheme.typography.labelSmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
					modifier = Modifier.padding(top = 2.dp)
				)
				Box(
					modifier = Modifier
						.padding(top = 6.dp)
						.background(bg, RoundedCornerShape(6.dp))
						.padding(horizontal = 8.dp, vertical = 3.dp)
				) {
					Text(member.status.name, style = MaterialTheme.typography.labelSmall, color = fg, fontWeight = FontWeight.Bold)
				}
			}
			if (statusChangePending) {
				CircularProgressIndicator(modifier = Modifier.size(24.dp))
			} else {
				Switch(checked = isActive, onCheckedChange = { onToggleStatus() })
			}
		}
	}
}
