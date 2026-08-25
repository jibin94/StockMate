package com.jibin.stockmate.presentation.stock

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.North
import androidx.compose.material.icons.filled.South
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jibin.stockmate.domain.model.StockTransaction
import com.jibin.stockmate.domain.model.TransactionType
import com.jibin.stockmate.presentation.common.StatusInStockBg
import com.jibin.stockmate.presentation.common.StatusInStockFg
import com.jibin.stockmate.presentation.common.StatusOutBg
import com.jibin.stockmate.presentation.common.StatusOutFg

@Composable
fun StockScreen(
	onQuickStockIn: () -> Unit,
	onQuickStockOut: () -> Unit,
	viewModel: StockViewModel = hiltViewModel()
) {
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()

	val lifecycleOwner = LocalLifecycleOwner.current
	DisposableEffect(lifecycleOwner) {
		val observer = LifecycleEventObserver { _, event ->
			if (event == Lifecycle.Event.ON_RESUME) viewModel.retry()
		}
		lifecycleOwner.lifecycle.addObserver(observer)
		onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
	}

	// See DashboardScreen.kt for why this isn't the Scaffold default: the outer StockMateNavHost
	// Scaffold already owns the bottom-nav-bar inset, so the default WindowInsets.safeDrawing here
	// would double-reserve that space while still needing to keep the status bar inset (top).
	Scaffold(contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top)) { innerPadding ->
		Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
			Text(
				text = "Stock",
				style = MaterialTheme.typography.headlineSmall,
				modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
			)

			Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
				Button(onClick = onQuickStockIn, modifier = Modifier.weight(1f)) {
					Icon(Icons.Filled.North, contentDescription = null, modifier = Modifier.size(17.dp))
					Text("Stock in", modifier = Modifier.padding(start = 6.dp))
				}
				OutlinedButton(onClick = onQuickStockOut, modifier = Modifier.weight(1f)) {
					Icon(Icons.Filled.South, contentDescription = null, modifier = Modifier.size(17.dp))
					Text("Stock out", modifier = Modifier.padding(start = 6.dp))
				}
			}

			OutlinedTextField(
				value = uiState.query,
				onValueChange = viewModel::onQueryChange,
				label = { Text("Search transactions by product") },
				singleLine = true,
				modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
			)

			Text(
				text = "${uiState.transactions.size} of ${uiState.totalElements} transactions",
				style = MaterialTheme.typography.labelMedium,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
				modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
			)

			if (uiState.errorMessage != null) {
				Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
					Text(uiState.errorMessage.orEmpty(), color = MaterialTheme.colorScheme.error)
					TextButton(onClick = viewModel::retry) { Text("Retry") }
				}
			}

			when {
				uiState.isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
					CircularProgressIndicator()
				}
				uiState.transactions.isEmpty() -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
					Text("No transactions match", style = MaterialTheme.typography.bodyLarge)
				}
				else -> LazyColumn(
					contentPadding = PaddingValues(16.dp),
					verticalArrangement = Arrangement.spacedBy(12.dp),
					modifier = Modifier.weight(1f)
				) {
					items(uiState.transactions, key = { it.id }) { transaction ->
						TransactionRow(transaction)
					}
					if (uiState.hasMore) {
						item {
							Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
								if (uiState.isLoadingMore) {
									CircularProgressIndicator(modifier = Modifier.padding(16.dp).size(24.dp))
								} else {
									TextButton(onClick = viewModel::loadNextPage) { Text("Load more") }
								}
							}
						}
					}
				}
			}
		}
	}
}

@Composable
private fun TransactionRow(transaction: StockTransaction) {
	val isIn = transaction.type == TransactionType.STOCK_IN
	val fg = if (isIn) StatusInStockFg else StatusOutFg
	val bg = if (isIn) StatusInStockBg else StatusOutBg
	val sign = if (isIn) "+" else "−"

	Card(modifier = Modifier.fillMaxWidth()) {
		Row(modifier = Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
			Column(modifier = Modifier.weight(1f)) {
				Text(transaction.productName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
				Row(modifier = Modifier.padding(top = 5.dp), verticalAlignment = Alignment.CenterVertically) {
					Box(modifier = Modifier.background(bg, RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 3.dp)) {
						Text(transaction.type.name.replace('_', ' '), style = MaterialTheme.typography.labelSmall, color = fg, fontWeight = FontWeight.Bold)
					}
					Text(
						" ${transaction.reason.name.replace('_', ' ')} · ${transaction.createdAt?.take(16)?.replace('T', ' ') ?: ""} · ${transaction.createdByName}",
						style = MaterialTheme.typography.labelSmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant
					)
				}
			}
			Column(horizontalAlignment = Alignment.End) {
				Text("$sign${transaction.quantity}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = fg)
				Text(
					"${transaction.newStock} left",
					style = MaterialTheme.typography.labelSmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
		}
	}
}
