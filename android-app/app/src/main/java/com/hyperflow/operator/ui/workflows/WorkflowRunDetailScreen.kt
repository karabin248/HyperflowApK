package com.hyperflow.operator.ui.workflows

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hyperflow.operator.ui.components.StatusBadge
import com.hyperflow.operator.ui.components.UiStateScaffold
import com.hyperflow.operator.ui.components.currentApp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkflowRunDetailScreen(
    runId: String,
    onBack: () -> Unit,
    onGoToSettings: () -> Unit,
) {
    val app = currentApp()
    val viewModel: WorkflowRunDetailViewModel = viewModel(
        factory = viewModelFactory { initializer { WorkflowRunDetailViewModel(app.workflowsRepository, runId) } },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val actionInFlight by viewModel.actionInFlight.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(runId, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(data.run.status)
                }

                ListItem(
                    headlineContent = { Text("Workflow") },
                    supportingContent = { Text(data.run.workflowId ?: "—") },
                )
                ListItem(
                    headlineContent = { Text("Version") },
                    supportingContent = { Text(data.run.workflowVersion ?: "—") },
                )
                ListItem(
                    headlineContent = { Text("Checkpoints") },
                    supportingContent = { Text(data.checkpointCount.toString()) },
                )

                data.run.error?.let { error ->
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            error,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(onClick = viewModel::resume, enabled = !actionInFlight, modifier = Modifier.weight(1f)) {
                        Text("Resume")
                    }
                    Button(
                        onClick = viewModel::cancel,
                        enabled = !actionInFlight,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Cancel")
                    }
                }

                if (actionInFlight) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                data.run.output?.let { output ->
                    Text("Output", style = MaterialTheme.typography.titleMedium)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            output.toString(),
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
