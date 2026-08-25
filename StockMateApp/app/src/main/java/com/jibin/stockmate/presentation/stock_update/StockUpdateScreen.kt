package com.jibin.stockmate.presentation.stock_update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jibin.stockmate.domain.model.TransactionType
import com.jibin.stockmate.domain.model.reasonsFor
import com.jibin.stockmate.presentation.common.StatusInStockFg
import com.jibin.stockmate.presentation.common.StatusOutFg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockUpdateScreen(
	onBack: () -> Unit,
	onSaved: () -> Unit,
	viewModel: StockUpdateViewModel = hiltViewModel()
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
					text = "Update stock",
					style = MaterialTheme.typography.titleLarge,
					fontWeight = FontWeight.Bold,
					modifier = Modifier.align(Alignment.Center)
				)
			}

			if (uiState.isLoading) {
				Box(modifier = Modifier.fillMaxSize()) { CircularProgressIndicator(modifier = Modifier.padding(32.dp)) }
			} else if (uiState.loadErrorMessage != null) {
				Column(modifier = Modifier.padding(16.dp)) {
					Text(uiState.loadErrorMessage.orEmpty(), color = MaterialTheme.colorScheme.error)
					TextButton(onClick = viewModel::load) { Text("Retry") }
				}
			} else {
				Column(
					modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
				) {
					var productMenuExpanded by remember { mutableStateOf(false) }
					Text("Product", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(bottom = 8.dp))
					ExposedDropdownMenuBox(expanded = productMenuExpanded, onExpandedChange = { productMenuExpanded = it }) {
						OutlinedTextField(
							value = uiState.productName,
							onValueChange = {},
							readOnly = true,
							trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = productMenuExpanded) },
							modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
						)
						ExposedDropdownMenu(
							expanded = productMenuExpanded,
							onDismissRequest = { productMenuExpanded = false }
						) {
							uiState.productOptions.forEach { product ->
								DropdownMenuItem(
									text = { Text(product.name) },
									onClick = {
										viewModel.onProductSelected(product)
										productMenuExpanded = false
									}
								)
							}
						}
					}

					Text(
						"Current stock: ${uiState.currentStock}",
						style = MaterialTheme.typography.bodyMedium,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
						modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
					)

					Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
						val inSelected = uiState.type == TransactionType.STOCK_IN
						OutlinedButton(
							onClick = { viewModel.onTypeChange(TransactionType.STOCK_IN) },
							modifier = Modifier.weight(1f)
						) {
							Text("Stock in", color = if (inSelected) StatusInStockFg else MaterialTheme.colorScheme.onSurface)
						}
						OutlinedButton(
							onClick = { viewModel.onTypeChange(TransactionType.STOCK_OUT) },
							modifier = Modifier.weight(1f)
						) {
							Text("Stock out", color = if (!inSelected) StatusOutFg else MaterialTheme.colorScheme.onSurface)
						}
					}

					Text("Quantity", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))
					Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
						OutlinedButton(onClick = viewModel::decrement) { Text("−") }
						OutlinedTextField(
							value = uiState.quantity,
							onValueChange = viewModel::onQuantityChange,
							singleLine = true,
							keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
							modifier = Modifier.weight(1f)
						)
						OutlinedButton(onClick = viewModel::increment) { Text("+") }
					}

					var reasonMenuExpanded by remember { mutableStateOf(false) }
					Text("Reason", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))
					ExposedDropdownMenuBox(expanded = reasonMenuExpanded, onExpandedChange = { reasonMenuExpanded = it }) {
						OutlinedTextField(
							value = uiState.reason.name,
							onValueChange = {},
							readOnly = true,
							trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = reasonMenuExpanded) },
							modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
						)
						ExposedDropdownMenu(
							expanded = reasonMenuExpanded,
							onDismissRequest = { reasonMenuExpanded = false }
						) {
							reasonsFor(uiState.type).forEach { reason ->
								DropdownMenuItem(
									text = { Text(reason.name) },
									onClick = {
										viewModel.onReasonChange(reason)
										reasonMenuExpanded = false
									}
								)
							}
						}
					}

					Text("Notes", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))
					OutlinedTextField(
						value = uiState.notes,
						onValueChange = viewModel::onNotesChange,
						minLines = 2,
						keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
						modifier = Modifier.fillMaxWidth()
					)

					Row(
						modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
						horizontalArrangement = Arrangement.SpaceBetween
					) {
						Column {
							Text("Current", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
							Text("${uiState.currentStock}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
						}
						Column {
							Text("After update", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
							val afterColor = if (uiState.afterStock < 0) MaterialTheme.colorScheme.error
								else if (uiState.type == TransactionType.STOCK_IN) StatusInStockFg else MaterialTheme.colorScheme.onSurface
							Text(
								if (uiState.afterStock < 0) "—" else "${uiState.afterStock}",
								style = MaterialTheme.typography.titleLarge,
								fontWeight = FontWeight.Bold,
								color = afterColor
							)
						}
					}

					if (uiState.errorMessage != null) {
						Text(
							uiState.errorMessage.orEmpty(),
							color = MaterialTheme.colorScheme.error,
							modifier = Modifier.padding(top = 16.dp)
						)
					}
				}

				Button(
					onClick = viewModel::submit,
					enabled = !uiState.isSaving, // disabled while saving so a slow request can't be double-submitted
					modifier = Modifier.fillMaxWidth().padding(16.dp)
				) {
					if (uiState.isSaving) {
						CircularProgressIndicator(modifier = Modifier.width(20.dp).padding(vertical = 2.dp))
					} else {
						Text("Update stock")
					}
				}
			}
		}
	}
}
