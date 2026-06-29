package com.hyperflow.operator.data.network.dto

data class TaskDto(
    val id: String,
    val title: String,
    val description: String?,
    val status: String,
    val createdAt: String,
    val updatedAt: String?
)
