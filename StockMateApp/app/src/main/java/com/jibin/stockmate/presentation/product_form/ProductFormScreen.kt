package com.jibin.stockmate.presentation.product_form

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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExposedDropdownMenuAnchorType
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormScreen(
	onBack: () -> Unit,
	onSaved: () -> Unit,
	viewModel: ProductFormViewModel = hiltViewModel()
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
					text = if (uiState.mode == ProductFormMode.EDIT) "Edit product" else "Add product",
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
						label = "Product name",
						value = uiState.name,
						onValueChange = viewModel::onNameChange,
						error = uiState.fieldErrors["name"]
					)

					FormField(
						label = "SKU",
						value = uiState.sku,
						onValueChange = viewModel::onSkuChange,
						error = uiState.fieldErrors["sku"],
						capitalization = KeyboardCapitalization.Characters
					)

					var categoryMenuExpanded by remember { mutableStateOf(false) }
					val selectedCategoryName = uiState.categories.firstOrNull { it.id == uiState.categoryId }?.name ?: ""
					Text("Category", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 16.dp, bottom = 6.dp))
					ExposedDropdownMenuBox(
						expanded = categoryMenuExpanded,
						onExpandedChange = { categoryMenuExpanded = it }
					) {
						OutlinedTextField(
							value = selectedCategoryName,
							onValueChange = {},
							readOnly = true,
							trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryMenuExpanded) },
							modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
						)
						ExposedDropdownMenu(
							expanded = categoryMenuExpanded,
							onDismissRequest = { categoryMenuExpanded = false }
						) {
							uiState.categories.forEach { category ->
								DropdownMenuItem(
									text = { Text(category.name) },
									onClick = {
										viewModel.onCategorySelected(category.id)
										categoryMenuExpanded = false
									}
								)
							}
						}
					}

					FormField(
						label = "Selling price",
						value = uiState.price,
						onValueChange = viewModel::onPriceChange,
						error = uiState.fieldErrors["price"],
						keyboardType = KeyboardType.Decimal
					)

					// Stock quantity is only settable at creation; editing an existing product's
					// stock goes through the dedicated stock in/out flow instead.
					if (uiState.mode == ProductFormMode.ADD) {
						FormField(
							label = "Current stock",
							value = uiState.quantity,
							onValueChange = viewModel::onQuantityChange,
							keyboardType = KeyboardType.Number
						)
					}

					FormField(
						label = "Minimum stock",
						value = uiState.minimumStock,
						onValueChange = viewModel::onMinimumStockChange,
						keyboardType = KeyboardType.Number
					)

					Text("Description", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 16.dp, bottom = 6.dp))
					OutlinedTextField(
						value = uiState.description,
						onValueChange = viewModel::onDescriptionChange,
						minLines = 3,
						keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
						modifier = Modifier.fillMaxWidth()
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
							Text("Save product")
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
	// Numeric fields ignore capitalization anyway; text fields default to Words (e.g. "Product
	// name") unless the call site needs something else (e.g. SKU uses Characters).
	capitalization: KeyboardCapitalization = KeyboardCapitalization.Words
) {
	Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 16.dp, bottom = 6.dp))
	OutlinedTextField(
		value = value,
		onValueChange = onValueChange,
		singleLine = true,
		isError = error != null,
		keyboardOptions = KeyboardOptions(keyboardType = keyboardType, capitalization = capitalization),
		modifier = Modifier.fillMaxWidth()
	)
	if (error != null) {
		Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp))
	}
}
