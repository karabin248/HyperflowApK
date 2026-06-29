package com.hyperflow.operator.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hyperflow.operator.data.network.dto.CodingAgentTaskDto
import com.hyperflow.operator.data.network.dto.CodingAgentTaskListResponse
import com.hyperflow.operator.data.network.dto.TaskDiffResponse
import com.hyperflow.operator.data.network.dto.TaskEventDto
import com.hyperflow.operator.data.repository.TasksRepository
import com.hyperflow.operator.ui.components.UiState
import com.hyperflow.operator.ui.components.toUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TaskListViewModel(private val repo: TasksRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<CodingAgentTaskListResponse>>(UiState.Loading)
    val state: StateFlow<UiState<CodingAgentTaskListResponse>> = _state.asStateFlow()

    private var statusFilter: String? = null

    init { refresh() }

    fun setStatusFilter(status: String?) {
        statusFilter = status
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            repo.listTasks(status = statusFilter).fold(
                onSuccess = { _state.value = UiState.Success(it) },
                onFailure = { _state.value = it.toUiState() },
            )
        }
    }
}

class NewTaskViewModel(private val repo: TasksRepository) : ViewModel() {
    private val _submitting = MutableStateFlow(false)
    val submitting: StateFlow<Boolean> = _submitting.asStateFlow()

    private val _result = MutableStateFlow<Result<String>?>(null)
    val result: StateFlow<Result<String>?> = _result.asStateFlow()

    fun submit(prompt: String, runNow: Boolean, validationProfile: String?) {
        viewModelScope.launch {
            _submitting.value = true
            repo.createTask(prompt, runNow, validationProfile?.takeIf { it.isNotBlank() }).fold(
                onSuccess = { _result.value = Result.success(it.resolvedTaskId ?: "") },
                onFailure = { _result.value = Result.failure(it) },
            )
            _submitting.value = false
        }
    }

    fun consumeResult() { _result.value = null }
}

data class TaskDetailUiData(
    val task: CodingAgentTaskDto,
    val events: List<TaskEventDto>,
    val diff: TaskDiffResponse?,
)

class TaskDetailViewModel(private val repo: TasksRepository, private val taskId: String) : ViewModel() {
    private val _state = MutableStateFlow<UiState<TaskDetailUiData>>(UiState.Loading)
    val state: StateFlow<UiState<TaskDetailUiData>> = _state.asStateFlow()

    private val _actionInFlight = MutableStateFlow(false)
    val actionInFlight: StateFlow<Boolean> = _actionInFlight.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            val taskResult = repo.getTask(taskId)
            taskResult.fold(
                onSuccess = { task ->
                    val events = repo.getTaskEvents(taskId).getOrNull()?.events ?: emptyList()
                    val diff = repo.getTaskDiff(taskId).getOrNull()
                    _state.value = UiState.Success(TaskDetailUiData(task, events, diff))
                },
                onFailure = { _state.value = it.toUiState() },
            )
        }
    }

    fun resume() = runAction { repo.resumeTask(taskId) }
    fun cancel() = runAction { repo.cancelTask(taskId) }
    fun rollback() = runAction { repo.rollbackTask(taskId) }
    fun retry() = runAction { repo.retryTask(taskId) }

    private fun runAction(block: suspend () -> Result<*>) {
        viewModelScope.launch {
            _actionInFlight.value = true
            block()
            _actionInFlight.value = false
            refresh()
        }
    }
}

