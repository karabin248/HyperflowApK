package com.hyperflow.operator.data.repository

import com.hyperflow.operator.data.network.ApiClientProvider
import com.hyperflow.operator.data.network.dto.ApprovalDecisionRequest

class ApprovalsRepository(apiClientProvider: ApiClientProvider) : BaseRepository(apiClientProvider) {

    suspend fun listApprovals(runId: String? = null, status: String? = null, limit: Int = 50, offset: Int = 0) =
        call { it.listApprovals(runId, status, limit, offset) }

    suspend fun decide(id: String, approved: Boolean, note: String?) =
        call { it.decideApproval(id, ApprovalDecisionRequest(approved = approved, note = note)) }
}
