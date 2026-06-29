package com.hyperflow.operator.data.repository

import com.hyperflow.operator.data.network.ApiClientProvider
import com.hyperflow.operator.data.network.dto.*
import kotlinx.serialization.json.JsonElement

class RepositoriesRepository(apiClientProvider: ApiClientProvider) : BaseRepository(apiClientProvider) {
    suspend fun listRepositories() = call { it.listRepositories() }
    suspend fun scanRepository(url: String) = call { it.scanRepository(ScanRepositoryRequest(url)) }
    suspend fun getRepositoryGraph() = call { it.getRepositoryGraph() }
}

class AgentsRepository(apiClientProvider: ApiClientProvider) : BaseRepository(apiClientProvider) {
    suspend fun listAgents() = call { it.listAgents() }
    suspend fun getAgent(id: String) = call { it.getAgent(id) }
    suspend fun createAgent(name: String, description: String?, role: String?) =
        call { it.createAgent(CreateAgentRequest(name = name, description = description, role = role)) }
    suspend fun enableAgent(id: String) = call { it.enableAgent(id) }
    suspend fun disableAgent(id: String) = call { it.disableAgent(id) }

    suspend fun listAgentRuns(limit: Int = 50, offset: Int = 0) = call { it.listAgentRuns(limit, offset) }
    suspend fun getAgentRun(id: String) = call { it.getAgentRun(id) }
    suspend fun runAgent(agentId: String, input: JsonElement?) = call { it.runAgent(RunAgentRequest(agentId, input)) }
    suspend fun retryAgentRun(id: String) = call { it.retryAgentRun(id) }
    suspend fun cancelAgentRun(id: String) = call { it.cancelAgentRun(id) }
}

class MiscRepository(apiClientProvider: ApiClientProvider) : BaseRepository(apiClientProvider) {
    suspend fun getAuditLogs(limit: Int = 50, offset: Int = 0) = call { it.getAuditLogs(limit, offset) }
    suspend fun getLogs(limit: Int = 100) = call { it.getLogs(limit) }
    suspend fun getCodingAgentMetrics() = call { it.getCodingAgentMetrics() }
    suspend fun getSystemHealth() = call { it.healthz() }
}
