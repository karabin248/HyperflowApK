package com.hyperflow.operator.ui.logs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hyperflow.operator.data.network.dto.AuditLogEntryDto
import com.hyperflow.operator.data.network.dto.LogEntryDto
import com.hyperflow.operator.data.repository.MiscRepository
import com.hyperflow.operator.ui.components.UiState
import com.hyperflow.operator.ui.components.UiStateScaffold
import com.hyperflow.operator.ui.components.currentApp
import com.hyperflow.operator.ui.components.toUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LogsViewModel(private val repo: MiscRepository) : ViewModel() {
    private val _auditState = MutableStateFlow<UiState<List<AuditLogEntryDto>>>(UiState.Loading)
    val auditState: StateFlow<UiState<List<AuditLogEntryDto>>> = _auditState.asStateFlow()

    private val _logsState = MutableStateFlow<UiState<List<LogEntryDto>>>(UiState.Loading)
    val logsState: StateFlow<UiState<List<LogEntryDto>>> = _logsState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _auditState.value = UiState.Loading
            repo.getAuditLogs().fold(
                onSuccess = { _auditState.value = UiState.Success(it.logs) },
                onFailure = { _auditState.value = it.toUiState() },
            )
        }
        viewModelScope.launch {
            _logsState.value = UiState.Loading
            repo.getLogs().fold(
                onSuccess = { _logsState.value = UiState.Success(it.logs) },
                onFailure = { _logsState.value = it.toUiState() },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogsScreen(onGoToSettings: () -> Unit) {
    val app = currentApp()
    val viewModel: LogsViewModel = viewModel(
        factory = viewModelFactory { initializer { LogsViewModel(app.miscRepository) } },
    )
    var tab by remember { mutableStateOf(0) }
    val auditState by viewModel.auditState.collectAsStateWithLifecycle()
    val logsState by viewModel.logsState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Logs") }) },
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Audit log") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Agent logs") })
            }

            if (tab == 0) {
                UiStateScaffold(
                    state = auditState,
                    onRetry = viewModel::refresh,
                    onGoToSettings = onGoToSettings,
                    emptyCheck = { it.isEmpty() },
                    emptyMessage = "No audit entries",
                ) { entries ->
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(entries) { entry ->
                            ListItem(
                                headlineContent = { Text(entry.action ?: "—") },
                                supportingContent = { Text("${entry.actorId ?: "system"} · ${entry.createdAt ?: ""}") },
                            )
                        }
                    }
                }
            } else {
                UiStateScaffold(
                    state = logsState,
                    onRetry = viewModel::refresh,
                    onGoToSettings = onGoToSettings,
                    emptyCheck = { it.isEmpty() },
                    emptyMessage = "No log entries",
                ) { entries ->
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(entries) { entry ->
                            Text(
                                "[${entry.level ?: "info"}] ${entry.message ?: ""}",
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }
    }
}
