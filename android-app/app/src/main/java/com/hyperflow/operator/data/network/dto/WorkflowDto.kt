package com.hyperflow.operator.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class WorkflowDto(
    val id: String,
    val name: String? = null,
    val version: String? = null,
    val definition: JsonElement? = null,
    val createdAt: String? = null,
)

@Serializable
data class WorkflowListResponse(
    val workflows: List<WorkflowDto> = emptyList(),
)

/** Mirrors `workflow_runs` (lib/db/src/schema/workflowRuns.ts). */
@Serializable
data class WorkflowRunDto(
    val id: String,
    val workflowId: String? = null,
    val workflowVersion: String? = null,
    val organizationId: String? = null,
    val status: String = "queued",
    val input: JsonElement? = null,
    val output: JsonElement? = null,
    val error: String? = null,
    val checkpointStrategy: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

@Serializable
data class WorkflowRunListResponse(
    val runs: List<WorkflowRunDto> = emptyList(),
    val total: Int = 0,
    val limit: Int = 0,
    val offset: Int = 0,
)

/** Request body for POST /workflows/run. */
@Serializable
data class RunWorkflowRequest(
    val workflowId: String,
    val workflowVersion: String? = null,
    val input: JsonElement? = null,
)

@Serializable
data class WorkflowRunArtifactDto(
    val id: String? = null,
    val type: String? = null,
    @SerialName("storage_uri") val storageUri: String? = null,
)

@Serializable
data class WorkflowRunArtifactsResponse(
    val artifacts: List<WorkflowRunArtifactDto> = emptyList(),
)

@Serializable
data class HumanInputRequest(
    val input: JsonElement,
)

@Serializable
data class CheckpointDto(
    val id: String? = null,
    val runId: String? = null,
    val nodeId: String? = null,
    val state: JsonElement? = null,
    val createdAt: String? = null,
)

@Serializable
data class CheckpointsResponse(
    val checkpoints: List<CheckpointDto> = emptyList(),
)

@Serializable
data class SystemPressureResponse(
    val activeRuns: Int? = null,
    val queueDepth: Int? = null,
    val maxConcurrentWorkflows: Int? = null,
    val pressure: String? = null,
)

@Serializable
data class MpsProfileDto(
    val level: Int? = null,
    val name: String? = null,
    val temperature: Double? = null,
    val maxCandidatePaths: Int? = null,
)

@Serializable
data class MpsProfilesResponse(
    val profiles: List<MpsProfileDto> = emptyList(),
)
