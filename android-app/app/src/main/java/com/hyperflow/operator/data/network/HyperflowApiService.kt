package com.hyperflow.operator.data.network

import com.hyperflow.operator.data.network.dto.*
import retrofit2.Response
import retrofit2.http.*

/**
 * One Retrofit interface per the full route inventory read directly from
 * artifacts/api-server/src/routes/*.ts (index.ts mounts all of these under
 * the same base path — see NetworkModule for the base URL, which the user
 * configures in Settings and should end in `/v1/`).
 *
 * Every method here corresponds to a route that was actually found in the
 * source, not assumed. Routes that exist in the source but are pure
 * proxy-throughs to the Python core with highly dynamic/untyped bodies
 * (e.g. the legacy /agents/run prompt payload) accept/return JsonElement
 * rather than a guessed concrete shape.
 */
interface HyperflowApiService {

    // ---- health -----------------------------------------------------------
    @GET("livez")
    suspend fun livez(): Response<kotlinx.serialization.json.JsonElement>

    @GET("healthz")
    suspend fun healthz(): Response<HealthResponse>

    // ---- coding agent: tasks ------------------------------------------------
    @GET("coding-agent/tasks")
    suspend fun listTasks(
        @Query("status") status: String? = null,
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0,
    ): Response<CodingAgentTaskListResponse>

    @POST("coding-agent/tasks")
    suspend fun createTask(@Body body: CreateCodingAgentTaskRequest): Response<CreateCodingAgentTaskResponse>

    @GET("coding-agent/tasks/{id}")
    suspend fun getTask(@Path("id") id: String): Response<CodingAgentTaskDto>

    @GET("coding-agent/tasks/{id}/events")
    suspend fun getTaskEvents(@Path("id") id: String): Response<TaskEventsResponse>

    @GET("coding-agent/tasks/{id}/artifacts")
    suspend fun getTaskArtifacts(@Path("id") id: String): Response<TaskArtifactsResponse>

    @GET("coding-agent/tasks/{id}/diff")
    suspend fun getTaskDiff(@Path("id") id: String): Response<TaskDiffResponse>

    @POST("coding-agent/tasks/{id}/resume")
    suspend fun resumeTask(@Path("id") id: String): Response<kotlinx.serialization.json.JsonElement>

    @POST("coding-agent/tasks/{id}/cancel")
    suspend fun cancelTask(@Path("id") id: String): Response<kotlinx.serialization.json.JsonElement>

    @POST("coding-agent/tasks/{id}/rollback")
    suspend fun rollbackTask(@Path("id") id: String): Response<kotlinx.serialization.json.JsonElement>

    @POST("coding-agent/tasks/{id}/retry")
    suspend fun retryTask(@Path("id") id: String): Response<kotlinx.serialization.json.JsonElement>

    // ---- coding agent: queue / worker / approvals / skills -----------------
    @GET("coding-agent/queue")
    suspend fun getQueue(): Response<CodingAgentQueueResponse>

    @POST("coding-agent/worker/tick")
    suspend fun tickWorker(): Response<kotlinx.serialization.json.JsonElement>

    @GET("coding-agent/approvals")
    suspend fun listCodingAgentApprovals(): Response<CodingAgentApprovalsResponse>

    @POST("coding-agent/approvals/{id}/approve")
    suspend fun approveCodingAgentApproval(
        @Path("id") id: String,
        @Body body: ApprovalDecisionSimpleRequest = ApprovalDecisionSimpleRequest(),
    ): Response<kotlinx.serialization.json.JsonElement>

    @POST("coding-agent/approvals/{id}/reject")
    suspend fun rejectCodingAgentApproval(
        @Path("id") id: String,
        @Body body: ApprovalDecisionSimpleRequest = ApprovalDecisionSimpleRequest(),
    ): Response<kotlinx.serialization.json.JsonElement>

    @GET("coding-agent/skills")
    suspend fun listSkills(): Response<SkillsResponse>

    @GET("coding-agent/metrics")
    suspend fun getCodingAgentMetrics(): Response<kotlinx.serialization.json.JsonElement>

    // ---- workflows / workflow runs ------------------------------------------
    @GET("workflows")
    suspend fun listWorkflows(): Response<WorkflowListResponse>

    @GET("workflows/{id}")
    suspend fun getWorkflow(@Path("id") id: String): Response<WorkflowDto>

    @POST("workflows/run")
    suspend fun runWorkflow(@Body body: RunWorkflowRequest): Response<WorkflowRunDto>

    @GET("workflow-runs")
    suspend fun listWorkflowRuns(
        @Query("status") status: String? = null,
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0,
    ): Response<WorkflowRunListResponse>

    @GET("workflow-runs/{id}")
    suspend fun getWorkflowRun(@Path("id") id: String): Response<WorkflowRunDto>

    @POST("workflow-runs/{id}/resume")
    suspend fun resumeWorkflowRun(@Path("id") id: String): Response<WorkflowRunDto>

    @POST("workflow-runs/{id}/cancel")
    suspend fun cancelWorkflowRun(@Path("id") id: String): Response<WorkflowRunDto>

    @GET("workflow-runs/{id}/artifacts")
    suspend fun getWorkflowRunArtifacts(@Path("id") id: String): Response<WorkflowRunArtifactsResponse>

    @POST("workflow-runs/{id}/nodes/{nodeId}/input")
    suspend fun submitHumanInput(
        @Path("id") runId: String,
        @Path("nodeId") nodeId: String,
        @Body body: HumanInputRequest,
    ): Response<kotlinx.serialization.json.JsonElement>

    @GET("checkpoints/{runId}")
    suspend fun getCheckpoints(@Path("runId") runId: String): Response<CheckpointsResponse>

    @GET("system/pressure")
    suspend fun getSystemPressure(): Response<SystemPressureResponse>

    @GET("mps-profiles")
    suspend fun getMpsProfiles(): Response<MpsProfilesResponse>

    // ---- approvals (workflow-native) ----------------------------------------
    @GET("approvals")
    suspend fun listApprovals(
        @Query("runId") runId: String? = null,
        @Query("status") status: String? = null,
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0,
    ): Response<ApprovalListResponse>

    @POST("approvals")
    suspend fun createApproval(@Body body: CreateApprovalRequest): Response<ApprovalDto>

    @POST("approvals/{id}/decision")
    suspend fun decideApproval(
        @Path("id") id: String,
        @Body body: ApprovalDecisionRequest,
    ): Response<ApprovalDto>

    // ---- agents / agent runs -------------------------------------------------
    @GET("agents")
    suspend fun listAgents(): Response<AgentListResponse>

    @GET("agents/{id}")
    suspend fun getAgent(@Path("id") id: String): Response<AgentDto>

    @POST("agents")
    suspend fun createAgent(@Body body: CreateAgentRequest): Response<AgentDto>

    @PATCH("agents/{id}")
    suspend fun updateAgent(@Path("id") id: String, @Body body: kotlinx.serialization.json.JsonElement): Response<AgentDto>

    @POST("agents/{id}/enable")
    suspend fun enableAgent(@Path("id") id: String): Response<AgentDto>

    @POST("agents/{id}/disable")
    suspend fun disableAgent(@Path("id") id: String): Response<AgentDto>

    @GET("agent-runs")
    suspend fun listAgentRuns(
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0,
    ): Response<AgentRunListResponse>

    @GET("agent-runs/{id}")
    suspend fun getAgentRun(@Path("id") id: String): Response<AgentRunDto>

    @POST("agents/run")
    suspend fun runAgent(@Body body: RunAgentRequest): Response<AgentRunDto>

    @POST("agent-runs/{id}/retry")
    suspend fun retryAgentRun(@Path("id") id: String): Response<AgentRunDto>

    @POST("agent-runs/{id}/resume")
    suspend fun resumeAgentRun(@Path("id") id: String): Response<AgentRunDto>

    @POST("agent-runs/{id}/cancel")
    suspend fun cancelAgentRun(@Path("id") id: String): Response<AgentRunDto>

    // ---- repositories ----------------------------------------------------
    @GET("repositories")
    suspend fun listRepositories(): Response<RepositoryListResponse>

    @POST("repositories/scan")
    suspend fun scanRepository(@Body body: ScanRepositoryRequest): Response<RepositoryDto>

    @GET("repositories/graph")
    suspend fun getRepositoryGraph(): Response<RepositoryGraphResponse>

    // ---- audit / logs ------------------------------------------------------
    @GET("audit-logs")
    suspend fun getAuditLogs(
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0,
    ): Response<AuditLogsResponse>

    @GET("logs")
    suspend fun getLogs(
        @Query("limit") limit: Int = 100,
    ): Response<LogsResponse>
}
