package com.hyperflow.operator.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hyperflow.operator.ui.theme.*

/**
 * Maps the status strings actually used across the backend (queued, running,
 * completed, failed, waiting_approval, waiting_input, cancelled, pending,
 * approved, rejected, created, etc. — see WORKFLOW_RUN_STATUSES in
 * lib/db/src/schema/workflowRuns.ts and the coding_agent_tasks status column)
 * to a consistent color treatment.
 */
@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val (bg, fg) = colorsFor(status)
    Surface(
        color = bg,
        contentColor = fg,
        shape = RoundedCornerShape(6.dp),
        modifier = modifier,
    ) {
        Text(
            text = status.replace('_', ' '),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

private fun colorsFor(status: String): Pair<androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color> =
    when (status.lowercase()) {
        "completed", "approved", "active", "done" -> StatusSuccessContainer to StatusSuccess
        "failed", "rejected", "error", "cancelled" -> StatusErrorContainer to StatusError
        "waiting_approval", "waiting_input", "pending", "queued" -> StatusPendingContainer to StatusPending
        "running", "in_progress" -> StatusWarningContainer to StatusWarning
        else -> StatusNeutralContainer to StatusNeutral
    }
