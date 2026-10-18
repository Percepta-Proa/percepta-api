package com.example.Percepta.task.dto

import jakarta.validation.constraints.NotBlank

data class TaskRequestExample(
    @field:NotBlank(message = "title is required")
    val title: String,
    val description: String = ""
)
