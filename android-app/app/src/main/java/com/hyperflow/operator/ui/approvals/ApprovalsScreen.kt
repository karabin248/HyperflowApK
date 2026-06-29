package com.hyperflow.operator.ui.approvals

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hyperflow.operator.data.network.dto.ApprovalDto
import com.hyperflow.operator.ui.components.StatusBadge
import com.hyperflow.operator.ui.components.UiStateScaffold
import com.hyperflow.operator.ui.components.currentApp

private val STATUS_FILTERS = listOf("pending", "approved", "rejected", null)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApprovalsScreen(onGoToSettings: () -> Unit) {
    val app = currentApp()
    val viewModel: ApprovalsViewModel = viewModel(
        factory = viewModelFactory { initializer { ApprovalsViewModel(app.approvalsRepository) } },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val decisionInFlight by viewModel.decisionInFlight.collectAsStateWithLifecycle()
    var selectedFilter by remember { mutableStateOf<String?>("pending") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Approvals") }) },
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            LazyRow(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(STATUS_FILTERS) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = {
                            selectedFilter = filter
                            viewModel.setStatusFilter(filter)
                        },
                        label = { Text(filter ?: "All") },
                    )
                }
            }

            UiStateScaffold(
                state = state,
                onRetry = viewModel::refresh,
                onGoToSettings = onGoToSettings,
                emptyCheck = { it.approvals.isEmpty() },
                emptyMessage = "No approvals to review",
            ) { data ->
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(data.approvals, key = { it.id }) { approval ->
                        ApprovalCard(
                            approval = approval,
                            busy = decisionInFlight == approval.id,
                            onApprove = { note -> viewModel.decide(approval.id, true, note) },
                            onReject = { note -> viewModel.decide(approval.id, false, note) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ApprovalCard(
    approval: ApprovalDto,
    busy: Boolean,
    onApprove: (String?) -> Unit,
    onReject: (String?) -> Unit,
) {
    var noteText by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    Card {
        Column(Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    approval.reason.ifBlank { approval.nodeId ?: approval.id },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                StatusBadge(approval.status)
            }
            approval.objective?.let {
                Spacer(Modifier.height(4.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(2.dp))
            Text(
                "Run ${approval.runId ?: "—"} · Node ${approval.nodeId ?: "—"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (approval.status == "pending") {
                Spacer(Modifier.height(8.dp))
                if (expanded) {
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(
                        onClick = { expanded = !expanded },
                        enabled = !busy,
                    ) {
                        Text(if (expanded) "Hide note" else "Add note")
                    }
                    Spacer(Modifier.weight(1f))
                    OutlinedButton(
                        onClick = { onReject(noteText) },
                        enabled = !busy,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) {
                        Text("Reject")
                    }
                    Button(onClick = { onApprove(noteText) }, enabled = !busy) {
                        Text("Approve")
                    }
                }
                if (busy) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                }
            } else {
                approval.note?.takeIf { it.isNotBlank() }?.let {
                    Spacer(Modifier.height(6.dp))
                    Text("Note: $it", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
