package com.jibin.stockmate.presentation.products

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
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.jibin.stockmate.domain.model.Product
import com.jibin.stockmate.domain.model.ProductStatus
import com.jibin.stockmate.presentation.common.AccentBg
import com.jibin.stockmate.presentation.common.AccentFg
import com.jibin.stockmate.presentation.common.statusPaletteOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsScreen(
	onOpenProduct: (String) -> Unit,
	onAddProduct: () -> Unit,
	onOpenCategories: () -> Unit,
	viewModel: ProductsViewModel = hiltViewModel()
) {
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()

	// Refreshes on first display AND whenever this screen is returned to (e.g. after adding,
	// editing, or deleting a product on a nested screen) — the ViewModel stays alive across that
	// nested navigation, so resume is the natural place to pick up server-side changes.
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
			Row(
				verticalAlignment = Alignment.CenterVertically,
				modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)
			) {
				Text(
					text = "Products",
					style = MaterialTheme.typography.headlineSmall,
					modifier = Modifier.weight(1f)
				)
				// Category/product management is ADMIN-only (docs/ROLE_MANAGEMENT_ANALYSIS.md
				// decision #1) — the backend enforces this independently; hiding the entry points
				// is just so STAFF never lands on a screen where every action 403s.
				if (uiState.isAdmin) {
					TextButton(onClick = onOpenCategories) { Text("Categories") }
					TextButton(onClick = onAddProduct) {
						Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(17.dp))
						Text("Add", modifier = Modifier.padding(start = 4.dp))
					}
				}
			}

			Row(
				verticalAlignment = Alignment.CenterVertically,
				modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
			) {
				OutlinedTextField(
					value = uiState.query,
					onValueChange = viewModel::onQueryChange,
					label = { Text("Search name or SKU") },
					leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
					singleLine = true,
					modifier = Modifier.weight(1f)
				)
				TextButton(onClick = viewModel::openFilterSheet, modifier = Modifier.padding(start = 8.dp)) {
					Icon(Icons.Filled.FilterList, contentDescription = null, modifier = Modifier.size(17.dp))
					Text("Filter", modifier = Modifier.padding(start = 4.dp))
				}
			}

			Text(
				text = resultLabel(uiState),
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
				uiState.products.isEmpty() -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
					Text("No products found", style = MaterialTheme.typography.bodyLarge)
				}
				else -> LazyColumn(
					contentPadding = PaddingValues(16.dp),
					verticalArrangement = Arrangement.spacedBy(12.dp),
					modifier = Modifier.weight(1f)
				) {
					items(uiState.products, key = { it.id }) { product ->
						ProductRow(product = product, onClick = { onOpenProduct(product.id) })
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

	if (uiState.filterSheetOpen) {
		val sheetState = rememberModalBottomSheetState()
		ModalBottomSheet(onDismissRequest = viewModel::closeFilterSheet, sheetState = sheetState) {
			Column(modifier = Modifier.padding(16.dp)) {
				Text("Filter by status", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 12.dp))
				FilterOption("All", uiState.statusFilter == null) { viewModel.onStatusFilterSelected(null) }
				FilterOption("In stock", uiState.statusFilter == ProductStatus.IN_STOCK) { viewModel.onStatusFilterSelected(ProductStatus.IN_STOCK) }
				FilterOption("Low stock", uiState.statusFilter == ProductStatus.LOW_STOCK) { viewModel.onStatusFilterSelected(ProductStatus.LOW_STOCK) }
				FilterOption("Out of stock", uiState.statusFilter == ProductStatus.OUT_OF_STOCK) { viewModel.onStatusFilterSelected(ProductStatus.OUT_OF_STOCK) }
			}
		}
	}
}

private fun resultLabel(uiState: ProductsUiState): String {
	val filterSuffix = when (uiState.statusFilter) {
		ProductStatus.IN_STOCK -> " · In stock"
		ProductStatus.LOW_STOCK -> " · Low stock"
		ProductStatus.OUT_OF_STOCK -> " · Out of stock"
		null -> ""
	}
	return "${uiState.products.size} of ${uiState.totalElements} products$filterSuffix"
}

@Composable
private fun FilterOption(label: String, selected: Boolean, onClick: () -> Unit) {
	Row(
		verticalAlignment = Alignment.CenterVertically,
		modifier = Modifier
			.fillMaxWidth()
			.clickable(onClick = onClick)
			.padding(vertical = 12.dp)
	) {
		Text(
			text = label,
			style = MaterialTheme.typography.bodyLarge,
			fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
			modifier = Modifier.weight(1f)
		)
		if (selected) Text("Selected", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
	}
}

@Composable
private fun ProductRow(product: Product, onClick: () -> Unit) {
	val palette = statusPaletteOf(product.status)
	val avatarBg = if (product.status == ProductStatus.IN_STOCK) AccentBg else palette.bg
	val avatarFg = if (product.status == ProductStatus.IN_STOCK) AccentFg else palette.fg

	Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
		Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(13.dp)) {
			Box(
				modifier = Modifier
					.size(52.dp)
					.background(avatarBg, RoundedCornerShape(14.dp)),
				contentAlignment = Alignment.Center
			) {
				Text(initialsOf(product.name), color = avatarFg, fontWeight = FontWeight.Bold)
			}
			Column(modifier = Modifier.weight(1f).padding(start = 13.dp)) {
				Text(product.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
				Text(product.sku, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
				Row(modifier = Modifier.padding(top = 6.dp)) {
					Text("₹${product.price}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
					Text(" · ${product.quantity} in stock", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
				}
			}
			Box(
				modifier = Modifier
					.background(palette.bg, RoundedCornerShape(8.dp))
					.padding(horizontal = 8.dp, vertical = 5.dp)
			) {
				Text(palette.label, style = MaterialTheme.typography.labelSmall, color = palette.fg, fontWeight = FontWeight.Bold)
			}
		}
	}
}

private fun initialsOf(name: String): String =
	name.split(" ")
		.filter { it.isNotBlank() }
		.take(2)
		.mapNotNull { it.firstOrNull()?.uppercaseChar() }
		.joinToString("")
