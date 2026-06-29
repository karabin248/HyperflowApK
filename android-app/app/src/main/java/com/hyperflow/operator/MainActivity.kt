package com.hyperflow.operator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.hyperflow.operator.ui.agents.AgentListScreen
import com.hyperflow.operator.ui.approvals.ApprovalsScreen
import com.hyperflow.operator.ui.dashboard.DashboardScreen
import com.hyperflow.operator.ui.logs.LogsScreen
import com.hyperflow.operator.ui.metrics.MetricsScreen
import com.hyperflow.operator.ui.navigation.Destination
import com.hyperflow.operator.ui.navigation.DetailRoutes
import com.hyperflow.operator.ui.repositories.RepositoriesScreen
import com.hyperflow.operator.ui.settings.SettingsScreen
import com.hyperflow.operator.ui.skills.SkillsScreen
import com.hyperflow.operator.ui.tasks.NewTaskScreen
import com.hyperflow.operator.ui.tasks.TaskDetailScreen
import com.hyperflow.operator.ui.tasks.TaskListScreen
import com.hyperflow.operator.ui.theme.HyperflowOperatorTheme
import com.hyperflow.operator.ui.workflows.NewWorkflowRunScreen
import com.hyperflow.operator.ui.workflows.WorkflowListScreen
import com.hyperflow.operator.ui.workflows.WorkflowRunDetailScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HyperflowOperatorTheme {
                HyperflowOperatorApp()
            }
        }
    }
}

@Composable
private fun HyperflowOperatorApp() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { HyperflowBottomBar(navController) },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Destination.Dashboard.route,
            modifier = Modifier.padding(padding),
        ) {
            composable(Destination.Dashboard.route) {
                DashboardScreen(
                    onNavigate = { dest -> navController.navigate(dest.route) },
                    onNewTask = { navController.navigate(DetailRoutes.NEW_TASK) },
                )
            }
            composable(Destination.Tasks.route) {
                TaskListScreen(
                    onOpenTask = { id -> navController.navigate(DetailRoutes.taskDetail(id)) },
                    onNewTask = { navController.navigate(DetailRoutes.NEW_TASK) },
                    onGoToSettings = { navController.navigate(Destination.Settings.route) },
                )
            }
            composable(DetailRoutes.NEW_TASK) {
                NewTaskScreen(
                    onSubmitted = { id ->
                        navController.popBackStack()
                        navController.navigate(DetailRoutes.taskDetail(id))
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                DetailRoutes.TASK_DETAIL,
                arguments = listOf(navArgument("taskId") { type = NavType.StringType }),
            ) { backStackEntry ->
                val taskId = backStackEntry.arguments?.getString("taskId").orEmpty()
                TaskDetailScreen(
                    taskId = taskId,
                    onBack = { navController.popBackStack() },
                    onGoToSettings = { navController.navigate(Destination.Settings.route) },
                )
            }

            composable(Destination.Workflows.route) {
                WorkflowListScreen(
                    onOpenRun = { id -> navController.navigate(DetailRoutes.workflowRunDetail(id)) },
                    onNewRun = { navController.navigate(DetailRoutes.NEW_WORKFLOW_RUN) },
                    onGoToSettings = { navController.navigate(Destination.Settings.route) },
                )
            }
            composable(DetailRoutes.NEW_WORKFLOW_RUN) {
                NewWorkflowRunScreen(
                    onSubmitted = { id ->
                        navController.popBackStack()
                        navController.navigate(DetailRoutes.workflowRunDetail(id))
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                DetailRoutes.WORKFLOW_RUN_DETAIL,
                arguments = listOf(navArgument("runId") { type = NavType.StringType }),
            ) { backStackEntry ->
                val runId = backStackEntry.arguments?.getString("runId").orEmpty()
                WorkflowRunDetailScreen(
                    runId = runId,
                    onBack = { navController.popBackStack() },
                    onGoToSettings = { navController.navigate(Destination.Settings.route) },
                )
            }

            composable(Destination.Approvals.route) {
                ApprovalsScreen(onGoToSettings = { navController.navigate(Destination.Settings.route) })
            }
            composable(Destination.Repositories.route) {
                RepositoriesScreen(onGoToSettings = { navController.navigate(Destination.Settings.route) })
            }
            composable(Destination.Agents.route) {
                AgentListScreen(onGoToSettings = { navController.navigate(Destination.Settings.route) })
            }
            composable(Destination.Skills.route) {
                SkillsScreen(onGoToSettings = { navController.navigate(Destination.Settings.route) })
            }
            composable(Destination.Metrics.route) {
                MetricsScreen(onGoToSettings = { navController.navigate(Destination.Settings.route) })
            }
            composable(Destination.Logs.route) {
                LogsScreen(onGoToSettings = { navController.navigate(Destination.Settings.route) })
            }
            composable(Destination.Settings.route) {
                SettingsScreen()
            }
        }
    }
}

@Composable
private fun HyperflowBottomBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    NavigationBar {
        Destination.bottomBarItems.forEach { destination ->
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = {
                    navController.navigate(destination.route) {
                        popUpTo(Destination.Dashboard.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(destination.icon, contentDescription = destination.label) },
                label = { Text(destination.label) },
            )
        }
    }
}
