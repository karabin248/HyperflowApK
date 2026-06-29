package com.hyperflow.operator.ui.workflows

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hyperflow.operator.data.network.dto.WorkflowDto
import com.hyperflow.operator.data.network.dto.WorkflowListResponse
import com.hyperflow.operator.data.network.dto.WorkflowRunDto
import com.hyperflow.operator.data.network.dto.WorkflowRunListResponse
import com.hyperflow.operator.data.repository.WorkflowsRepository
import com.hyperflow.operator.ui.components.UiState
import com.hyperflow.operator.ui.components.toUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonElement

class WorkflowRunListViewModel(private val repo: WorkflowsRepository) : ViewModel() {
    private val _runsState = MutableStateFlow<UiState<WorkflowRunListResponse>>(UiState.Loading)
    val runsState: StateFlow<UiState<WorkflowRunListResponse>> = _runsState.asStateFlow()

    private val _workflowsState = MutableStateFlow<UiState<WorkflowListResponse>>(UiState.Loading)
    val workflowsState: StateFlow<UiState<WorkflowListResponse>> = _workflowsState.asStateFlow()

    init {
        refresh()
        loadWorkflows()
    }

    fun refresh() {
        viewModelScope.launch {
            _runsState.value = UiState.Loading
            repo.listWorkflowRuns().fold(
                onSuccess = { _runsState.value = UiState.Success(it) },
                onFailure = { _runsState.value = it.toUiState() },
            )
        }
    }

    private fun loadWorkflows() {
        viewModelScope.launch {
            repo.listWorkflows().fold(
                onSuccess = { _workflowsState.value = UiState.Success(it) },
                onFailure = { _workflowsState.value = it.toUiState() },
            )
        }
    }
}

class NewWorkflowRunViewModel(private val repo: WorkflowsRepository) : ViewModel() {
    private val _submitting = MutableStateFlow(false)
    val submitting: StateFlow<Boolean> = _submitting.asStateFlow()

    private val _result = MutableStateFlow<Result<String>?>(null)
    val result: StateFlow<Result<String>?> = _result.asStateFlow()

    fun submit(workflowId: String, input: JsonElement?) {
        viewModelScope.launch {
            _submitting.value = true
            repo.runWorkflow(workflowId, workflowVersion = null, input = input).fold(
                onSuccess = { _result.value = Result.success(it.id) },
                onFailure = { _result.value = Result.failure(it) },
            )
            _submitting.value = false
        }
    }

    fun consumeResult() { _result.value = null }
}

data class WorkflowRunDetailUiData(
    val run: WorkflowRunDto,
    val checkpointCount: Int,
)

class WorkflowRunDetailViewModel(private val repo: WorkflowsRepository, private val runId: String) : ViewModel() {
    private val _state = MutableStateFlow<UiState<WorkflowRunDetailUiData>>(UiState.Loading)
    val state: StateFlow<UiState<WorkflowRunDetailUiData>> = _state.asStateFlow()

    private val _actionInFlight = MutableStateFlow(false)
    val actionInFlight: StateFlow<Boolean> = _actionInFlight.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            repo.getWorkflowRun(runId).fold(
                onSuccess = { run ->
                    val checkpoints = repo.getCheckpoints(runId).getOrNull()?.checkpoints?.size ?: 0
                    _state.value = UiState.Success(WorkflowRunDetailUiData(run, checkpoints))
                },
                onFailure = { _state.value = it.toUiState() },
            )
        }
    }

    fun resume() = runAction { repo.resumeWorkflowRun(runId) }
    fun cancel() = runAction { repo.cancelWorkflowRun(runId) }

    private fun runAction(block: suspend () -> Result<*>) {
        viewModelScope.launch {
            _actionInFlight.value = true
            block()
            _actionInFlight.value = false
            refresh()
        }
    }
}
