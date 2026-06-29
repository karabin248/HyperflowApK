package com.hyperflow.operator.ui.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hyperflow.operator.ui.components.currentApp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewTaskScreen(
    onSubmitted: (String) -> Unit,
    onBack: () -> Unit,
) {
    val app = currentApp()
    val viewModel: NewTaskViewModel = viewModel(
        factory = viewModelFactory { initializer { NewTaskViewModel(app.tasksRepository) } },
    )

    var prompt by remember { mutableStateOf("") }
    var runNow by remember { mutableStateOf(true) }
    var validationProfile by remember { mutableStateOf("") }

    val submitting by viewModel.submitting.collectAsStateWithLifecycle()
    val result by viewModel.result.collectAsStateWithLifecycle()

    LaunchedEffect(result) {
        result?.onSuccess { taskId ->
            viewModel.consumeResult()
            onSubmitted(taskId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New task") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(androidx.compose.material.icons.Icons.Filled.ArrowBack, contentDescription = "Back")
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
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                label = { Text("What should the agent do?") },
                placeholder = { Text("e.g. Refactor the auth module and add error handling tests") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .heightIn(min = 120.dp),
                minLines = 4,
            )

            OutlinedTextField(
                value = validationProfile,
                onValueChange = { validationProfile = it },
                label = { Text("Validation profile (optional)") },
                placeholder = { Text("e.g. node.typescript") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Run immediately", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "If off, the task is queued and a worker picks it up on its next tick.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = runNow, onCheckedChange = { runNow = it })
            }

            result?.exceptionOrNull()?.let { error ->
                Text(
                    error.message ?: "Failed to submit task",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = { viewModel.submit(prompt, runNow, validationProfile) },
                enabled = prompt.isNotBlank() && !submitting,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (submitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text("Submit task")
            }
        }
    }
}
