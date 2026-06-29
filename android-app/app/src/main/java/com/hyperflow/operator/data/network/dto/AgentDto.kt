package com.hyperflow.operator.data.network.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/** Mirrors `agents` (lib/db/src/schema/agents.ts). */
@Serializable
data class AgentDto(
    val id: String,
    val name: String = "",
    val version: String? = null,
    val description: String? = null,
    val status: String = "active",
    val role: String? = null,
    val capabilities: List<String> = emptyList(),
    val runtimeMode: String? = null,
    val promptTemplate: String? = null,
    val tags: List<String>? = null,
    val owner: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

@Serializable
data class AgentListResponse(
    val agents: List<AgentDto> = emptyList(),
)

@Serializable
data class CreateAgentRequest(
    val name: String,
    val description: String? = null,
    val role: String? = null,
    val capabilities: List<String>? = null,
    val promptTemplate: String? = null,
    val tags: List<String>? = null,
)

@Serializable
data class AgentRunDto(
    val id: String,
    val agentId: String? = null,
    val status: String? = null,
    val input: JsonElement? = null,
    val output: JsonElement? = null,
    val error: String? = null,
    val createdAt: String? = null,
)

@Serializable
data class AgentRunListResponse(
    val runs: List<AgentRunDto> = emptyList(),
    val total: Int = 0,
)

@Serializable
data class RunAgentRequest(
    val agentId: String,
    val input: JsonElement? = null,
)

/** Mirrors `repositories` (lib/db/src/schema/repositories.ts). */
@Serializable
data class RepositoryDto(
    val id: String,
    val name: String = "",
    val url: String = "",
    val language: String? = null,
    val classification: String? = null,
    val dependencyCount: Int? = null,
    val overlapScore: Double? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

@Serializable
data class RepositoryListResponse(
    val repositories: List<RepositoryDto> = emptyList(),
)

@Serializable
data class ScanRepositoryRequest(
    val url: String,
)

@Serializable
data class RepositoryGraphResponse(
    val nodes: JsonElement? = null,
    val edges: JsonElement? = null,
)

@Serializable
data class AuditLogEntryDto(
    val id: String? = null,
    val action: String? = null,
    val actorId: String? = null,
    val createdAt: String? = null,
    val metadata: JsonElement? = null,
)

@Serializable
data class AuditLogsResponse(
    val logs: List<AuditLogEntryDto> = emptyList(),
    val total: Int = 0,
)

@Serializable
data class LogEntryDto(
    val id: String? = null,
    val level: String? = null,
    val message: String? = null,
    val createdAt: String? = null,
)

@Serializable
data class LogsResponse(
    val logs: List<LogEntryDto> = emptyList(),
)

@Serializable
data class HealthResponse(
    val status: String? = null,
    val ok: Boolean? = null,
)
