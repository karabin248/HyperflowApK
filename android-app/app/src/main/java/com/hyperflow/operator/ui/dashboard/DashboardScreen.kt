package com.hyperflow.operator.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hyperflow.operator.ui.components.UiState
import com.hyperflow.operator.ui.components.currentApp
import com.hyperflow.operator.ui.components.toUiState
import com.hyperflow.operator.ui.navigation.Destination
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DashboardOverview(
    val pendingApprovals: Int?,
    val queueDepth: Int?,
    val activeRuns: Int?,
)

class DashboardViewModel(
    private val app: com.hyperflow.operator.HyperflowApp,
) : ViewModel() {
    private val _state = MutableStateFlow<UiState<DashboardOverview>>(UiState.Loading)
    val state: StateFlow<UiState<DashboardOverview>> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            val approvalsResult = app.approvalsRepository.listApprovals(status = "pending", limit = 1)
            approvalsResult.fold(
                onSuccess = { approvals ->
                    val pressure = app.workflowsRepository.getSystemPressure().getOrNull()
                    _state.value = UiState.Success(
                        DashboardOverview(
                            pendingApprovals = approvals.total,
                            queueDepth = pressure?.queueDepth,
                            activeRuns = pressure?.activeRuns,
                        ),
                    )
                },
                onFailure = { _state.value = it.toUiState() },
            )
        }
    }
}

private data class MoreItem(val destination: Destination, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigate: (Destination) -> Unit,
    onNewTask: () -> Unit,
) {
    val app = currentApp()
    val viewModel: DashboardViewModel = viewModel(
        factory = viewModelFactory { initializer { DashboardViewModel(app) } },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Hyperflow Operator") }) },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (val s = state) {
                is UiState.Success -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OverviewCard("Pending approvals", s.data.pendingApprovals?.toString() ?: "—", Modifier.weight(1f)) {
                            onNavigate(Destination.Approvals)
                        }
                        OverviewCard("Queue depth", s.data.queueDepth?.toString() ?: "—", Modifier.weight(1f)) {
                            onNavigate(Destination.Metrics)
                        }
                    }
                    OverviewCard("Active workflow runs", s.data.activeRuns?.toString() ?: "—", Modifier.fillMaxWidth()) {
                        onNavigate(Destination.Workflows)
                    }
                }
                is UiState.NotConfigured -> {
                    Text(
                        "Connect to your Hyperflow server in Settings to see live status here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                is UiState.Error -> {
                    Text(s.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
                is UiState.Loading -> {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }

            Button(onClick = onNewTask, modifier = Modifier.fillMaxWidth()) {
                Text("New task")
            }

            Text("More", style = MaterialTheme.typography.titleMedium)

            val moreItems = listOf(
                MoreItem(Destination.Repositories, androidx.compose.material.icons.Icons.Filled.Storage),
                MoreItem(Destination.Agents, androidx.compose.material.icons.Icons.Filled.SmartToy),
                MoreItem(Destination.Skills, androidx.compose.material.icons.Icons.Filled.Extension),
                MoreItem(Destination.Metrics, androidx.compose.material.icons.Icons.Filled.Insights),
                MoreItem(Destination.Logs, androidx.compose.material.icons.Icons.Filled.Article),
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(180.dp),
            ) {
                items(moreItems) { item ->
                    MoreGridItem(item.destination.label, item.icon) { onNavigate(item.destination) }
                }
            }
        }
    }
}

@Composable
private fun OverviewCard(label: String, value: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MoreGridItem(label: String, icon: ImageVector, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = null)
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}
