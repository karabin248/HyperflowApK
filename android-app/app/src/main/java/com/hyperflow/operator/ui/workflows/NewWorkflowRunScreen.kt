package com.hyperflow.operator.ui.workflows

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hyperflow.operator.ui.components.currentApp
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewWorkflowRunScreen(
    onSubmitted: (String) -> Unit,
    onBack: () -> Unit,
) {
    val app = currentApp()
    val listViewModel: WorkflowRunListViewModel = viewModel(
        factory = viewModelFactory { initializer { WorkflowRunListViewModel(app.workflowsRepository) } },
    )
    val newRunViewModel: NewWorkflowRunViewModel = viewModel(
        factory = viewModelFactory { initializer { NewWorkflowRunViewModel(app.workflowsRepository) } },
    )

    val workflowsState by listViewModel.workflowsState.collectAsStateWithLifecycle()
    val submitting by newRunViewModel.submitting.collectAsStateWithLifecycle()
    val result by newRunViewModel.result.collectAsStateWithLifecycle()

    var selectedWorkflowId by remember { mutableStateOf<String?>(null) }
    var inputJsonText by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var jsonError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(result) {
        result?.onSuccess { runId ->
            newRunViewModel.consumeResult()
            onSubmitted(runId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Run workflow") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val workflows = when (val ws = workflowsState) {
                is com.hyperflow.operator.ui.components.UiState.Success -> ws.data.workflows
                else -> emptyList()
            }

            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                OutlinedTextField(
                    value = selectedWorkflowId ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Workflow") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    if (workflows.isEmpty()) {
                        DropdownMenuItem(text = { Text("No workflows found") }, onClick = {}, enabled = false)
                    }
                    workflows.forEach { wf ->
                        DropdownMenuItem(
                            text = { Text(wf.name ?: wf.id) },
                            onClick = {
                                selectedWorkflowId = wf.id
                                expanded = false
                            },
                        )
                    }
                }
            }

            OutlinedTextField(
                value = inputJsonText,
                onValueChange = { inputJsonText = it; jsonError = null },
                label = { Text("Input (JSON, optional)") },
                placeholder = { Text("""{"key": "value"}""") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth(),
                isError = jsonError != null,
                supportingText = { jsonError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
            )

            result?.exceptionOrNull()?.let { error ->
                Text(
                    error.message ?: "Failed to start workflow run",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    val parsedInput: JsonElement? = if (inputJsonText.isBlank()) {
                        null
                    } else {
                        try {
                            Json.parseToJsonElement(inputJsonText)
                        } catch (e: Exception) {
                            jsonError = "Invalid JSON: ${e.message}"
                            null
                        }
                    }
                    val workflowId = selectedWorkflowId
                    if (workflowId != null && jsonError == null) {
                        newRunViewModel.submit(workflowId, parsedInput)
                    }
                },
                enabled = selectedWorkflowId != null && !submitting,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (submitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text("Start run")
            }
        }
    }
}
