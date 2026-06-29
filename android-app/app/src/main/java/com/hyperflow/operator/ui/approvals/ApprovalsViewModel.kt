package com.hyperflow.operator.ui.approvals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hyperflow.operator.data.network.dto.ApprovalListResponse
import com.hyperflow.operator.data.repository.ApprovalsRepository
import com.hyperflow.operator.ui.components.UiState
import com.hyperflow.operator.ui.components.toUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ApprovalsViewModel(private val repo: ApprovalsRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<ApprovalListResponse>>(UiState.Loading)
    val state: StateFlow<UiState<ApprovalListResponse>> = _state.asStateFlow()

    private val _decisionInFlight = MutableStateFlow<String?>(null)
    val decisionInFlight: StateFlow<String?> = _decisionInFlight.asStateFlow()

    private var statusFilter: String? = "pending"

    init { refresh() }

    fun setStatusFilter(status: String?) {
        statusFilter = status
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            repo.listApprovals(status = statusFilter).fold(
                onSuccess = { _state.value = UiState.Success(it) },
                onFailure = { _state.value = it.toUiState() },
            )
        }
    }

    fun decide(approvalId: String, approved: Boolean, note: String?) {
        viewModelScope.launch {
            _decisionInFlight.value = approvalId
            repo.decide(approvalId, approved, note?.takeIf { it.isNotBlank() })
            _decisionInFlight.value = null
            refresh()
        }
    }
}
