package com.hyperflow.operator.data.network.dto

import kotlinx.serialization.Serializable

/**
 * Mirrors the `{ error, code, correlationId }` shape returned by api-server's
 * `fail()` helper (see src/routes/approvals.ts, codingAgent.ts, etc.) and the
 * global error handlers. All fields are nullable/defaulted because not every
 * error path populates every field, and unknown additional fields must not
 * break parsing.
 */
@Serializable
data class ApiErrorBody(
    val error: String? = null,
    val code: String? = null,
    val correlationId: String? = null,
)

/** Generic `{ items/total/limit/offset }`-style envelope used by several list endpoints. */
@Serializable
data class PageMeta(
    val total: Int = 0,
    val limit: Int = 0,
    val offset: Int = 0,
)
