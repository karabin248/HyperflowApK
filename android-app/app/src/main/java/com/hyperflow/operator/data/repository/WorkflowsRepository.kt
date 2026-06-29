package com.hyperflow.operator.data.repository

import com.hyperflow.operator.data.network.ApiClientProvider
import com.hyperflow.operator.data.network.dto.*
import kotlinx.serialization.json.JsonElement

class WorkflowsRepository(apiClientProvider: ApiClientProvider) : BaseRepository(apiClientProvider) {

    suspend fun listWorkflows() = call { it.listWorkflows() }

    suspend fun getWorkflow(id: String) = call { it.getWorkflow(id) }

    suspend fun runWorkflow(workflowId: String, workflowVersion: String?, input: JsonElement?) =
        call { it.runWorkflow(RunWorkflowRequest(workflowId, workflowVersion, input)) }

    suspend fun listWorkflowRuns(status: String? = null, limit: Int = 50, offset: Int = 0) =
        call { it.listWorkflowRuns(status, limit, offset) }

    suspend fun getWorkflowRun(id: String) = call { it.getWorkflowRun(id) }

    suspend fun resumeWorkflowRun(id: String) = call { it.resumeWorkflowRun(id) }

    suspend fun cancelWorkflowRun(id: String) = call { it.cancelWorkflowRun(id) }

    suspend fun getWorkflowRunArtifacts(id: String) = call { it.getWorkflowRunArtifacts(id) }

    suspend fun submitHumanInput(runId: String, nodeId: String, input: JsonElement) =
        call { it.submitHumanInput(runId, nodeId, HumanInputRequest(input)) }

    suspend fun getCheckpoints(runId: String) = call { it.getCheckpoints(runId) }

    suspend fun getSystemPressure() = call { it.getSystemPressure() }

    suspend fun getMpsProfiles() = call { it.getMpsProfiles() }
}
