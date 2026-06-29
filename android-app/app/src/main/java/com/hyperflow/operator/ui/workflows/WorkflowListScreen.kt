package com.hyperflow.operator.ui.workflows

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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hyperflow.operator.data.network.dto.WorkflowRunDto
import com.hyperflow.operator.ui.components.StatusBadge
import com.hyperflow.operator.ui.components.UiStateScaffold
import com.hyperflow.operator.ui.components.currentApp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkflowListScreen(
    onOpenRun: (String) -> Unit,
    onNewRun: () -> Unit,
    onGoToSettings: () -> Unit,
) {
    val app = currentApp()
    val viewModel: WorkflowRunListViewModel = viewModel(
        factory = viewModelFactory { initializer { WorkflowRunListViewModel(app.workflowsRepository) } },
    )
    val runsState by viewModel.runsState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Workflows") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNewRun) {
                Icon(Icons.Filled.Add, contentDescription = "Run workflow")
            }
        },
    ) { padding ->
        UiStateScaffold(
            state = runsState,
            onRetry = viewModel::refresh,
            onGoToSettings = onGoToSettings,
            modifier = Modifier.padding(padding),
            emptyCheck = { it.runs.isEmpty() },
            emptyMessage = "No workflow runs yet — tap + to start one",
        ) { data ->
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(data.runs, key = { it.id }) { run ->
                    WorkflowRunRow(run, onClick = { onOpenRun(run.id) })
                }
            }
        }
    }
}

@Composable
private fun WorkflowRunRow(run: WorkflowRunDto, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = run.workflowId ?: run.id,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                )
                StatusBadge(run.status)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = run.id,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            run.error?.let {
                Spacer(Modifier.height(4.dp))
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 2,
                )
            }
        }
    }
}
