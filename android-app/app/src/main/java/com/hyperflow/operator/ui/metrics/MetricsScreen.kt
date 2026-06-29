package com.hyperflow.operator.ui.metrics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.hyperflow.operator.data.network.dto.MpsProfileDto
import com.hyperflow.operator.data.network.dto.SystemPressureResponse
import com.hyperflow.operator.data.repository.MiscRepository
import com.hyperflow.operator.data.repository.WorkflowsRepository
import com.hyperflow.operator.ui.components.UiState
import com.hyperflow.operator.ui.components.UiStateScaffold
import com.hyperflow.operator.ui.components.currentApp
import com.hyperflow.operator.ui.components.toUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonElement

data class MetricsUiData(
    val pressure: SystemPressureResponse?,
    val mpsProfiles: List<MpsProfileDto>,
    val codingAgentMetrics: JsonElement?,
)

class MetricsViewModel(
    private val workflowsRepo: WorkflowsRepository,
    private val miscRepo: MiscRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<UiState<MetricsUiData>>(UiState.Loading)
    val state: StateFlow<UiState<MetricsUiData>> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            val pressureResult = workflowsRepo.getSystemPressure()
            pressureResult.fold(
                onSuccess = { pressure ->
                    val profiles = workflowsRepo.getMpsProfiles().getOrNull()?.profiles ?: emptyList()
                    val metrics = miscRepo.getCodingAgentMetrics().getOrNull()
                    _state.value = UiState.Success(MetricsUiData(pressure, profiles, metrics))
                },
                onFailure = { _state.value = it.toUiState() },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetricsScreen(onGoToSettings: () -> Unit) {
    val app = currentApp()
    val viewModel: MetricsViewModel = viewModel(
        factory = viewModelFactory { initializer { MetricsViewModel(app.workflowsRepository, app.miscRepository) } },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Metrics") }) },
    ) { padding ->
        UiStateScaffold(
            state = state,
            onRetry = viewModel::refresh,
            onGoToSettings = onGoToSettings,
            modifier = Modifier.padding(padding),
        ) { data ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text("System pressure", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard("Active runs", data.pressure?.activeRuns?.toString() ?: "—", Modifier.weight(1f))
                    MetricCard("Queue depth", data.pressure?.queueDepth?.toString() ?: "—", Modifier.weight(1f))
                }
                data.pressure?.pressure?.let {
                    MetricCard("Pressure level", it, Modifier.fillMaxWidth())
                }

                if (data.mpsProfiles.isNotEmpty()) {
                    Text("MPS profiles", style = MaterialTheme.typography.titleMedium)
                    data.mpsProfiles.forEach { profile ->
                        ListItem(
                            headlineContent = { Text("Level ${profile.level} — ${profile.name ?: ""}") },
                            supportingContent = {
                                Text("temperature=${profile.temperature ?: "—"}, candidates=${profile.maxCandidatePaths ?: "—"}")
                            },
                        )
                    }
                }

                data.codingAgentMetrics?.let { metrics ->
                    Text("Coding agent metrics (raw)", style = MaterialTheme.typography.titleMedium)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            metrics.toString(),
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
