package com.hyperflow.operator.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Destination(val route: String, val label: String, val icon: ImageVector) {
    data object Dashboard : Destination("dashboard", "Dashboard", Icons.Filled.Dashboard)
    data object Tasks : Destination("tasks", "Tasks", Icons.Filled.Checklist)
    data object Workflows : Destination("workflows", "Workflows", Icons.Filled.AccountTree)
    data object Approvals : Destination("approvals", "Approvals", Icons.Filled.Gavel)
    data object Repositories : Destination("repositories", "Repos", Icons.Filled.Storage)
    data object Agents : Destination("agents", "Agents", Icons.Filled.SmartToy)
    data object Skills : Destination("skills", "Skills", Icons.Filled.Extension)
    data object Metrics : Destination("metrics", "Metrics", Icons.Filled.Insights)
    data object Logs : Destination("logs", "Logs", Icons.Filled.Article)
    data object Settings : Destination("settings", "Settings", Icons.Filled.Settings)

    companion object {
        /** Shown in the bottom navigation bar — the rest are reachable from Dashboard / overflow. */
        val bottomBarItems = listOf(Dashboard, Tasks, Workflows, Approvals, Settings)

        /** Everything else, surfaced from a "More" grid on the Dashboard. */
        val moreItems = listOf(Repositories, Agents, Skills, Metrics, Logs)
    }
}

object DetailRoutes {
    const val TASK_DETAIL = "tasks/{taskId}"
    fun taskDetail(taskId: String) = "tasks/$taskId"

    const val WORKFLOW_RUN_DETAIL = "workflow-runs/{runId}"
    fun workflowRunDetail(runId: String) = "workflow-runs/$runId"

    const val NEW_TASK = "tasks/new"
    const val NEW_WORKFLOW_RUN = "workflows/new-run"
}
