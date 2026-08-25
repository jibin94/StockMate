package com.jibin.stockmate.presentation.product_details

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.North
import androidx.compose.material.icons.filled.South
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import com.jibin.stockmate.domain.model.Product
import com.jibin.stockmate.presentation.common.StatusInStockBg
import com.jibin.stockmate.presentation.common.StatusInStockFg
import com.jibin.stockmate.presentation.common.StatusOutBg
import com.jibin.stockmate.presentation.common.StatusOutFg
import com.jibin.stockmate.presentation.common.statusPaletteOf

@Composable
fun ProductDetailsScreen(
	onBack: () -> Unit,
	onEdit: (String) -> Unit,
	onDeleted: () -> Unit,
	onAddStock: (String) -> Unit,
	onRemoveStock: (String) -> Unit,
	viewModel: ProductDetailsViewModel = hiltViewModel()
) {
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()

	LaunchedEffect(Unit) {
		viewModel.deleted.collect { onDeleted() }
	}

	// Reloads on first display and every time this screen is returned to (e.g. after Edit saves
	// a change) — see ProductsScreen for the same pattern and why ON_RESUME is the right hook.
	val lifecycleOwner = LocalLifecycleOwner.current
	DisposableEffect(lifecycleOwner) {
		val observer = LifecycleEventObserver { _, event ->
			if (event == Lifecycle.Event.ON_RESUME) viewModel.load()
		}
		lifecycleOwner.lifecycle.addObserver(observer)
		onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
	}

	Scaffold { innerPadding ->
		Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
			Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
				TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) { Text("Back") }
				Text(
					text = "Product details",
					style = MaterialTheme.typography.titleLarge,
					fontWeight = FontWeight.Bold,
					modifier = Modifier.align(Alignment.Center)
				)
			}

			when {
				uiState.isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
					CircularProgressIndicator()
				}
				uiState.product != null -> ProductDetailsContent(
					product = uiState.product!!,
					isAdmin = uiState.isAdmin,
					deleteInProgress = uiState.deleteInProgress,
					onAddStock = { onAddStock(uiState.product!!.id) },
					onRemoveStock = { onRemoveStock(uiState.product!!.id) },
					onEdit = { onEdit(uiState.product!!.id) },
					onDelete = viewModel::askDelete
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

	if (uiState.confirmDeleteOpen) {
		AlertDialog(
			onDismissRequest = viewModel::cancelDelete,
			title = { Text("Delete this product?") },
			text = { Text("This can't be undone. Its stock history will be kept for the record.") },
			confirmButton = { TextButton(onClick = viewModel::confirmDelete) { Text("Delete") } },
			dismissButton = { TextButton(onClick = viewModel::cancelDelete) { Text("Cancel") } }
		)
	}
}

@Composable
private fun ProductDetailsContent(
	product: Product,
	isAdmin: Boolean,
	deleteInProgress: Boolean,
	onAddStock: () -> Unit,
	onRemoveStock: () -> Unit,
	onEdit: () -> Unit,
	onDelete: () -> Unit
) {
	val palette = statusPaletteOf(product.status)

	Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
		Row(verticalAlignment = Alignment.Top) {
			Text(
				text = product.name,
				style = MaterialTheme.typography.headlineSmall,
				fontWeight = FontWeight.Bold,
				modifier = Modifier.weight(1f)
			)
			Box(modifier = Modifier.background(palette.bg, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 5.dp)) {
				Text(palette.label, color = palette.fg, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
			}
		}
		Text(
			text = "${product.sku} · ${product.categoryName}",
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
			modifier = Modifier.padding(top = 4.dp)
		)

		Row(modifier = Modifier.fillMaxWidth().padding(top = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
			DetailStat(label = "Price", value = "₹${product.price}", modifier = Modifier.weight(1f))
			DetailStat(label = "In stock", value = "${product.quantity}", valueColor = palette.fg, modifier = Modifier.weight(1f))
			DetailStat(label = "Min level", value = "${product.minimumStock}", modifier = Modifier.weight(1f))
		}

		if (!product.description.isNullOrBlank()) {
			Text(
				text = product.description,
				style = MaterialTheme.typography.bodyMedium,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
				modifier = Modifier.padding(top = 18.dp)
			)
		}

		Row(modifier = Modifier.fillMaxWidth().padding(top = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
			Button(
				onClick = onAddStock,
				colors = ButtonDefaults.buttonColors(containerColor = StatusInStockBg, contentColor = StatusInStockFg),
				modifier = Modifier.weight(1f)
			) {
				Icon(Icons.Filled.North, contentDescription = null, modifier = Modifier.size(16.dp))
				Text("Add stock", modifier = Modifier.padding(start = 6.dp))
			}
			Button(
				onClick = onRemoveStock,
				colors = ButtonDefaults.buttonColors(containerColor = StatusOutBg, contentColor = StatusOutFg),
				modifier = Modifier.weight(1f)
			) {
				Icon(Icons.Filled.South, contentDescription = null, modifier = Modifier.size(16.dp))
				Text("Remove stock", modifier = Modifier.padding(start = 6.dp))
			}
		}
		// Edit/delete are ADMIN-only, enforced by the backend independently (docs/
		// ROLE_MANAGEMENT_ANALYSIS.md decision #1) — hidden here just so STAFF isn't shown actions
		// that would 403.
		if (isAdmin) {
			OutlinedButton(onClick = onEdit, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) { Text("Edit product") }
			Button(
				onClick = onDelete,
				enabled = !deleteInProgress,
				colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
				modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
			) {
				if (deleteInProgress) {
					CircularProgressIndicator(modifier = Modifier.padding(vertical = 2.dp), color = MaterialTheme.colorScheme.onError)
				} else {
					Text("Delete product")
				}
			}
		}
	}
}

@Composable
private fun DetailStat(label: String, value: String, modifier: Modifier = Modifier, valueColor: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified) {
	Column(
		modifier = modifier
			.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
			.padding(12.dp)
	) {
		Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
		Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = valueColor, modifier = Modifier.padding(top = 4.dp))
	}
}
