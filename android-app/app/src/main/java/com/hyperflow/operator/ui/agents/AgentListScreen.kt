package com.hyperflow.operator.ui.agents

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.hyperflow.operator.data.network.dto.AgentDto
import com.hyperflow.operator.data.network.dto.AgentListResponse
import com.hyperflow.operator.data.repository.AgentsRepository
import com.hyperflow.operator.ui.components.StatusBadge
import com.hyperflow.operator.ui.components.UiState
import com.hyperflow.operator.ui.components.UiStateScaffold
import com.hyperflow.operator.ui.components.currentApp
import com.hyperflow.operator.ui.components.toUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AgentsViewModel(private val repo: AgentsRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<AgentListResponse>>(UiState.Loading)
    val state: StateFlow<UiState<AgentListResponse>> = _state.asStateFlow()

    private val _toggling = MutableStateFlow<String?>(null)
    val toggling: StateFlow<String?> = _toggling.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            repo.listAgents().fold(
                onSuccess = { _state.value = UiState.Success(it) },
                onFailure = { _state.value = it.toUiState() },
            )
        }
    }

    fun toggle(agent: AgentDto) {
        viewModelScope.launch {
            _toggling.value = agent.id
            if (agent.status == "active") repo.disableAgent(agent.id) else repo.enableAgent(agent.id)
            _toggling.value = null
            refresh()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentListScreen(onGoToSettings: () -> Unit) {
    val app = currentApp()
    val viewModel: AgentsViewModel = viewModel(
        factory = viewModelFactory { initializer { AgentsViewModel(app.agentsRepository) } },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toggling by viewModel.toggling.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Agents") }) },
    ) { padding ->
        UiStateScaffold(
            state = state,
            onRetry = viewModel::refresh,
            onGoToSettings = onGoToSettings,
            modifier = Modifier.padding(padding),
            emptyCheck = { it.agents.isEmpty() },
            emptyMessage = "No agents registered",
        ) { data ->
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(data.agents, key = { it.id }) { agent ->
                    AgentRow(agent, busy = toggling == agent.id, onToggle = { viewModel.toggle(agent) })
                }
            }
        }
    }
}

@Composable
private fun AgentRow(agent: AgentDto, busy: Boolean, onToggle: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text(agent.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                agent.description?.let {
                    Spacer(Modifier.height(2.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                }
                Spacer(Modifier.height(4.dp))
                StatusBadge(agent.status)
            }
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = agent.status == "active",
                onCheckedChange = { onToggle() },
                enabled = !busy,
            )
        }
    }
}
