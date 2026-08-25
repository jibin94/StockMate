package com.jibin.stockmate.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.North
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jibin.stockmate.domain.model.Product
import com.jibin.stockmate.domain.model.StockTransaction
import com.jibin.stockmate.domain.model.TransactionType
import com.jibin.stockmate.presentation.common.AccentBg
import com.jibin.stockmate.presentation.common.AccentFg
import com.jibin.stockmate.presentation.common.StatusInStockBg
import com.jibin.stockmate.presentation.common.StatusInStockFg
import com.jibin.stockmate.presentation.common.StatusLowBg
import com.jibin.stockmate.presentation.common.StatusLowFg
import com.jibin.stockmate.presentation.common.StatusOutBg
import com.jibin.stockmate.presentation.common.StatusOutFg
import com.jibin.stockmate.presentation.common.statusPaletteOf
import java.time.LocalTime

@Composable
fun DashboardScreen(
	onOpenProfile: () -> Unit,
	onOpenProduct: (String) -> Unit,
	onViewStock: () -> Unit,
	onQuickStockIn: () -> Unit,
	onAddProduct: () -> Unit,
	viewModel: DashboardViewModel = hiltViewModel()
) {
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()

	val lifecycleOwner = LocalLifecycleOwner.current
	// Re-fetch every time this screen comes back into view (e.g. returning from stock update or
	// product edit), not just on first composition — otherwise the stats/lists here go stale as
	// soon as the user does anything elsewhere and comes back.
	DisposableEffect(lifecycleOwner) {
		val observer = LifecycleEventObserver { _, event ->
			if (event == Lifecycle.Event.ON_RESUME) viewModel.load()
		}
		lifecycleOwner.lifecycle.addObserver(observer)
		onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
	}

	// The outer StockMateNavHost Scaffold already reserves space for the bottom nav bar (and only
	// forwards that bottom inset down to us) — but it has no top bar, so the status bar inset is
	// never otherwise applied. Keep just the top side here; a full WindowInsets.safeDrawing default
	// would double up the bottom nav bar space again, and a fully-zeroed one would let content draw
	// under the status bar.
	Scaffold(contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top)) { innerPadding ->
		Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
			DashboardHeader(userName = uiState.userName, onOpenProfile = onOpenProfile)

			when {
				uiState.isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
					CircularProgressIndicator()
				}
				uiState.errorMessage != null -> Column(
					modifier = Modifier.fillMaxSize().padding(16.dp),
					horizontalAlignment = Alignment.CenterHorizontally,
					verticalArrangement = Arrangement.Center
				) {
					Text(uiState.errorMessage.orEmpty(), color = MaterialTheme.colorScheme.error)
					TextButton(onClick = viewModel::load) { Text("Retry") }
				}
				else -> Column(
					modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
				) {
					Column(modifier = Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
						Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
							StatCard(label = "Total products", value = "${uiState.totalProducts}", modifier = Modifier.weight(1f))
							StatCard(label = "Total stock", value = "${uiState.totalStock}", modifier = Modifier.weight(1f))
						}
						Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
							StatCard(
								label = "Low stock", value = "${uiState.lowStockCount}", modifier = Modifier.weight(1f),
								containerColor = StatusLowBg, contentColor = StatusLowFg
							)
							StatCard(label = "Today's changes", value = "${uiState.todayChangeCount}", modifier = Modifier.weight(1f))
						}
						// Admin-only stat — staff headcount isn't relevant to a STAFF user's own
						// workflow (docs/ROLE_MANAGEMENT_ANALYSIS.md §7).
						if (uiState.isAdmin) {
							StatCard(label = "Total staff", value = "${uiState.totalStaff}", modifier = Modifier.fillMaxWidth())
						}
					}

					Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
						Button(onClick = onQuickStockIn, modifier = Modifier.weight(1f)) {
							Icon(Icons.Filled.North, contentDescription = null, modifier = Modifier.size(17.dp))
							Text("Stock in", modifier = Modifier.padding(start = 6.dp))
						}
						// Product creation is ADMIN-only (docs/ROLE_MANAGEMENT_ANALYSIS.md decision #1).
						if (uiState.isAdmin) {
							OutlinedButton(onClick = onAddProduct, modifier = Modifier.weight(1f)) {
								Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(17.dp))
								Text("Add product", modifier = Modifier.padding(start = 6.dp))
							}
						}
					}

					Text(
						text = "Needs restocking",
						style = MaterialTheme.typography.titleSmall,
						modifier = Modifier.padding(top = 24.dp, bottom = 12.dp)
					)
					if (uiState.lowStockProducts.isEmpty()) {
						Text(
							"Everything is above minimum stock.",
							style = MaterialTheme.typography.bodyMedium,
							color = MaterialTheme.colorScheme.onSurfaceVariant
						)
					} else {
						Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
							uiState.lowStockProducts.forEach { product ->
								LowStockRow(product = product, onClick = { onOpenProduct(product.id) })
							}
						}
					}

					Row(
						verticalAlignment = Alignment.CenterVertically,
						modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 4.dp)
					) {
						Text(
							text = "Recent activity",
							style = MaterialTheme.typography.titleSmall,
							modifier = Modifier.weight(1f)
						)
						TextButton(onClick = onViewStock) { Text("See all") }
					}
					if (uiState.recentTransactions.isEmpty()) {
						Text(
							"No stock activity yet.",
							style = MaterialTheme.typography.bodyMedium,
							color = MaterialTheme.colorScheme.onSurfaceVariant,
							modifier = Modifier.padding(bottom = 16.dp)
						)
					} else {
						Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(bottom = 16.dp)) {
							uiState.recentTransactions.forEach { transaction ->
								RecentTransactionRow(transaction)
							}
						}
					}
				}
			}
		}
	}
}

@Composable
private fun DashboardHeader(userName: String, onOpenProfile: () -> Unit) {
	val greeting = remember {
		when (LocalTime.now().hour) {
			in 5..11 -> "Good morning,"
			in 12..16 -> "Good afternoon,"
			else -> "Good evening,"
		}
	}
	Row(
		verticalAlignment = Alignment.CenterVertically,
		modifier = Modifier
			.fillMaxWidth()
			.background(MaterialTheme.colorScheme.surface)
			.padding(horizontal = 20.dp, vertical = 18.dp)
	) {
		Column(modifier = Modifier.weight(1f)) {
			Text(greeting, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
			Text(
				userName.ifBlank { "…" },
				style = MaterialTheme.typography.titleLarge,
				modifier = Modifier.padding(top = 2.dp)
			)
		}
		Box(
			modifier = Modifier
				.size(44.dp)
				.clickable(onClick = onOpenProfile)
				.background(AccentBg, CircleShape),
			contentAlignment = Alignment.Center
		) {
			Text(
				userName.take(1).uppercase().ifBlank { "?" },
				style = MaterialTheme.typography.titleMedium,
				color = AccentFg
			)
		}
	}
}

@Composable
private fun StatCard(
	label: String,
	value: String,
	modifier: Modifier = Modifier,
	containerColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surface,
	contentColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
	Card(
		modifier = modifier,
		colors = CardDefaults.cardColors(containerColor = containerColor),
		border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
	) {
		Column(modifier = Modifier.padding(16.dp)) {
			Text(label, style = MaterialTheme.typography.labelMedium, color = contentColor.copy(alpha = 0.75f))
			Text(value, style = MaterialTheme.typography.headlineSmall, color = contentColor, modifier = Modifier.padding(top = 6.dp))
		}
	}
}

@Composable
private fun LowStockRow(product: Product, onClick: () -> Unit) {
	val palette = statusPaletteOf(product.status)
	Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
		Row(
			modifier = Modifier.padding(13.dp).fillMaxWidth(),
			verticalAlignment = Alignment.CenterVertically
		) {
			Column(modifier = Modifier.weight(1f)) {
				Text(product.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
				Text(
					"${product.sku} · min ${product.minimumStock}",
					style = MaterialTheme.typography.labelSmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
			Box(modifier = Modifier.background(palette.bg, RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
				Text("${product.quantity} left", style = MaterialTheme.typography.labelSmall, color = palette.fg, fontWeight = FontWeight.Bold)
			}
		}
	}
}

@Composable
private fun RecentTransactionRow(transaction: StockTransaction) {
	val isIn = transaction.type == TransactionType.STOCK_IN
	val fg = if (isIn) StatusInStockFg else StatusOutFg
	val bg = if (isIn) StatusInStockBg else StatusOutBg
	val sign = if (isIn) "+" else "−"

	Card(modifier = Modifier.fillMaxWidth()) {
		Row(modifier = Modifier.padding(13.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
			Column(modifier = Modifier.weight(1f)) {
				Text(transaction.productName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
				Row(modifier = Modifier.padding(top = 5.dp), verticalAlignment = Alignment.CenterVertically) {
					Box(modifier = Modifier.background(bg, RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 3.dp)) {
						Text(transaction.type.name.replace('_', ' '), style = MaterialTheme.typography.labelSmall, color = fg, fontWeight = FontWeight.Bold)
					}
					Text(
						" ${transaction.reason.name.replace('_', ' ')} · ${transaction.createdByName}",
						style = MaterialTheme.typography.labelSmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant
					)
				}
			}
			Text("$sign${transaction.quantity}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = fg)
		}
	}
}
