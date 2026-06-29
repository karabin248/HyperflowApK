package com.hyperflow.operator.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * Mirrors `coding_agent_tasks` (lib/db/src/schema/codingAgentTasks.ts). Field
 * names match the Drizzle JS property names exactly, since GET /coding-agent/tasks
 * returns rows straight from `db.select()` with no case transformation.
 *
 * Most fields are nullable/defaulted because the API itself returns this same
 * shape from two different code paths (a Postgres-projection path and a
 * proxy-to-core path) that don't always populate every column, and because
 * `runtime_task` / `runtime_result` / `metrics` are untyped jsonb on the
 * server — captured here as raw JsonElement rather than guessed sub-shapes.
 */
@Serializable
data class CodingAgentTaskDto(
    val id: String,
    val userRequest: String = "",
    val status: String = "created",
    val source: String? = null,
    val runMode: String? = null,
    val requestedBy: String? = null,
    val correlationId: String? = null,
    val runtimeTask: JsonElement? = null,
    val runtimeResult: JsonElement? = null,
    val selectedSkills: JsonElement? = null,
    val metrics: JsonElement? = null,
    val diffSummary: String? = null,
    val lastError: String? = null,
    val queueJobId: String? = null,
    val workflowRunId: String? = null,
    val workflowDefinitionId: String? = null,
    val workflowRevisionId: String? = null,
    val executionModel: String? = null,
    val approvalState: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val queuedAt: String? = null,
    val startedAt: String? = null,
    val completedAt: String? = null,
    val failedAt: String? = null,
    val cancelledAt: String? = null,
)

@Serializable
data class CodingAgentTaskListResponse(
    val tasks: List<CodingAgentTaskDto> = emptyList(),
    val total: Int = 0,
    val limit: Int = 0,
    val offset: Int = 0,
    val source: String? = null,
)

/** Request body for POST /coding-agent/tasks (see routes/codingAgent.ts). */
@Serializable
data class CreateCodingAgentTaskRequest(
    val prompt: String,
    @SerialName("run_now") val runNow: Boolean = false,
    val validationProfile: String? = null,
    val idempotencyKey: String? = null,
)

/**
 * Response for POST /coding-agent/tasks. The server returns somewhat
 * different shapes depending on whether persistence is enabled, whether this
 * is an idempotency-key hit, etc. — fields are nullable to tolerate all of
 * the observed variants rather than assuming one canonical shape.
 */
@Serializable
data class CreateCodingAgentTaskResponse(
    @SerialName("task_id") val taskId: String? = null,
    val id: String? = null,
    val status: String? = null,
    @SerialName("execution_model") val executionModel: String? = null,
    @SerialName("workflow_run_id") val workflowRunId: String? = null,
    @SerialName("workflow_id") val workflowId: String? = null,
    @SerialName("workflow_version") val workflowVersion: String? = null,
    val persistence: String? = null,
    val idempotencyHit: Boolean? = null,
    val message: String? = null,
) {
    /** Either field may carry the id depending on which code path responded. */
    val resolvedTaskId: String? get() = taskId ?: id
}

@Serializable
data class TaskEventDto(
    val ts: Double? = null,
    val type: String? = null,
    val data: JsonElement? = null,
)

@Serializable
data class TaskEventsResponse(
    val events: List<TaskEventDto> = emptyList(),
)

@Serializable
data class TaskArtifactDto(
    val id: String? = null,
    val type: String? = null,
    @SerialName("storage_uri") val storageUri: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class TaskArtifactsResponse(
    val artifacts: List<TaskArtifactDto> = emptyList(),
)

@Serializable
data class TaskDiffResponse(
    val diff: String? = null,
    @SerialName("diff_summary") val diffSummary: String? = null,
)

@Serializable
data class CodingAgentQueueEntryDto(
    val id: String? = null,
    val status: String? = null,
    val kind: String? = null,
    @SerialName("task_id") val taskId: String? = null,
    @SerialName("created_at") val createdAt: Double? = null,
    @SerialName("worker_id") val workerId: String? = null,
)

@Serializable
data class CodingAgentQueueResponse(
    val jobs: List<CodingAgentQueueEntryDto> = emptyList(),
)

@Serializable
data class CodingAgentApprovalDto(
    val id: String? = null,
    @SerialName("task_id") val taskId: String? = null,
    val kind: String? = null,
    val risk: String? = null,
    val reason: String? = null,
    val status: String? = null,
    val payload: JsonElement? = null,
    @SerialName("created_at") val createdAt: Double? = null,
)

@Serializable
data class CodingAgentApprovalsResponse(
    val approvals: List<CodingAgentApprovalDto> = emptyList(),
)

@Serializable
data class ApprovalDecisionSimpleRequest(
    val note: String? = null,
)

@Serializable
data class SkillDto(
    val name: String? = null,
    val description: String? = null,
    @SerialName("trust_level") val trustLevel: String? = null,
    val path: String? = null,
)

@Serializable
data class SkillsResponse(
    val skills: List<SkillDto> = emptyList(),
)
