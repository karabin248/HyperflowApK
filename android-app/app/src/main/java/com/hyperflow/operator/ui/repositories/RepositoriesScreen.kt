package com.hyperflow.operator.ui.repositories

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hyperflow.operator.data.network.dto.RepositoryDto
import com.hyperflow.operator.data.network.dto.RepositoryListResponse
import com.hyperflow.operator.data.repository.RepositoriesRepository
import com.hyperflow.operator.ui.components.UiState
import com.hyperflow.operator.ui.components.UiStateScaffold
import com.hyperflow.operator.ui.components.currentApp
import com.hyperflow.operator.ui.components.toUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RepositoriesViewModel(private val repo: RepositoriesRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<RepositoryListResponse>>(UiState.Loading)
    val state: StateFlow<UiState<RepositoryListResponse>> = _state.asStateFlow()

    private val _scanning = MutableStateFlow(false)
    val scanning: StateFlow<Boolean> = _scanning.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            repo.listRepositories().fold(
                onSuccess = { _state.value = UiState.Success(it) },
                onFailure = { _state.value = it.toUiState() },
            )
        }
    }

    fun scan(url: String) {
        viewModelScope.launch {
            _scanning.value = true
            repo.scanRepository(url)
            _scanning.value = false
            refresh()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepositoriesScreen(onGoToSettings: () -> Unit) {
    val app = currentApp()
    val viewModel: RepositoriesViewModel = viewModel(
        factory = viewModelFactory { initializer { RepositoriesViewModel(app.repositoriesRepository) } },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scanning by viewModel.scanning.collectAsStateWithLifecycle()
    var showScanDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Repositories") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showScanDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Scan repository")
            }
        },
    ) { padding ->
        UiStateScaffold(
            state = state,
            onRetry = viewModel::refresh,
            onGoToSettings = onGoToSettings,
            modifier = Modifier.padding(padding),
            emptyCheck = { it.repositories.isEmpty() },
            emptyMessage = "No repositories scanned yet",
        ) { data ->
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(data.repositories, key = { it.id }) { repository ->
                    RepositoryRow(repository)
                }
            }
        }
    }

    if (showScanDialog) {
        var url by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showScanDialog = false },
            title = { Text("Scan repository") },
            text = {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Repository URL") },
                    placeholder = { Text("https://github.com/org/repo") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.scan(url); showScanDialog = false },
                    enabled = url.isNotBlank() && !scanning,
                ) { Text("Scan") }
            },
            dismissButton = {
                TextButton(onClick = { showScanDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun RepositoryRow(repository: RepositoryDto) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(repository.name.ifBlank { repository.url }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(repository.url, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            repository.language?.let {
                Spacer(Modifier.height(4.dp))
                AssistChip(onClick = {}, label = { Text(it) })
            }
        }
    }
}
