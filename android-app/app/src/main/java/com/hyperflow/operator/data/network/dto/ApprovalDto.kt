package com.hyperflow.operator.data.network.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/** Mirrors `workflow_approvals` (lib/db/src/schema/approvals.ts) plus the
 * server-derived `actionability` projection added in routes/approvals.ts. */
@Serializable
data class ApprovalDto(
    val id: String,
    val runId: String? = null,
    val nodeId: String? = null,
    val status: String = "pending",
    val reason: String = "",
    val objective: String? = null,
    val metadata: JsonElement? = null,
    val requestedAt: String? = null,
    val decidedAt: String? = null,
    val actorId: String? = null,
    val note: String? = null,
    val actionability: ActionabilityDto? = null,
)

@Serializable
data class ActionabilityDto(
    val actionable: Boolean? = null,
    val reason: String? = null,
)

@Serializable
data class ApprovalListResponse(
    val approvals: List<ApprovalDto> = emptyList(),
    val total: Int = 0,
    val limit: Int = 0,
    val offset: Int = 0,
)

/** Exact shape of `ApprovalRequestBody` in lib/orchestrationSchemas.ts. */
@Serializable
data class CreateApprovalRequest(
    val runId: String,
    val nodeId: String,
    val reason: String,
    val objective: String? = null,
    val metadata: JsonElement? = null,
)

/** Exact shape of `ApprovalDecisionBody` in lib/orchestrationSchemas.ts. */
@Serializable
data class ApprovalDecisionRequest(
    val approved: Boolean,
    val actorId: String? = null,
    val note: String? = null,
)
