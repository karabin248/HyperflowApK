package com.hyperflow.operator.ui.skills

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
import com.hyperflow.operator.data.network.dto.SkillDto
import com.hyperflow.operator.data.network.dto.SkillsResponse
import com.hyperflow.operator.data.repository.TasksRepository
import com.hyperflow.operator.ui.components.UiState
import com.hyperflow.operator.ui.components.UiStateScaffold
import com.hyperflow.operator.ui.components.currentApp
import com.hyperflow.operator.ui.components.toUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SkillsViewModel(private val repo: TasksRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<SkillsResponse>>(UiState.Loading)
    val state: StateFlow<UiState<SkillsResponse>> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            repo.listSkills().fold(
                onSuccess = { _state.value = UiState.Success(it) },
                onFailure = { _state.value = it.toUiState() },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillsScreen(onGoToSettings: () -> Unit) {
    val app = currentApp()
    val viewModel: SkillsViewModel = viewModel(
        factory = viewModelFactory { initializer { SkillsViewModel(app.tasksRepository) } },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Skills") }) },
    ) { padding ->
        UiStateScaffold(
            state = state,
            onRetry = viewModel::refresh,
            onGoToSettings = onGoToSettings,
            modifier = Modifier.padding(padding),
            emptyCheck = { it.skills.isEmpty() },
            emptyMessage = "No skills imported",
        ) { data ->
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(data.skills, key = { it.name ?: it.hashCode().toString() }) { skill ->
                    SkillRow(skill)
                }
            }
        }
    }
}

@Composable
private fun SkillRow(skill: SkillDto) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(skill.name ?: "—", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                skill.trustLevel?.let { AssistChip(onClick = {}, label = { Text(it) }) }
            }
            skill.description?.let {
                Spacer(Modifier.height(4.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
