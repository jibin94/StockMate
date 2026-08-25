package com.jibin.stockmate.presentation.categories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jibin.stockmate.domain.model.Category

@Composable
fun CategoriesScreen(
	onBack: () -> Unit,
	viewModel: CategoriesViewModel = hiltViewModel()
) {
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()

	Scaffold { innerPadding ->
		Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
			Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
				TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) { Text("Back") }
				Text(
					text = "Categories",
					style = MaterialTheme.typography.titleLarge,
					fontWeight = FontWeight.Bold,
					modifier = Modifier.align(Alignment.Center)
				)
				TextButton(onClick = viewModel::openAddDialog, modifier = Modifier.align(Alignment.CenterEnd)) { Text("+ Add") }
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
				uiState.categories.isEmpty() -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
					Text("No categories yet", style = MaterialTheme.typography.bodyLarge)
				}
				else -> LazyColumn(
					contentPadding = PaddingValues(16.dp),
					verticalArrangement = Arrangement.spacedBy(12.dp),
					modifier = Modifier.weight(1f)
				) {
					items(uiState.categories, key = { it.id }) { category ->
						CategoryRow(
							category = category,
							onEdit = { viewModel.openEditDialog(category) },
							onDelete = { viewModel.askDelete(category) }
						)
					}
				}
			}
		}
	}

	if (uiState.dialogOpen) {
		CategoryDialog(uiState = uiState, viewModel = viewModel)
	}

	if (uiState.deleteTarget != null) {
		DeleteCategoryDialog(uiState = uiState, viewModel = viewModel)
	}
}

@Composable
private fun CategoryRow(category: Category, onEdit: () -> Unit, onDelete: () -> Unit) {
	Card(modifier = Modifier.fillMaxWidth()) {
		Column(modifier = Modifier.padding(16.dp)) {
			Text(category.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
			if (!category.description.isNullOrBlank()) {
				Text(
					category.description,
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
					modifier = Modifier.padding(top = 4.dp)
				)
			}
			Row(modifier = Modifier.padding(top = 8.dp)) {
				TextButton(onClick = onEdit) { Text("Edit") }
				TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
			}
		}
	}
}

@Composable
private fun CategoryDialog(uiState: CategoriesUiState, viewModel: CategoriesViewModel) {
	val nameFocusRequester = remember { FocusRequester() }
	LaunchedEffect(Unit) { nameFocusRequester.requestFocus() }

	AlertDialog(
		onDismissRequest = viewModel::closeDialog,
		title = { Text(if (uiState.editingCategoryId != null) "Edit category" else "Add category") },
		text = {
			Column {
				OutlinedTextField(
					value = uiState.dialogName,
					onValueChange = viewModel::onDialogNameChange,
					label = { Text("Name") },
					isError = uiState.dialogNameError != null,
					singleLine = true,
					keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
					modifier = Modifier.fillMaxWidth().focusRequester(nameFocusRequester)
				)
				if (uiState.dialogNameError != null) {
					Text(
						uiState.dialogNameError,
						color = MaterialTheme.colorScheme.error,
						style = MaterialTheme.typography.labelSmall,
						modifier = Modifier.padding(top = 4.dp)
					)
				}
				OutlinedTextField(
					value = uiState.dialogDescription,
					onValueChange = viewModel::onDialogDescriptionChange,
					label = { Text("Description (optional)") },
					keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
					modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
				)
				if (uiState.dialogErrorMessage != null) {
					Text(
						uiState.dialogErrorMessage,
						color = MaterialTheme.colorScheme.error,
						modifier = Modifier.padding(top = 12.dp)
					)
				}
			}
		},
		confirmButton = {
			TextButton(onClick = viewModel::saveDialog, enabled = !uiState.dialogSaving) {
				if (uiState.dialogSaving) {
					CircularProgressIndicator(modifier = Modifier.padding(2.dp))
				} else {
					Text("Save")
				}
			}
		},
		dismissButton = {
			TextButton(onClick = viewModel::closeDialog) { Text("Cancel") }
		}
	)
}

@Composable
private fun DeleteCategoryDialog(uiState: CategoriesUiState, viewModel: CategoriesViewModel) {
	val target = uiState.deleteTarget ?: return
	AlertDialog(
		onDismissRequest = viewModel::cancelDelete,
		title = { Text("Delete '${target.name}'?") },
		text = {
			Column {
				Text("This can't be undone.")
				if (uiState.deleteErrorMessage != null) {
					Text(
						uiState.deleteErrorMessage,
						color = MaterialTheme.colorScheme.error,
						modifier = Modifier.padding(top = 12.dp)
					)
				}
			}
		},
		confirmButton = {
			TextButton(onClick = viewModel::confirmDelete, enabled = !uiState.deleteInProgress) {
				if (uiState.deleteInProgress) {
					CircularProgressIndicator(modifier = Modifier.padding(2.dp))
				} else {
					Text("Delete")
				}
			}
		},
		dismissButton = {
			TextButton(onClick = viewModel::cancelDelete) { Text("Cancel") }
		}
	)
}
