package com.hyperflow.operator.data.repository

import com.hyperflow.operator.data.network.ApiClientProvider
import com.hyperflow.operator.data.network.dto.*

class TasksRepository(apiClientProvider: ApiClientProvider) : BaseRepository(apiClientProvider) {

    suspend fun listTasks(status: String? = null, limit: Int = 50, offset: Int = 0) =
        call { it.listTasks(status, limit, offset) }

    suspend fun getTask(id: String) = call { it.getTask(id) }

    suspend fun createTask(prompt: String, runNow: Boolean, validationProfile: String?) =
        call { it.createTask(CreateCodingAgentTaskRequest(prompt = prompt, runNow = runNow, validationProfile = validationProfile)) }

    suspend fun getTaskEvents(id: String) = call { it.getTaskEvents(id) }

    suspend fun getTaskArtifacts(id: String) = call { it.getTaskArtifacts(id) }

    suspend fun getTaskDiff(id: String) = call { it.getTaskDiff(id) }

    suspend fun resumeTask(id: String) = call { it.resumeTask(id) }

    suspend fun cancelTask(id: String) = call { it.cancelTask(id) }

    suspend fun rollbackTask(id: String) = call { it.rollbackTask(id) }

    suspend fun retryTask(id: String) = call { it.retryTask(id) }

    suspend fun getQueue() = call { it.getQueue() }

    suspend fun tickWorker() = call { it.tickWorker() }

    suspend fun listCodingAgentApprovals() = call { it.listCodingAgentApprovals() }

    suspend fun approveCodingAgentApproval(id: String, note: String?) =
        call { it.approveCodingAgentApproval(id, ApprovalDecisionSimpleRequest(note)) }

    suspend fun rejectCodingAgentApproval(id: String, note: String?) =
        call { it.rejectCodingAgentApproval(id, ApprovalDecisionSimpleRequest(note)) }

    suspend fun listSkills() = call { it.listSkills() }
}
